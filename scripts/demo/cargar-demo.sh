#!/bin/bash
# Carga los datos FICTICIOS de la demo (caso de Emilia) por la API, como lo
# haria una persona desde las pantallas: todo queda en auditoria e historial.
#
# Uso (Git Bash, con la aplicacion ya corriendo):
#   bash scripts/demo/cargar-demo.sh                        # http://localhost:8080
#   B=http://localhost:8081 bash scripts/demo/cargar-demo.sh
#
# Usar una sola vez por base: los documentos ficticios no se pueden repetir.
# Ver PROGRESS.md para lo que crea.
set -u
B=${B:-http://localhost:8080}
D=$(cd "$(dirname "$0")" && pwd)
TMP=$(mktemp)
trap 'rm -f "$TMP"' EXIT

login(){ curl -s -X POST "$B/api/auth/login" -H "Content-Type: application/json" -d "{\"username\":\"$1\",\"password\":\"$2\"}" | grep -o '"token":"[^"]*"' | cut -d'"' -f4; }
TEC=$(login tecnico1 'Tecnico123!'); JUEZ=$(login juez1 'Juez123!')
[ -z "$TEC" ] && { echo "No se pudo iniciar sesion en $B. ¿Esta corriendo la aplicacion?"; exit 1; }

# El cuerpo va por archivo: en Windows, -d "..." dana las tildes.
req(){ # metodo ruta token json
  printf "%s" "$4" > "$TMP"
  curl -s -w '\n%{http_code}' -X "$1" "$B$2" ${3:+-H "Authorization: Bearer $3"} \
       -H "Content-Type: application/json; charset=utf-8" --data-binary @"$TMP"; }
campo(){ grep -o "\"$1\":\"[^\"]*\"" | head -1 | cut -d'"' -f4; }

menor(){ # nombres apellidos sexo nacimiento documento hermanos cantidad ingreso
  local cant=""; [ "$6" = si ] && cant=",\"hermanos_cantidad\":$7"
  req POST /api/tecnico/expedientes "$TEC" "{\"nombres\":\"$1\",\"apellidos\":\"$2\",\"sexo\":\"$3\",\"fecha_nacimiento\":\"$4\",\"tipo_documento\":\"certificado_nacimiento\",\"numero_documento\":\"$5\",\"provincia_nacimiento\":\"Panamá\",\"distrito_nacimiento\":\"Panamá\",\"fecha_ingreso\":\"$8\",\"modalidad_acogida\":\"centro_acogimiento\",\"autoridad_remitente\":\"juzgado_ninez\",\"motivo_ingreso\":\"negligencia\",\"hermanos\":\"$6\"$cant,\"necesidades_especiales\":\"no\",\"declaracion_autorizacion\":true,\"declaracion_trazabilidad\":true}"; }

familia_json(){ # nombres apellidos documento min max sexo hermanos ocupacion distrito (sin cerrar la llave)
  echo "{\"nombres\":\"$1\",\"apellidos\":\"$2\",\"tipo_documento\":\"cedula\",\"numero_documento\":\"$3\",\"fecha_nacimiento\":\"1984-05-12\",\"ocupacion\":\"$8\",\"telefono\":\"6000-0000\",\"tiene_segundo\":\"no\",\"estado_civil\":\"casado\",\"provincia_residencia\":\"Panamá\",\"distrito_residencia\":\"$9\",\"direccion\":\"Dirección ficticia de demostración\",\"tipo_vivienda\":\"propia\",\"habitaciones\":3,\"personas_hogar\":2,\"tiene_hijos\":\"no\",\"ingreso_rango\":\"1000_2000\",\"fuente_ingreso\":\"empleo\",\"modalidad_solicitada\":\"adopcion\",\"edad_minima\":$4,\"edad_maxima\":$5,\"sexo_preferencia\":\"$6\",\"acepta_hermanos\":\"$7\",\"acepta_necesidades\":\"no\",\"motivacion\":\"Queremos dar un hogar estable y amoroso a un niño o niña.\",\"declaracion_veracidad\":true,\"declaracion_requisitos\":true,\"declaracion_trazabilidad\":true"; }

idonea(){ local r n; r=$(req POST /api/tecnico/familias "$TEC" "$(familia_json "$@")}"); n=$(echo "$r" | campo numeroSolicitud)
  echo "Familia $1 $2 -> ${n:-ERROR $(echo "$r" | head -c 300)}"; [ -z "$n" ] && return
  req PATCH "/api/tecnico/familias/$n/estado" "$TEC" '{"estado":"EN_EVALUACION"}' >/dev/null
  req POST "/api/tecnico/familias/$n/dictamen" "$TEC" '{"resultado":"IDONEA","observacion":"Evaluación psicosocial y socioeconómica completa del hogar. Datos ficticios de demostración."}' | tail -1 | sed 's/^/  dictamen idonea: HTTP /'; echo; }

# 1) Emilia: 7 anos, con un hermano, llega a Declarado adoptable con resolucion
r=$(menor Emilia "Ruiz Demo" F 2019-03-14 8-900-1001 si 1 2025-08-04); EMILIA=$(echo "$r" | campo numeroExpediente)
echo "Emilia -> ${EMILIA:-ERROR $(echo "$r" | head -c 300)}"; [ -z "$EMILIA" ] && exit 1
req PATCH "/api/juez/expedientes/$EMILIA/estado-juridico" "$JUEZ" '{"etapa":"EN_PROCESO_JUDICIAL","observacion":"Audiencia ante el Juzgado de Niñez y Adolescencia. Caso ficticio de demostración."}' | tail -1 | sed 's/^/  en proceso judicial: HTTP /'; echo
(cd "$D" && curl -s -o /dev/null -w '  declarado adoptable: HTTP %{http_code}\n' -X POST "$B/api/juez/expedientes/$EMILIA/declaracion-adoptabilidad" \
  -H "Authorization: Bearer $JUEZ" -F "archivo=@resolucion.pdf;type=application/pdf" -F "observacion=<obs.txt" \
  -F "resolucion_numero=RES-0457-2026" -F "resolucion_fecha=2026-11-24" -F "resolucion_juzgado=<juzgado.txt")

# 2) Mateo: 4 anos, sigue En proteccion (la busqueda debe responder 409)
r=$(menor Mateo "Castro Demo" M 2022-06-02 8-900-1002 no 0 2026-02-10); echo "Mateo -> $(echo "$r" | campo numeroExpediente)"

# 3) Familias idoneas: dos coinciden con Emilia y dos quedan fuera por los filtros
idonea Laura "Rodríguez Demo" 8-900-2001 5 9 F si Enfermera "San Miguelito"
idonea Carlos "González Demo" 8-900-2002 3 10 indistinto si Docente Panamá
idonea Ana "Castillo Demo" 8-900-2003 4 8 indistinto no Contadora Arraiján
idonea Jorge "Herrera Demo" 8-900-2004 6 10 M si Ingeniero "La Chorrera"

# 4) Familia que se registra sola desde la pagina de inicio (con acceso a Mi proceso)
FT=$(curl -s "$B/api/solicitudes/familias/token" | campo token); sleep 4
P=$(familia_json Sofía "Méndez Demo" 8-900-2005 3 9 indistinto si Abogada Panamá)
r=$(req POST /api/solicitudes/familias "" "$P,\"correo\":\"familia.demo@senniaf.test\",\"clave\":\"FamiliaDemo2026\",\"clave_confirmacion\":\"FamiliaDemo2026\",\"website\":\"\",\"form_token\":\"$FT\"}")
echo "Autorregistro Sofia -> $(echo "$r" | tr '\n' ' ' | head -c 200)"
