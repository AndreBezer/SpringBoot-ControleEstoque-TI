package com.bezer.Gerenciamento.de.Estoque.exception;

// Lançada quando um registro buscado não existe (vira HTTP 404)
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
