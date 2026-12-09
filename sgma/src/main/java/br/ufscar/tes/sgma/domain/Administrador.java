package br.ufscar.tes.sgma.domain;

import jakarta.persistence.Entity;

@Entity
public class Administrador extends Usuario {
  protected Administrador() {}

  public Administrador(String nome, String email) {
    super(nome, email, "!SEM_LOGIN");
  }
}
