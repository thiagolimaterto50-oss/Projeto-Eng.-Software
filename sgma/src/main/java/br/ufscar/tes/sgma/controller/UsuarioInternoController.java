package br.ufscar.tes.sgma.controller;

import br.ufscar.tes.sgma.service.CadastroService;
import br.ufscar.tes.sgma.service.CadastroService.EdicaoUsuarioForm;
import br.ufscar.tes.sgma.service.CadastroService.PerfilInterno;
import br.ufscar.tes.sgma.service.CadastroService.UsuarioInternoForm;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioInternoController {
  @Autowired private CadastroService cadastro;
  @Autowired private MensagensPortal textos;

  @GetMapping("/usuarios")
  public String usuarios(Model model) {
    model.addAttribute("usuarios", cadastro.listarUsuarios());
    model.addAttribute("perfis", PerfilInterno.values());
    if (!model.containsAttribute("form"))
      model.addAttribute("form", new UsuarioInternoForm("", "", null, ""));
    return "usuarios";
  }

  @PostMapping("/usuarios")
  public String cadastrar(@Valid @ModelAttribute("form") UsuarioInternoForm form,
      BindingResult errors, Model model, RedirectAttributes redirect) {
    if (!errors.hasErrors()) {
      try {
        cadastro.cadastrarUsuarioInterno(form);
        redirect.addFlashAttribute("sucesso", "feedback.internalAccountCreated");
        return "redirect:/usuarios";
      } catch (IllegalArgumentException e) {
        errors.reject("usuarios", textos.erro(e));
      } catch (DataIntegrityViolationException e) {
        errors.rejectValue("email", "rule.emailTaken");
      }
    }
    return usuarios(model);
  }

  @GetMapping("/usuarios/{id}/editar")
  public String editar(@PathVariable Long id, Model model) {
    var usuario = cadastro.buscarUsuarioParaEdicao(id);
    if (!model.containsAttribute("form"))
      model.addAttribute("form", new EdicaoUsuarioForm(usuario.getNome(), usuario.getEmail()));
    if (!model.containsAttribute("ativo")) model.addAttribute("ativo", usuario.isAtivo());
    model.addAttribute("id", id);
    model.addAttribute("perfilEditado", usuario.getPerfil());
    return "editar-usuario";
  }

  @PostMapping("/usuarios/{id}/editar")
  public String salvar(@PathVariable Long id, @Valid @ModelAttribute("form") EdicaoUsuarioForm form,
      BindingResult errors, @RequestParam(defaultValue = "false") boolean ativo,
      @RequestParam(defaultValue = "") String senha, Model model,
      RedirectAttributes redirect) {
    model.addAttribute("ativo", ativo);
    if (!errors.hasErrors()) {
      try {
        cadastro.editarUsuario(id, form, ativo, senha);
        redirect.addFlashAttribute("sucesso", "feedback.userUpdated");
        return "redirect:/usuarios";
      } catch (IllegalArgumentException e) {
        errors.reject("usuarios", textos.erro(e));
      } catch (DataIntegrityViolationException e) {
        errors.rejectValue("email", "rule.emailTaken");
      }
    }
    return editar(id, model);
  }
}
