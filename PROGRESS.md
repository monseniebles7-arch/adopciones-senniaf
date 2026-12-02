# Progreso · SENNIAF

Última actualización: 2026-12-01 (Hernán). Plan del proyecto: 10 sprints. **El Sprint 10 es el último.**

## Dónde quedó todo

- Sprint 10 en `main` (commit `5d04344`), GitHub Actions en verde: 128 pruebas, cobertura 85 %.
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

Cargados con `scripts/demo/cargar-demo.sh` el 2026-12-01.

| Dato | Detalle |
|---|---|
| EXP-2026-0001 **Emilia Ruiz Demo** | 7 años, niña, 1 hermano. *Declarado adoptable* con resolución RES-0457-2026 y su PDF |
| EXP-2026-0002 **Mateo Castro Demo** | 4 años, *En protección*: la búsqueda responde 409 |
| FAM-2026-0001 Laura Rodríguez Demo | Idónea · 5-9 años, niña, acepta hermanos → coincide con Emilia |
| FAM-2026-0002 Carlos González Demo | Idónea · 3-10, indistinto, acepta hermanos → coincide |
| FAM-2026-0003 Ana Castillo Demo | Idónea · 4-8, **no acepta hermanos** → descartada |
| FAM-2026-0004 Jorge Herrera Demo | Idónea · 6-10, **prefiere niño** → descartada |
| FAM-2026-0005 Sofía Méndez Demo | Autorregistro desde el inicio, asignada a `tecnico1`. Acceso: `familia.demo@senniaf.test` / `FamiliaDemo2026` |

- Emilia ya tiene 4 búsquedas registradas, del ensayo del 2026-12-01. Sirven para mostrar
  *Búsquedas anteriores* (HU-08.4).
- El PDF de la resolución está cifrado en `data/documentos` **de la computadora de Hernán**,
  no en Neon. Desde otra computadora se ve el expediente, pero el PDF no se descarga.
  → La demo se hace desde la computadora de Hernán.

Guion de la lámina 10: Familia (Sofía, *Mi proceso*) → Juez (historial jurídico de Emilia) →
Técnico (buscar familias, *Ver ficha* de Laura) → Admin (auditoría).

## Pendiente

| Qué | Estado | Quién |
|---|---|---|
| Ensayo de la demo en las pantallas | Hecho el 2026-12-01 contra Neon: Familia, Juez (historial y PDF), Técnico (búsqueda: Laura y Carlos; Ana y Jorge descartadas; ficha de Laura) y Admin (auditoría). Falta que lo ensaye el equipo con su guion | Equipo |
| Pruebas **E2E** | No están en el repo (prometidas en el Sprint 9). Requieren Playwright | |
| CSP y fuentes propias (los 2 medios de ZAP) | Recomendado para después de la entrega | |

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
| Presentación `Sprint10_SENNIAF.pptx` | En la computadora de Tiphany. Cambiar "base local" por "PostgreSQL 17 en Neon" | Tiphany |
| Factura Sprint 10 | ₦23,868, acumulado ₦679,890 (cuadra con Sprints 7-9). Confirmar horas: 6, 6, 10, 9, 7 | Hernán |

Si no se hacen las pruebas E2E, la presentación debe decirlo como no cumplido.

## Riesgos conocidos (decirlos en la presentación)

- Los documentos cifrados quedan en la carpeta del servidor que corre la app, no en la base.
- No hay URL pública: la app corre en una laptop; la nube es solo la base.
- Los usuarios de prueba (`admin` / `Admin123!`, etc.) tienen contraseñas publicadas en GitHub.
- El límite de envíos del registro público vive en la memoria de cada instancia.
