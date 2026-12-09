package br.ufscar.tes.sgma.controller;

import br.ufscar.tes.sgma.domain.*;
import br.ufscar.tes.sgma.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PortalController {
  @Autowired private MensagensPortal textos;
  @Autowired private CadastroService cadastro;
  @Autowired private SolicitacaoService servico;
  @Autowired private MessageSource mensagens;
  @Autowired private HttpServletRequest request;

  @ModelAttribute
  void referencias(Model model) {
    model.addAttribute("situacoes", SituacaoSolicitacao.values());
    model.addAttribute("tipos", TipoServico.values());
  }

  @GetMapping("/painel")
  public String painel(Model model) {
    var resumo = servico.resumoPainel();
    model.addAttribute("total", resumo.total());
    model.addAttribute("abertas", resumo.abertas());
    model.addAttribute("analise", resumo.emAnalise());
    if (Boolean.TRUE.equals(model.getAttribute("administrador"))) {
      var cadastros = cadastro.resumoAdministrativo();
      model.addAttribute("aeronavesTotal", cadastros.aeronaves());
      model.addAttribute("clientesTotal", cadastros.clientes());
      model.addAttribute("usuariosTotal", cadastros.usuarios());
      model.addAttribute("totaisPorSituacao", servico.resumoPorSituacao());
    } else {
      model.addAttribute("aeronavesTotal", cadastro.listarAeronavesVisiveis().size());
    }
    model.addAttribute("registros", resumo.recentes());
    return "painel";
  }

  @GetMapping("/clientes")
  public String clientes(Model model) {
    model.addAttribute("clientes", cadastro.listarClientes());
    if (!model.containsAttribute("form"))
      model.addAttribute("form", new CadastroService.ClienteForm("", "", "", ""));
    return "clientes";
  }

  @PostMapping("/clientes")
  public String cadastrarCliente(
      @Valid @ModelAttribute("form") CadastroService.ClienteForm form,
      BindingResult errors,
      @RequestParam(defaultValue = "") String senha,
      Model model,
      RedirectAttributes redirect) {
    if (errors.hasErrors()) return clientes(model);
    try {
      cadastro.cadastrarCliente(form, senha);
    } catch (IllegalArgumentException e) {
      errors.reject("cadastro", textos.erro(e));
      return clientes(model);
    }
    redirect.addFlashAttribute("sucesso", "feedback.customerCreated");
    return "redirect:/clientes";
  }

  @GetMapping("/aeronaves")
  public String aeronaves(Model model) {
    model.addAttribute("aeronaves", cadastro.listarAeronavesVisiveis());
    model.addAttribute("clientes", cadastro.listarClientesAtivosParaVinculo());
    if (!model.containsAttribute("form"))
      model.addAttribute("form", new CadastroService.AeronaveForm("", "", "", null));
    return "aeronaves";
  }

  @PostMapping("/aeronaves")
  public String cadastrarAeronave(
      @Valid @ModelAttribute("form") CadastroService.AeronaveForm form,
      BindingResult errors,
      @RequestParam(defaultValue = "") String justificativaVinculo,
      Model model,
      RedirectAttributes redirect) {
    if (justificativaVinculo.length() <= 1000) model.addAttribute("justificativaVinculo", justificativaVinculo);
    if (errors.hasErrors()) return aeronaves(model);
    try {
      cadastro.cadastrarAeronave(form, justificativaVinculo);
    } catch (IllegalArgumentException e) {
      errors.reject("cadastro", textos.erro(e));
      return aeronaves(model);
    }
    redirect.addFlashAttribute("sucesso", "feedback.aircraftCreated");
    return "redirect:/aeronaves";
  }

  @GetMapping("/solicitacoes")
  public String listar(
      @RequestParam(defaultValue = "") String busca,
      @RequestParam(required = false) SituacaoSolicitacao situacao,
      @RequestParam(defaultValue = "0") int pagina,
      Model model) {
    var resultado = servico.pesquisar(busca, situacao, pagina);
    model.addAttribute("resultado", resultado);
    model.addAttribute("registros", resultado.getContent());
    model.addAttribute("busca", busca);
    model.addAttribute("situacaoSelecionada", situacao);
    return "solicitacoes";
  }

  @GetMapping("/solicitacoes/nova")
  public String nova(Model model) {
    model.addAttribute("aeronaves", cadastro.listarAeronavesParaSolicitacao());
    if (!model.containsAttribute("form"))
      model.addAttribute("form", new SolicitacaoService.AberturaForm(null, null, ""));
    return "nova-solicitacao";
  }

  @PostMapping("/solicitacoes")
  public String abrir(
      @Valid @ModelAttribute("form") SolicitacaoService.AberturaForm form,
      BindingResult errors,
      Model model,
      RedirectAttributes redirect) {
    if (errors.hasErrors()) return nova(model);
    try {
      Long id = servico.abrir(form).getId();
      redirect.addFlashAttribute("sucesso", "feedback.requestOpened");
      return "redirect:/solicitacoes/" + id;
    } catch (IllegalArgumentException e) {
      errors.reject("abertura", textos.erro(e));
      return nova(model);
    }
  }

  @GetMapping("/solicitacoes/{id}")
  public String detalhes(@PathVariable Long id, Model model) {
    model.addAttribute("solicitacao", servico.detalhar(id));
    return "detalhes";
  }

  @PostMapping("/solicitacoes/{id}/complementos")
  public String pedirComplemento(
      @PathVariable Long id,
      @Valid SolicitacaoService.PerguntaForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.solicitarComplemento(id, form);
        redirect.addFlashAttribute("sucesso", "feedback.questionSent");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "pergunta");
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/complementos/{complementoId}/responder")
  public String responderComplemento(
      @PathVariable Long id,
      @PathVariable Long complementoId,
      @Valid SolicitacaoService.RespostaForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.responderComplemento(id, complementoId, form);
        redirect.addFlashAttribute("sucesso", "feedback.answerSent");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "resposta");
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/analisar")
  public String analisar(@PathVariable Long id, RedirectAttributes redirect) {
    try {
      servico.iniciarAnalise(id);
      redirect.addFlashAttribute("sucesso", "feedback.reviewStarted");
    } catch (IllegalArgumentException | IllegalStateException e) {
      redirect.addFlashAttribute("erro", orientacao(e));
    }
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/orcamentos")
  public String enviarOrcamento(
      @PathVariable Long id,
      @Valid SolicitacaoService.OrcamentoForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.enviarOrcamento(id, form);
        redirect.addFlashAttribute("sucesso", "feedback.quoteSent");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "descricaoServico", "valorTotal", "dataValidade");
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/orcamentos/{oid}/decidir")
  public String decidirOrcamento(
      @PathVariable Long id,
      @PathVariable Long oid,
      @Valid SolicitacaoService.DecisaoForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.decidirOrcamento(id, oid, form);
        redirect.addFlashAttribute("sucesso", "feedback.decisionSaved");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/orcamentos/{oid}/revisar")
  public String revisarOrcamento(
      @PathVariable Long id, @PathVariable Long oid, RedirectAttributes redirect) {
    try {
      servico.iniciarRevisao(id, oid);
      redirect.addFlashAttribute("sucesso", "feedback.revisionStarted");
    } catch (IllegalArgumentException | IllegalStateException e) {
      redirect.addFlashAttribute("erro", orientacao(e));
    }
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/cancelar")
  public String cancelar(
      @PathVariable Long id,
      @Valid SolicitacaoService.CancelamentoForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.cancelar(id, form);
        redirect.addFlashAttribute("sucesso", "feedback.requestCanceled");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "motivo");
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/encaminhar")
  public String encaminhar(
      @PathVariable Long id,
      @Valid SolicitacaoService.EncaminhamentoForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.encaminhar(id, form);
        redirect.addFlashAttribute("sucesso", "feedback.requestForwarded");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "descricao");
    return "redirect:/solicitacoes/" + id;
  }

  @PostMapping("/solicitacoes/{id}/confirmar")
  public String confirmar(
      @PathVariable Long id,
      @Valid SolicitacaoService.ConfirmacaoForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.confirmar(id, form);
        redirect.addFlashAttribute("sucesso", "feedback.requestCompleted");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "dataRealizacao", "referencia");
    return "redirect:/solicitacoes/" + id;
  }

  private String orientacao(RuntimeException erro) {
    if (erro instanceof IllegalStateException)
      return textos.obter("error.checkStatus", textos.erro(erro));
    return textos.erro(erro);
  }

  private String mensagensDeCampo(BindingResult errors) {
    return errors.getAllErrors().stream()
        .map(error -> mensagens.getMessage(error, LocaleContextHolder.getLocale()))
        .distinct()
        .collect(Collectors.joining(" "));
  }

  private void preservarCampos(RedirectAttributes redirect, BindingResult errors, String... campos) {
    if (!redirect.getFlashAttributes().containsKey("erro")) return;
    var valores = new LinkedHashMap<String, Object>();
    for (String campo : campos) {
      String valor = request.getParameter(campo);
      if (!errors.hasFieldErrors(campo) && valor != null && valor.length() <= 2000)
        valores.put(campo, valor);
    }
    redirect.addFlashAttribute("rascunho", valores);
  }

  @PostMapping("/solicitacoes/{id}/triagem")
  public String triagem(
      @PathVariable Long id,
      @Valid SolicitacaoService.TriagemForm form,
      BindingResult errors,
      RedirectAttributes redirect) {
    if (errors.hasErrors())
      redirect.addFlashAttribute("erro", mensagensDeCampo(errors));
    else
      try {
        servico.registrarTriagem(id, form);
        redirect.addFlashAttribute("sucesso", "feedback.screeningSaved");
      } catch (IllegalArgumentException | IllegalStateException e) {
        redirect.addFlashAttribute("erro", orientacao(e));
      }
    preservarCampos(redirect, errors, "observacoes");
    return "redirect:/solicitacoes/" + id;
  }
}
