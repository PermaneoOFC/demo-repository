FROM mysql:8.4
ENV MYSQL_DATABASE=permaneo_demo MYSQL_USER=permaneo_api MYSQL_ROOT_HOST=localhost
COPY 10-permaneo-demo.sql 20-permissoes-e-admin.sh /docker-entrypoint-initdb.d/
CMD ["mysqld", "--character-set-server=utf8mb4", "--collation-server=utf8mb4_unicode_ci", "--partial-revokes=OFF"]
