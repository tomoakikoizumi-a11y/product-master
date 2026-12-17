@echo off
rem Builds the WAR file with Maven and deploys it to Tomcat.
setlocal
call "%~dp0config.bat"

if not exist "%CATALINA_HOME%\bin\catalina.bat" (
    echo [ERROR] Tomcat was not found. Run 2_setup-tomcat.bat first.
    goto :fail
)
if not defined JAVA_HOME (
    echo [ERROR] Java was not found. Install JDK 21, or set JAVA_HOME.
    goto :fail
)

echo Building %APP_NAME%.war ...
pushd "%PROJECT_DIR%"
call mvnw.cmd -B clean package -DskipTests
set "BUILD_RESULT=%ERRORLEVEL%"
popd
if not "%BUILD_RESULT%"=="0" (
    echo [ERROR] Build failed.
    goto :fail
)

rem If Tomcat is stopped, remove the old expanded folder so that the new WAR is used.
netstat -ano | findstr /r /c:":%APP_PORT% .*LISTENING" >nul
if errorlevel 1 (
    if exist "%CATALINA_HOME%\webapps\%APP_NAME%" rmdir /s /q "%CATALINA_HOME%\webapps\%APP_NAME%"
)

copy /y "%PROJECT_DIR%\target\%APP_NAME%.war" "%CATALINA_HOME%\webapps\%APP_NAME%.war" >nul
if errorlevel 1 (
    echo [ERROR] Could not copy the WAR file to Tomcat.
    goto :fail
)
echo.
echo Deployed: %CATALINA_HOME%\webapps\%APP_NAME%.war
echo If Tomcat is running, it reloads the application automatically.
exit /b 0

:fail
pause
exit /b 1
