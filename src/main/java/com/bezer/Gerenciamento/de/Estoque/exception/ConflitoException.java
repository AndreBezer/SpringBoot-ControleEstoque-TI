package com.bezer.Gerenciamento.de.Estoque.exception;

// Lançada quando a operação conflita com o estado atual: valor duplicado, equipamento indisponível etc. (vira HTTP 409)
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
