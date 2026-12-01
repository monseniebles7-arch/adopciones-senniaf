# Arranca la aplicacion para pruebas de QA en una base H2 EN MEMORIA (nunca la
# de la nube), con los datos ficticios de la demo. Se usa con "source".
#   source scripts/qa/app-local.sh; arrancar_app; ...; detener_app
# Puerto: QA_PUERTO (8099 por defecto).
RAIZ=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
QA_PUERTO=${QA_PUERTO:-8099}
APP="http://localhost:$QA_PUERTO"
JAR=$(ls "$RAIZ"/target/adopciones-senniaf-*.jar 2>/dev/null | head -1)

arrancar_app(){
  [ -n "$JAR" ] || { echo "Falta el jar: corre 'mvn -DskipTests package'"; return 1; }
  QA_TMP=$(mktemp -d)
  # Se quitan las variables de la nube para no tocar Neon por accidente.
  ( unset DB_URL DB_USUARIO DB_CLAVE JWT_SECRETO DOCUMENTOS_CLAVE
    exec java -jar "$JAR" --server.port=$QA_PUERTO \
      "--spring.datasource.url=jdbc:h2:mem:qa;DB_CLOSE_DELAY=-1" \
      --app.documentos.ruta="$QA_TMP/documentos" ${QA_ARGS:-} ) > "$QA_TMP/app.log" 2>&1 &
  QA_PID=$!
  for _ in $(seq 1 90); do
    curl -s -o /dev/null "$APP/" && break; sleep 2
  done
  curl -s -o /dev/null "$APP/" || { echo "La app no arranco; ver $QA_TMP/app.log"; return 1; }
  grep -q "jdbc:h2:mem:qa" "$QA_TMP/app.log" 2>/dev/null || true
  B=$APP bash "$RAIZ/scripts/demo/cargar-demo.sh" > "$QA_TMP/demo.log" 2>&1 \
    || { echo "Fallo la carga de la demo; ver $QA_TMP/demo.log"; return 1; }
  echo "App de QA lista en $APP (H2 en memoria, log en $QA_TMP/app.log)"
}

detener_app(){
  [ -n "${QA_PID:-}" ] && kill "$QA_PID" 2>/dev/null
  # En Windows, kill no siempre alcanza al java: se cierra por el puerto.
  powershell -NoProfile -Command "Get-NetTCPConnection -LocalPort $QA_PUERTO -State Listen -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id \$_.OwningProcess -Force }" 2>/dev/null
  return 0
}

token(){ curl -s -X POST "$APP/api/auth/login" -H "Content-Type: application/json" \
  -d "{\"username\":\"$1\",\"password\":\"$2\"}" | grep -o '"token":"[^"]*"' | cut -d'"' -f4; }
