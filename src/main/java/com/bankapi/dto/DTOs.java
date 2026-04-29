package com.bankapi.dto;

import com.bankapi.model.Conta;
import com.bankapi.model.Transacao;
import com.bankapi.model.Usuario;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTOs (Data Transfer Objects) - objetos usados para transferir dados entre
 * o cliente (frontend/Postman) e a API.
 *
 * Por que usar DTOs e não as entidades diretamente?
 * 1. Segurança: evita expor campos sensíveis (como senha)
 * 2. Flexibilidade: o formato da API fica independente do banco de dados
 * 3. Validação: podemos validar os dados de entrada separadamente
 */
public class DTOs {

    // ============================================================
    // DTOs DE AUTENTICAÇÃO
    // ============================================================

    /**
     * Dados para fazer login
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {

        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        private String email;

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter pelo menos 6 caracteres")
        private String senha;
    }

    /**
     * Resposta após login bem-sucedido
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {
        private String token;       // JWT token para usar nas próximas requisições
        private String tipo;        // "Bearer"
        private String nome;
        private String email;
        private String role;
    }

    // ============================================================
    // DTOs DE USUÁRIO
    // ============================================================

    /**
     * Dados para criar um novo usuário
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CriarUsuarioRequest {

        @NotBlank(message = "Nome é obrigatório")
        @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
        private String nome;

        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        private String email;

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter pelo menos 6 caracteres")
        private String senha;
    }

    /**
     * Resposta com dados do usuário (sem senha!)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsuarioResponse {
        private Long id;
        private String nome;
        private String email;
        private String role;
        private boolean ativo;
        private LocalDateTime criadoEm;

        // Método estático para converter Usuario -> UsuarioResponse
        public static UsuarioResponse fromUsuario(Usuario usuario) {
            return UsuarioResponse.builder()
                    .id(usuario.getId())
                    .nome(usuario.getNome())
                    .email(usuario.getEmail())
                    .role(usuario.getRole().name())
                    .ativo(usuario.isAtivo())
                    .criadoEm(usuario.getCriadoEm())
                    .build();
        }
    }

    // ============================================================
    // DTOs DE CONTA
    // ============================================================

    /**
     * Dados para criar uma nova conta
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CriarContaRequest {

        @NotBlank(message = "Tipo da conta é obrigatório")
        @Pattern(regexp = "CORRENTE|POUPANCA", message = "Tipo deve ser CORRENTE ou POUPANCA")
        private String tipo;

        @DecimalMin(value = "0.0", message = "Saldo inicial não pode ser negativo")
        private BigDecimal saldoInicial;
    }

    /**
     * Resposta com dados da conta
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContaResponse {
        private Long id;
        private String numeroConta;
        private String agencia;
        private String tipo;
        private BigDecimal saldo;
        private String nomeUsuario;
        private boolean ativa;
        private LocalDateTime criadaEm;

        public static ContaResponse fromConta(Conta conta) {
            return ContaResponse.builder()
                    .id(conta.getId())
                    .numeroConta(conta.getNumeroConta())
                    .agencia(conta.getAgencia())
                    .tipo(conta.getTipo().name())
                    .saldo(conta.getSaldo())
                    .nomeUsuario(conta.getUsuario().getNome())
                    .ativa(conta.isAtiva())
                    .criadaEm(conta.getCriadaEm())
                    .build();
        }
    }

    // ============================================================
    // DTOs DE TRANSAÇÃO
    // ============================================================

    /**
     * Dados para realizar um depósito
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepositoRequest {

        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
        private BigDecimal valor;

        private String descricao;
    }

    /**
     * Dados para realizar um saque
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SaqueRequest {

        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
        private BigDecimal valor;

        private String descricao;
    }

    /**
     * Dados para realizar uma transferência
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransferenciaRequest {

        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
        private BigDecimal valor;

        @NotNull(message = "ID da conta de destino é obrigatório")
        private Long contaDestinoId;

        private String descricao;
    }

    /**
     * Resposta com dados da transação
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransacaoResponse {
        private Long id;
        private String tipo;
        private BigDecimal valor;
        private String descricao;
        private String contaOrigem;
        private String contaDestino;
        private LocalDateTime realizadaEm;

        public static TransacaoResponse fromTransacao(Transacao transacao) {
            return TransacaoResponse.builder()
                    .id(transacao.getId())
                    .tipo(transacao.getTipo().name())
                    .valor(transacao.getValor())
                    .descricao(transacao.getDescricao())
                    .contaOrigem(transacao.getContaOrigem() != null
                            ? transacao.getContaOrigem().getNumeroConta() : null)
                    .contaDestino(transacao.getContaDestino() != null
                            ? transacao.getContaDestino().getNumeroConta() : null)
                    .realizadaEm(transacao.getRealizadaEm())
                    .build();
        }
    }

    /**
     * Resposta genérica para mensagens simples
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MensagemResponse {
        private String mensagem;
        private boolean sucesso;
    }
}
