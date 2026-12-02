# Sistema de Gestión de Adopciones — SENNIAF

**Versión final (Sprint 10, cierre del MVP)** — HU-08.2 a HU-08.5
(búsqueda refinada, explicada, registrada y con ficha de la familia
candidata, 6 SP), registro y panel de las familias, base de datos lista
para la nube y secretos fuera del código.

Backend en Java (Spring Boot) con autenticación JWT y permisos separados
para Administrador del sistema, Equipo técnico, Juez y Familia solicitante.

## Sprint 10 · cierre del MVP

| Historia | Quién | Qué hace |
|---|---|---|
| **HU-08.2** Refinar por sexo, hermanos y necesidades | Equipo técnico | Además de la edad, la búsqueda deja fuera a la familia que prefiere el otro sexo, a la que no acepta un grupo de hermanos cuando el menor los tiene y a la que no puede atender necesidades especiales cuando el menor las tiene. Los filtros vienen encendidos; el técnico puede apagar uno con motivo y la búsqueda lo avisa |
| **HU-08.3** Orden y razón de cada coincidencia | Equipo técnico | Cada familia trae en palabras por qué coincide (edad, sexo, hermanos, necesidades y tiempo en espera). Orden por lista de espera (por defecto) o por cercanía de edad |
| **HU-08.4** Registrar cada búsqueda | Equipo técnico, Administrador (auditoría) | Cada búsqueda guarda criterios, orden, autor, fecha y resultado (tabla `busquedas_familias`), aparece en *Búsquedas anteriores de este menor*, en el historial del expediente y en la auditoría |
| **HU-08.5** Ficha resumida de la familia candidata | Equipo técnico | Botón *Ver ficha*: quiénes son, su hogar, a quién pueden recibir, su motivación, el dictamen y por qué es candidata. No muestra documentos de identidad, ingresos, teléfono ni dirección exacta. Se puede imprimir |
| Registro y panel de las familias | Familia | Al enviar la solicitud desde la página de inicio la familia crea su acceso (su correo y una contraseña). En *Mi proceso* ve su recorrido (recibida, técnico a cargo, evaluación, resultado, lista de espera), qué sigue y las novedades. Nunca ve menores, búsquedas, su lugar en la lista ni la fundamentación profesional |
| Base de datos en la nube | Equipo / DevOps | Con las variables `DB_URL`, `DB_USUARIO` y `DB_CLAVE` la aplicación usa PostgreSQL sin cambiar código. Sin ellas sigue usando el archivo H2 local |
| Secretos y consola H2 | Seguridad | `JWT_SECRETO` y `DOCUMENTOS_CLAVE` por variables de entorno; con una base en la nube la aplicación no arranca con las claves de ejemplo. La consola H2 viene cerrada |

| Método y ruta | Roles | Respuestas |
|---|---|---|
| `GET /api/tecnico/expedientes/{numero}/familias-compatibles?sexo=&hermanos=&necesidades=&orden=espera\|cercania` | Equipo técnico | 200 con `criteriosAplicados`, `avisos`, `descartadas`, `familias[].razones` · 403 · 404 · 409 |
| `GET /api/tecnico/expedientes/{numero}/busquedas` | Equipo técnico | 200 historial de búsquedas · 403 · 404 |
| `GET /api/tecnico/expedientes/{numero}/familias-compatibles/{solicitud}` | Equipo técnico | 200 ficha resumida · 403 · 404 · 409 la familia no está en espera o no es compatible |
| `POST /api/solicitudes/familias` (con `correo`, `clave`, `clave_confirmacion`) | Público | 201 `accesoCreado: true` · 400 clave débil o distinta · 409 correo con acceso |
| `GET /api/familia/mi-proceso` | Familia | 200 su propia solicitud · 401 · 403 cualquier otro rol |

Verificado: 128 pruebas en verde (21 nuevas: `Sprint10ApiIntegrationTest`,
`AuditoriaServiceTest`, `ConfiguracionSeguraTest`), cobertura de líneas
85.0 % (78.0 % en el Sprint 9; la auditoría pasó de 10 % a 91 %), y un
recorrido completo de 50 peticiones contra PostgreSQL 17 sin fallos.

## Base de datos en la nube (PostgreSQL)

1. Crear una base PostgreSQL gestionada (por ejemplo Neon, Supabase,
   Render o Azure Database for PostgreSQL) y copiar su servidor, base,
   usuario y contraseña.
2. En IntelliJ: *Run > Edit Configurations... > AdopcionesApplication >
   Environment variables* y agregar (con los datos reales):

   ```
   DB_URL=jdbc:postgresql://<servidor>:5432/<base>?sslmode=require
   DB_USUARIO=<usuario>
   DB_CLAVE=<contraseña>
   JWT_SECRETO=<texto aleatorio de al menos 32 caracteres>
   DOCUMENTOS_CLAVE=<otro texto aleatorio de al menos 32 caracteres>
   ```

3. Arrancar. Hibernate crea las tablas la primera vez y `DataInitializer`
   crea los usuarios de prueba. Si falta un secreto, la consola lo dice y
   la aplicación no arranca: es a propósito.
   Si el puerto 8080 está ocupado ("Port 8080 was already in use"),
   agrega también `SERVER_PORT=8081` y entra a `http://localhost:8081`.
4. Nunca subir estos valores a GitHub. `DOCUMENTOS_CLAVE` no se puede
   cambiar después sin perder los documentos ya cifrados.

Textos largos (Sprint 10, después del ensayo): nueve campos de texto estaban
como `@Lob`, que en PostgreSQL se guarda como *large object* y obliga a varios
viajes a la base por cada valor. Contra Neon, la lista de espera tardaba 12 s y
la búsqueda de familias 14 s. Ahora son columnas `text`. `MigracionTextoLargo`
convierte una sola vez las columnas viejas al arrancar, antes que JPA, y en una
transacción. **Después de esa migración, una versión anterior del código ya no
puede leer esa base: todos deben hacer Pull antes de usar la nube.**

Límites conocidos: los documentos cifrados siguen en la carpeta
`DOCUMENTOS_RUTA` del servidor donde corre la aplicación, no en la base;
y el límite de envíos del registro público vive en la memoria de cada
instancia.

## Ver la base local (consola H2)

La consola está cerrada por defecto. Para abrirla en tu computadora,
agrega `H2_CONSOLE=true` en las variables de entorno de IntelliJ y entra
a `http://localhost:8080/h2-console` con la URL
`jdbc:h2:file:./data/adopcionesdb`, usuario `sa` y sin contraseña.

## Sprint 9

| Historia | Quién | Qué hace |
|---|---|---|
| **HU-07.3** Resolución judicial obligatoria | Juez | Para pasar a *Declarado adoptable* exige número, fecha (no futura), juzgado y documento de la resolución. El documento se guarda cifrado en el expediente (categoría *Resolución judicial*). Sin esos datos el cambio se rechaza y el error nombra lo que falta |
| **HU-07.4** Historial jurídico | Equipo técnico y Juez | Línea de tiempo en la ficha, separada del historial general: del ingreso (*En protección*) a la etapa actual, con la observación, quién y cuándo, y la resolución con su documento. Los cambios hechos antes del Sprint 9 se muestran marcados como anteriores a la resolución obligatoria |
| **HU-08.1** Búsqueda de familias por edad | Equipo técnico | En la ficha de un menor *Declarado adoptable*, botón *Buscar familias compatibles*: familias con dictamen *Idónea* cuya edad mínima y máxima incluyen la edad del menor, en el orden de la lista de espera. Las familias sin rango de edad se cuentan aparte |

| Método y ruta | Roles | Respuestas |
|---|---|---|
| `POST /api/juez/expedientes/{numero}/declaracion-adoptabilidad` (multipart: `observacion`, `resolucion_numero`, `resolucion_fecha`, `resolucion_juzgado`, `archivo`) | Juez | 200 · 400 falta un dato o el archivo no es válido · 403 · 404 · 409 cerrado o no está *En proceso judicial* |
| `PATCH /api/juez/expedientes/{numero}/estado-juridico` | Juez | Igual que antes, pero `DECLARADO_ADOPTABLE` ahora responde 400: usa la ruta anterior |
| `GET /api/expedientes/{numero}/historial-juridico` | Equipo técnico y Juez | 200 · 403 Administrador · 404 |
| `GET /api/tecnico/expedientes/{numero}/familias-compatibles` | Equipo técnico | 200 · 403 Juez y Administrador · 404 · 409 el menor no está *Declarado adoptable* o el expediente está cerrado |

Tablas nuevas (se crean solas al arrancar, sin borrar `data`):
`resoluciones_judiciales` y `cambios_etapa_juridica`.

## Responsabilidades de los roles

- **Administrador del sistema (TI / Seguridad):** crear y consultar cuentas de usuario y revisar la auditoría de casos y cuentas. No accede a fichas ni modifica casos.
- **Equipo técnico de adopciones:** registra y actualiza expedientes y familias, gestiona documentos y dictámenes técnicos, y realiza reaperturas justificadas.
- **Juez:** consulta los casos y actualiza la etapa jurídica.
- **Familia solicitante (Sprint 10):** envía su solicitud desde la página de inicio y sigue su proceso en *Mi proceso*. Solo ve su propia solicitud. Sus cuentas no se crean desde *Crear usuario*.

El Administrador no hereda los permisos del Equipo técnico. La auditoría registra consultas, cambios y creación de cuentas, y muestra solo metadatos. Las alertas automáticas, permisos granulares y gestión de respaldos aún requieren desarrollo adicional.

## Tecnologías

- Java 17 + Spring Boot 3 (Web, Security, Data JPA, Validation)
- Base de datos H2 en archivo para desarrollo y PostgreSQL para la nube
  (Sprint 10, por variables de entorno)
- JWT (io.jsonwebtoken / jjwt)
- BCrypt para el hash de contraseñas
- JUnit 5 + Mockito + MockMvc para las pruebas
- GitHub Actions para integración continua (compilación + pruebas)

## Cómo abrir el proyecto en IntelliJ

1. `File > Open...` y seleccionar la carpeta `adopciones-senniaf` (la que
   contiene el `pom.xml`).
2. IntelliJ detecta el proyecto Maven automáticamente y descarga las
   dependencias (requiere conexión a internet la primera vez).
3. Ejecutar la clase `AdopcionesApplication` (botón ▶ o `Shift+F10`).
4. La aplicación queda disponible en `http://localhost:8080`.

## Usuarios de prueba

Al iniciar la aplicación, `DataInitializer` crea automáticamente estos
usuarios (solo si no existen todavía) para poder probar los tres roles:

| Usuario   | Contraseña   | Rol            |
|-----------|--------------|----------------|
| admin     | Admin123!    | ADMINISTRADOR  |
| tecnico1  | Tecnico123!  | TECNICO        |
| juez1     | Juez123!     | JUEZ           |

> Estos usuarios son solo para el MVP/pruebas de este sprint. En un
> sprint posterior se reemplazan por un módulo real de administración
> de usuarios.

## Endpoints

### Login (público)

```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin123!"
}
```

Respuesta:

```json
{
  "token": "eyJhbGciOi...",
  "username": "admin",
  "rol": "ADMINISTRADOR"
}
```

### Endpoints protegidos por rol (demostración)

Enviar el token recibido en el header `Authorization: Bearer <token>`.

- `GET /api/admin/ping` → solo rol `ADMINISTRADOR`
- `GET /api/tecnico/ping` → solo rol `TECNICO`
- `GET /api/juez/ping` → solo rol `JUEZ`
- `GET /api/admin/auditoria` → solo `ADMINISTRADOR`; filtros opcionales `usuario`, `tipo`, `entidad`, `desde` y `hasta`, con paginación.

Un usuario sin el rol correcto recibe `403 Forbidden`; sin token o con
un token inválido/expirado recibe `401 Unauthorized`.

## Ejecutar las pruebas

Desde IntelliJ: clic derecho sobre `src/test/java` → `Run 'All Tests'`.

Desde la terminal:

```bash
mvn clean test
```

Pruebas incluidas:

- `AuthServiceTest`: login válido, contraseña incorrecta, usuario
  inexistente, usuario deshabilitado.
- `JwtServiceTest`: generación, validación y expiración de tokens.
- `RoleAccessIntegrationTest`: prueba de extremo a extremo (login real +
  acceso/rechazo a rutas protegidas según el rol).
- `FamiliaApiIntegrationTest` (16 pruebas): registro técnico y público,
  documentos duplicados, campo trampa y token antirrobots.
- `SolicitudFamiliaRateLimitFilterTest` (3),
  `TokenFormularioSolicitudTest` (3) y
  `FamiliaDocumentosDuplicadosTest` (2): límite por IP, tokens de un solo
  uso y comparación normalizada de los documentos de ambos solicitantes.
- `Sprint9ApiIntegrationTest` (12 pruebas) y `EstadoJuridicoServiceTest`
  (4 pruebas nuevas): resolución obligatoria, historial jurídico y
  búsqueda por edad. En total, 107 pruebas.
- `Sprint10ApiIntegrationTest` (14 pruebas): filtros por sexo, hermanos y
  necesidades, razones y orden, registro de búsquedas, ficha resumida,
  registro y panel de las familias, permisos y consola H2 cerrada.
- `AuditoriaServiceTest` (4) y `ConfiguracionSeguraTest` (3). En total,
  128 pruebas.

## Integración continua (GitHub Actions)

El workflow `.github/workflows/ci.yml` se ejecuta en cada `push` y
`pull request` hacia `main`: compila el proyecto y corre todas las
pruebas JUnit con `mvn clean verify`, publicando el reporte de pruebas
como artefacto del workflow.

## Notas de seguridad de este sprint

- Las contraseñas nunca se guardan en texto plano (hash con BCrypt).
- La sesión es *stateless*: se usa un token JWT con expiración
  (configurable en `application.properties`, `app.jwt.expiration-minutes`).
- Sprint 10: el secreto de JWT y la clave de documentos se leen de las
  variables `JWT_SECRETO` y `DOCUMENTOS_CLAVE`. Los valores de ejemplo de
  `application.properties` solo se aceptan con la base H2 local; con una
  base en la nube la aplicación se niega a arrancar.
- Sprint 10: la consola H2 está cerrada (solo se abre con `H2_CONSOLE=true`)
  y las pantallas ya no se pueden incrustar en sitios de terceros.
