package com.bankapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade Transacao - representa uma operação financeira (depósito, saque, transferência).
 *
 * Cada transação é imutável: uma vez criada, não deve ser alterada.
 * Isso é uma boa prática em sistemas financeiros (auditoria).
 */
@Entity
@Table(name = "transacoes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoTransacao tipo;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(length = 255)
    private String descricao;

    /**
     * Conta de origem (null em depósitos)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_origem_id")
    private Conta contaOrigem;

    /**
     * Conta de destino (null em saques)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_destino_id")
    private Conta contaDestino;

    @Column(name = "realizada_em", nullable = false, updatable = false)
    private LocalDateTime realizadaEm;

    @PrePersist
    protected void onCreate() {
        this.realizadaEm = LocalDateTime.now();
    }

    /**
     * Tipos de transação possíveis
     */
    public enum TipoTransacao {
        DEPOSITO,       // Entrada de dinheiro
        SAQUE,          // Saída de dinheiro
        TRANSFERENCIA   // Movimentação entre contas
    }
}
