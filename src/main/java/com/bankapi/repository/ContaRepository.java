package com.bankapi.repository;

import com.bankapi.model.Conta;
import com.bankapi.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de Conta.
 */
@Repository
public interface ContaRepository extends JpaRepository<Conta, Long> {

    /**
     * Lista todas as contas de um usuário específico.
     * SQL gerado: SELECT * FROM contas WHERE usuario_id = ?
     */
    List<Conta> findByUsuario(Usuario usuario);

    /**
     * Busca uma conta pelo número.
     */
    Optional<Conta> findByNumeroConta(String numeroConta);

    /**
     * Conta quantas contas um usuário tem (para gerar número de conta único).
     */
    long countByUsuario(Usuario usuario);

    /**
     * Lista contas ativas de um usuário.
     * Demonstra como encadear condições com "And"
     */
    List<Conta> findByUsuarioAndAtivaTrue(Usuario usuario);
}
