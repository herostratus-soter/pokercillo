#!/bin/bash
set -e

cd "$(dirname "$0")"

if [ ! -f out/interfaz/Main.class ]; then
    ./compilar.sh
fi

java -cp "out:lib/*" interfaz.Main