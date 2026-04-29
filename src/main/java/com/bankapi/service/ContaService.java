package com.bankapi.service;

import com.bankapi.dto.DTOs.*;
import com.bankapi.exception.GlobalExceptionHandler.*;
import com.bankapi.model.Conta;
import com.bankapi.model.Usuario;
import com.bankapi.repository.ContaRepository;
import com.bankapi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service de Conta - lógica de negócio para contas bancárias.
 */
@Service
@RequiredArgsConstructor
public class ContaService {

    private final ContaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Cria uma nova conta bancária para um usuário.
     */
    @Transactional
    public ContaResponse criarConta(Long usuarioId, CriarContaRequest request) {
        // 1. Busca o usuário
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + usuarioId));

        // 2. Gera número de conta único
        String numeroConta = gerarNumeroConta(usuarioId);

        // 3. Define saldo inicial (padrão 0 se não informado)
        BigDecimal saldoInicial = request.getSaldoInicial() != null
                ? request.getSaldoInicial()
                : BigDecimal.ZERO;

        // 4. Cria a conta
        Conta conta = Conta.builder()
                .numeroConta(numeroConta)
                .agencia("0001")
                .tipo(Conta.TipoConta.valueOf(request.getTipo()))
                .saldo(saldoInicial)
                .usuario(usuario)
                .ativa(true)
                .build();

        return ContaResponse.fromConta(contaRepository.save(conta));
    }

    /**
     * Lista todas as contas de um usuário.
     */
    @Transactional(readOnly = true)
    public List<ContaResponse> listarContasDoUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + usuarioId));

        return contaRepository.findByUsuarioAndAtivaTrue(usuario)
                .stream()
                .map(ContaResponse::fromConta)
                .toList();
    }

    /**
     * Busca uma conta pelo ID.
     */
    @Transactional(readOnly = true)
    public ContaResponse buscarPorId(Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada: " + contaId));
        return ContaResponse.fromConta(conta);
    }

    /**
     * Encerra (desativa) uma conta.
     */
    @Transactional
    public MensagemResponse encerrarConta(Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada: " + contaId));

        // Validação: não pode encerrar conta com saldo
        if (conta.getSaldo().compareTo(BigDecimal.ZERO) > 0) {
            throw new OperacaoInvalidaException(
                    "Não é possível encerrar uma conta com saldo. Saldo atual: R$ " + conta.getSaldo());
        }

        conta.setAtiva(false);
        contaRepository.save(conta);

        return MensagemResponse.builder()
                .mensagem("Conta " + conta.getNumeroConta() + " encerrada com sucesso")
                .sucesso(true)
                .build();
    }

    // ============================================================
    // Métodos auxiliares
    // ============================================================

    /**
     * Gera um número de conta único no formato XXXX-D
     * onde XXXX é baseado no ID do usuário e D é um dígito verificador
     */
    private String gerarNumeroConta(Long usuarioId) {
        // Conta quantas contas o usuário já tem
        long qtdContas = contaRepository.countByUsuario(
                usuarioRepository.findById(usuarioId).orElseThrow());

        // Formato: ID do usuário (4 dígitos) + sequencial
        String numero = String.format("%04d-%d", usuarioId, qtdContas + 1);
        return numero;
    }

    /**
     * Método interno para buscar entidade Conta (usado pelo TransacaoService)
     */
    public Conta buscarEntidadePorId(Long contaId) {
        return contaRepository.findById(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada: " + contaId));
    }
}
