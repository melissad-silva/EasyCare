-- MySQL 8+
-- Migracao para trocar o login do paciente de email+telefone para email+senha.
-- A aplicacao passa a armazenar SHA-256 da senha na coluna senha_hash.

-- 1) Adiciona a coluna de hash da senha.
ALTER TABLE pacientes
    ADD COLUMN senha_hash CHAR(64) NULL AFTER email;

-- 2) Garanta que cada paciente tenha um email unico antes de criar a constraint.
-- Se esta consulta retornar linhas, resolva os emails duplicados antes de continuar:
-- SELECT email, COUNT(*) FROM pacientes GROUP BY email HAVING COUNT(*) > 1;

-- 3) Defina uma senha inicial para os pacientes ja existentes.
-- Repita o UPDATE para cada paciente antigo, trocando email e senha conforme necessario.
-- Exemplo:
-- UPDATE pacientes
--    SET senha_hash = SHA2('NovaSenha123', 256)
--  WHERE email = 'paciente@exemplo.com';

-- 4) Depois que todos os registros antigos tiverem senha_hash preenchido, execute:
ALTER TABLE pacientes
    MODIFY COLUMN senha_hash CHAR(64) NOT NULL;

ALTER TABLE pacientes
    MODIFY COLUMN email VARCHAR(255) NOT NULL;

ALTER TABLE pacientes
    ADD CONSTRAINT uk_pacientes_email UNIQUE (email);
