package com.bankapi;

import com.bankapi.exception.GlobalExceptionHandler.OperacaoInvalidaException;
import com.bankapi.model.Conta;
import com.bankapi.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários - testam a lógica de negócio isoladamente.
 *
 * @DisplayName: nome legível para o teste
 * @BeforeEach: executado antes de cada teste para configurar o estado
 *
 * Padrão AAA (Arrange, Act, Assert):
 * - Arrange: prepara os dados
 * - Act: executa a ação
 * - Assert: verifica o resultado
 */
class BankApiTests {

    private Conta contaOrigem;
    private Conta contaDestino;

    @BeforeEach
    void setUp() {
        // Arrange: cria uma conta com saldo inicial de R$ 1000
        Usuario usuario = Usuario.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@email.com")
                .role(Usuario.Role.USER)
                .ativo(true)
                .build();

        contaOrigem = Conta.builder()
                .id(1L)
                .numeroConta("0001-1")
                .agencia("0001")
                .tipo(Conta.TipoConta.CORRENTE)
                .saldo(new BigDecimal("1000.00"))
                .usuario(usuario)
                .ativa(true)
                .build();

        contaDestino = Conta.builder()
                .id(2L)
                .numeroConta("0002-1")
                .agencia("0001")
                .tipo(Conta.TipoConta.POUPANCA)
                .saldo(BigDecimal.ZERO)
                .usuario(usuario)
                .ativa(true)
                .build();
    }

    // ============================================================
    // Testes de Saldo
    // ============================================================

    @Test
    @DisplayName("Deve retornar true quando conta tem saldo suficiente")
    void temSaldoSuficiente_quandoSaldoAdequado_deveRetornarTrue() {
        // Act & Assert
        assertTrue(contaOrigem.temSaldoSuficiente(new BigDecimal("500.00")));
        assertTrue(contaOrigem.temSaldoSuficiente(new BigDecimal("1000.00"))); // valor exato
    }

    @Test
    @DisplayName("Deve retornar false quando conta não tem saldo suficiente")
    void temSaldoSuficiente_quandoSaldoInsuficiente_deveRetornarFalse() {
        // Act & Assert
        assertFalse(contaOrigem.temSaldoSuficiente(new BigDecimal("1000.01")));
        assertFalse(contaOrigem.temSaldoSuficiente(new BigDecimal("9999.99")));
    }

    // ============================================================
    // Testes de Débito
    // ============================================================

    @Test
    @DisplayName("Deve debitar corretamente do saldo")
    void debitar_deveSubtrairValorDoSaldo() {
        // Arrange
        BigDecimal saldoInicial = contaOrigem.getSaldo();
        BigDecimal valorDebito = new BigDecimal("300.00");

        // Act
        contaOrigem.debitar(valorDebito);

        // Assert
        BigDecimal saldoEsperado = saldoInicial.subtract(valorDebito);
        assertEquals(0, saldoEsperado.compareTo(contaOrigem.getSaldo()),
                "Saldo após débito deveria ser R$ 700,00");
    }

    // ============================================================
    // Testes de Crédito
    // ============================================================

    @Test
    @DisplayName("Deve creditar corretamente no saldo")
    void creditar_deveAdicionarValorAoSaldo() {
        // Arrange
        BigDecimal saldoInicial = contaDestino.getSaldo(); // R$ 0,00
        BigDecimal valorCredito = new BigDecimal("500.00");

        // Act
        contaDestino.creditar(valorCredito);

        // Assert
        BigDecimal saldoEsperado = saldoInicial.add(valorCredito);
        assertEquals(0, saldoEsperado.compareTo(contaDestino.getSaldo()),
                "Saldo após crédito deveria ser R$ 500,00");
    }

    // ============================================================
    // Testes de Transferência Simulada
    // ============================================================

    @Test
    @DisplayName("Transferência deve debitar da origem e creditar no destino")
    void transferencia_deveDebitarOrigemECreditarDestino() {
        // Arrange
        BigDecimal valorTransferencia = new BigDecimal("400.00");
        BigDecimal saldoOrigemAntes = contaOrigem.getSaldo();
        BigDecimal saldoDestinoAntes = contaDestino.getSaldo();

        // Act (simula a transferência)
        contaOrigem.debitar(valorTransferencia);
        contaDestino.creditar(valorTransferencia);

        // Assert
        assertEquals(0, new BigDecimal("600.00").compareTo(contaOrigem.getSaldo()),
                "Saldo da origem deveria ser R$ 600,00");
        assertEquals(0, new BigDecimal("400.00").compareTo(contaDestino.getSaldo()),
                "Saldo do destino deveria ser R$ 400,00");

        // Verifica que o total de dinheiro não mudou (conservação de valor)
        BigDecimal totalAntes = saldoOrigemAntes.add(saldoDestinoAntes);
        BigDecimal totalDepois = contaOrigem.getSaldo().add(contaDestino.getSaldo());
        assertEquals(0, totalAntes.compareTo(totalDepois),
                "O total de dinheiro não deve mudar em uma transferência");
    }

    // ============================================================
    // Testes de Validação do Modelo
    // ============================================================

    @Test
    @DisplayName("Conta inativa deve ser identificada corretamente")
    void conta_inativa_deveSerIdentificada() {
        // Act
        contaOrigem.setAtiva(false);

        // Assert
        assertFalse(contaOrigem.isAtiva());
    }

    @Test
    @DisplayName("Saldo não deve ser negativo após débito válido")
    void debitar_comValorIgualAoSaldo_deveResultarEmZero() {
        // Arrange
        BigDecimal saldoTotal = contaOrigem.getSaldo();

        // Act
        contaOrigem.debitar(saldoTotal);

        // Assert
        assertEquals(0, BigDecimal.ZERO.compareTo(contaOrigem.getSaldo()),
                "Saldo deveria ser zero após sacar tudo");
    }
}
