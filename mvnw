#!/bin/sh
# Maven Wrapper Script (simplified)
# Downloads Maven if not present and runs it.
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
MAVEN_WRAPPER_JAR="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties"

if [ -r "$MAVEN_WRAPPER_JAR" ]; then
    jarFound=true
else
    jarFound=false
fi

DOWNLOAD_URL=$(grep distributionUrl "$MAVEN_WRAPPER_PROPERTIES" | sed 's/distributionUrl=//')

if ! command -v mvn > /dev/null 2>&1; then
    # fall back to downloading
    exec java -jar "$MAVEN_WRAPPER_JAR" "$@"
else
    exec mvn "$@"
fi
