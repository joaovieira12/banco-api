package com.bankapi.controller;

import com.bankapi.config.JwtUtil;
import com.bankapi.dto.DTOs.*;
import com.bankapi.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.bankapi.repository.UsuarioRepository;

/**
 * Controller de Autenticação.
 *
 * @RestController: combina @Controller e @ResponseBody (retorna JSON automaticamente)
 * @RequestMapping: prefixo de URL para todos os endpoints deste controller
 * @Tag: agrupa endpoints no Swagger
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints para login e cadastro")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    /**
     * Endpoint de login.
     *
     * POST /api/auth/login
     * Body: { "email": "...", "senha": "..." }
     *
     * @Operation: documenta o endpoint no Swagger
     * @Valid: ativa as validações definidas no DTO (ex: @NotBlank, @Email)
     * ResponseEntity: permite controlar o status HTTP da resposta
     */
    @PostMapping("/login")
    @Operation(summary = "Fazer login", description = "Retorna um token JWT para uso nas demais requisições")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        // 1. Autentica o usuário (lança exceção se credenciais inválidas)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        // 2. Busca o usuário para gerar o token
        UserDetails userDetails = usuarioRepository.findByEmail(request.getEmail()).orElseThrow();

        // 3. Gera o token JWT
        String token = jwtUtil.gerarToken(userDetails);

        // 4. Monta a resposta
        var usuario = (com.bankapi.model.Usuario) userDetails;
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .tipo("Bearer")
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .role(usuario.getRole().name())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de cadastro.
     *
     * POST /api/auth/cadastro
     * Body: { "nome": "...", "email": "...", "senha": "..." }
     */
    @PostMapping("/cadastro")
    @Operation(summary = "Cadastrar novo usuário")
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody CriarUsuarioRequest request) {
        UsuarioResponse usuario = usuarioService.cadastrar(request);
        // Retorna 201 Created ao invés de 200 OK (boa prática REST)
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }
}
