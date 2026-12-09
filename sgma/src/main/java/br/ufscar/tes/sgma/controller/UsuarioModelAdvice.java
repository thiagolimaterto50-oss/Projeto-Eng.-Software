package br.ufscar.tes.sgma.controller;

import br.ufscar.tes.sgma.domain.*;
import br.ufscar.tes.sgma.service.AcessoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice(
    assignableTypes = {
      PortalController.class,
      CadastroEdicaoController.class,
      AnexoController.class,
      ContaController.class
    })
public class UsuarioModelAdvice {
  @Autowired private AcessoService acesso;

  @ModelAttribute
  public void usuario(Model model) {
    var u = acesso.atual();
    model.addAttribute("usuarioAtual", u);
    model.addAttribute("gestor", u instanceof GestorSolicitacoes);
    model.addAttribute("cliente", u instanceof Cliente);
    model.addAttribute("responsavel", u instanceof ResponsavelConfirmacao);
  }
}
