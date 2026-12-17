@echo off
rem Builds, deploys and starts the application in one step.
call "%~dp03_build-deploy.bat"
if errorlevel 1 exit /b 1
call "%~dp04_start-tomcat.bat"
