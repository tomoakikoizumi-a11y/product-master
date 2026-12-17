@echo off
rem Starts Tomcat in this window. Logs are shown here. Press Ctrl+C to stop.
setlocal
call "%~dp0config.bat"

if not exist "%CATALINA_HOME%\bin\catalina.bat" (
    echo [ERROR] Tomcat was not found. Run 2_setup-tomcat.bat first.
    goto :fail
)
if not exist "%CATALINA_HOME%\webapps\%APP_NAME%.war" (
    echo [ERROR] The application is not deployed. Run 3_build-deploy.bat first.
    goto :fail
)
if not defined JAVA_HOME (
    echo [ERROR] Java was not found. Install JDK 21, or set JAVA_HOME.
    goto :fail
)

title Tomcat - %APP_NAME%
echo Java   : %JAVA_HOME%
echo Tomcat : %CATALINA_HOME%
echo DB     : %DB_URL%
echo URL    : %APP_URL%
echo.
rem Open the browser after the application has had time to start
start "" /min cmd /c "timeout /t 20 /nobreak >nul & start "" %APP_URL%"
call "%CATALINA_HOME%\bin\catalina.bat" run
exit /b 0

:fail
pause
exit /b 1
