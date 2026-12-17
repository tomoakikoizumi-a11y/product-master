@echo off
rem Stops Tomcat that was started with 4_start-tomcat.bat.
setlocal
call "%~dp0config.bat"
call "%CATALINA_HOME%\bin\catalina.bat" stop
