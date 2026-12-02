# Resultados de QA · Sprint 10

Fecha: 2026-12-01. Todas las pruebas de seguridad y carga corrieron contra la aplicación en
una **base H2 en memoria** con los datos ficticios de la demo (`scripts/qa/app-local.sh`),
nunca contra la base de la nube. Así no ensucian los datos de la demo.

## 1. Respaldo probado de la base (Neon)

| Qué | Resultado |
|---|---|
| Respaldo | `pg_dump` 17 en formato *custom*, 60 KB, guardado en `data/respaldos/` (no se sube a GitHub) |
| Restauración | En una base temporal del mismo servidor, que se borra al terminar. La base real no se toca |
| Comprobación | Filas de cada tabla, antes y después: **11 de 11 tablas y 39 de 39 filas iguales** |
| Prueba negativa | Con el conteo alterado a propósito, la comprobación **falla** como debe (salida 1) |

Cómo repetirlo (con `DB_URL`, `DB_USUARIO` y `DB_CLAVE` en el entorno):

```
bash scripts/respaldo/respaldar.sh
bash scripts/respaldo/probar-restauracion.sh
```

Límite conocido: el respaldo cubre la base. Los documentos cifrados viven en `data/documentos`
de la computadora que corre la app y se respaldan copiando esa carpeta.

## 2. Escaneo OWASP ZAP 2.17.1

`bash scripts/qa/zap.sh` → reporte en `docs/qa/zap/reporte-zap.html`.

- **Cobertura:** el spider recorre las páginas públicas. Además se pasa por ZAP el tráfico real
  de la API con un token de cada rol (técnico, juez, administrador y familia), para que el
  escaneo activo ataque también las rutas protegidas.
- **Escaneo activo completo:** 50 de 52 reglas. Las 2 restantes necesitan servicios externos
  (OAST y scripts) que no se usan. Fueron 9,001 peticiones.
- Se excluyen del ataque las páginas `.html` *con parámetros*. Son estáticas: el servidor
  ignora esos parámetros, y en un primer intento el escaneo se atascó 25 minutos atacándolas
  sin probar nada real.

| Riesgo | Alertas | Detalle |
|---|---|---|
| **Alto** | **0** | — |
| **Medio** | 2 tipos | *Content Security Policy no definida* (4 páginas) y *Sub Resource Integrity ausente* (5 páginas) |
| **Bajo** | **0** | — |
| Informativo | 8 tipos | Ninguno es una vulnerabilidad (ver abajo) |

**Los dos medios:**
- **CSP no definida (CWE-693).** El servidor no manda la cabecera `Content-Security-Policy`.
  Es una defensa extra contra XSS. *Recomendación:* agregarla en `SecurityConfig` después de la
  entrega, porque las páginas usan estilos y scripts en línea y una CSP estricta los rompería.
  No se cambió antes de la demo.
- **SRI ausente (CWE-345).** Es la hoja de Google Fonts. Google genera ese CSS distinto según el
  navegador, así que no admite un hash de integridad. *Recomendación:* servir las fuentes desde
  la propia app.

**Corregido en este sprint por el escaneo:** ZAP envió el formulario de login y el de registro
de familias por **GET**, con la contraseña en la URL (CWE-598). La app normal no lo hace, porque
el JavaScript intercepta el envío. Pero si el script fallara, el navegador pondría la clave en
la URL y en el historial. Se agregó `method="post"` a los tres formularios con contraseña
(login, crear usuario y registro de familias). Comprobado: el login sigue entrando por
`POST /api/auth/login` y el registro sigue validando sin recargar.

**Informativos:** detección del login y del token (esperado), comentarios en los JS, "Modern
Web Application", User Agent Fuzzer (sin diferencias) y "posible XSS" en parámetros de páginas
estáticas que la app no lee.

## 3. Prueba de carga JMeter 5.6.3

`bash scripts/qa/jmeter.sh` → tablero en `docs/qa/jmeter/tablero/index.html`.

Escenario: **20 usuarios simultáneos** (subida en 10 s), **25 vueltas** cada uno. Cada vuelta:
login del Equipo técnico, lista de espera, ficha de Emilia, búsqueda de familias compatibles
(HU-08.1 a HU-08.3) y página de inicio.

| Petición | Peticiones | Promedio | p95 | Máximo | Errores |
|---|---|---|---|---|---|
| Login | 500 | 80 ms | 89 ms | 115 ms | 0 % |
| Lista de espera | 500 | 6 ms | 10 ms | 16 ms | 0 % |
| Ficha de Emilia | 500 | 6 ms | 11 ms | 16 ms | 0 % |
| Buscar familias compatibles | 500 | 8 ms | 15 ms | 31 ms | 0 % |
| Página de inicio | 500 | 5 ms | 9 ms | 13 ms | 0 % |
| **Total** | **2,500** | **21 ms** | **83 ms** | **115 ms** | **0 %** |

Rendimiento: **212 peticiones por segundo**. El login es lo más lento a propósito: BCrypt está
hecho para tardar y así frenar los ataques de fuerza bruta.

Límites: corre en una laptop, con H2 en memoria y app y JMeter en la misma máquina. Mide la
aplicación, no la red ni Neon. Contra Neon cada petición suma la latencia hasta Virginia.

## 4. Pruebas automáticas

`mvn -B clean verify`: **128 de 128 pruebas en verde** con el cambio de los formularios.

## 5. SonarCloud

Activo desde el 2026-12-01: el paso del CI ya no se salta. Proyecto
`senniaf-utp_adopciones-senniaf` (público): https://sonarcloud.io/project/overview?id=senniaf-utp_adopciones-senniaf

Primer análisis, el del PR #2: **Quality Gate aprobado**, con 0 bugs, 0 vulnerabilidades,
0 *code smells*, 0 *security hotspots* y 0 % de duplicación en el código nuevo.

**Ojo para la presentación:** el análisis de un PR mide **solo el código que cambia ese PR**.
Las métricas de todo el proyecto (bugs, vulnerabilidades y cobertura, que en JaCoCo es de ~85 %)
aparecen con el primer análisis de `main`, que corre al fusionar. La rama principal de
SonarCloud venía como `master` y ya se renombró a `main` (*Project → Branches*).

**Primer análisis de `main` (2026-12-01):** 5,501 líneas, cobertura de líneas 85.1 %,
duplicación 2.6 %, mantenibilidad A. Encontró 2 bugs, 3 vulnerabilidades y 5 *code smells*,
con confiabilidad E y seguridad D. El PR #3 corrige lo real:

- la transacción de `FamiliaService.cambiarEstado`, para que el estado y su evento del historial se
  guarden juntos;
- `DataInitializer`;
- las expresiones regulares del registro público, ahora validadas en `ValidacionTexto`. Una prueba
  la compara con las expresiones originales en 400.000 casos.

Lo demás se marca como seguro en SonarCloud: CSRF, SQL dinámico y el texto interno del historial
(ver `docs/qa/SONARCLOUD.md`, sección 7).

**Resultado final en `main` (2026-12-01):** confiabilidad **A**, seguridad **A**, mantenibilidad
**A**; 0 bugs, 0 vulnerabilidades, 0 *code smells*, 0 *security hotspots*; cobertura de líneas
**85.4 %** y duplicación 2.6 %. Los 4 hallazgos que no eran problemas quedaron como *Accept*
con su razón.

## 6. Pendiente

- **E2E** (recorrer las pantallas en un navegador automático): no se hizo. Requiere instalar
  Playwright y sus navegadores, y escribir las pruebas de las cuatro pantallas de la demo. Queda
  para después del ensayo.
- **CSP y fuentes propias** (los dos medios de ZAP): después de la entrega.
