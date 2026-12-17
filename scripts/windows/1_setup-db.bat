@echo off
rem Creates the database user "master_app" and the database "master_db" in PostgreSQL.
rem Tables and sample data are created automatically by Flyway when the app starts.
setlocal
call "%~dp0config.bat"

if not defined PSQL (
    echo [ERROR] psql.exe was not found. Install PostgreSQL, or set PSQL in config.bat.
    goto :fail
)
echo Using psql: %PSQL%
echo Enter the password of the "postgres" user that you set when installing PostgreSQL.
"%PSQL%" -U postgres -h localhost -p 5432 -f "%PROJECT_DIR%\setup\create_database.sql"
if errorlevel 1 goto :fail
echo.
echo Done. (If you see "already exists", the database was created before. That is OK.)
pause
exit /b 0

:fail
pause
exit /b 1
