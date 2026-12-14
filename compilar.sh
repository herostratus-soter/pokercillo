#!/bin/bash
set -e

cd "$(dirname "$0")"
mkdir -p out
javac -Xlint:all -cp "lib/*" -d out poker/logica/*.java poker/interfaz/*.java poker/datos/*.java
echo "compilacion lista en out"