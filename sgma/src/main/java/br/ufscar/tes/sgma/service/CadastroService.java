package br.ufscar.tes.sgma.service;

import br.ufscar.tes.sgma.dao.*;
import br.ufscar.tes.sgma.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

@Service
@Validated
@Transactional
public class CadastroService {
  @Autowired private IClienteDAO clientes;
  @Autowired private IUsuarioDAO usuarios;
  @Autowired private IAeronaveDAO aeronaves;
  @Autowired private AcessoService acesso;
  @Autowired private org.springframework.security.crypto.password.PasswordEncoder encoder;

  @Transactional(readOnly = true)
  public List<Cliente> listarClientes() {
    acesso.exigirGestao();
    return clientes.findAll();
  }

  /** Clientes ativos disponíveis no cadastro de aeronave pela gestão. */
  @Transactional(readOnly = true)
  public List<Cliente> listarClientesAtivosParaVinculo() {
    var autor = acesso.atual();
    if (!(autor instanceof GestorSolicitacoes || autor instanceof Administrador)) return List.of();
    return clientes.findAll().stream().filter(Cliente::isAtivo).toList();
  }

  /** Aeronaves que o usuário atual pode ver (o cliente vê somente as próprias). */
  @Transactional(readOnly = true)
  public List<Aeronave> listarAeronavesVisiveis() {
    Long clienteId = acesso.filtroCliente();
    var lista =
        aeronaves.findAll().stream()
            .filter(a -> clienteId == null || a.getCliente().getId().equals(clienteId))
            .toList();
    lista.forEach(a -> a.getCliente().getNome());
    return lista;
  }

  /** Aeronaves ativas do cliente atual, disponíveis para abrir uma solicitação. */
  @Transactional(readOnly = true)
  public List<Aeronave> listarAeronavesParaSolicitacao() {
    acesso.cliente();
    return listarAeronavesVisiveis().stream()
        .filter(a -> a.isAtiva() && a.getCliente().isAtivo())
        .toList();
  }

  @Transactional(readOnly = true)
  public Cliente buscarClienteParaEdicao(Long id) {
    acesso.exigirGestao();
    return clientes
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @Transactional(readOnly = true)
  public Aeronave buscarAeronaveParaEdicao(Long id) {
    acesso.exigirGestao();
    var a =
        aeronaves
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    a.getCliente().getNome();
    return a;
  }

  public record ClienteForm(
      @NotBlank @Size(max = 120) String nome,
      @NotBlank @Email @Size(max = 180) String email,
      @NotBlank @Size(max = 30) String documento,
      @Size(max = 30) String telefone) {}

  public record AeronaveForm(
      @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{3,12}") String matricula,
      @NotBlank @Size(max = 80) String fabricante,
      @NotBlank @Size(max = 80) String modelo,
      Long clienteId) {}

  public Cliente cadastrarCliente(@Valid ClienteForm form, String senha) {
    acesso.exigirGestao();
    return criarCliente(form, senha);
  }

  public record CadastroPublicoForm(
      @NotBlank @Size(max = 120) String nome,
      @NotBlank @Email @Size(max = 180) String email,
      @NotBlank @Size(max = 30) String documento,
      @Size(max = 30) String telefone,
      @NotBlank @Size(min = 8, max = 72) String senha,
      @NotBlank @Size(max = 72) String confirmacaoSenha) {}

  public enum PerfilInterno { GESTOR, RESPONSAVEL }

  public record UsuarioInternoForm(
      @NotBlank @Size(max = 120) String nome,
      @NotBlank @Email @Size(max = 180) String email,
      @NotNull PerfilInterno perfil,
      @NotBlank @Size(min = 8, max = 72) String senha) {}

  @Transactional(readOnly = true)
  public List<Usuario> listarUsuarios() {
    acesso.exigirAdministrador();
    return usuarios.findAllByOrderByNomeAscEmailAsc();
  }

  public record ResumoAdministrativo(long clientes, long usuarios, long aeronaves) {}

  @Transactional(readOnly = true)
  public ResumoAdministrativo resumoAdministrativo() {
    acesso.exigirAdministrador();
    return new ResumoAdministrativo(clientes.count(), usuarios.count(), aeronaves.count());
  }

  public record EdicaoUsuarioForm(
      @NotBlank @Size(max = 120) String nome,
      @NotBlank @Email @Size(max = 180) String email) {}

  @Transactional(readOnly = true)
  public Usuario buscarUsuarioParaEdicao(Long id) {
    var admin = acesso.exigirAdministrador();
    var usuario = usuarios.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (usuario.getId().equals(admin.getId()) || usuario instanceof Cliente)
      throw new AccessDeniedException("Use a tela correspondente para administrar esta conta.");
    return usuario;
  }

  public void editarUsuario(Long id, @Valid EdicaoUsuarioForm form, boolean ativo, String senha) {
    var usuario = buscarUsuarioParaEdicao(id);
    String email = form.email().strip().toLowerCase(Locale.ROOT);
    verificarEmailDisponivel(email, id);
    if (senha != null && !senha.isEmpty()) {
      validarSenha(senha);
      usuario.definirSenhaHash(encoder.encode(senha));
    }
    usuario.atualizarDados(form.nome().strip(), email, ativo);
  }

  public void cadastrarUsuarioInterno(@Valid UsuarioInternoForm form) {
    acesso.exigirAdministrador();
    validarSenha(form.senha());
    String nome = form.nome().strip();
    String email = form.email().strip().toLowerCase(Locale.ROOT);
    if (usuarios.existsByEmailIgnoreCase(email))
      throw new ErroDeRegra.Dados("rule.emailTaken",
          "E-mail já cadastrado. Informe outro endereço ou confira a conta existente.");
    Usuario usuario = switch (form.perfil()) {
      case GESTOR -> new GestorSolicitacoes(nome, email);
      case RESPONSAVEL -> new ResponsavelConfirmacao(nome, email);
    };
    usuario.definirSenhaHash(encoder.encode(form.senha()));
    usuarios.save(usuario);
  }

  public Cliente cadastrarPublico(@Valid CadastroPublicoForm form) {
    if (!form.senha().equals(form.confirmacaoSenha()))
      throw new ErroDeRegra.Dados("rule.passwordMismatch",
          "As senhas não coincidem. Em Confirmar senha, repita a senha informada.");
    // O tipo da conta é fixo. Nenhum perfil ou identificador vem do formulário público.
    return criarCliente(new ClienteForm(form.nome(), form.email(), form.documento(), form.telefone()), form.senha());
  }

  private Cliente criarCliente(ClienteForm form, String senha) {
    validarSenha(senha);
    String email = form.email().strip().toLowerCase(Locale.ROOT);
    if (usuarios.existsByEmailIgnoreCase(email))
      throw new ErroDeRegra.Dados("rule.emailTaken",
          "E-mail já cadastrado. Informe outro endereço ou confira a conta existente.");
    if (clientes.existsByDocumento(form.documento().strip()))
      throw new ErroDeRegra.Dados("rule.documentTaken",
          "Documento já cadastrado. Confira o número e a conta existente.");
    var cliente =
        new Cliente(form.nome().strip(), email, form.documento().strip(), form.telefone());
    cliente.definirSenhaHash(encoder.encode(senha));
    return clientes.save(cliente);
  }

  public Aeronave cadastrarAeronave(@Valid AeronaveForm form, String justificativa) {
    var autor = acesso.atual();
    Long clienteId;
    if (autor instanceof Cliente clienteAtual) {
      if (form.clienteId() != null && !form.clienteId().equals(clienteAtual.getId()))
        throw new org.springframework.security.access.AccessDeniedException("Cadastre a aeronave em sua própria conta.");
      clienteId = clienteAtual.getId();
      justificativa = null;
    } else {
      acesso.exigirGestao();
      clienteId = form.clienteId();
    }
    if (clienteId == null) throw new ErroDeRegra.Dados("rule.selectCustomer",
          "Selecione o cliente da aeronave.");
    validarJustificativa(justificativa);
    String matricula = form.matricula().toUpperCase(Locale.ROOT);
    Cliente cliente =
        clientes
            .findById(clienteId)
            .orElseThrow(() -> new ErroDeRegra.Dados("rule.customerMissing",
          "Cliente não encontrado."));
    if (!cliente.isAtivo()) throw new ErroDeRegra.Dados("rule.customerInactive",
          "Cliente inativo.");
    if (aeronaves.existsByMatriculaIgnoreCaseAndAtivaTrue(matricula))
      throw new ErroDeRegra.Dados("rule.registrationTaken",
          "Já existe uma aeronave ativa com esta matrícula.");
    var a = new Aeronave(matricula, form.fabricante().strip(), form.modelo().strip(), cliente);
    a.atualizar(matricula, form.fabricante().strip(), form.modelo().strip(), justificativa, true);
    return aeronaves.save(a);
  }

  public void editarCliente(Long id, @Valid ClienteForm form, boolean ativo, String senha) {
    acesso.exigirGestao();
    var c =
        clientes
            .findById(id)
            .orElseThrow(() -> new ErroDeRegra.Dados("rule.customerMissing",
          "Cliente não encontrado."));
    if (senha != null && !senha.isEmpty()) {
      validarSenha(senha);
      c.definirSenhaHash(encoder.encode(senha));
    }
    atualizarDados(c, form, ativo);
  }

  public void editarMeusDados(@Valid ClienteForm form) {
    var cliente = acesso.cliente();
    atualizarDados(cliente, form, cliente.isAtivo());
  }

  private void atualizarDados(Cliente cliente, ClienteForm form, boolean ativo) {
    String email = form.email().strip().toLowerCase(Locale.ROOT);
    verificarEmailDisponivel(email, cliente.getId());
    if (clientes.findAll().stream().anyMatch(u ->
        !u.getId().equals(cliente.getId()) && u.getDocumento().equals(form.documento().strip())))
      throw new ErroDeRegra.Dados("rule.documentTaken",
          "Documento já cadastrado. Confira o número e a conta existente.");
    cliente.atualizar(form.nome().strip(), email, form.documento().strip(), form.telefone(), ativo);
  }

  private void verificarEmailDisponivel(String email, Long id) {
    if (usuarios.findByEmailIgnoreCase(email).filter(u -> !u.getId().equals(id)).isPresent())
      throw new ErroDeRegra.Dados("rule.emailTaken",
          "E-mail já cadastrado. Informe outro endereço ou confira a conta existente.");
  }

  public void editarAeronave(
      Long id, @Valid AeronaveForm form, boolean ativa, String justificativa) {
    var autor = acesso.exigirGestao();
    validarJustificativa(justificativa);
    var a =
        aeronaves
            .buscarParaAlteracao(id)
            .orElseThrow(() -> new ErroDeRegra.Dados("rule.aircraftMissing",
          "Aeronave não encontrada."));
    var cliente = a.getCliente();
    if (autor instanceof GestorSolicitacoes) {
      if (form.clienteId() == null) throw new ErroDeRegra.Dados("rule.selectCustomer",
          "Selecione o cliente da aeronave.");
      cliente = clientes.findById(form.clienteId())
          .orElseThrow(() -> new ErroDeRegra.Dados("rule.customerMissing", "Cliente não encontrado."));
    } else {
      if (form.clienteId() != null && !form.clienteId().equals(cliente.getId()))
        throw new AccessDeniedException("A correção de vínculo é uma operação do gestor.");
      justificativa = a.getJustificativaVinculo();
    }
    if (ativa && !cliente.isAtivo())
      throw new ErroDeRegra.Dados("rule.reactivateCustomer",
          "Reative o cliente antes de ativar a aeronave.");
    String matricula = form.matricula().toUpperCase(Locale.ROOT);
    if (ativa
        && aeronaves.findAll().stream()
            .anyMatch(
                o ->
                    !o.getId().equals(id)
                        && o.isAtiva()
                        && o.getMatricula().equalsIgnoreCase(matricula)))
      throw new ErroDeRegra.Dados("rule.registrationTaken",
          "Já existe uma aeronave ativa com esta matrícula.");
    if (autor instanceof GestorSolicitacoes gestor) a.corrigirVinculo(cliente, justificativa, gestor);
    a.atualizar(matricula, form.fabricante().strip(), form.modelo().strip(), justificativa, ativa);
  }

  @Transactional(readOnly = true)
  public java.util.List<AlteracaoVinculo> historicoVinculo(Long id) {
    acesso.exigirGestao();
    var historico = aeronaves.findById(id).orElseThrow().getAlteracoesVinculo();
    historico.forEach(h -> {
      h.getClienteAnterior().getNome(); h.getClienteNovo().getNome(); h.getAutor().getNome();
    });
    return java.util.List.copyOf(historico);
  }

  private void validarJustificativa(String texto) {
    if (texto != null && texto.length() > 1000)
      throw new ErroDeRegra.Dados("rule.reasonLength",
          "Justificativa deve ter até 1000 caracteres.");
  }

  private void validarSenha(String senha) {
    if (senha == null
        || senha.isBlank()
        || senha.length() < 8
        || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new ErroDeRegra.Dados("rule.passwordLength",
          "Senha deve ter no mínimo 8 caracteres e no máximo 72 bytes.");
  }
}
