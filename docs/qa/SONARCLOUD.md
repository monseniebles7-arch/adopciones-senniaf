# Activar SonarCloud

El paso ya está en `.github/workflows/ci.yml`. Hoy se salta porque falta el secreto
`SONAR_TOKEN`. Cuando exista, cada push a `main` y cada PR mandan el análisis a SonarCloud,
con la cobertura de JaCoCo.

**Quién lo hace.** Los secretos de un repo personal solo los puede crear su dueña
(**monseniebles7-arch**). Los pasos 1 a 4 los puede hacer cualquiera del equipo. Los pasos 5 y 6
los hace Monserrate, o se los pasa a quien tenga permiso de administración en el repo.

## 1. Entrar a SonarCloud

1. Abre https://sonarcloud.io y pulsa **Log in → GitHub**.
2. Si es la primera vez, pide crear una **organización**. Elige **Create an organization
   manually**: no hace falta instalar nada en la cuenta de Monserrate.
   - Nombre y **Key**: por ejemplo `senniaf-utp`. Anota la key: es `SONAR_ORGANIZATION`.
   - Plan: **Free**.

## 2. Crear el proyecto

1. En la organización: **+ → Analyze new project → Create a project manually**.
2. **Display name:** `adopciones-senniaf`. **Project key:** `senniaf-utp_adopciones-senniaf`,
   o la que proponga. Anótala: es `SONAR_PROJECT_KEY`.
3. Visibilidad: **Public**. El plan gratis solo analiza proyectos públicos.
4. "New code": **Previous version**.

## 3. Elegir análisis por CI

1. En el proyecto: **Administration → Analysis Method**.
2. **Apaga "Automatic Analysis"**. Si queda encendido, el análisis del CI falla.
3. Elige **With GitHub Actions**. Los pasos que muestra ya están en nuestro `ci.yml`.

## 4. Crear el token

1. Arriba a la derecha: tu avatar → **My Account → Security**.
2. **Generate Tokens**: nombre `github-actions-senniaf`, tipo **Project analysis token** (de
   este proyecto) y vencimiento **90 days**.
3. Copia el token. **Solo se muestra una vez.** No lo pegues en el chat del grupo ni en el repo.

## 5. Guardar el token y las variables en GitHub (Monserrate)

En https://github.com/monseniebles7-arch/adopciones-senniaf → **Settings → Secrets and
variables → Actions**:

| Pestaña | Botón | Nombre | Valor |
|---|---|---|---|
| Secrets | New repository secret | `SONAR_TOKEN` | el token del paso 4 |
| Variables | New repository variable | `SONAR_ORGANIZATION` | la key de la organización (paso 1) |
| Variables | New repository variable | `SONAR_PROJECT_KEY` | la key del proyecto (paso 2) |

## 6. Comprobar

1. **Actions → CI → Run workflow**, o un push cualquiera a `main`.
2. En el job, el paso **"Analisis estatico (SonarCloud)"** ya no debe salir como *skipped*,
   y debe terminar en verde.
3. En SonarCloud, el proyecto muestra Bugs, Vulnerabilities, Code Smells, Coverage (≈85 %) y
   Duplications. Esos números van a la lámina de métricas de calidad.

Si el paso falla con *"You are running CI analysis while Automatic Analysis is enabled"*,
falta apagar Automatic Analysis (paso 3). Si falla con *"Not authorized"*, el token es de otra
organización o ya venció.

## 7. Hallazgos que se marcan como seguros

Cuatro hallazgos del primer análisis de `main` (de 3 reglas) no son problemas reales. Se marcan a mano en
SonarCloud: **Issues** → abrir el hallazgo → cambiar el estado → comentario con la razón.
Lo hace el dueño del proyecto (Hernán).

| Regla | Dónde | Estado | Comentario |
|---|---|---|---|
| java:S4502 CSRF desactivado | `SecurityConfig.java` | **Accept** (o *Won't fix*) | La API se autentica con JWT en la cabecera Authorization, sin cookies de sesión: CSRF no aplica. |
| java:S2077 SQL dinámico (2) | `EsquemaEventos.java` | **Accept** | Los nombres de tablas y columnas salen del catálogo de la base, no de un usuario. |
| java:S8786 expresión regular | `HistorialJuridicoService.java` | **Accept** | Solo lee texto que escribe el propio sistema (Sprint 8), no lo que envía un usuario. |

Los demás hallazgos (2 bugs, 4 expresiones regulares y la transacción) se corrigieron en el
código en el PR #3.
