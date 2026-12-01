#!/bin/bash
# Prueba que un respaldo se puede restaurar: lo carga en una base temporal
# del mismo servidor, compara las filas de cada tabla con las que tenia la
# base al respaldarla y borra la base temporal.
#   bash scripts/respaldo/probar-restauracion.sh                 # el respaldo mas reciente
#   bash scripts/respaldo/probar-restauracion.sh <archivo.dump>
# No toca la base real.
source "$(dirname "$0")/comun.sh"
archivo=${1:-$(ls -t "$CARPETA"/*.dump 2>/dev/null | head -1)}
[ -f "$archivo" ] || { echo "No hay respaldos en $CARPETA"; exit 1; }
esperado="${archivo%.dump}.filas.txt"
temporal="senniaf_prueba_restauracion"

"$PG_BIN/psql" -d "$BASE" -q -c "drop database if exists $temporal" -c "create database $temporal"
trap '"$PG_BIN/psql" -d "$BASE" -q -c "drop database if exists $temporal"' EXIT

"$PG_BIN/pg_restore" -d "$temporal" --no-owner --no-acl --exit-on-error "$archivo"
contar_filas "$temporal" > "$CARPETA/restaurado.filas.txt" || exit 1

if diff -u "$esperado" "$CARPETA/restaurado.filas.txt"; then
  echo "OK: $(wc -l < "$esperado") tablas y $(awk '{s+=$2} END {print s}' "$esperado") filas restauradas igual que en el respaldo."
else
  echo "ERROR: la restauracion no coincide con el respaldo (diferencias arriba)."; exit 1
fi
