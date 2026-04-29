package com.bankapi.controller;

import com.bankapi.dto.DTOs.*;
import com.bankapi.service.ContaService;
import com.bankapi.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.bankapi.model.Usuario;

import java.util.List;

/**
 * Controller de Contas Bancárias.
 *
 * @SecurityRequirement: indica no Swagger que este endpoint precisa de token
 * @AuthenticationPrincipal: injeta o usuário autenticado diretamente no método
 * @PreAuthorize: verifica a permissão antes de executar o método
 */
@RestController
@RequestMapping("/api/contas")
@RequiredArgsConstructor
@Tag(name = "Contas", description = "Gerenciamento de contas bancárias")
@SecurityRequirement(name = "Bearer Authentication")
public class ContaController {

    private final ContaService contaService;
    private final TransacaoService transacaoService;

    /**
     * Cria uma nova conta para o usuário autenticado.
     * POST /api/contas
     */
    @PostMapping
    @Operation(summary = "Criar conta", description = "Cria uma nova conta bancária para o usuário logado")
    public ResponseEntity<ContaResponse> criarConta(
            @AuthenticationPrincipal Usuario usuarioLogado,  // Usuário do token JWT
            @Valid @RequestBody CriarContaRequest request) {

        ContaResponse conta = contaService.criarConta(usuarioLogado.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(conta);
    }

    /**
     * Lista as contas do usuário autenticado.
     * GET /api/contas
     */
    @GetMapping
    @Operation(summary = "Listar minhas contas")
    public ResponseEntity<List<ContaResponse>> listarMinhasContas(
            @AuthenticationPrincipal Usuario usuarioLogado) {

        return ResponseEntity.ok(contaService.listarContasDoUsuario(usuarioLogado.getId()));
    }

    /**
     * Busca uma conta específica pelo ID.
     * GET /api/contas/{id}
     *
     * @PathVariable: extrai o valor do {id} da URL
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta por ID")
    public ResponseEntity<ContaResponse> buscarConta(@PathVariable Long id) {
        return ResponseEntity.ok(contaService.buscarPorId(id));
    }

    /**
     * Encerra uma conta.
     * DELETE /api/contas/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Encerrar conta")
    public ResponseEntity<MensagemResponse> encerrarConta(@PathVariable Long id) {
        return ResponseEntity.ok(contaService.encerrarConta(id));
    }

    // ============================================================
    // ENDPOINTS DE TRANSAÇÕES (aninhados em /contas)
    // ============================================================

    /**
     * Realiza um depósito.
     * POST /api/contas/{id}/deposito
     */
    @PostMapping("/{id}/deposito")
    @Operation(summary = "Realizar depósito")
    public ResponseEntity<TransacaoResponse> depositar(
            @PathVariable Long id,
            @Valid @RequestBody DepositoRequest request) {

        return ResponseEntity.ok(transacaoService.depositar(id, request));
    }

    /**
     * Realiza um saque.
     * POST /api/contas/{id}/saque
     */
    @PostMapping("/{id}/saque")
    @Operation(summary = "Realizar saque")
    public ResponseEntity<TransacaoResponse> sacar(
            @PathVariable Long id,
            @Valid @RequestBody SaqueRequest request) {

        return ResponseEntity.ok(transacaoService.sacar(id, request));
    }

    /**
     * Realiza uma transferência.
     * POST /api/contas/{id}/transferencia
     */
    @PostMapping("/{id}/transferencia")
    @Operation(summary = "Realizar transferência")
    public ResponseEntity<TransacaoResponse> transferir(
            @PathVariable Long id,
            @Valid @RequestBody TransferenciaRequest request) {

        return ResponseEntity.ok(transacaoService.transferir(id, request));
    }

    /**
     * Consulta o extrato da conta.
     * GET /api/contas/{id}/extrato?pagina=0&tamanho=10
     *
     * @RequestParam: parâmetros de query na URL
     */
    @GetMapping("/{id}/extrato")
    @Operation(summary = "Consultar extrato",
               description = "Retorna as transações paginadas. Parâmetros: pagina (default 0), tamanho (default 10)")
    public ResponseEntity<List<TransacaoResponse>> extrato(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {

        return ResponseEntity.ok(transacaoService.extrato(id, pagina, tamanho));
    }
}
