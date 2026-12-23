package com.bezer.Gerenciamento.de.Estoque.exception;

// Lançada quando o dado enviado é inválido: campo obrigatório vazio, tamanho excedido etc. (vira HTTP 400)
public class DadoInvalidoException extends RuntimeException {

    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
