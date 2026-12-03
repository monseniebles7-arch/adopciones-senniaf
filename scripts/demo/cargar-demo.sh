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

. "$D/comun.sh"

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
PROV="Panamá Oeste" idonea Ana "Castillo Demo" 8-900-2003 4 8 indistinto no Contadora Arraiján
PROV="Panamá Oeste" idonea Jorge "Herrera Demo" 8-900-2004 6 10 M si Ingeniero "La Chorrera"

# 4) Familia que se registra sola desde la pagina de inicio (con acceso a Mi proceso)
FT=$(curl -s "$B/api/solicitudes/familias/token" | campo token); sleep 4
P=$(familia_json Sofía "Méndez Demo" 8-900-2005 3 9 indistinto si Abogada Panamá)
r=$(req POST /api/solicitudes/familias "" "$P,\"correo\":\"familia.demo@senniaf.test\",\"clave\":\"FamiliaDemo2026\",\"clave_confirmacion\":\"FamiliaDemo2026\",\"website\":\"\",\"form_token\":\"$FT\"}")
echo "Autorregistro Sofia -> $(echo "$r" | tr '\n' ' ' | head -c 200)"
