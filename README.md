# 🏦 Bank API — Sistema Bancário REST

> API REST completa para gerenciamento bancário, desenvolvida com **Spring Boot 3**, **Spring Security + JWT** e **Java 17**.

---

## 📌 Sobre o Projeto

Projeto de portfólio que simula um sistema bancário com funcionalidades essenciais:

- ✅ Autenticação segura com **JWT (JSON Web Token)**
- ✅ Cadastro de clientes e contas bancárias
- ✅ Depósitos, saques e transferências
- ✅ Extrato paginado de transações
- ✅ Controle de acesso por perfis (Admin / User)
- ✅ Documentação interativa com **Swagger UI**
- ✅ Testes unitários com **JUnit 5**

---

## 🛠️ Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 17 | Linguagem principal |
| Spring Boot 3.2 | Framework |
| Spring Security | Autenticação e autorização |
| JWT (JJWT) | Tokens de autenticação |
| Spring Data JPA | Acesso ao banco de dados |
| H2 Database | Banco em memória (desenvolvimento) |
| Lombok | Redução de código boilerplate |
| Springdoc OpenAPI | Documentação Swagger |
| JUnit 5 | Testes unitários |
| Maven | Gerenciamento de dependências |

---

## 🚀 Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.6+

### Passos

```bash
# 1. Clone o repositório
git clone https://github.com/seu-usuario/bank-api.git
cd bank-api

# 2. Execute com Maven
mvn spring-boot:run

# 3. Acesse a documentação
# Swagger UI: http://localhost:8080/swagger-ui.html
# H2 Console: http://localhost:8080/h2-console
```

---

## 📖 Documentação da API

Acesse o **Swagger UI** após iniciar: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### Fluxo básico de uso:

1. **Cadastre-se** ou use as credenciais de teste
2. **Faça login** em `POST /api/auth/login` e copie o token
3. Clique em **Authorize** no Swagger e cole o token
4. **Explore** os endpoints!

---

## 🔐 Credenciais de Teste

| Usuário | Email | Senha | Perfil |
|---|---|---|---|
| Administrador | admin@banco.com | admin123 | ADMIN |
| João Silva | joao@email.com | user123 | USER |

---

## 📡 Endpoints

### Autenticação
| Método | Endpoint | Descrição | Auth |
|---|---|---|---|
| POST | `/api/auth/login` | Fazer login | ❌ |
| POST | `/api/auth/cadastro` | Cadastrar usuário | ❌ |

### Contas
| Método | Endpoint | Descrição | Auth |
|---|---|---|---|
| POST | `/api/contas` | Criar conta | ✅ |
| GET | `/api/contas` | Listar minhas contas | ✅ |
| GET | `/api/contas/{id}` | Buscar conta | ✅ |
| DELETE | `/api/contas/{id}` | Encerrar conta | ✅ |
| POST | `/api/contas/{id}/deposito` | Depositar | ✅ |
| POST | `/api/contas/{id}/saque` | Sacar | ✅ |
| POST | `/api/contas/{id}/transferencia` | Transferir | ✅ |
| GET | `/api/contas/{id}/extrato` | Extrato paginado | ✅ |

### Admin (somente ADMIN)
| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/admin/usuarios` | Listar todos os usuários |
| GET | `/api/admin/usuarios/{id}` | Buscar usuário |
| PUT | `/api/admin/usuarios/{id}/ativar` | Ativar usuário |
| PUT | `/api/admin/usuarios/{id}/desativar` | Desativar usuário |

---

## 🗂️ Estrutura do Projeto

```
src/main/java/com/bankapi/
├── BankApiApplication.java     # Classe principal
├── config/                     # Configurações
│   ├── JwtFilter.java         # Filtro JWT
│   ├── JwtUtil.java           # Utilitário JWT
│   ├── SecurityConfig.java    # Configuração do Spring Security
│   └── SwaggerConfig.java     # Configuração do Swagger
├── controller/                 # Endpoints REST
│   ├── AuthController.java    # Login e cadastro
│   ├── ContaController.java   # Contas e transações
│   └── AdminController.java   # Administração
├── service/                    # Lógica de negócio
│   ├── UsuarioService.java
│   ├── ContaService.java
│   └── TransacaoService.java
├── repository/                 # Acesso ao banco
│   ├── UsuarioRepository.java
│   ├── ContaRepository.java
│   └── TransacaoRepository.java
├── model/                      # Entidades do banco
│   ├── Usuario.java
│   ├── Conta.java
│   └── Transacao.java
├── dto/                        # Objetos de transferência
│   └── DTOs.java
└── exception/                  # Tratamento de erros
    └── GlobalExceptionHandler.java
```

---

## 🏗️ Arquitetura

O projeto segue a **arquitetura em camadas**:

```
Controller → Service → Repository → Database
```

- **Controller**: recebe as requisições HTTP e retorna respostas
- **Service**: contém as regras de negócio
- **Repository**: acessa o banco de dados
- **Model**: representa as tabelas do banco
- **DTO**: transfere dados entre camadas sem expor detalhes internos

---

## 🧪 Executar Testes

```bash
mvn test
```

---

## 📄 Licença

Este projeto está sob a licença MIT. Fique à vontade para usar e modificar!
