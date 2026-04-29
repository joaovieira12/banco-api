package com.bankapi.service;

import com.bankapi.dto.DTOs.*;
import com.bankapi.exception.GlobalExceptionHandler.*;
import com.bankapi.model.Usuario;
import com.bankapi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de Usuario - contém a lógica de negócio relacionada aos usuários.
 *
 * @Service: registra a classe como um serviço Spring
 * @Transactional: garante que as operações de banco de dados sejam atômicas
 *   (se algo falhar, todas as operações são revertidas - rollback)
 * @RequiredArgsConstructor: Lombok gera o construtor com todos os campos final
 *
 * A camada Service:
 * - Contém as regras de negócio
 * - Coordena as operações entre repositories
 * - É chamada pelos Controllers
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Cadastra um novo usuário.
     *
     * @param request dados do novo usuário
     * @return dados do usuário criado (sem senha)
     */
    @Transactional
    public UsuarioResponse cadastrar(CriarUsuarioRequest request) {
        // 1. Verifica se o email já está em uso
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailJaCadastradoException(request.getEmail());
        }

        // 2. Cria o usuário com a senha criptografada
        Usuario usuario = Usuario.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                // IMPORTANTE: NUNCA salve senha em texto puro!
                .senha(passwordEncoder.encode(request.getSenha()))
                .role(Usuario.Role.USER)  // Novos usuários são sempre USER
                .ativo(true)
                .build();

        // 3. Salva no banco e retorna
        Usuario salvo = usuarioRepository.save(usuario);
        return UsuarioResponse.fromUsuario(salvo);
    }

    /**
     * Busca um usuário pelo ID.
     *
     * @param id ID do usuário
     * @return dados do usuário
     */
    @Transactional(readOnly = true)  // readOnly = true otimiza a leitura
    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com id: " + id));
        return UsuarioResponse.fromUsuario(usuario);
    }

    /**
     * Lista todos os usuários (apenas admin).
     */
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponse::fromUsuario)  // Referência de método (shortcut de lambda)
                .toList();
    }

    /**
     * Ativa ou desativa um usuário.
     */
    @Transactional
    public UsuarioResponse alterarStatus(Long id, boolean ativo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com id: " + id));
        usuario.setAtivo(ativo);
        return UsuarioResponse.fromUsuario(usuarioRepository.save(usuario));
    }
}
