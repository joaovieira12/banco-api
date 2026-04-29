package com.bankapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Entidade Usuario - representa um cliente/usuário do banco.
 *
 * @Entity: indica que esta classe é uma tabela no banco de dados
 * @Table: define o nome da tabela
 * @Data: Lombok gera getters, setters, equals, hashCode e toString
 * @Builder: permite criar objetos com o padrão Builder (Usuario.builder().nome("João").build())
 *
 * Implementa UserDetails para integrar com o Spring Security.
 */
@Entity
@Table(name = "usuarios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario implements UserDetails {

    /**
     * @Id: chave primária
     * @GeneratedValue: o banco gera o ID automaticamente (auto-increment)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column: configura a coluna no banco
     * nullable = false: campo obrigatório
     * length = 100: tamanho máximo
     */
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String senha;

    /**
     * @Enumerated: armazena o enum como String no banco (ex: "ADMIN", "USER")
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    /**
     * @OneToMany: um usuário pode ter várias contas
     * mappedBy: o lado "dono" da relação é a Conta (campo "usuario")
     * CascadeType.ALL: operações em Usuario refletem nas Contas
     * fetch = LAZY: contas só são carregadas quando necessário (mais eficiente)
     */
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Conta> contas = new ArrayList<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    /**
     * @PrePersist: executado automaticamente ANTES de salvar no banco
     * Útil para definir valores padrão como datas
     */
    @PrePersist
    protected void onCreate() {
        this.criadoEm = LocalDateTime.now();
    }

    // ============================================================
    // Métodos do Spring Security (UserDetails)
    // Estes métodos dizem ao Spring Security quem é este usuário
    // ============================================================

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Retorna as permissões do usuário (ex: ROLE_ADMIN, ROLE_USER)
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email; // usamos o email como "username"
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return ativo; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return ativo; }

    /**
     * Enum para papéis/perfis de acesso
     */
    public enum Role {
        ADMIN,  // Administrador: acesso total
        USER    // Cliente: acesso às próprias contas
    }
}
