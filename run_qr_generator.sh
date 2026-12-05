#!/bin/bash
set -e

PROJECT_DIR="$(pwd)"
if [ -n "${1:-}" ] && [[ "$1" != --* ]]; then
    PROJECT_DIR="$1"
    shift
fi
PROJECT_DIR="$(cd "$PROJECT_DIR" && pwd)"

mvn -q -f "$PROJECT_DIR/qrcode_generator/pom.xml" package -DskipTests

JAVA_CANDIDATES=()
if [ -n "${JAVA_HOME:-}" ]; then
    JAVA_CANDIDATES+=("$JAVA_HOME/bin/java")
fi
JAVA_CANDIDATES+=("$(command -v java || true)"
    /usr/lib/jvm/java-21-openjdk-amd64/bin/java
    /usr/lib/jvm/java-17-openjdk-amd64/bin/java
    /usr/lib/jvm/java-11-openjdk-amd64/bin/java)

JAVA_BIN=""
for candidate in "${JAVA_CANDIDATES[@]}"; do
    if [ ! -x "$candidate" ]; then
        continue
    fi
    version=$("$candidate" -version 2>&1 | sed -n '1s/.*version "\([^"]*\)".*/\1/p')
    major=${version%%.*}
    if [ "$major" = "1" ]; then
        major=$(printf '%s' "$version" | cut -d. -f2)
    fi
    if [ -n "$major" ] && [ "$major" -ge 11 ]; then
        JAVA_BIN="$candidate"
        break
    fi
done

if [ -z "$JAVA_BIN" ]; then
    echo "Java 11 ou plus est requis pour le generateur QR." >&2
    exit 1
fi

cd "$PROJECT_DIR/qrcode_generator"
"$JAVA_BIN" -jar target/qrcode-generator-1.0-jar-with-dependencies.jar "$@"
