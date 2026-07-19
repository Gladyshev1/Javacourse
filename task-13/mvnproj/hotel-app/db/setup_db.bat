@echo off
REM ====================================================================
REM Установка БД "Электронный администратор гостиницы" (PostgreSQL).
REM Создаёт БД (если не существует), применяет DDL и заполняет тестовыми
REM данными из DML.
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

set SCRIPT_DIR=%~dp0

echo == Проверка/создание базы данных '%DB_NAME%' ==
for /f %%i in ('psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -tAc "SELECT 1 FROM pg_database WHERE datname='%DB_NAME%'"') do set EXISTS=%%i

if not "%EXISTS%"=="1" (
    psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -c "CREATE DATABASE %DB_NAME%;"
    echo База данных '%DB_NAME%' создана.
) else (
    echo База данных '%DB_NAME%' уже существует, пересоздание структуры.
)

echo == Применение DDL (структура таблиц) ==
psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -f "%SCRIPT_DIR%ddl.sql"
if errorlevel 1 goto :error

echo == Применение DML (тестовые данные) ==
psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -f "%SCRIPT_DIR%dml.sql"
if errorlevel 1 goto :error

echo == Готово. База данных '%DB_NAME%' установлена и заполнена тестовыми данными. ==
goto :eof

:error
echo Ошибка при выполнении скрипта.
exit /b 1
