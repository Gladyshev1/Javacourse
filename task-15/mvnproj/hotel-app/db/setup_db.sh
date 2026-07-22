#!/bin/bash
# ====================================================================
# Создание ПУСТОЙ БД "Электронный администратор гостиницы" (PostgreSQL).
#
# ВАЖНО: начиная с задания "Версионирование БД" структура таблиц (DDL)
# и тестовые данные (DML) больше не применяются этим скриптом вручную -
# это теперь делает Flyway автоматически при первом же старте приложения
# (см. src/main/resources/db/migration и hotel.config.FlywayMigrationRunner).
# Этот скрипт лишь создаёт пустую базу данных, если её ещё нет - саму
# схему создаст Flyway. Файлы db/ddl.sql и db/dml.sql оставлены в проекте
# только как архив/справка и больше не используются приложением.
#
# Использование:
#   ./setup_db.sh [db_name] [db_user] [db_host] [db_port]
# По умолчанию: hotel_db, postgres, localhost, 5432
# Требуется установленный клиент psql и переменная окружения PGPASSWORD
# (или настроенный ~/.pgpass), если для пользователя нужен пароль.
# ====================================================================
set -e

DB_NAME="${1:-hotel_db}"
DB_USER="${2:-postgres}"
DB_HOST="${3:-localhost}"
DB_PORT="${4:-5432}"

echo "== Проверка/создание базы данных '${DB_NAME}' =="
EXISTS=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -tAc "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'")
if [ "$EXISTS" != "1" ]; then
    psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -c "CREATE DATABASE ${DB_NAME};"
    echo "База данных '${DB_NAME}' создана."
else
    echo "База данных '${DB_NAME}' уже существует."
fi

echo "== Готово. Запустите приложение (hotel.Main) - Flyway применит миграции автоматически. =="
