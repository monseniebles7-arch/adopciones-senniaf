#!/bin/bash
# Agrega datos FICTICIOS de relleno para que los listados no se vean vacios.
# Se corre DESPUES de cargar-demo.sh, una sola vez por base.
#
#   B=http://localhost:8081 bash scripts/demo/cargar-mas-datos.sh
#
# A proposito NO crea familias idoneas: la busqueda de Emilia cuenta todas las
# de la lista de espera y tiene que seguir dando "2 de 4" (guion y presentacion).
set -u
B=${B:-http://localhost:8080}
D=$(cd "$(dirname "$0")" && pwd)
TMP=$(mktemp)
trap 'rm -f "$TMP"' EXIT
. "$D/comun.sh"

# Si ya se corrio en esta base, no repite nada.
curl -s -G "$B/api/expedientes" --data-urlencode "q=8-900-1003" -H "Authorization: Bearer $TEC" | grep -q '8-900-1003\|Valentina' \
  && { echo "Estos datos ya estan cargados en $B."; exit 0; }

codigo(){ tail -1 | sed "s/^/  $1: HTTP /"; echo; }
numero(){ echo "$2 -> ${1:-ERROR}"; }

etapa(){ # expediente etapa observacion
  req PATCH "/api/juez/expedientes/$1/estado-juridico" "$JUEZ" "{\"etapa\":\"$2\",\"observacion\":\"$3 Caso ficticio de demostración.\"}" | codigo "$2"; }
revision(){ req PATCH "/api/tecnico/expedientes/$1/estado" "$TEC" '{"estado":"EN_REVISION"}' | codigo "en revision"; }

# ---------------------------------------------------------------- menores
N=$(PROV="Colón" DIST="Colón" MOTIVO=orfandad menor Valentina "Ortega Demo" F 2016-09-21 8-900-1003 si 2 2025-03-11 | campo numeroExpediente); numero "$N" Valentina
etapa "$N" EN_PROCESO_JUDICIAL "Audiencia programada en el juzgado."; revision "$N"
N=$(PROV="Chiriquí" DIST="David" ACOGIDA=familia_acogida MOTIVO=abandono menor Diego "Batista Demo" M 2020-01-30 8-900-1004 no 0 2025-11-18 | campo numeroExpediente); numero "$N" Diego
revision "$N"
N=$(PROV="Veraguas" DIST="Santiago" ACOGIDA=familiar menor Camila "Pinzón Demo" F 2013-07-08 8-900-1005 no 0 2026-05-06 | campo numeroExpediente); numero "$N" Camila
N=$(PROV="Coclé" DIST="Penonomé" ACOGIDA=hospital MOTIVO=entrega_voluntaria AUTORIDAD=mides menor Samuel "Quintero Demo" M 2026-04-17 8-900-1006 no 0 2026-06-22 | campo numeroExpediente); numero "$N" Samuel
etapa "$N" EN_PROCESO_JUDICIAL "El juzgado admitió la solicitud de adoptabilidad."
N=$(PROV="Herrera" DIST="Chitré" ACOGIDA=familiar AUTORIDAD=ministerio_publico menor Lucía "Morales Demo" F 2018-12-03 8-900-1007 si 1 2025-06-30 | campo numeroExpediente); numero "$N" Lucia
etapa "$N" EN_PROCESO_JUDICIAL "Evaluación del entorno familiar ordenada por el juzgado."
etapa "$N" REINTEGRADO "El juzgado ordenó la reintegración con su abuela materna, con seguimiento."

# --------------------------------------------------------------- familias
familia(){ req POST /api/tecnico/familias "$TEC" "$(familia_json "$@")}" | campo numeroSolicitud; }
evaluar(){ req PATCH "/api/tecnico/familias/$1/estado" "$TEC" '{"estado":"EN_EVALUACION"}' | codigo "en evaluacion"; }

N=$(PROV="Coclé" NACIO=1988-02-19 CIVIL=union_de_hecho familia Roberto "Aguilar Demo" 8-900-2006 2 6 indistinto no Contador Penonomé); numero "$N" Roberto
evaluar "$N"
N=$(PROV="Chiriquí" NACIO=1979-10-04 CIVIL=soltero VIVIENDA=alquilada familia Patricia "Vega Demo" 8-900-2007 8 14 F si Farmacéutica David); numero "$N" Patricia
evaluar "$N"
N=$(MODALIDAD=acogimiento_familiar NACIO=1975-06-27 familia Elena "Samudio Demo" 8-900-2008 0 12 indistinto si Docente "San Miguelito"); numero "$N" Elena
evaluar "$N"
N=$(PROV="Colón" MODALIDAD=acogimiento_familiar NACIO=1982-01-15 CIVIL=divorciado familia Marcos "Delgado Demo" 8-900-2009 5 15 M si Electricista Colón); numero "$N" Marcos
N=$(PROV="Los Santos" NACIO=1990-08-09 familia Daniela "Barría Demo" 8-900-2010 0 4 indistinto no Arquitecta "Las Tablas"); numero "$N" Daniela
N=$(PROV="Panamá Oeste" NACIO=1968-03-22 VIVIENDA=alquilada familia Tomás "Rivas Demo" 8-900-2011 1 5 M no Comerciante Arraiján); numero "$N" Tomas
evaluar "$N"
req POST "/api/tecnico/familias/$N/dictamen" "$TEC" '{"resultado":"NO_IDONEA","observacion":"El hogar no completó la evaluación socioeconómica en el plazo. Puede solicitarla de nuevo. Datos ficticios de demostración."}' | codigo "dictamen no idonea"
