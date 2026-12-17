#!/bin/bash
set -e

cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -Xlint:all -cp "lib/*" -d out poker/logica/*.java poker/interfaz/*.java poker/datos/*.java

# jar ejecutable: las clases van adentro y la libreria sqlite queda al lado, en lib/
printf 'Manifest-Version: 1.0\nMain-Class: interfaz.Main\nClass-Path: lib/%s\n' "$(basename lib/*.jar)" > .manifest
jar --create --file pokercillo.jar --date=2024-01-01T00:00:00Z --manifest .manifest -C out .
rm -f .manifest

# si esta el compilador cruzado, se regenera tambien el lanzador de windows
if command -v x86_64-w64-mingw32-gcc >/dev/null 2>&1; then
    x86_64-w64-mingw32-gcc -O2 -mwindows -Wl,--no-insert-timestamp -o pokercillo.exe windows/launcher.c
    echo "compilacion lista en out, pokercillo.jar y pokercillo.exe"
else
    echo "compilacion lista en out y pokercillo.jar (sin mingw no se regenera pokercillo.exe)"
fi
