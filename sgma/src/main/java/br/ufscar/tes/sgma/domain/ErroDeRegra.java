package br.ufscar.tes.sgma.domain;

/** Identifica uma regra para a tradução na camada web e mantém a mensagem do domínio. */
public interface ErroDeRegra {
  String codigo();

  final class Dados extends IllegalArgumentException implements ErroDeRegra {
    private final String codigo;

    public Dados(String codigo, String mensagem) {
      super(mensagem);
      this.codigo = codigo;
    }

    @Override
    public String codigo() {
      return codigo;
    }
  }

  final class Estado extends IllegalStateException implements ErroDeRegra {
    private final String codigo;

    public Estado(String codigo, String mensagem) {
      super(mensagem);
      this.codigo = codigo;
    }

    @Override
    public String codigo() {
      return codigo;
    }
  }
}
