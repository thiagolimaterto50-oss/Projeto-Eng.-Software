package br.ufscar.tes.sgma.service;

import br.ufscar.tes.sgma.dao.IUsuarioDAO;
import br.ufscar.tes.sgma.domain.ErroDeRegra;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ContaService {
  @Autowired private AcessoService acesso;
  @Autowired private PasswordEncoder encoder;
  @Autowired private IUsuarioDAO usuarios;

  public void alterarSenha(String atual, String nova) {
    var u = acesso.atual();
    if (!encoder.matches(atual, u.getSenhaHash()))
      throw new ErroDeRegra.Dados("rule.currentPassword",
          "Senha atual incorreta.");
    if (nova == null
        || nova.isBlank()
        || nova.length() < 8
        || nova.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new ErroDeRegra.Dados("rule.newPasswordLength",
          "Nova senha deve ter no mínimo 8 caracteres e no máximo 72 bytes.");
    u.definirSenhaHash(encoder.encode(nova));
    usuarios.save(u);
  }
}
