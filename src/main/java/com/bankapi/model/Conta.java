package com.bankapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade Conta - representa uma conta bancária.
 *
 * Usamos BigDecimal para valores monetários (NUNCA use double/float para dinheiro!)
 * BigDecimal garante precisão exata nos cálculos financeiros.
 */
@Entity
@Table(name = "contas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_conta", nullable = false, unique = true, length = 20)
    private String numeroConta;

    @Column(nullable = false, length = 10)
    private String agencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoConta tipo;

    /**
     * precision = 15: total de dígitos
     * scale = 2: casas decimais (ex: 1234567890123.45)
     */
    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal saldo = BigDecimal.ZERO;

    /**
     * @ManyToOne: muitas contas pertencem a um usuário
     * @JoinColumn: define a coluna de chave estrangeira
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativa = true;

    /**
     * @OneToMany: uma conta pode ter muitas transações
     */
    @OneToMany(mappedBy = "contaOrigem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Transacao> transacoesEnviadas = new ArrayList<>();

    @OneToMany(mappedBy = "contaDestino", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Transacao> transacoesRecebidas = new ArrayList<>();

    @Column(name = "criada_em", nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    @PrePersist
    protected void onCreate() {
        this.criadaEm = LocalDateTime.now();
    }

    /**
     * Tipos de conta disponíveis
     */
    public enum TipoConta {
        CORRENTE,   // Conta corrente
        POUPANCA    // Conta poupança
    }

    // ============================================================
    // Métodos de negócio
    // ============================================================

    /**
     * Verifica se a conta tem saldo suficiente para um saque/transferência
     * @param valor o valor desejado
     * @return true se tem saldo suficiente
     */
    public boolean temSaldoSuficiente(BigDecimal valor) {
        // compareTo retorna negativo se saldo < valor
        return this.saldo.compareTo(valor) >= 0;
    }

    /**
     * Debita (subtrai) um valor do saldo
     * @param valor o valor a ser debitado
     */
    public void debitar(BigDecimal valor) {
        this.saldo = this.saldo.subtract(valor);
    }

    /**
     * Credita (adiciona) um valor ao saldo
     * @param valor o valor a ser creditado
     */
    public void creditar(BigDecimal valor) {
        this.saldo = this.saldo.add(valor);
    }
}
