#!/bin/bash
# ====================================================================
# Установка БД "Электронный администратор гостиницы" (PostgreSQL).
# Создаёт БД (если не существует), применяет DDL и заполняет тестовыми
# данными из DML.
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

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "== Проверка/создание базы данных '${DB_NAME}' =="
EXISTS=$(psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -tAc "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'")
if [ "$EXISTS" != "1" ]; then
    psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -c "CREATE DATABASE ${DB_NAME};"
    echo "База данных '${DB_NAME}' создана."
else
    echo "База данных '${DB_NAME}' уже существует, пересоздание структуры."
fi

echo "== Применение DDL (структура таблиц) =="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f "${SCRIPT_DIR}/ddl.sql"

echo "== Применение DML (тестовые данные) =="
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -f "${SCRIPT_DIR}/dml.sql"

echo "== Готово. База данных '${DB_NAME}' установлена и заполнена тестовыми данными. =="
