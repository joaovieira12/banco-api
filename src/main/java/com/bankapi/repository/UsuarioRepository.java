package com.bankapi.repository;

import com.bankapi.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório de Usuario.
 *
 * JpaRepository já fornece os métodos básicos:
 * - save(entity): salva ou atualiza
 * - findById(id): busca por ID
 * - findAll(): lista todos
 * - delete(entity): remove
 * - count(): conta registros
 * ... e muito mais!
 *
 * Métodos personalizados seguem a convenção de nomes do Spring Data:
 * findBy + NomeDoCampo + (operador opcional)
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca usuário pelo email.
     * Spring Data converte automaticamente em: SELECT * FROM usuarios WHERE email = ?
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Verifica se já existe um usuário com este email.
     * Útil para validação no cadastro.
     */
    boolean existsByEmail(String email);
}
