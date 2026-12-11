#!/bin/bash
set -e

cd "$(dirname "$0")"
mkdir -p out
javac -Xlint:all -d out poker/logica/*.java poker/interfaz/*.java
echo "compilacion lista en out"
