package br.ufscar.tes.sgma.controller;

import br.ufscar.tes.sgma.domain.ErroDeRegra;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class MensagensPortal {
  private final MessageSource mensagens;

  public MensagensPortal(MessageSource mensagens) {
    this.mensagens = mensagens;
  }

  public String obter(String codigo, Object... argumentos) {
    return mensagens.getMessage(codigo, argumentos, LocaleContextHolder.getLocale());
  }

  public String erro(RuntimeException erro) {
    if (erro instanceof ErroDeRegra regra)
      return mensagens.getMessage(regra.codigo(), null, erro.getMessage(), LocaleContextHolder.getLocale());
    return erro.getMessage();
  }
}
