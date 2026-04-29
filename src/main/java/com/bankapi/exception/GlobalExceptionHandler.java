package com.bankapi.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Tratamento global de exceções.
 *
 * @RestControllerAdvice: intercepta exceções lançadas em qualquer Controller
 * e retorna uma resposta JSON formatada ao invés de um stack trace feio.
 *
 * Isso é uma boa prática pois:
 * 1. O cliente recebe sempre um JSON no mesmo formato
 * 2. Mensagens de erro são amigáveis
 * 3. Não expõe detalhes internos do servidor
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ============================================================
    // Exceções personalizadas do negócio
    // ============================================================

    /**
     * Lançada quando um recurso não é encontrado (404)
     */
    public static class RecursoNaoEncontradoException extends RuntimeException {
        public RecursoNaoEncontradoException(String mensagem) {
            super(mensagem);
        }
    }

    /**
     * Lançada quando uma operação de negócio é inválida (400)
     * Ex: saldo insuficiente, conta inativa
     */
    public static class OperacaoInvalidaException extends RuntimeException {
        public OperacaoInvalidaException(String mensagem) {
            super(mensagem);
        }
    }

    /**
     * Lançada quando um email já está cadastrado (409 Conflict)
     */
    public static class EmailJaCadastradoException extends RuntimeException {
        public EmailJaCadastradoException(String email) {
            super("Email já cadastrado: " + email);
        }
    }

    // ============================================================
    // Formato padrão de resposta de erro
    // ============================================================

    @Data
    @AllArgsConstructor
    public static class ErroResponse {
        private int status;
        private String erro;
        private String mensagem;
        private LocalDateTime timestamp;
    }

    // ============================================================
    // Handlers - cada método trata um tipo de exceção
    // ============================================================

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> handleRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse(404, "Não Encontrado", ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(OperacaoInvalidaException.class)
    public ResponseEntity<ErroResponse> handleOperacaoInvalida(OperacaoInvalidaException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroResponse(400, "Operação Inválida", ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ErroResponse> handleEmailJaCadastrado(EmailJaCadastradoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErroResponse(409, "Conflito", ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResponse> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErroResponse(401, "Não Autorizado", "Email ou senha inválidos", LocalDateTime.now()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErroResponse(403, "Acesso Negado", "Você não tem permissão para esta operação", LocalDateTime.now()));
    }

    /**
     * Trata erros de validação (@Valid nos controllers)
     * Retorna um mapa com campo -> mensagem de erro
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensagem = error.getDefaultMessage();
            erros.put(campo, mensagem);
        });

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("status", 400);
        resposta.put("erro", "Dados Inválidos");
        resposta.put("campos", erros);
        resposta.put("timestamp", LocalDateTime.now());

        return ResponseEntity.badRequest().body(resposta);
    }

    /**
     * Handler genérico - captura qualquer exceção não tratada
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse(500, "Erro Interno", "Ocorreu um erro inesperado", LocalDateTime.now()));
    }
}
