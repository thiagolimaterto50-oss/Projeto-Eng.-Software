package br.ufscar.tes.sgma.controller;

import br.ufscar.tes.sgma.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CadastroEdicaoController {
  @Autowired private MensagensPortal textos;
  @Autowired private CadastroService cadastro;
  @Autowired private AcessoService acesso;

  @GetMapping("/clientes/{id}/editar")
  public String cliente(@PathVariable Long id, Model model) {
    var c = cadastro.buscarClienteParaEdicao(id);
    if (!model.containsAttribute("form"))
      model.addAttribute(
          "form",
          new CadastroService.ClienteForm(
              c.getNome(), c.getEmail(), c.getDocumento(), c.getTelefone()));
    model.addAttribute("id", id);
    if (!model.containsAttribute("ativo")) model.addAttribute("ativo", c.isAtivo());
    return "editar-cliente";
  }

  @PostMapping("/clientes/{id}/editar")
  public String clienteSalvar(
      @PathVariable Long id,
      @Valid @ModelAttribute("form") CadastroService.ClienteForm form,
      BindingResult errors,
      @RequestParam(defaultValue = "false") boolean ativo,
      @RequestParam(defaultValue = "") String senha,
      Model model,
      RedirectAttributes redirect) {
    acesso.exigirGestao();
    model.addAttribute("ativo", ativo);
    if (!errors.hasErrors())
      try {
        cadastro.editarCliente(id, form, ativo, senha);
        redirect.addFlashAttribute("sucesso", "feedback.customerUpdated");
        return "redirect:/clientes";
      } catch (IllegalArgumentException e) {
        errors.reject("cadastro", textos.erro(e));
      }
    return cliente(id, model);
  }

  @GetMapping("/aeronaves/{id}/editar")
  public String aeronave(@PathVariable Long id, Model model) {
    var a = cadastro.buscarAeronaveParaEdicao(id);
    if (!model.containsAttribute("form"))
      model.addAttribute(
          "form",
          new CadastroService.AeronaveForm(
              a.getMatricula(), a.getFabricante(), a.getModelo(), a.getCliente().getId()));
    model.addAttribute("id", id);
    if (!model.containsAttribute("ativa")) model.addAttribute("ativa", a.isAtiva());
    if (!model.containsAttribute("justificativaVinculo"))
      model.addAttribute("justificativaVinculo", a.getJustificativaVinculo());
    model.addAttribute("proprietario", a.getCliente().getNome());
    model.addAttribute("clientes", cadastro.listarClientes());
    model.addAttribute("alteracoesVinculo", cadastro.historicoVinculo(id));
    return "editar-aeronave";
  }

  @PostMapping("/aeronaves/{id}/editar")
  public String aeronaveSalvar(
      @PathVariable Long id,
      @Valid @ModelAttribute("form") CadastroService.AeronaveForm form,
      BindingResult errors,
      @RequestParam(defaultValue = "false") boolean ativa,
      @RequestParam(defaultValue = "") String justificativaVinculo,
      Model model,
      RedirectAttributes redirect) {
    acesso.exigirGestao();
    model.addAttribute("ativa", ativa);
    model.addAttribute("justificativaVinculo", justificativaVinculo);
    if (!errors.hasErrors())
      try {
        cadastro.editarAeronave(id, form, ativa, justificativaVinculo);
        redirect.addFlashAttribute("sucesso", "feedback.aircraftUpdated");
        return "redirect:/aeronaves";
      } catch (IllegalArgumentException e) {
        errors.reject("cadastro", textos.erro(e));
      }
    return aeronave(id, model);
  }
}
