#!/bin/bash
set -e
PROJECT_DIR="${1:-$(pwd)}"
TOMCAT_WEBAPPS="/opt/tomcat/webapps"
APP_NAME="gestion_patients"

cd "$PROJECT_DIR"
echo "[1/3] Build Maven..."
mvn clean package -DskipTests -q

echo "[2/3] Nettoyage de l'ancienne version..."
rm -rf "$TOMCAT_WEBAPPS/$APP_NAME" "$TOMCAT_WEBAPPS/$APP_NAME.war"

echo "[3/3] Deploiement..."
cp "target/$APP_NAME.war" "$TOMCAT_WEBAPPS/$APP_NAME.war"

echo "OK -> http://localhost:8080/$APP_NAME/"
echo "Logs : tail -f /opt/tomcat/logs/catalina.out"
