package com.bezer.Gerenciamento.de.Estoque.exception;

import java.time.LocalDateTime;

// Formato padrão do JSON devolvido pela API quando acontece um erro
public record ErroResposta(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho
) {}
