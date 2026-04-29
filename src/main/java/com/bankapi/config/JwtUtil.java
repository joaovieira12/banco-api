package com.bankapi.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utilitário para manipulação de JWT (JSON Web Token).
 *
 * JWT é uma forma de autenticação stateless: o servidor não precisa guardar
 * sessões. O token contém todas as informações necessárias e é assinado
 * digitalmente para garantir que não foi adulterado.
 *
 * Estrutura de um JWT: header.payload.signature
 * Exemplo: eyJhbGc...eyJzdWIi...SflKxwRJSMeK
 *
 * @Component: registra esta classe como um bean gerenciado pelo Spring
 */
@Component
public class JwtUtil {

    /**
     * @Value injeta o valor do application.properties
     * Se a propriedade não existir, usa o valor padrão após ":"
     */
    @Value("${jwt.secret:chave-secreta-padrao-minimo-32-caracteres-aqui}")
    private String secret;

    @Value("${jwt.expiration:86400000}")
    private long expiration;

    /**
     * Extrai o username (email) do token
     */
    public String extrairUsername(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    /**
     * Extrai a data de expiração do token
     */
    public Date extrairExpiracao(String token) {
        return extrairClaim(token, Claims::getExpiration);
    }

    /**
     * Método genérico para extrair qualquer informação (claim) do token
     */
    public <T> T extrairClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extrairTodosOsClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Gera um token JWT para o usuário
     */
    public String gerarToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return criarToken(claims, userDetails.getUsername());
    }

    /**
     * Valida se o token é válido para o usuário
     */
    public boolean validarToken(String token, UserDetails userDetails) {
        final String username = extrairUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpirado(token));
    }

    // ============================================================
    // Métodos privados (implementação interna)
    // ============================================================

    private Claims extrairTodosOsClaims(String token) {
        return Jwts.parser()
                .verifyWith(getChave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isTokenExpirado(String token) {
        return extrairExpiracao(token).before(new Date());
    }

    private String criarToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getChave())
                .compact();
    }

    private SecretKey getChave() {
        // Garante que a chave tem pelo menos 32 bytes (256 bits) para HMAC-SHA256
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
