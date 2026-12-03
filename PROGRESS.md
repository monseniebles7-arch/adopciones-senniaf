# Progreso · SENNIAF

Última actualización: 2026-12-02 (Hernán). Plan del proyecto: 10 sprints. **El Sprint 10 es el último.**

## Dónde quedó todo

- Sprint 10 en `main` (PR #1 a #9 fusionados), GitHub Actions en verde: **139 pruebas**, cobertura
  de líneas 85.4 %.
- Sprint 10 hecho en código: HU-08.2 a HU-08.5, registro y panel de familias (*Mi proceso*),
  PostgreSQL por variables de entorno, secretos fuera del código y consola H2 cerrada.

## Base de datos en la nube (Neon) · hecho el 2026-12-01

- Proyecto **"Senniaf"** en Neon: PostgreSQL 17, región AWS US East 1 (N. Virginia), base
  `neondb`, usuario `neondb_owner`, **conexión directa** (sin `-pooler`).
- En IntelliJ hay dos configuraciones:
  - **AdopcionesApplication**: base local H2 (`data/adopcionesdb`).
  - **AdopcionesApplication (nube)**: Neon, con las 5 variables (`DB_URL`, `DB_USUARIO`,
    `DB_CLAVE`, `JWT_SECRETO`, `DOCUMENTOS_CLAVE`).
- Los valores se reparten por el chat privado del equipo, **nunca por GitHub**. Todos deben
  tener **la misma** `DOCUMENTOS_CLAVE`.
- Comprobado: arranca, crea tablas y usuarios, entran los 4 roles, consola H2 responde 401.
- Neon "duerme" la base tras unos minutos sin uso: la primera petición tarda ~1 s más.
- **Textos largos (2026-12-01):** en el ensayo, la lista de espera tardaba 12 s y la búsqueda 14 s
  contra Neon. Causa: 9 campos `@Lob` guardados como *large objects* (`oid`). Ahora son `text`;
  `MigracionTextoLargo` convierte la base al arrancar. Probado en una copia de Neon: 53 de 53
  textos idénticos y búsqueda en 0.58 s. **Aplicada en Neon el 2026-12-01 (PR #4)**, con respaldo
  previo `data/respaldos/senniaf-20261201-2120.dump`: 53 de 53 textos idénticos, 0 columnas `oid`.
  **Desde entonces, todos deben hacer Pull antes de conectarse a Neon: el código anterior ya no
  lee esas columnas.**

### Puerto 8080 ocupado

En la computadora de Hernán el 8080 lo ocupa el servicio de Windows **Apache Tomcat 9**
(de otra materia). Solución: agregar `SERVER_PORT=8081` en las variables de entorno de la
configuración y abrir `http://localhost:8081`.

## Datos de la demo en Neon (todos ficticios)

Cargados con `scripts/demo/cargar-demo.sh` el 2026-12-01 y `scripts/demo/cargar-mas-datos.sh` el
2026-12-02 (respaldo previo: `data/respaldos/senniaf-20261202-1942.dump`).

| Dato | Detalle |
|---|---|
| EXP-2026-0001 **Emilia Ruiz Demo** | 7 años, niña, 1 hermano. *Declarado adoptable* con resolución RES-0457-2026 y su PDF |
| EXP-2026-0002 **Mateo Castro Demo** | 4 años, *En protección*: la búsqueda responde 409 |
| FAM-2026-0001 Laura Rodríguez Demo | Idónea · 5-9 años, niña, acepta hermanos → coincide con Emilia |
| FAM-2026-0002 Carlos González Demo | Idónea · 3-10, indistinto, acepta hermanos → coincide |
| FAM-2026-0003 Ana Castillo Demo | Idónea · 4-8, **no acepta hermanos** → descartada |
| FAM-2026-0004 Jorge Herrera Demo | Idónea · 6-10, **prefiere niño** → descartada |
| FAM-2026-0005 Sofía Méndez Demo | Autorregistro desde el inicio, asignada a `tecnico1`. Acceso: `familia.demo@senniaf.test` / `FamiliaDemo2026` |
| EXP-2026-0003 a 0007 (relleno) | Valentina y Samuel *En proceso judicial*; Diego y Camila *En protección*; Lucía *Reintegrada*, que se cierra sola el 2026-12-09 |
| FAM-2026-0006 a 0011 (relleno) | Roberto, Patricia y Elena *En evaluación*; Marcos y Daniela *Registradas*; Tomás *No idónea* |

- **El relleno no tiene familias idóneas a propósito**: la búsqueda cuenta toda la lista de espera y
  Emilia tiene que seguir dando "2 de 4" (guion y presentación). No emitir dictámenes antes de la demo.
- Emilia ya tiene varias búsquedas registradas, de los ensayos. Sirven para mostrar
  *Búsquedas anteriores* (HU-08.4).
- El PDF de la resolución está cifrado en `data/documentos` **de la computadora de Hernán**,
  no en Neon. Desde otra computadora se ve el expediente, pero el PDF no se descarga.
  → La demo se hace desde la computadora de Hernán.

**Guion paso a paso (3:30; corta 2:55): [`docs/GUION_DEMO.md`](docs/GUION_DEMO.md)** y [PDF para el celular](docs/GUION_DEMO.pdf) (lámina 4): una página por paso, con fotos marcadas, dónde dejar cada pestaña y qué tocar. Los 17 pasos se recorrieron solo con el ratón en 1366, 1536 y 1920 px, sin fallas. Familia (Sofía, *Mi
proceso*) → Juez (historial jurídico de Emilia) → Técnico (buscar familias, *Ver ficha* de Laura) →
Admin (auditoría). El PDF de la resolución está en blanco: no abrirlo.

## Pendiente

| Qué | Estado | Quién |
|---|---|---|
| Ensayo de la demo en las pantallas | Guion repetido clic por clic el 2026-12-02 contra Neon, sin fallas (base dormida: la 1.ª petición tarda 2.5 s; al reiniciar la app las sesiones siguen). Antes, el 2026-12-01: Familia, Juez (historial y PDF), Técnico (búsqueda: Laura y Carlos; Ana y Jorge descartadas; ficha de Laura) y Admin (auditoría). Falta que lo ensaye el equipo con `docs/GUION_DEMO.md` | Equipo |
| Pruebas **E2E** | No están en el repo (prometidas en el Sprint 9). La presentación las declara como no hechas (láminas 12 y 17) | |
| Presentación | `Sprint10_SENNIAF_actualizada.pptx`, en la carpeta de fuera del repo: cifras, Neon, ZAP, JMeter, SonarCloud, riesgos y capturas al día. Falta que Tiphany la revise y la adopte | Tiphany |
| Factura Sprint 10 | **Cambio pedido por Hernán el 2026-12-02: ₦50,000**, con números redondos como pidió la profesora. Nómina ₦12,000 (las mismas 62 h), operación ₦9,500, cierre técnico a precio fijo ₦17,000 y ganancia ₦11,500. Acumulado ₦706,380. Reemplaza a ₦33,930. Falta que el equipo apruebe los precios fijos, presentarla y ver cuánto acepta la profesora | Equipo |
| CSP y fuentes propias (los 2 medios de ZAP) | Recomendado para después de la entrega | |
| Sesión en el servidor | Probado el 2026-12-02: 4 roles en 4 pestañas no se mezclan y cada uno ve solo lo suyo. Límite conocido: *Cerrar sesión* borra el token de la pestaña, pero el servidor lo acepta hasta que vence (60 min). Para después de la entrega | |

### Hecho el 2026-12-02 (revisión visual)

- El historial mostraba la etiqueta `BUSQUEDA_FAMILIAS` en clave y encimada con el texto. Ya dice
  *Búsqueda*, con su color, y la auditoría permite filtrarla.
- También: estados y roles en clave, filtros recortados en Familias, campo de la resolución sin
  estilo, fechas más altas que los demás campos y dos ojos en la contraseña (Edge).

### Hecho el 2026-12-01 (detalle en `docs/qa/RESULTADOS.md`)

- **Respaldo probado de Neon:** `scripts/respaldo/`. 11 de 11 tablas y 39 de 39 filas
  restauradas iguales. Los respaldos quedan en `data/respaldos/` (no se suben).
- **OWASP ZAP 2.17.1:** `scripts/qa/zap.sh`. 0 altos, 2 medios (CSP y SRI), 0 bajos, escaneo
  activo completo. Por el escaneo se agregó `method="post"` a los formularios con contraseña.
- **JMeter 5.6.3:** `scripts/qa/jmeter.sh`. 20 usuarios × 25 vueltas = 2,500 peticiones,
  0 errores, 212 req/s, p95 83 ms.
- **SonarCloud (`main`, 2026-12-01):** confiabilidad, seguridad y mantenibilidad **A**; 0 bugs,
  0 vulnerabilidades, 0 *code smells*, 0 *security hotspots*, cobertura de líneas 85.4 %. Se
  corrigieron los hallazgos reales (PR #3) y se marcaron 4 como *Accept* con su razón
  (`docs/qa/SONARCLOUD.md`, sección 7).
- ZAP y JMeter están en `~/tools` de la computadora de Hernán (descargas oficiales,
  verificadas con su checksum).

### Facturas: presentado y aceptado

La profesora actúa como cliente y **paga solo lo que acepta**. El acumulado suma lo aceptado, no lo
presentado.

| Sprint | Presentado | Aceptado | Acumulado |
|---|---|---|---|
| 0 a 6 | Sin monto en sus láminas | ₦570,000 | ₦570,000 |
| 7 | ₦50,385 | ₦18,000 | ₦588,000 |
| 8 | ₦48,360 | ₦48,360 | ₦636,360 |
| 9 | ₦20,020 | ₦20,020 | ₦656,380 |
| 10 | ₦50,000 | Por aceptar | ₦706,380 si se acepta completo |

- Lo aceptado sale de la lámina 15 del Sprint 10. Falta cotejarlo con el registro del equipo.
- La lámina del Sprint 9 decía ₦656,022: ₦358 menos. La diferencia viene de los Sprints 0 a 7, porque
  los Sprints 8 y 9 coinciden.
- Si aceptan menos de ₦50,000 se actualizan las láminas 2, 12, 13, 14, 15 y 18. Con menos de ₦38,500
  el Sprint 10 queda en pérdida.
- El cierre técnico (₦17,000) es trabajo fuera de las 62 h: nube ₦6,000, seguridad y rendimiento ₦5,000,
  diseño ₦3,000, demo y documentación ₦3,000. La justificación está en la nota de la lámina 14.

## Riesgos conocidos (decirlos en la presentación)

- Los documentos cifrados quedan en la carpeta del servidor que corre la app, no en la base.
- No hay URL pública: la app corre en una laptop; la nube es solo la base.
- Los usuarios de prueba (`admin` / `Admin123!`, etc.) tienen contraseñas publicadas en GitHub.
- El límite de envíos del registro público vive en la memoria de cada instancia.
