package com.bezer.Gerenciamento.de.Estoque.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.Arrays;

// Captura as exceções lançadas pelos controllers/services e transforma em respostas JSON padronizadas.
// Sem isso, qualquer RuntimeException viraria um 500 genérico.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: registro não existe
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest request) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 400: dado enviado é inválido
    @ExceptionHandler(DadoInvalidoException.class)
    public ResponseEntity<ErroResposta> tratarDadoInvalido(DadoInvalidoException ex, HttpServletRequest request) {
        return montar(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // 409: conflito com o estado atual (duplicado, indisponível...)
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResposta> tratarConflito(ConflitoException ex, HttpServletRequest request) {
        return montar(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // 400: valor inválido na URL, ex.: /Telefone/status/XYZ (enum que não existe) ou id não numérico
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> tratarTipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String mensagem = "Valor '" + ex.getValue() + "' inválido para o parâmetro '" + ex.getName() + "'.";

        Class<?> tipo = ex.getRequiredType();
        if (tipo != null && tipo.isEnum()) {
            mensagem += " Valores aceitos: " + Arrays.toString(tipo.getEnumConstants());
        }

        return montar(HttpStatus.BAD_REQUEST, mensagem, request);
    }

    // 400: JSON malformado ou com valor inválido no corpo (ex.: status que não existe)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarCorpoInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return montar(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Verifique se o JSON está correto e se os valores dos campos existem.", request);
    }

    // 409: rede de segurança para erros do banco que escaparam das validações (ex.: campo obrigatório ausente)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> tratarIntegridade(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violação de integridade no banco: {}", ex.getMostSpecificCause().getMessage());
        return montar(HttpStatus.CONFLICT,
                "Os dados enviados violam uma regra do banco (campo obrigatório ausente ou valor duplicado).", request);
    }

    // Último recurso: qualquer outro erro. Os erros do próprio Spring (rota inexistente, método HTTP errado)
    // mantêm o status deles; o resto vira 500 sem expor detalhes internos ao cliente.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarGenerico(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse erroSpring) {
            HttpStatusCode codigo = erroSpring.getStatusCode();
            return montar(codigo, mensagemDoSpring(codigo, erroSpring), request);
        }

        log.error("Erro inesperado em {}", request.getRequestURI(), ex);
        return montar(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor.", request);
    }

    private String mensagemDoSpring(HttpStatusCode codigo, ErrorResponse erroSpring) {
        if (codigo.value() == 404) {
            return "Rota não encontrada.";
        }
        if (codigo.value() == 405) {
            return "Método HTTP não permitido para esta rota.";
        }
        String detalhe = erroSpring.getBody().getDetail();
        return detalhe != null ? detalhe : "Requisição inválida.";
    }

    // Monta a resposta padrão (status + corpo ErroResposta)
    private ResponseEntity<ErroResposta> montar(HttpStatusCode status, String mensagem, HttpServletRequest request) {
        HttpStatus conhecido = HttpStatus.resolve(status.value());
        String nomeDoErro = conhecido != null ? conhecido.getReasonPhrase() : "Erro";

        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                nomeDoErro,
                mensagem,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
