package com.bankapi.service;

import com.bankapi.dto.DTOs.*;
import com.bankapi.exception.GlobalExceptionHandler.*;
import com.bankapi.model.Conta;
import com.bankapi.model.Transacao;
import com.bankapi.repository.ContaRepository;
import com.bankapi.repository.TransacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de Transacao - lógica de negócio para operações financeiras.
 *
 * IMPORTANTE: todas as operações financeiras devem ser @Transactional
 * para garantir consistência dos dados. Se ocorrer erro no meio de uma
 * transferência, o rollback reverte TUDO (debitou mas não creditou = nunca acontece).
 */
@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final ContaRepository contaRepository;
    private final ContaService contaService;

    /**
     * Realiza um depósito em uma conta.
     *
     * @param contaId  ID da conta que receberá o depósito
     * @param request  dados do depósito (valor, descrição)
     */
    @Transactional
    public TransacaoResponse depositar(Long contaId, DepositoRequest request) {
        // 1. Busca a conta
        Conta conta = contaService.buscarEntidadePorId(contaId);

        // 2. Validações
        if (!conta.isAtiva()) {
            throw new OperacaoInvalidaException("Conta inativa. Não é possível realizar depósito.");
        }

        // 3. Credita o valor
        conta.creditar(request.getValor());
        contaRepository.save(conta);

        // 4. Registra a transação para histórico
        Transacao transacao = Transacao.builder()
                .tipo(Transacao.TipoTransacao.DEPOSITO)
                .valor(request.getValor())
                .descricao(request.getDescricao() != null ? request.getDescricao() : "Depósito")
                .contaDestino(conta)  // No depósito, destino = conta que recebe
                .build();

        return TransacaoResponse.fromTransacao(transacaoRepository.save(transacao));
    }

    /**
     * Realiza um saque de uma conta.
     */
    @Transactional
    public TransacaoResponse sacar(Long contaId, SaqueRequest request) {
        Conta conta = contaService.buscarEntidadePorId(contaId);

        // Validações
        if (!conta.isAtiva()) {
            throw new OperacaoInvalidaException("Conta inativa. Não é possível realizar saque.");
        }

        if (!conta.temSaldoSuficiente(request.getValor())) {
            throw new OperacaoInvalidaException(
                    String.format("Saldo insuficiente. Saldo disponível: R$ %.2f | Valor solicitado: R$ %.2f",
                            conta.getSaldo(), request.getValor()));
        }

        // Debita o valor
        conta.debitar(request.getValor());
        contaRepository.save(conta);

        // Registra a transação
        Transacao transacao = Transacao.builder()
                .tipo(Transacao.TipoTransacao.SAQUE)
                .valor(request.getValor())
                .descricao(request.getDescricao() != null ? request.getDescricao() : "Saque")
                .contaOrigem(conta)  // No saque, origem = conta que perde o dinheiro
                .build();

        return TransacaoResponse.fromTransacao(transacaoRepository.save(transacao));
    }

    /**
     * Realiza uma transferência entre contas.
     *
     * Esta operação modifica DUAS contas - por isso @Transactional é essencial!
     * Se débito OK mas crédito falhar → rollback: nenhuma conta é modificada.
     */
    @Transactional
    public TransacaoResponse transferir(Long contaOrigemId, TransferenciaRequest request) {
        // 1. Busca as duas contas
        Conta contaOrigem = contaService.buscarEntidadePorId(contaOrigemId);
        Conta contaDestino = contaService.buscarEntidadePorId(request.getContaDestinoId());

        // 2. Validações
        if (!contaOrigem.isAtiva()) {
            throw new OperacaoInvalidaException("Conta de origem inativa.");
        }
        if (!contaDestino.isAtiva()) {
            throw new OperacaoInvalidaException("Conta de destino inativa.");
        }
        if (contaOrigem.getId().equals(contaDestino.getId())) {
            throw new OperacaoInvalidaException("Não é possível transferir para a mesma conta.");
        }
        if (!contaOrigem.temSaldoSuficiente(request.getValor())) {
            throw new OperacaoInvalidaException(
                    String.format("Saldo insuficiente. Saldo disponível: R$ %.2f", contaOrigem.getSaldo()));
        }

        // 3. Realiza a transferência
        contaOrigem.debitar(request.getValor());
        contaDestino.creditar(request.getValor());

        // 4. Salva ambas as contas
        contaRepository.save(contaOrigem);
        contaRepository.save(contaDestino);

        // 5. Registra a transação
        Transacao transacao = Transacao.builder()
                .tipo(Transacao.TipoTransacao.TRANSFERENCIA)
                .valor(request.getValor())
                .descricao(request.getDescricao() != null ? request.getDescricao() : "Transferência")
                .contaOrigem(contaOrigem)
                .contaDestino(contaDestino)
                .build();

        return TransacaoResponse.fromTransacao(transacaoRepository.save(transacao));
    }

    /**
     * Retorna o extrato (histórico de transações) de uma conta.
     *
     * @param contaId ID da conta
     * @param pagina  número da página (começa em 0)
     * @param tamanho quantidade de itens por página
     */
    @Transactional(readOnly = true)
    public List<TransacaoResponse> extrato(Long contaId, int pagina, int tamanho) {
        Conta conta = contaService.buscarEntidadePorId(contaId);

        // PageRequest cria um objeto de paginação
        // Ex: PageRequest.of(0, 10) = primeira página, 10 itens
        return transacaoRepository.findByConta(conta, PageRequest.of(pagina, tamanho))
                .stream()
                .map(TransacaoResponse::fromTransacao)
                .toList();
    }
}
