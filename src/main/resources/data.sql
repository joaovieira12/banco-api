-- ============================================================
-- DADOS INICIAIS PARA TESTE
-- Este arquivo é executado automaticamente ao iniciar a aplicação
-- ============================================================

-- Inserindo um cliente administrador para testes
-- Senha: admin123 (criptografada com BCrypt)
INSERT INTO usuarios (nome, email, senha, role, ativo, criado_em)
VALUES ('Administrador', 'admin@banco.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'ADMIN', true, CURRENT_TIMESTAMP);

-- Inserindo um cliente comum para testes
-- Senha: user123
INSERT INTO usuarios (nome, email, senha, role, ativo, criado_em)
VALUES ('João Silva', 'joao@email.com',
        '$2a$10$8K1p/a0dR1xqM8K3Qx2ZyeKjt0G5Vt8pN9mL7RzXwE4I3hJ6sQo2',
        'USER', true, CURRENT_TIMESTAMP);

-- Inserindo contas bancárias para os clientes
INSERT INTO contas (numero_conta, agencia, tipo, saldo, usuario_id, ativa, criada_em)
VALUES ('0001-1', '0001', 'CORRENTE', 5000.00, 1, true, CURRENT_TIMESTAMP);

INSERT INTO contas (numero_conta, agencia, tipo, saldo, usuario_id, ativa, criada_em)
VALUES ('0002-1', '0001', 'POUPANCA', 2500.00, 2, true, CURRENT_TIMESTAMP);
