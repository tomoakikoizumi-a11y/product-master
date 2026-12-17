#!/bin/sh
# JVM options for Tomcat (Mac / Linux). Copy to $CATALINA_HOME/bin/setenv.sh
CATALINA_OPTS="$CATALINA_OPTS -Xms256m -Xmx512m -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Tokyo"
