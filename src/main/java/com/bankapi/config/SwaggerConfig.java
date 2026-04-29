package com.bankapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do Swagger / OpenAPI.
 *
 * O Swagger gera automaticamente uma documentação interativa da API,
 * onde é possível visualizar e testar todos os endpoints.
 *
 * Acesse: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Bank API - Sistema Bancário")
                        .description("""
                                API REST para gerenciamento bancário.
                                
                                **Funcionalidades:**
                                - Cadastro e autenticação de usuários (JWT)
                                - Gerenciamento de contas bancárias
                                - Depósitos, saques e transferências
                                - Extrato de transações
                                
                                **Como usar:**
                                1. Faça login em `/api/auth/login`
                                2. Copie o token retornado
                                3. Clique em **Authorize** e cole o token
                                4. Explore os endpoints!
                                
                                **Credenciais de teste:**
                                - Admin: admin@banco.com / admin123
                                - User: joao@email.com / user123
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Seu Nome")
                                .email("seu@email.com")))

                // Configuração do botão "Authorize" para JWT
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Insira o token JWT obtido no endpoint de login")));
    }
}
