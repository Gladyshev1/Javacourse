@echo off
REM ====================================================================
REM Создание ПУСТОЙ БД "Электронный администратор гостиницы" (PostgreSQL).
REM
REM ВАЖНО: начиная с задания "Версионирование БД" структура таблиц (DDL)
REM и тестовые данные (DML) больше не применяются этим скриптом вручную -
REM это теперь делает Flyway автоматически при первом же старте приложения
REM (см. src/main/resources/db/migration и hotel.config.FlywayMigrationRunner).
REM Этот скрипт лишь создаёт пустую базу данных, если её ещё нет - саму
REM схему создаст Flyway. Файлы db/ddl.sql и db/dml.sql оставлены в проекте
REM только как архив/справка и больше не используются приложением.
REM
REM Использование:
REM   setup_db.bat [db_name] [db_user] [db_host] [db_port]
REM По умолчанию: hotel_db, postgres, localhost, 5432
REM Требуется установленный клиент psql (в PATH) и заданный при
REM необходимости пароль через переменную окружения PGPASSWORD.
REM ====================================================================
setlocal

set DB_NAME=%1
if "%DB_NAME%"=="" set DB_NAME=hotel_db
set DB_USER=%2
if "%DB_USER%"=="" set DB_USER=postgres
set DB_HOST=%3
if "%DB_HOST%"=="" set DB_HOST=localhost
set DB_PORT=%4
if "%DB_PORT%"=="" set DB_PORT=5432

echo == Проверка/создание базы данных '%DB_NAME%' ==
for /f %%i in ('psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -tAc "SELECT 1 FROM pg_database WHERE datname='%DB_NAME%'"') do set EXISTS=%%i

if not "%EXISTS%"=="1" (
    psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -c "CREATE DATABASE %DB_NAME%;"
    echo База данных '%DB_NAME%' создана.
) else (
    echo База данных '%DB_NAME%' уже существует.
)

echo == Готово. Запустите приложение (hotel.Main) - Flyway применит миграции автоматически. ==
