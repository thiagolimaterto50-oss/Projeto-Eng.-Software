package br.ufscar.tes.sgma.config;

import br.ufscar.tes.sgma.dao.*;
import br.ufscar.tes.sgma.domain.*;
import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class DadosIniciais {
  @Bean
  CommandLineRunner contasIniciais(
      IUsuarioDAO usuarios,
      IAeronaveDAO aeronaves,
      ISolicitacaoDAO solicitacoes,
      DadosDemonstracao demonstracao,
      PasswordEncoder encoder,
      Environment env,
      TransactionTemplate transacao) {
    return args -> transacao.executeWithoutResult(status -> {
      boolean demo = env.acceptsProfiles(Profiles.of("!prod"));
      boolean adminDemo = demo && env.matchesProfiles("demo", "test", "apresentacao");
      String adminEmail = env.getProperty("SGMA_ADMIN_EMAIL", adminDemo ? "admin@sgma.com.br" : "")
          .strip().toLowerCase(Locale.ROOT);
      String adminSenha = env.getProperty("SGMA_ADMIN_SENHA", adminDemo ? "Admin123!" : "");
      if (!adminEmail.isBlank() && !adminSenha.isBlank()) {
        preparar(usuarios, encoder, new Administrador("Administrador", adminEmail), adminSenha);
      }
      String gestorEmail =
          env.getProperty("SGMA_GESTOR_EMAIL", demo ? "operador@sgma.com.br" : "");
      String gestorSenha = env.getProperty("SGMA_GESTOR_SENHA", demo ? "Gestor123!" : "");
      String responsavelEmail =
          env.getProperty("SGMA_RESPONSAVEL_EMAIL", demo ? "confirmacao@sgma.com.br" : "");
      String responsavelSenha =
          env.getProperty("SGMA_RESPONSAVEL_SENHA", demo ? "Responsavel123!" : "");
      if (demo) {
        if ("operador@sgma.com.br".equalsIgnoreCase(gestorEmail))
          demonstracao.migrarConta("operador", GestorSolicitacoes.class::isInstance);
        if ("confirmacao@sgma.com.br".equalsIgnoreCase(responsavelEmail))
          demonstracao.migrarConta("confirmacao", ResponsavelConfirmacao.class::isInstance);
        demonstracao.migrarConta("cliente",
            u -> u instanceof Cliente c && "DEMO-LOGIN".equals(c.getDocumento()));
      }
      preparar(usuarios, encoder, new GestorSolicitacoes("Gestor", gestorEmail), gestorSenha);
      preparar(
          usuarios,
          encoder,
          new ResponsavelConfirmacao("Responsável", responsavelEmail),
          responsavelSenha);
      if (demo) {
        preparar(
            usuarios,
            encoder,
            new Cliente("Cliente demonstração", "cliente@sgma.com.br", "DEMO-LOGIN", ""),
            "Cliente123!");
        if (usuarios.findByEmailIgnoreCase("cliente@sgma.com.br").orElseThrow() instanceof Cliente cliente
            && "DEMO-LOGIN".equals(cliente.getDocumento())
            && cliente.isAtivo()) {
          if (!aeronaves.existsByMatriculaIgnoreCase("PT-LOGIN"))
            aeronaves.save(new Aeronave("PT-LOGIN", "Embraer", "Demonstração", cliente));
          inserirExemplo(aeronaves, solicitacoes, cliente, "PT-DMA", "Cessna", "172S",
              TipoServico.INSPECAO, "Demonstração: inspeção periódica da aeronave.");
          inserirExemplo(aeronaves, solicitacoes, cliente, "PT-DMB", "Piper", "PA-28",
              TipoServico.REPARO, "Demonstração: avaliação do sistema de iluminação.");
          var gestor = usuarios.findByEmailIgnoreCase(gestorEmail).orElse(null);
          var responsavel = usuarios.findByEmailIgnoreCase(responsavelEmail).orElse(null);
          if (gestor instanceof GestorSolicitacoes g && g.isAtivo()
              && responsavel instanceof ResponsavelConfirmacao r && r.isAtivo()) {
            demonstracao.popular(cliente, g, r);
          }
        }
      }
    });
  }

  private void inserirExemplo(
      IAeronaveDAO aeronaves, ISolicitacaoDAO solicitacoes, Cliente cliente,
      String matricula, String fabricante, String modelo, TipoServico tipo, String descricao) {
    if (aeronaves.existsByMatriculaIgnoreCase(matricula)) return;
    var aeronave = aeronaves.save(new Aeronave(matricula, fabricante, modelo, cliente));
    solicitacoes.save(new Solicitacao(aeronave, tipo, descricao));
  }

  private void preparar(IUsuarioDAO usuarios, PasswordEncoder encoder, Usuario novo, String senha) {
    if (novo.getEmail().isBlank() || senha.isBlank()) return;
    var existente = usuarios.findByEmailIgnoreCase(novo.getEmail());
    if (existente.isPresent() && !existente.get().getPerfil().equals(novo.getPerfil()))
      throw new IllegalStateException("O e-mail da conta inicial já pertence a outro perfil: " + novo.getEmail());
    // Migra somente os marcadores antigos. Nunca redefine uma senha já configurada.
    if (existente.isPresent() && !existente.get().getSenhaHash().equals("!SEM_LOGIN")) return;
    if (senha.length() < 8 || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new IllegalArgumentException(
          "Senha inicial deve ter no mínimo 8 caracteres e no máximo 72 bytes.");
    var u = existente.orElse(novo);
    u.definirSenhaHash(encoder.encode(senha));
    usuarios.save(u);
  }
}
