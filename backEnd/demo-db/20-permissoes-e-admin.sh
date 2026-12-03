# Sourced once by the official MySQL image, after the demo tables are initialized.
docker_process_sql --database=permaneo_demo <<'SQL'
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'permaneo_api'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON `permaneo\_demo`.* TO 'permaneo_api'@'%';
SQL

# Optional bcrypt hash for the first demo admin. Never pass a plaintext password here.
if [[ -n "${DEMO_ADMIN_BCRYPT:-}" ]]; then
    if [[ ! "$DEMO_ADMIN_BCRYPT" =~ ^\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}$ ]]; then
        mysql_error 'DEMO_ADMIN_BCRYPT precisa ser um hash bcrypt valido'
    fi
    docker_process_sql --database=permaneo_demo <<SQL
START TRANSACTION;
INSERT INTO usuario (nome_usuario, email_usuario, senha_hash, ativo)
VALUES ('Admin Escola Modelo', 'admin@permaneo.example', '${DEMO_ADMIN_BCRYPT}', TRUE);
SET @demo_admin = LAST_INSERT_ID();
INSERT INTO usuario_instituicao (id_usuario, id_instituicao, id_perfil)
SELECT @demo_admin, i.id_instituicao, p.id_perfil
FROM instituicao i JOIN perfil p ON p.nome_perfil = 'ADMINISTRADOR'
WHERE i.cnpj_instituicao = '12.345.678/0001-90';
COMMIT;
SQL
fi
