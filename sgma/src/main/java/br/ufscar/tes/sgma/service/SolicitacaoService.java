package br.ufscar.tes.sgma.service;

import br.ufscar.tes.sgma.dao.*;
import br.ufscar.tes.sgma.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

@Service
@Validated
@Transactional
public class SolicitacaoService {
  @Autowired private ISolicitacaoDAO solicitacoes;
  @Autowired private IAeronaveDAO aeronaves;
  @Autowired private AcessoService acesso;

  /** Dados exibidos no painel inicial. */
  public record ResumoPainel(long total, long abertas, long emAnalise, List<Solicitacao> recentes) {}

  @Transactional(readOnly = true)
  public java.util.Map<SituacaoSolicitacao, Long> resumoPorSituacao() {
    acesso.exigirAdministrador();
    var totais = new java.util.EnumMap<SituacaoSolicitacao, Long>(SituacaoSolicitacao.class);
    for (var situacao : SituacaoSolicitacao.values()) totais.put(situacao, 0L);
    solicitacoes.contarPorSituacao().forEach(linha -> totais.put(linha.getSituacao(), linha.getTotal()));
    return totais;
  }

  @Transactional(readOnly = true)
  public ResumoPainel resumoPainel() {
    Long clienteId = acesso.filtroCliente();
    var recentes =
        solicitacoes
            .pesquisar(null, "%", clienteId, PageRequest.of(0, 5, Sort.by("id").descending()))
            .getContent();
    // Materializa os vínculos ainda na transação, sem Open Session in View.
    recentes.forEach(this::carregarVinculos);
    return new ResumoPainel(
        solicitacoes.contar(clienteId, null),
        solicitacoes.contar(clienteId, SituacaoSolicitacao.ABERTA),
        solicitacoes.contar(clienteId, SituacaoSolicitacao.EM_ANALISE),
        recentes);
  }

  @Transactional(readOnly = true)
  public Page<Solicitacao> pesquisar(String busca, SituacaoSolicitacao situacao, int pagina) {
    String termo =
        busca
            .strip()
            .toLowerCase(Locale.ROOT)
            .replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");
    var resultado =
        solicitacoes.pesquisar(
            situacao,
            "%" + termo + "%",
            acesso.filtroCliente(),
            PageRequest.of(Math.max(0, pagina), 10, Sort.by("id").descending()));
    resultado.forEach(this::carregarVinculos);
    return resultado;
  }

  @Transactional(readOnly = true)
  public Solicitacao detalhar(Long id) {
    var s =
        solicitacoes
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    acesso.verificar(s);
    carregarVinculos(s);
    s.getHistorico().forEach(e -> e.getAutor().getNome());
    s.getComplementos().size();
    if (s.getConfirmacao() != null) s.getConfirmacao().getResponsavel().getNome();
    s.getOrcamentos()
        .forEach(
            o -> {
              o.getElaborador().getNome();
              if (o.getDecisor() != null) o.getDecisor().getNome();
            });
    return s;
  }

  private void carregarVinculos(Solicitacao s) {
    s.getCliente().getNome();
    s.getAeronave().getMatricula();
  }

  public record AberturaForm(
      @NotNull Long aeronaveId,
      @NotNull TipoServico tipoServico,
      @NotBlank @Size(max = 2000) String descricao) {}

  public record CancelamentoForm(@NotBlank @Size(max = 1000) String motivo) {}

  public record EncaminhamentoForm(@NotBlank @Size(max = 2000) String descricao) {}

  public record ConfirmacaoForm(
      @NotNull
          @PastOrPresent
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
          java.time.LocalDate dataRealizacao,
      @Size(max = 500) String referencia) {}

  public void encaminhar(Long id, @Valid EncaminhamentoForm form) {
    buscar(id).encaminhar(form.descricao(), gestorAtual());
  }

  public void confirmar(Long id, @Valid ConfirmacaoForm form) {
    var responsavel = acesso.responsavel();
    buscar(id).confirmar(form.dataRealizacao(), form.referencia(), responsavel);
  }

  public record TriagemForm(@NotBlank @Size(max = 2000) String observacoes) {}

  public void registrarTriagem(Long id, @Valid TriagemForm form) {
    buscar(id).registrarTriagem(form.observacoes(), acesso.gestor());
  }

  public record PerguntaForm(@NotBlank @Size(max = 2000) String pergunta) {}

  public record RespostaForm(@NotBlank @Size(max = 2000) String resposta) {}

  public record OrcamentoForm(
      @NotBlank @Size(max = 2000) String descricaoServico,
      @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2)
          java.math.BigDecimal valorTotal,
      @NotNull
          @FutureOrPresent
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
          java.time.LocalDate dataValidade) {}

  public record DecisaoForm(@NotNull DecisaoOrcamento decisao) {}

  public void enviarOrcamento(Long id, @Valid OrcamentoForm form) {
    buscar(id)
        .enviarOrcamento(
            form.descricaoServico(), form.valorTotal(), form.dataValidade(), gestorAtual());
  }

  public void iniciarRevisao(Long id, Long orcamentoId) {
    buscar(id).iniciarRevisao(orcamentoId, gestorAtual());
  }

  public void decidirOrcamento(Long id, Long orcamentoId, @Valid DecisaoForm form) {
    Solicitacao solicitacao = buscar(id);
    solicitacao.decidirOrcamento(orcamentoId, form.decisao(), acesso.cliente());
  }

  public void solicitarComplemento(Long id, @Valid PerguntaForm form) {
    buscar(id).solicitarComplemento(form.pergunta(), gestorAtual());
  }

  public void responderComplemento(Long id, Long complementoId, @Valid RespostaForm form) {
    Solicitacao solicitacao = buscar(id);
    solicitacao.responderComplemento(complementoId, form.resposta(), acesso.cliente());
  }

  public Solicitacao abrir(@Valid AberturaForm form) {
    acesso.cliente();
    Aeronave aeronave =
        aeronaves
            .buscarParaAlteracao(form.aeronaveId())
            .orElseThrow(() -> new ErroDeRegra.Dados("rule.aircraftMissing",
          "Aeronave não encontrada."));
    acesso.verificarCliente(aeronave.getCliente().getId());
    return solicitacoes.save(new Solicitacao(aeronave, form.tipoServico(), form.descricao()));
  }

  public void iniciarAnalise(Long id) {
    buscar(id).iniciarAnalise(gestorAtual());
  }

  public void cancelar(Long id, @Valid CancelamentoForm form) {
    if (acesso.atual() instanceof ResponsavelConfirmacao)
      throw new org.springframework.security.access.AccessDeniedException(
          "O responsável não pode cancelar solicitações.");
    buscar(id).cancelar(form.motivo(), acesso.atual());
  }

  private Solicitacao buscar(Long id) {
    var s =
        solicitacoes
            .findById(id)
            .orElseThrow(() -> new ErroDeRegra.Dados("rule.requestMissing",
          "Solicitação não encontrada."));
    acesso.verificar(s);
    return s;
  }

  private GestorSolicitacoes gestorAtual() {
    return acesso.gestor();
  }
}
