#!/usr/bin/env sh
# Uso: ./vecino.sh [ejecutar|probar] [opciones]
set -e
cd "$(dirname "$0")"
rm -rf bin
find src test -name '*.java' > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt
rm fuentes.txt
accion="${1:-ejecutar}"
[ $# -gt 0 ] && shift
if [ "$accion" = "probar" ]; then
  exec java -cp bin co.vecino.PruebasVecino
else
  exec java -cp bin co.vecino.App "$@"
fi
