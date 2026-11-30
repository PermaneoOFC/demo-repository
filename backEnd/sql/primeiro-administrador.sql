-- Defina @nome, @email, @hash (BCrypt) e @cnpj na sessão.
-- Normaliza as variáveis para a collation adotada pelo esquema de desenvolvimento.
SET @cnpj = CONVERT(@cnpj USING utf8mb4) COLLATE utf8mb4_unicode_ci;
SET @email = CONVERT(@email USING utf8mb4) COLLATE utf8mb4_unicode_ci;
START TRANSACTION;
INSERT INTO usuario(nome_usuario,email_usuario,senha_hash,ativo)
SELECT @nome,@email,@hash,1 FROM instituicao i JOIN perfil p ON p.nome_perfil='ADMINISTRADOR'
WHERE i.cnpj_instituicao=@cnpj AND @nome IS NOT NULL AND @email IS NOT NULL AND CHAR_LENGTH(@hash)=60
AND NOT EXISTS (SELECT 1 FROM usuario WHERE email_usuario=@email);
SET @novo_usuario = IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
INSERT INTO usuario_instituicao(id_usuario,id_instituicao,id_perfil)
SELECT @novo_usuario,i.id_instituicao,p.id_perfil FROM instituicao i JOIN perfil p ON p.nome_perfil='ADMINISTRADOR'
WHERE i.cnpj_instituicao=@cnpj AND @novo_usuario IS NOT NULL;
COMMIT;
SELECT id_usuario,id_instituicao FROM usuario_instituicao WHERE id_usuario=@novo_usuario;
