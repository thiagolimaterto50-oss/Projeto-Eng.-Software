package br.ufscar.tes.sgma.config;

import br.ufscar.tes.sgma.dao.IAeronaveDAO;
import br.ufscar.tes.sgma.dao.IClienteDAO;
import br.ufscar.tes.sgma.dao.ISolicitacaoDAO;
import br.ufscar.tes.sgma.dao.IUsuarioDAO;
import br.ufscar.tes.sgma.domain.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class DadosDemonstracao {
  private final IUsuarioDAO usuarios;
  private final IClienteDAO clientes;
  private final IAeronaveDAO aeronaves;
  private final ISolicitacaoDAO solicitacoes;
  private final EntityManager entityManager;
  private final PasswordEncoder encoder;

  DadosDemonstracao(IUsuarioDAO usuarios, IClienteDAO clientes, IAeronaveDAO aeronaves,
      ISolicitacaoDAO solicitacoes, EntityManager entityManager, PasswordEncoder encoder) {
    this.usuarios = usuarios;
    this.clientes = clientes;
    this.aeronaves = aeronaves;
    this.solicitacoes = solicitacoes;
    this.entityManager = entityManager;
    this.encoder = encoder;
  }

  void popular(Cliente demo, GestorSolicitacoes gestor, ResponsavelConfirmacao responsavel) {
    var laura = cliente("Laura Nogueira Tavares", "laura.tavares", "DOC-DEMO-0001");
    var marcos = cliente("Marcos Vinícius Azevedo", "marcos.azevedo", "DOC-DEMO-0002");
    var renata = cliente("Renata Albuquerque Lima", "renata.lima", "DOC-DEMO-0003");
    var pedro = cliente("Pedro Henrique Siqueira", "pedro.siqueira", "DOC-DEMO-0004");
    var camila = cliente("Camila Duarte Ribeiro", "camila.ribeiro", "DOC-DEMO-0005");

    exemplo(demo, "DEMO-101", "Cessna", "182T Skylane", TipoServico.INSPECAO,
        "Solicito inspeção periódica e conferência da documentação para agendar a próxima operação.",
        s -> s.iniciarAnalise(gestor));
    exemplo(demo, "DEMO-102", "Embraer", "Phenom 300E", TipoServico.REPARO,
        "A iluminação de leitura da cabine apresenta falhas intermitentes.",
        s -> {
          s.iniciarAnalise(gestor);
          orcar(s, gestor, "Avaliação da iluminação interna e orçamento de peças e mão de obra.",
              "4850.00");
        });
    exemplo(demo, "DEMO-103", "Piper", "Archer LX", TipoServico.MODIFICACAO,
        "Gostaria de avaliar a instalação de portas USB para os passageiros.",
        s -> {
          s.iniciarAnalise(gestor);
          s.solicitarComplemento("Quantos pontos de recarga deseja incluir na proposta?", gestor);
        });
    exemplo(laura, "DEMO-104", "Cessna", "172 Skyhawk", TipoServico.INSPECAO,
        "Peço a conferência de registros e a inspeção de recebimento da aeronave.",
        s -> s.iniciarAnalise(gestor));
    exemplo(laura, "DEMO-105", "Piper", "PA-44 Seminole", TipoServico.REPARO,
        "A trava do compartimento de bagagem está difícil de acionar.",
        s -> {
          s.iniciarAnalise(gestor);
          s.registrarTriagem("Aguardar a disponibilidade da aeronave para avaliação na oficina.", gestor);
        });
    exemplo(marcos, "DEMO-106", "Embraer", "Praetor 600", TipoServico.MODIFICACAO,
        "Solicito proposta para renovar o revestimento dos assentos da cabine.",
        s -> {
          s.iniciarAnalise(gestor);
          orcar(s, gestor, "Fornecimento de materiais para revestimento e mão de obra.",
              "42900.00");
          decidir(s, marcos, DecisaoOrcamento.APROVADO);
        });
    exemplo(marcos, "DEMO-107", "Cessna", "208 Caravan", TipoServico.OUTRO,
        "Preciso reagendar a entrada da aeronave na oficina por mudança na escala de voos.",
        s -> s.cancelar("O atendimento será solicitado novamente após a definição da escala.", marcos));
    exemplo(renata, "DEMO-108", "Piper", "M600", TipoServico.REPARO,
        "Solicito avaliação de desgaste no acabamento do compartimento de bagagem.",
        s -> {
          s.iniciarAnalise(gestor);
          orcar(s, gestor, "Serviço de acabamento interno e substituição de itens danificados.",
              "3200.00");
          decidir(s, renata, DecisaoOrcamento.RECUSADO);
        });
    exemplo(pedro, "DEMO-109", "Cessna", "182T Skylane", TipoServico.INSPECAO,
        "Solicito inspeção programada antes de retornar a aeronave à operação.",
        s -> {
          s.iniciarAnalise(gestor);
          orcar(s, gestor, "Inspeção programada e conferência de registros.", "6750.00");
          decidir(s, pedro, DecisaoOrcamento.APROVADO);
          s.encaminhar("Atendimento encaminhado à equipe da oficina.", gestor);
          s.confirmar(s.getDataHoraEncaminhamento().toLocalDate(), "OS-DEMO-0109", responsavel);
        });
    exemplo(camila, "DEMO-110", "Embraer", "Phenom 300E", TipoServico.REPARO,
        "O acionamento elétrico de um assento da cabine apresenta falha.",
        s -> {
          s.iniciarAnalise(gestor);
          orcar(s, gestor, "Avaliação do assento e substituição do componente necessário.", "8300.00");
          decidir(s, camila, DecisaoOrcamento.APROVADO);
          s.encaminhar("Aeronave recebida pela oficina. Aguardando confirmação do serviço.", gestor);
        });
  }

  private Cliente cliente(String nome, String conta, String documento) {
    String email = conta + "@sgma.com.br";
    migrarConta(conta, u -> u instanceof Cliente c && documento.equals(c.getDocumento()));
    var existente = usuarios.findByEmailIgnoreCase(email);
    if (existente.isPresent()) {
      return existente.get() instanceof Cliente c && documento.equals(c.getDocumento()) ? c : null;
    }
    if (clientes.existsByDocumento(documento)) return null;
    var cliente = new Cliente(nome, email, documento, "");
    cliente.definirSenhaHash(encoder.encode("Cliente123!"));
    return clientes.save(cliente);
  }

  void migrarConta(String conta, Predicate<Usuario> contaDeDemonstracao) {
    String email = conta + "@sgma.com.br";
    if (usuarios.existsByEmailIgnoreCase(email)) return;
    usuarios.findByEmailIgnoreCase(conta + "@sgma.invalid").filter(contaDeDemonstracao)
        .ifPresent(u -> u.atualizarDados(u.getNome(), email, u.isAtivo()));
  }

  private void exemplo(Cliente cliente, String matricula, String fabricante, String modelo,
      TipoServico tipo, String descricao, Consumer<Solicitacao> fluxo) {
    if (cliente == null || !cliente.isAtivo() || aeronaves.existsByMatriculaIgnoreCase(matricula)) return;
    var aeronave = aeronaves.save(new Aeronave(matricula, fabricante, modelo, cliente));
    var solicitacao = new Solicitacao(aeronave, tipo, descricao);
    fluxo.accept(solicitacao);
    solicitacoes.save(solicitacao);
  }

  private void orcar(Solicitacao solicitacao, GestorSolicitacoes gestor, String descricao,
      String valor) {
    solicitacao.enviarOrcamento(descricao, new BigDecimal(valor), LocalDate.now().plusDays(30), gestor);
  }

  private void decidir(Solicitacao solicitacao, Cliente cliente, DecisaoOrcamento decisao) {
    solicitacoes.save(solicitacao);
    entityManager.flush();
    solicitacao.decidirOrcamento(solicitacao.getOrcamentoVigente().getId(), decisao, cliente);
  }
}
