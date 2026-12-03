# Funciones compartidas por cargar-demo.sh y cargar-mas-datos.sh (se usa con "source").
# Las variables ${PROV:-...} etc. permiten variar un dato sin repetir el cuerpo.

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
  req POST /api/tecnico/expedientes "$TEC" "{\"nombres\":\"$1\",\"apellidos\":\"$2\",\"sexo\":\"$3\",\"fecha_nacimiento\":\"$4\",\"tipo_documento\":\"certificado_nacimiento\",\"numero_documento\":\"$5\",\"provincia_nacimiento\":\"${PROV:-Panamá}\",\"distrito_nacimiento\":\"${DIST:-Panamá}\",\"fecha_ingreso\":\"$8\",\"modalidad_acogida\":\"${ACOGIDA:-centro_acogimiento}\",\"autoridad_remitente\":\"${AUTORIDAD:-juzgado_ninez}\",\"motivo_ingreso\":\"${MOTIVO:-negligencia}\",\"hermanos\":\"$6\"$cant,\"necesidades_especiales\":\"no\",\"declaracion_autorizacion\":true,\"declaracion_trazabilidad\":true}"; }

familia_json(){ # nombres apellidos documento min max sexo hermanos ocupacion distrito (sin cerrar la llave)
  echo "{\"nombres\":\"$1\",\"apellidos\":\"$2\",\"tipo_documento\":\"cedula\",\"numero_documento\":\"$3\",\"fecha_nacimiento\":\"${NACIO:-1984-05-12}\",\"ocupacion\":\"$8\",\"telefono\":\"6000-0000\",\"tiene_segundo\":\"no\",\"estado_civil\":\"${CIVIL:-casado}\",\"provincia_residencia\":\"${PROV:-Panamá}\",\"distrito_residencia\":\"$9\",\"direccion\":\"Dirección ficticia de demostración\",\"tipo_vivienda\":\"${VIVIENDA:-propia}\",\"habitaciones\":3,\"personas_hogar\":2,\"tiene_hijos\":\"no\",\"ingreso_rango\":\"1501_2500\",\"fuente_ingreso\":\"empleo_formal\",\"modalidad_solicitada\":\"${MODALIDAD:-adopcion}\",\"edad_minima\":$4,\"edad_maxima\":$5,\"sexo_preferencia\":\"$6\",\"acepta_hermanos\":\"$7\",\"acepta_necesidades\":\"no\",\"motivacion\":\"Queremos dar un hogar estable y amoroso a un niño o niña.\",\"declaracion_veracidad\":true,\"declaracion_requisitos\":true,\"declaracion_trazabilidad\":true"; }

idonea(){ local r n; r=$(req POST /api/tecnico/familias "$TEC" "$(familia_json "$@")}"); n=$(echo "$r" | campo numeroSolicitud)
  echo "Familia $1 $2 -> ${n:-ERROR $(echo "$r" | head -c 300)}"; [ -z "$n" ] && return
  req PATCH "/api/tecnico/familias/$n/estado" "$TEC" '{"estado":"EN_EVALUACION"}' >/dev/null
  req POST "/api/tecnico/familias/$n/dictamen" "$TEC" '{"resultado":"IDONEA","observacion":"Evaluación psicosocial y socioeconómica completa del hogar. Datos ficticios de demostración."}' | tail -1 | sed 's/^/  dictamen idonea: HTTP /'; echo; }
