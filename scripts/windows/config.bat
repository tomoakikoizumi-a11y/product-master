@echo off
rem ============================================================
rem  Local settings for running product-master on Tomcat.
rem  Edit the values below if your environment is different.
rem ============================================================

rem --- Tomcat ---
set "TOMCAT_VERSION=11.0.30"
set "APP_NAME=product-master"
set "APP_PORT=8080"

rem --- Database (read by Spring Boot as environment variables) ---
set "DB_URL=jdbc:postgresql://localhost:5432/master_db"
set "DB_USERNAME=master_app"
set "DB_PASSWORD=master_app"

rem ============================================================
rem  Derived values (usually no need to change)
rem ============================================================
for %%I in ("%~dp0..\..") do set "PROJECT_DIR=%%~fI"
set "TOMCAT_DIR=%PROJECT_DIR%\tomcat"
set "CATALINA_HOME=%TOMCAT_DIR%\apache-tomcat-%TOMCAT_VERSION%"
set "CATALINA_BASE=%CATALINA_HOME%"
set "APP_URL=http://localhost:%APP_PORT%/%APP_NAME%/"

rem --- Java: use JAVA_HOME if set, otherwise ask the java command on PATH ---
if not defined JAVA_HOME (
    for /f "tokens=2 delims==" %%A in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /c:"java.home"') do set "JAVA_HOME=%%A"
)
if defined JAVA_HOME for /f "tokens=* delims= " %%A in ("%JAVA_HOME%") do set "JAVA_HOME=%%A"

rem --- psql: use PATH, otherwise look in the default PostgreSQL install folder ---
if not defined PSQL (
    where psql >nul 2>&1 && set "PSQL=psql"
)
if not defined PSQL (
    for /d %%D in ("%ProgramFiles%\PostgreSQL\*") do if exist "%%D\bin\psql.exe" set "PSQL=%%D\bin\psql.exe"
)
exit /b 0
