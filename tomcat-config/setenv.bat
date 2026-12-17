@echo off
rem JVM options for Tomcat. Copied to %CATALINA_HOME%\bin by scripts\windows\2_setup-tomcat.bat.
set "CATALINA_OPTS=%CATALINA_OPTS% -Xms256m -Xmx512m -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Tokyo"
