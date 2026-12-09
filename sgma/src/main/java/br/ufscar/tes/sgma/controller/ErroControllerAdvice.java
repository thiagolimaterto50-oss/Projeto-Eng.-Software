package br.ufscar.tes.sgma.controller;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class ErroControllerAdvice {
  @Autowired private MensagensPortal textos;
  @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
  @ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
  public String arquivoGrande(Model model) {
    model.addAttribute(
        "mensagem",
        textos.obter("error.largeFile"));
    return "error";
  }

  @ExceptionHandler({
    DataIntegrityViolationException.class,
    ObjectOptimisticLockingFailureException.class
  })
  @ResponseStatus(HttpStatus.CONFLICT)
  public String conflito(Model model) {
    model.addAttribute(
        "mensagem",
        textos.obter("error.databaseConflict"));
    return "error";
  }
}
