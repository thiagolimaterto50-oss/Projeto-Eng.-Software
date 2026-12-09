package br.ufscar.tes.sgma.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import br.ufscar.tes.sgma.service.CadastroService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SessaoController {
  @Autowired private MensagensPortal textos;
  @Autowired private CadastroService cadastro;

  @GetMapping("/")
  public String inicio(Model model, java.security.Principal principal) {
    model.addAttribute("autenticado", principal != null);
    return "inicio";
  }

  @GetMapping("/cadastro")
  public String cadastro(Model model) {
    if (!model.containsAttribute("form"))
      model.addAttribute("form", new CadastroService.CadastroPublicoForm("", "", "", "", "", ""));
    return "cadastro";
  }

  @PostMapping("/cadastro")
  public String cadastrar(@Valid @ModelAttribute("form") CadastroService.CadastroPublicoForm form,
      BindingResult errors, Model model, RedirectAttributes redirect) {
    if (!errors.hasErrors()) {
      try {
        cadastro.cadastrarPublico(form);
        redirect.addFlashAttribute("sucesso", "feedback.signupComplete");
        return "redirect:/login";
      } catch (IllegalArgumentException e) {
        errors.reject("cadastro", textos.erro(e));
      } catch (DataIntegrityViolationException e) {
        errors.reject("cadastro", textos.obter("error.duplicateCustomer"));
      }
    }
    return cadastro(model);
  }
  @GetMapping("/login")
  public String login() {
    return "login";
  }
}
