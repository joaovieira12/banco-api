package com.bankapi.config;

import com.bankapi.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro JWT - intercepta TODAS as requisições para verificar o token.
 *
 * Como funciona:
 * 1. Cliente faz requisição com header: Authorization: Bearer <token>
 * 2. Este filtro extrai e valida o token
 * 3. Se válido, autentica o usuário no contexto do Spring Security
 * 4. A requisição segue para o Controller
 *
 * OncePerRequestFilter garante que o filtro execute apenas uma vez por requisição.
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Pega o header Authorization da requisição
        final String authHeader = request.getHeader("Authorization");

        // 2. Se não tem header ou não começa com "Bearer ", ignora
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extrai o token (remove "Bearer " do início)
        final String token = authHeader.substring(7);

        try {
            // 4. Extrai o email do token
            final String email = jwtUtil.extrairUsername(token);

            // 5. Se tem email e ainda não está autenticado no contexto
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Busca o usuário no banco
                UserDetails userDetails = usuarioRepository.findByEmail(email)
                        .orElse(null);

                // 7. Valida o token
                if (userDetails != null && jwtUtil.validarToken(token, userDetails)) {

                    // 8. Cria objeto de autenticação e coloca no contexto
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token inválido - não autentica, mas deixa a requisição continuar
            // O Spring Security vai bloquear se o endpoint precisar de autenticação
        }

        // 9. Continua a cadeia de filtros
        filterChain.doFilter(request, response);
    }
}
