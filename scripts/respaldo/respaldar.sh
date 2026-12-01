#!/bin/bash
# Saca un respaldo completo de la base de la nube a data/respaldos/.
#   bash scripts/respaldo/respaldar.sh
# Requiere DB_URL, DB_USUARIO y DB_CLAVE en el entorno (ver README).
source "$(dirname "$0")/comun.sh"
archivo="$CARPETA/senniaf-$(date +%Y%m%d-%H%M).dump"
"$PG_BIN/pg_dump" -d "$BASE" --format=custom --no-owner --no-acl -f "$archivo"
contar_filas "$BASE" > "${archivo%.dump}.filas.txt" || { rm -f "$archivo" "${archivo%.dump}.filas.txt"; exit 1; }
echo "Respaldo: $archivo ($(du -h "$archivo" | cut -f1))"
echo "Tablas: $(wc -l < "${archivo%.dump}.filas.txt"), filas: $(awk '{s+=$2} END {print s}' "${archivo%.dump}.filas.txt")"
