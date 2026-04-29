package com.bankapi.controller;

import com.bankapi.dto.DTOs.*;
import com.bankapi.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller Administrativo.
 *
 * Todos os endpoints aqui requerem perfil ADMIN.
 * Configurado na SecurityConfig via: .requestMatchers("/api/admin/**").hasRole("ADMIN")
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Endpoints exclusivos para administradores")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")  // Aplica a TODOS os métodos da classe
public class AdminController {

    private final UsuarioService usuarioService;

    /**
     * Lista todos os usuários do sistema.
     * GET /api/admin/usuarios
     */
    @GetMapping("/usuarios")
    @Operation(summary = "Listar todos os usuários")
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    /**
     * Busca um usuário pelo ID.
     * GET /api/admin/usuarios/{id}
     */
    @GetMapping("/usuarios/{id}")
    @Operation(summary = "Buscar usuário por ID")
    public ResponseEntity<UsuarioResponse> buscarUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    /**
     * Ativa um usuário.
     * PUT /api/admin/usuarios/{id}/ativar
     */
    @PutMapping("/usuarios/{id}/ativar")
    @Operation(summary = "Ativar usuário")
    public ResponseEntity<UsuarioResponse> ativarUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.alterarStatus(id, true));
    }

    /**
     * Desativa um usuário.
     * PUT /api/admin/usuarios/{id}/desativar
     */
    @PutMapping("/usuarios/{id}/desativar")
    @Operation(summary = "Desativar usuário")
    public ResponseEntity<UsuarioResponse> desativarUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.alterarStatus(id, false));
    }
}
