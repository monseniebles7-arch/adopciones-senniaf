#!/bin/bash
# Prueba de carga con JMeter contra la app con H2 en memoria y los datos de la
# demo (nunca contra la nube). Deja el tablero HTML y el resumen en docs/qa/jmeter/.
#   bash scripts/qa/jmeter.sh
#   USUARIOS=50 VUELTAS=20 bash scripts/qa/jmeter.sh
# Requiere JMeter 5.6.3 en JMETER_HOME (por defecto ~/tools/apache-jmeter-5.6.3)
# y el jar (mvn -DskipTests package).
set -u
source "$(dirname "$0")/app-local.sh"
JMETER_HOME=${JMETER_HOME:-"$HOME/tools/apache-jmeter-5.6.3"}
USUARIOS=${USUARIOS:-20}; SUBIDA=${SUBIDA:-10}; VUELTAS=${VUELTAS:-25}
SALIDA="$RAIZ/docs/qa/jmeter"
trap detener_app EXIT

arrancar_app || exit 1
rm -rf "$SALIDA"; mkdir -p "$SALIDA"
RESULTADOS="$QA_TMP/resultados.csv"

# Calentamiento: la primera peticion de cada ruta carga clases y no es representativa.
T=$(token tecnico1 'Tecnico123!')
for p in /api/familias/lista-espera /api/expedientes/EXP-2026-0001 \
         "/api/tecnico/expedientes/EXP-2026-0001/familias-compatibles?orden=espera"; do
  curl -s -o /dev/null "$APP$p" -H "Authorization: Bearer $T"
done

"$JMETER_HOME/bin/jmeter.bat" -n -t "$RAIZ/scripts/qa/carga-senniaf.jmx" \
  -Jhost=localhost -Jpuerto="$QA_PUERTO" -Jusuarios="$USUARIOS" -Jsubida="$SUBIDA" -Jvueltas="$VUELTAS" \
  -l "$RESULTADOS" -e -o "$SALIDA/tablero" -j "$QA_TMP/jmeter.log" < /dev/null

[ -f "$SALIDA/tablero/index.html" ] || { echo "JMeter fallo; ver $QA_TMP/jmeter.log"; exit 1; }
FALLOS=$(awk -F, 'NR>1 && $8!="true"' "$RESULTADOS" | wc -l)
echo "Peticiones: $(( $(wc -l < "$RESULTADOS") - 1 )), fallidas: $FALLOS"

echo "Usuarios: $USUARIOS, subida: ${SUBIDA}s, vueltas: $VUELTAS"
echo "Tablero: $SALIDA/tablero/index.html"
