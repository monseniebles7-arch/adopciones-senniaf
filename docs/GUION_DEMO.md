# Guion de la demo · Sprint 10

El caso de Emilia, de principio a fin. Va en la **lámina 4** (`Sprint10_SENNIAF`), en vivo.

- **Dura 3 minutos.** La lámina 4 tiene 90 segundos asignados: si no dan más tiempo, usar la
  [versión de 90 segundos](#versión-de-90-segundos).
- **Se hace desde la computadora de Hernán**: ahí está guardado el PDF de la resolución.
- **Uno habla y otro hace clic.** Sugerencia: habla Andrés (es su lámina) y hace clic Hernán.
- Recorrido completo el 2026-12-01 en un navegador con estos mismos datos: los 4 roles, sin errores.

## Antes de empezar

### 15 minutos antes

1. Conectar la laptop a la corriente y al internet (la base está en la nube).
2. En IntelliJ elegir arriba **AdopcionesApplication (nube)** y pulsar ▶. Esperar a que la
   consola diga `Started AdopcionesApplication` (unos 15 segundos).
3. Abrir el navegador en `http://localhost:8081` (en otra computadora, `http://localhost:8080`).
4. Abrir **4 pestañas nuevas** (Ctrl+T, escribir la dirección en cada una) y entrar con un rol en
   cada una: botón **Inicio de sesión** → usuario y contraseña → **Entrar**.

| Pestaña | Rol | Usuario | Contraseña | Dejarla en |
|---|---|---|---|---|
| 1 | Familia | `familia.demo@senniaf.test` | `FamiliaDemo2026` | *Mi proceso* (abre sola) |
| 2 | Juez | `juez1` | `Juez123!` | Pantalla de inicio |
| 3 | Equipo Técnico | `tecnico1` | `Tecnico123!` | Pantalla de inicio |
| 4 | Administrador | `admin` | `Admin123!` | Pantalla de inicio |

> **No duplicar pestañas** (clic derecho → Duplicar): la copia se lleva la sesión de la otra.
> Cada pestaña nueva tiene su propia sesión, por eso caben los 4 roles a la vez.

### 2 minutos antes

5. Recargar (F5) las 4 pestañas. Esto despierta la base de Neon, que se duerme sin uso, y confirma
   que ninguna sesión venció (**duran 60 minutos**).
6. Navegador en pantalla completa (F11) y zoom al 110 %. Cerrar correo, chats y notificaciones.
7. Dejar abierta la presentación en la lámina 4, por si hay que volver.

## La demo, paso a paso

### 1. La familia sabe en qué va · 35 s · pestaña 1

| Clic | Qué se ve | Qué decir |
|---|---|---|
| Ir a la **pestaña 1** | *Hola, Sofía Méndez Demo*, estado **Registrada** y *Te acompaña: Tecnico de Ejemplo* | "Sofía se registró sola desde la página de inicio. No tuvo que ir a la oficina." |
| Señalar **¿Qué sigue?** | El siguiente paso, en palabras simples | "Aquí sabe qué viene, sin llamar a preguntar." |
| Bajar a **Tu recorrido** | 5 pasos: 2 completados y 3 pendientes | "Ve su avance, pero nunca datos de niños ni de otras familias." |

### 2. El Juez decide con respaldo · 45 s · pestaña 2

| Clic | Qué se ve | Qué decir |
|---|---|---|
| Ir a la **pestaña 2** → tarjeta **Consultar expedientes** | 2 expedientes: Emilia (*Declarado adoptable*) y Mateo (*En protección*) | "El Juez ve los casos y en qué etapa legal está cada uno." |
| Clic en el número **EXP-2026-0001** (Emilia) | La ficha de Emilia, 7 años, con un hermano | "Emilia no puede ser adoptable sin la resolución del juzgado: el sistema no lo permite." |
| Bajar hasta **Historial jurídico** | En protección → En proceso judicial → Declarado adoptable, con la resolución **RES-0457-2026** | "Cada cambio tiene autor, fecha y resolución. Estas líneas no se pueden editar ni borrar." |
| *(Opcional)* **Descargar resolucion.pdf** | Se descarga el archivo | "El documento se guarda cifrado y descargarlo también queda registrado." |

> El PDF es de prueba y **está en blanco**: mostrar que se descarga, pero no abrirlo.
>
> **No tocar "Nueva etapa" ni "Cambiar etapa".** La única opción es *Adoptado*, no se puede
> deshacer, y la búsqueda dejaría de aparecer.

### 3. El equipo busca familia · 70 s · pestaña 3

| Clic | Qué se ve | Qué decir |
|---|---|---|
| Ir a la **pestaña 3** → **Consultar expedientes** → **EXP-2026-0001** | La ficha con la sección **Familias compatibles** | "Esta sección solo le aparece al Equipo Técnico, y solo si el niño ya es adoptable." |
| Señalar los 3 filtros encendidos | Sexo, hermanos y necesidades | "Vienen encendidos: por defecto, los hermanos no se separan." |
| Botón **Buscar familias compatibles** | **2 de 4 familias**: Laura y Carlos. *No coinciden: 1 por sexo, 1 por hermanos* | "De 4 familias en espera, 2 pueden recibir a Emilia. Y dice por qué las otras no." |
| Señalar **Por qué coincide** en Laura | Edad, sexo, hermanos y días en espera | "Cada familia trae sus razones. Esto se puede explicar ante un juez o una auditoría." |
| Botón **Ver ficha** de Laura | La ficha resumida (HU-08.5) | "Lo necesario para proponer: sin documentos, ingresos, teléfono ni dirección exacta." |
| Botón **Cerrar ficha** → abrir **Búsquedas anteriores de este menor** | Cada búsqueda con criterios, resultado, autor y fecha | "La búsqueda que acabamos de hacer ya quedó registrada. **El sistema no asigna niños: las personas deciden.**" |

> Ya salen búsquedas del ensayo en la lista. Está bien: la de arriba es la nueva.
>
> **No usar el botón "Actualizar"** del estado, arriba a la derecha: cambiaría el expediente.

### 4. Todo queda registrado · 30 s · pestaña 4

| Clic | Qué se ve | Qué decir |
|---|---|---|
| Ir a la **pestaña 4** | Solo 2 tarjetas: *Crear usuario* y *Auditoría del sistema* | "El Administrador gestiona cuentas, pero no ve fichas, documentos ni familias." |
| Tarjeta **Auditoría del sistema** | Arriba, lo que hicieron el técnico y el juez hace un momento | "Todo lo que vieron está aquí, con usuario, rol, fecha y hora, sin datos personales." |
| *(Opcional)* Escribir `tecnico1` en **Usuario** → **Filtrar** | Solo los movimientos del técnico | |

**Frase de cierre:** "De la solicitud de una familia a una propuesta explicada, con cada paso
respaldado y con personas tomando las decisiones."

Volver a la presentación y seguir con la lámina 5.

## Versión de 90 segundos

| Tiempo | Qué mostrar |
|---|---|
| 15 s | Pestaña 1: *Mi proceso*, sin bajar |
| 25 s | Pestaña 2: Emilia ya abierta, en el **Historial jurídico** |
| 40 s | Pestaña 3: Emilia ya abierta → **Buscar familias compatibles** → **Ver ficha** de Laura |
| 10 s | Pestaña 4: **Auditoría** ya abierta |

Para que alcance, dejar abiertas desde antes la ficha de Emilia (pestañas 2 y 3) y la auditoría
(pestaña 4). Recargar la pestaña 4 al llegar para que salga lo último.

## Si algo falla

| Problema | Qué hacer |
|---|---|
| *Port 8080 was already in use* | Agregar `SERVER_PORT=8081` en las variables de entorno y volver a correr |
| *Tu sesión terminó por seguridad* | Entrar otra vez con la tabla de arriba (pasaron 60 minutos) |
| Una pestaña tarda o no carga | Esperar 5 segundos y F5: la base estaba dormida |
| *No se pudo conectar con el servidor* | Mirar IntelliJ: si la app se detuvo, pulsar ▶ y recargar |
| Se cae el internet | No hay base: seguir con las capturas de las láminas 4, 5 y 6. La base local **no** tiene a Emilia |
| Otra computadora | Sirve para todo menos descargar el PDF (está cifrado en la de Hernán) |

## Preguntas probables

| Pregunta | Respuesta corta |
|---|---|
| ¿El sistema elige la familia? | No. Filtra, explica y registra. La propuesta la hace el Equipo Técnico. |
| ¿Y si apagan el filtro de hermanos? | Se puede con un motivo. Aparece Ana (3 de 4), sale un aviso y queda registrado. |
| ¿Por qué Mateo no tiene búsqueda? | Está *En protección*. La sección no aparece y el servidor la rechaza (409) aunque se pida directo. |
| ¿Puede una familia ver expedientes? | No. Si escribe la dirección, vuelve a *Mi proceso*, y el servidor responde 403. |
| ¿Dónde están los datos? | En PostgreSQL 17 en Neon (AWS). La app corre en la laptop y los documentos cifrados quedan en su disco: es un riesgo conocido. |
| ¿Hicieron las pruebas E2E? | No quedaron automatizadas. Hay 139 pruebas automáticas de la API y las reglas, y el recorrido completo en el navegador con los 4 roles. |
