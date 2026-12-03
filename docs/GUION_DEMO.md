# Guion de la demo · Sprint 10

El caso de Emilia, para una sola persona. **Completa: unos 3:30 minutos. Corta: unos 2:55** (sin lo marcado con ✂).
Tiempo calculado a 140 palabras por minuto más los clics: hay que confirmarlo en voz alta.

Versión para el celular: [`GUION_DEMO.pdf`](GUION_DEMO.pdf).

## Antes de empezar

1. Laptop de Hernán, con corriente e internet.
2. IntelliJ: **AdopcionesApplication (nube)** y ▶. Espera `Started AdopcionesApplication`.
3. Abre 4 pestañas con **Ctrl+T** y entra a `localhost:8081` en cada una. **No las dupliques.**
4. Para abrir a Emilia: **Consultar expedientes** → **EXP-2026-0001**.
5. A 2 minutos de empezar: **F5** en las 4 y vuelve a dejarlas en su sitio. Eso despierta la base.
6. Cierra chats, correo y notificaciones.

| Pestaña | Rol | Usuario | Contraseña | Déjala en |
|---|---|---|---|---|
| 1 | Familia | `familia.demo@senniaf.test` | `FamiliaDemo2026` | *Mi proceso*, arriba del todo |
| 2 | Juez | `juez1` | `Juez123!` | Emilia, bajado hasta *Historial jurídico* |
| 3 | Equipo Técnico | `tecnico1` | `Tecnico123!` | Emilia, bajado hasta que *Familias compatibles* quede arriba |
| 4 | Administrador | `admin` | `Admin123!` | Inicio, **sin** entrar a Auditoría |

**No tocar:**

- **Cambiar etapa** (Juez): no se deshace y Emilia se queda sin búsqueda.
- **Actualizar** el estado (Técnico, arriba a la derecha).
- **Abrir la solicitud completa** (en la ficha de Laura): ahí sí salen los ingresos.
- Abrir el PDF de la resolución: está en blanco.

## La demo

### 0. Apertura · 0:00 a 0:15 · Pestaña 1 · Mi proceso

- **Pasa:** En pantalla ya está *Mi proceso*, de Sofía.

> “Profesora, hoy usted es SENNIAF. Le voy a mostrar el caso de Emilia: tiene siete años, un hermano, y espera una familia. La vamos a seguir con las cuatro personas que usan el sistema. Todos los datos son ficticios.”

### 1. La familia · 0:15 a 0:50 · Pestaña 1 · Sofía

- **Haz:** Señala el nombre y *Te acompaña*.

> “Empezamos por Sofía, que quiere adoptar. Se registró sola desde la página de inicio, sin ir a la oficina, y ya tiene un técnico asignado.”

- **Haz:** Señala **¿Qué sigue?** y baja a **Tu recorrido**.

- **Pasa:** Se ven 5 pasos: 2 completados y 3 pendientes.

> “Aquí ve qué sigue y en qué paso va: lleva dos de cinco. Ya no tiene que llamar para preguntar.”

> “Y lo que no ve es a propósito: ni datos de niños, ni de otras familias.” ✂

### 2. El Juez · 0:50 a 1:20 · Pestaña 2 · Historial jurídico

- **Haz:** Ve a la **pestaña 2**.

- **Pasa:** El historial de Emilia: *En protección*, *En proceso judicial* y *Declarado adoptable*.

> “Ahora el Juez. Este es el recorrido legal de Emilia: entró en protección, pasó a proceso judicial y fue declarada adoptable.”

- **Haz:** Señala la resolución **RES-0457-2026**.

> “Para llegar ahí, el sistema exigió la resolución del juzgado, con su número, su fecha y el documento. Sin eso, no deja avanzar.”

> “Y estas líneas no se pueden editar ni borrar. Si mañana hay una auditoría, la respuesta está aquí.” ✂

### 3. El Equipo Técnico · 1:20 a 2:40 · Pestaña 3 · Familias compatibles

- **Haz:** Ve a la **pestaña 3**. Señala los 3 filtros.

> “Como Emilia ya es adoptable, el Equipo Técnico puede buscarle familia. Los filtros vienen encendidos: sexo, hermanos y necesidades. Por defecto, los hermanos no se separan.”

- **Haz:** Clic en **Buscar familias compatibles**. Baja un poco.

- **Pasa:** 2 de 4 familias: Laura y Carlos. *No coinciden: 1 por sexo, 1 por hermanos.*

> “Hay cuatro familias esperando. Dos pueden recibir a Emilia y a su hermano. Las otras dos no, y el sistema dice por qué: una por sexo y otra por hermanos.”

- **Haz:** Señala **Por qué coincide**, en Laura.

> “Cada familia trae sus razones: la edad, la preferencia, los hermanos y cuánto lleva esperando. No es una caja negra.”

- **Haz:** Clic en **Ver ficha**, de Laura. ✂

> “Esta es la ficha de Laura: lo necesario para conversar la propuesta, sin documentos, sin ingresos y sin dirección exacta.” ✂

- **Haz:** Clic en **Cerrar ficha**. Sube a los filtros, quita el visto de **Grupo de hermanos** y clic en **Buscar familias compatibles**. ✂

- **Pasa:** Ahora salen 3 de 4 familias, con un aviso. ✂

> “¿Y si alguien apaga el filtro de hermanos? Puede, por ejemplo si lo ordena el juzgado. Pero el sistema avisa.” ✂

- **Haz:** Baja y abre **Búsquedas anteriores de este menor**.

> “Y cada búsqueda queda registrada: quién la hizo, con qué criterios y a qué hora. El sistema no asigna niños. Muestra y explica; decide el equipo.”

### 4. El Administrador · 2:40 a 3:05 · Pestaña 4 · Auditoría

- **Haz:** Ve a la **pestaña 4** y clic en **Auditoría del sistema**.

> “Por último, el Administrador. Crea las cuentas, pero no puede ver ni una ficha. Lo que sí ve es la auditoría.”

- **Haz:** Señala la **primera fila**.

- **Pasa:** *Búsqueda de familias compatibles*, de tecnico1, con fecha y hora.

> “Esta línea es la búsqueda que hice hace unos segundos. Todo lo que vimos quedó aquí, con usuario, rol, fecha y hora.”

### 5. Cierre · 3:05 a 3:30 · Pestaña 4 · mira a la profesora

> “En resumen: la familia sabe en qué va, el Juez decide con respaldo, el equipo encuentra familia en segundos y puede explicar por qué. Y todo queda escrito.”

> “Usted nos preguntó cómo mejorar la trazabilidad y los tiempos sin deshumanizar el proceso. Esta es nuestra respuesta: el sistema ordena, las personas deciden. Muchas gracias.”

- **Haz:** Vuelve a la presentación, lámina 5.

## Si algo falla

- **Tarda en cargar:** “La base está en la nube y despierta en unos segundos.” Espera y F5.
- **Pide iniciar sesión:** Pasaron 60 minutos. Entra de nuevo.
- **Se cae el internet:** “Se lo muestro con las capturas.” Láminas 4, 5 y 6.
- **La app se detuvo:** IntelliJ ▶, 15 segundos, y sigue hablando mientras carga.

## Si preguntan

- **¿El sistema escoge la familia?** No. Filtra, explica y registra. La propuesta la hace el Equipo Técnico y decide una persona.
- **¿Por qué tiene 4 sesiones abiertas?** Solo para ir rápido en la demo. Cada pestaña tiene su propio acceso y el servidor revisa el rol en cada petición. En la oficina, cada quien entra desde su computadora.
- **¿Una familia puede ver expedientes?** No. Si escribe la dirección, vuelve a Mi proceso, y el servidor le responde 403.
- **¿Dónde están los datos?** En PostgreSQL, en la nube. La aplicación todavía corre en esta laptop y los documentos cifrados están en su disco. Es un riesgo conocido.
- **¿Qué tan probado está?** 139 pruebas automáticas, SonarCloud en A, ZAP sin riesgos altos y JMeter sin errores.
- **¿Hicieron pruebas E2E?** No quedaron automatizadas. El recorrido completo lo hicimos en el navegador, con los cuatro roles.

Al terminar: **Cerrar sesión** en las 4 pestañas y cerrarlas.
