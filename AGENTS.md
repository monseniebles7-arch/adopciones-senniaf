# SENNIAF · Sistema Integral de Gestión de Adopciones

Proyecto académico de Tópicos Especiales I (UTP), caso 10. Backend Spring Boot 3.3 (Java 17)
con JWT y frontend estático en `src/main/resources/static`.

Estas son las reglas para **cualquier agente de IA** (Claude Code, Codex, Cursor, Copilot u
otro) y para las personas del equipo. Claude Code las recibe a través de `CLAUDE.md`.

**Al abrir sesión, lee este archivo y `PROGRESS.md`** (dónde quedó todo y qué falta).
Al cerrarla, actualiza `PROGRESS.md`.

## Equipo y roles

| Persona | Rol | GitHub |
|---|---|---|
| Monserrate | Product Owner | monseniebles7-arch (dueña del repo) |
| Tiphany Díaz | Scrum Master | tiphanydiaz |
| Justine Hernández | Backend | |
| Andrés Mendoza | Seguridad y DevOps | |
| Hernán Solano | QA | hernansolano |

Srators30 (Diego) creó el repo en el Sprint 1 y salió del equipo en el Sprint 9.

## Reglas

- **Nunca subas secretos.** `DB_URL`, `DB_USUARIO`, `DB_CLAVE`, `JWT_SECRETO` y
  `DOCUMENTOS_CLAVE` viven solo en las variables de entorno de IntelliJ (`.idea/`, ignorada
  por Git) o en el chat privado del equipo. Si un secreto llega a GitHub, se cambia.
- **No borres `data/`** ni cambies `DOCUMENTOS_CLAVE` una vez usada: los documentos
  cifrados dejan de poder leerse.
- **Trabajo en ramas.** Cada cambio en su rama (`feature/…`, `fix/…`, `docs/…`) y un PR a
  `main`. `main` debe quedar siempre en verde en GitHub Actions (`mvn -B clean verify`).
- **Pruebas.** Toda historia nueva lleva su prueba en `src/test` (MockMvc). Antes de subir:
  `mvn -B clean verify`.
- **Commits y textos en español**, cortos y en presente ("agrega…", "corrige…").
- **Datos de prueba siempre ficticios** (apellido "Demo", correos `@senniaf.test`).
- **Moneda de las facturas:** ₦ = Neuronix, moneda ficticia del curso (presupuesto ₦1,000,000).
  No es un error.

## Dónde está cada cosa

| Qué | Dónde |
|---|---|
| Estado actual y pendientes | `PROGRESS.md` |
| Historias por sprint, endpoints y cómo usar la nube | `README.md` |
| Configuración (base, JWT, documentos, límites) | `src/main/resources/application.properties` |
| Revisión de secretos al arrancar | `config/ConfiguracionSegura.java` |
| Usuarios de prueba | `config/DataInitializer.java` |
| Guion de la demo paso a paso (3:30) | `docs/GUION_DEMO.md`; para el celular, `docs/GUION_DEMO.pdf` |
| Datos de la demo (caso de Emilia) | `scripts/demo/cargar-demo.sh`; relleno, `scripts/demo/cargar-mas-datos.sh` |
| Respaldo y prueba de restauración de la base | `scripts/respaldo/` |
| ZAP y JMeter (app en H2 en memoria, nunca la nube) | `scripts/qa/`, resultados en `docs/qa/` |
| Presentaciones y facturas de cada sprint | Fuera del repo (carpeta compartida del equipo) |
