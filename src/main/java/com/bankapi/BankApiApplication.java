package com.bankapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação.
 *
 * @SpringBootApplication é uma anotação que combina três anotações:
 * - @Configuration: define que esta classe tem configurações do Spring
 * - @EnableAutoConfiguration: habilita configuração automática
 * - @ComponentScan: escaneia os componentes (@Service, @Controller, etc.)
 */
@SpringBootApplication
public class BankApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankApiApplication.class, args);
        System.out.println("""
                
                =========================================
                  Bank API iniciada com sucesso!
                  Swagger UI: http://localhost:8080/swagger-ui.html
                  H2 Console: http://localhost:8080/h2-console
                =========================================
                """);
    }
}
