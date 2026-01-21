#!/bin/bash
set -euo pipefail

APP_HOME="/opt/media-organizer-app"
JAR="$APP_HOME/bin/nas-media-batch.jar"
CONF="$APP_HOME/conf/application.properties"
LOG_DIR="$APP_HOME/logs"

mkdir -p "$LOG_DIR"

LOG_FILE="$LOG_DIR/batch-$(date +%F).log"
JAVA_OPTS="-Xms256m -Xmx512m"

echo "[$(date)] Media ingest starting" >> "$LOG_FILE"

java $JAVA_OPTS \
  -Dnas.config="$CONF" \
  -jar "$JAR" \
  >> "$LOG_FILE" 2>&1

echo "[$(date)] NAS batch job completed" >> "$LOG_FILE"
