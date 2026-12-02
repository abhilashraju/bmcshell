#!/bin/bash

JAR_PATH="/root/bmcshell/target/bmcshell-0.0.1-SNAPSHOT.jar"
PORT=${PORT1:-8443}
# Optional first argument: PKCS12 keystore path (must be visible inside the container)
KEYSTORE_PATH=${1:-}
SSL_ARGS=()
if [ -n "$KEYSTORE_PATH" ]; then
    if [ ! -f "$KEYSTORE_PATH" ]; then
        echo "Keystore not found: $KEYSTORE_PATH" >&2
        exit 1
    fi
    SSL_ARGS=("-Dserver.ssl.key-store=file:$KEYSTORE_PATH")
fi

# Ensure shared working directory exists
mkdir -p /bmcshellhome
cd /bmcshellhome

exec java "${SSL_ARGS[@]}" -Dserver.port=$PORT -jar $JAR_PATH
