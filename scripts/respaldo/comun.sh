# Variables comunes de los scripts de respaldo. Se usa con "source".
# Lee la conexion de las mismas variables de entorno que la aplicacion:
#   DB_URL=jdbc:postgresql://<servidor>/<base>?sslmode=require
#   DB_USUARIO, DB_CLAVE
set -euo pipefail
: "${DB_URL:?Define DB_URL (la misma de IntelliJ)}"
: "${DB_USUARIO:?Define DB_USUARIO}"
: "${DB_CLAVE:?Define DB_CLAVE}"

# Herramientas de PostgreSQL 17 (deben ser de la misma version que Neon o mas nuevas).
PG_BIN=${PG_BIN:-"/c/Program Files/PostgreSQL/17/bin"}
[ -x "$PG_BIN/pg_dump.exe" ] || [ -x "$PG_BIN/pg_dump" ] || { echo "No encuentro pg_dump en $PG_BIN (define PG_BIN)"; exit 1; }

sin_prefijo=${DB_URL#jdbc:postgresql://}
PGHOST=${sin_prefijo%%/*}; PGHOST=${PGHOST%%:*}
resto=${sin_prefijo#*/}
BASE=${resto%%\?*}
export PGHOST PGUSER="$DB_USUARIO" PGPASSWORD="$DB_CLAVE" PGSSLMODE=require

RAIZ=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
CARPETA="$RAIZ/data/respaldos"   # data/ esta en .gitignore: los respaldos nunca se suben
mkdir -p "$CARPETA"

# Cuenta las filas de cada tabla de una base: "tabla filas", ordenado.
# Falla si alguna tabla no se puede contar (asi una prueba nunca pasa por error).
contar_filas(){
  local base=$1 t n tablas
  tablas=$("$PG_BIN/psql" -d "$base" -At -v ON_ERROR_STOP=1 -c "select tablename from pg_tables where schemaname='public' order by 1" | tr -d '\r')
  [ -n "$tablas" ] || { echo "La base $base no tiene tablas" >&2; return 1; }
  for t in $tablas; do
    n=$("$PG_BIN/psql" -d "$base" -At -v ON_ERROR_STOP=1 -c "select count(*) from public.\"$t\"" | tr -d '\r')
    [[ "$n" =~ ^[0-9]+$ ]] || { echo "No se pudo contar la tabla $t en $base" >&2; return 1; }
    echo "$t $n"
  done
}
