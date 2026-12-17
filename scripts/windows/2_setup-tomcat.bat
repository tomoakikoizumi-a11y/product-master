@echo off
rem Downloads Apache Tomcat into the "tomcat" folder of this project and configures it.
setlocal
call "%~dp0config.bat"

if exist "%CATALINA_HOME%\bin\catalina.bat" (
    echo Tomcat is already installed: %CATALINA_HOME%
    goto :configure
)

if not exist "%TOMCAT_DIR%" mkdir "%TOMCAT_DIR%"
set "ZIP=%TOMCAT_DIR%\apache-tomcat-%TOMCAT_VERSION%-windows-x64.zip"
set "URL=https://archive.apache.org/dist/tomcat/tomcat-11/v%TOMCAT_VERSION%/bin/apache-tomcat-%TOMCAT_VERSION%-windows-x64.zip"

echo Downloading Tomcat %TOMCAT_VERSION% ...
echo   %URL%
curl.exe -fL -o "%ZIP%" "%URL%"
if errorlevel 1 (
    echo [ERROR] Download failed. Check your network connection or TOMCAT_VERSION in config.bat.
    goto :fail
)

echo Extracting ...
powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%ZIP%' -DestinationPath '%TOMCAT_DIR%' -Force"
if errorlevel 1 (
    echo [ERROR] Extraction failed.
    goto :fail
)
del "%ZIP%"

rem Remove the sample applications that are not needed
for %%W in (docs examples host-manager manager) do (
    if exist "%CATALINA_HOME%\webapps\%%W" rmdir /s /q "%CATALINA_HOME%\webapps\%%W"
)

:configure
copy /y "%PROJECT_DIR%\tomcat-config\setenv.bat" "%CATALINA_HOME%\bin\setenv.bat" >nul
echo.
echo Done. Tomcat: %CATALINA_HOME%
pause
exit /b 0

:fail
pause
exit /b 1
