package com.bankapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.bankapi.repository.UsuarioRepository;

/**
 * Configuração de Segurança da aplicação.
 *
 * @Configuration: classe de configuração Spring
 * @EnableWebSecurity: habilita a segurança web do Spring
 * @EnableMethodSecurity: permite usar @PreAuthorize nos métodos
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final UsuarioRepository usuarioRepository;

    /**
     * Define as regras de segurança para cada endpoint.
     *
     * Endpoints públicos: acessíveis sem token
     * Endpoints protegidos: precisam de token válido
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Desabilita CSRF (não necessário para APIs REST)
            .csrf(AbstractHttpConfigurer::disable)

            // Define regras de autorização
            .authorizeHttpRequests(auth -> auth
                // ===== ENDPOINTS PÚBLICOS =====
                .requestMatchers("/api/auth/**").permitAll()                    // Login e cadastro
                .requestMatchers("/swagger-ui/**", "/api-docs/**").permitAll() // Documentação
                .requestMatchers("/h2-console/**").permitAll()                 // Console H2

                // ===== ENDPOINTS ADMIN =====
                .requestMatchers("/api/admin/**").hasRole("ADMIN")             // Apenas admins

                // ===== DEMAIS ENDPOINTS =====
                .anyRequest().authenticated()                                   // Qualquer outro precisa de auth
            )

            // Sem sessão - cada requisição é independente (stateless)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Necessário para o H2 Console funcionar no iframe
            .headers(headers ->
                headers.frameOptions(frame -> frame.sameOrigin()))

            // Adiciona nosso filtro JWT antes do filtro padrão do Spring
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * PasswordEncoder usando BCrypt.
     * BCrypt automaticamente adiciona "salt" (valor aleatório) à senha,
     * tornando impossível usar rainbow tables para decifrar.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * UserDetailsService - diz ao Spring Security como carregar um usuário
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
    }

    /**
     * AuthenticationProvider - combina UserDetailsService com PasswordEncoder
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * AuthenticationManager - usado nos controllers para autenticar
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
