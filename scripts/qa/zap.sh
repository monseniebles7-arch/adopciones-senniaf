#!/bin/bash
# Escaneo OWASP ZAP (pasivo + activo) contra la app con H2 en memoria y los
# datos ficticios de la demo. Recorre las paginas publicas y la API con un
# token de cada rol, para que ZAP ataque tambien las rutas protegidas.
#   bash scripts/qa/zap.sh
# Requiere ZAP 2.17 en ZAP_HOME (por defecto ~/tools/ZAP_2.17.1) y el jar
# (mvn -DskipTests package). Deja el reporte en docs/qa/zap/.
set -u
source "$(dirname "$0")/app-local.sh"
ZAP_HOME=${ZAP_HOME:-"$HOME/tools/ZAP_2.17.1"}
ZAP_PUERTO=${ZAP_PUERTO:-8090}
Z="http://127.0.0.1:$ZAP_PUERTO"
SALIDA="$RAIZ/docs/qa/zap"
MAX_MIN=${ZAP_MAX_MIN:-40}
mkdir -p "$SALIDA"

zap(){ curl -s "$Z/JSON/$1"; }
esperar(){ # ruta-de-estado  etiqueta
  local p=0
  while [ "$p" != "100" ]; do sleep 10; p=$(zap "$1" | grep -o '"status":"[0-9]*"' | grep -o '[0-9]*'); echo "  $2: ${p:-?} %"; done; }
terminar(){ curl -s "$Z/JSON/core/action/shutdown/" >/dev/null 2>&1; detener_app; }
trap terminar EXIT

arrancar_app || exit 1

ZAP_DIR=$(mktemp -d)
java -Xmx2g -jar "$ZAP_HOME"/zap-*.jar -daemon -host 127.0.0.1 -port "$ZAP_PUERTO" \
  -dir "$ZAP_DIR" -config api.disablekey=true > "$ZAP_DIR/zap.log" 2>&1 &
for _ in $(seq 1 90); do zap core/view/version/ | grep -q version && break; sleep 2; done
echo "ZAP $(zap core/view/version/ | grep -o '[0-9.]*') listo"

# 1) Trafico real a traves del proxy de ZAP, con un token por rol.
TEC=$(token tecnico1 'Tecnico123!'); JUEZ=$(token juez1 'Juez123!')
ADM=$(token admin 'Admin123!'); FAM=$(token familia.demo@senniaf.test FamiliaDemo2026)
px(){ curl -s -o /dev/null -x "$Z" "$@"; }
for p in / /index.html /login.html /familia_registro.html /bienvenida.html /mi_proceso.html \
         /expedientes.html /expediente_detalle.html /familias.html /familia_detalle.html \
         /lista_espera.html /registro_menor.html /auditoria.html /crear-usuario.html \
         /cierres_automaticos.html /api/solicitudes/familias/token; do px "$APP$p"; done
px -X POST "$APP/api/auth/login" -H "Content-Type: application/json" -d '{"username":"tecnico1","password":"Tecnico123!"}'
for p in /api/me /api/expedientes /api/expedientes/EXP-2026-0001 /api/expedientes/EXP-2026-0001/historial \
         /api/expedientes/EXP-2026-0001/historial-juridico /api/expedientes/EXP-2026-0001/documentos \
         /api/familias /api/familias/FAM-2026-0001 /api/familias/FAM-2026-0001/historial \
         /api/familias/FAM-2026-0001/dictamen /api/familias/lista-espera \
         "/api/tecnico/expedientes/EXP-2026-0001/familias-compatibles?orden=espera" \
         /api/tecnico/expedientes/EXP-2026-0001/busquedas \
         /api/tecnico/expedientes/EXP-2026-0001/familias-compatibles/FAM-2026-0001 \
         /api/tecnico/expedientes/cierres-automaticos; do px "$APP$p" -H "Authorization: Bearer $TEC"; done
px "$APP/api/expedientes/EXP-2026-0001/historial-juridico" -H "Authorization: Bearer $JUEZ"
px "$APP/api/admin/auditoria" -H "Authorization: Bearer $ADM"
px "$APP/api/admin/usuarios" -H "Authorization: Bearer $ADM"
px "$APP/api/familia/mi-proceso" -H "Authorization: Bearer $FAM"

# 2) Spider sobre lo publico y escaneo pasivo.
zap "spider/action/scan/?url=$APP/&recurse=true" >/dev/null; esperar "spider/view/status/?scanId=0" spider
while [ "$(zap pscan/view/recordsToScan/ | grep -o '[0-9]*')" != "0" ]; do sleep 3; done

# 3) Escaneo activo (ataques) sobre todo lo registrado, con tiempo maximo.
# Las paginas .html son estaticas: el servidor ignora sus parametros. El spider
# las llena con los ~40 campos del formulario y el escaneo se atasca atacandolas
# sin probar nada real, asi que se excluyen (la API y las paginas sin parametros
# si se atacan).
curl -s -G "$Z/JSON/ascan/action/excludeFromScan/" --data-urlencode 'regex=.*\.html\?.*' >/dev/null
curl -s "$Z/JSON/ascan/view/excludedFromScan/"; echo
zap "ascan/action/setOptionThreadPerHost/?Integer=4" >/dev/null
zap "ascan/action/setOptionMaxScanDurationInMins/?Integer=$MAX_MIN" >/dev/null
INICIO=$(date +%s)
zap "ascan/action/scan/?url=$APP/&recurse=true&inScopeOnly=false" >/dev/null
esperar "ascan/view/status/?scanId=0" "escaneo activo"
MINUTOS=$(( ($(date +%s) - INICIO) / 60 ))
# ZAP marca 100 % tambien cuando lo corta el tiempo maximo: se avisa aparte.
if [ "$MINUTOS" -ge "$MAX_MIN" ]; then
  echo "AVISO: el escaneo activo se corto por el tiempo maximo ($MAX_MIN min); no corrieron todas las reglas."
else
  echo "Escaneo activo completo en $MINUTOS min."
fi
zap "ascan/view/scanProgress/?scanId=0" > "$SALIDA/progreso-escaneo-activo.json"

# 4) Reportes.
curl -s "$Z/OTHER/core/other/htmlreport/" > "$SALIDA/reporte-zap.html"
curl -s "$Z/OTHER/core/other/jsonreport/" > "$SALIDA/reporte-zap.json"
echo "Peticiones enviadas: $(zap core/view/numberOfMessages/?baseurl=$APP | grep -o '[0-9]*')"
zap "alert/view/alertsSummary/?baseurl=$APP"; echo
echo "Reportes en $SALIDA"
