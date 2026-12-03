# Guion de la demo · Sprint 10

El caso de Emilia, paso a paso, para una sola persona. **Completa: unos 3:30 minutos. Corta: unos 2:55**, sin lo marcado con ✂ (pasos 10 a 13).
Tiempo calculado a 140 palabras por minuto más los clics: hay que confirmarlo en voz alta.

Con fotos y los botones marcados, para el celular: [`GUION_DEMO.pdf`](GUION_DEMO.pdf). Los números entre paréntesis son los de esas fotos.

## Preparación

### Arranca la app

1. Conecta la laptop a la corriente y al internet.
2. En IntelliJ, arriba a la derecha, elige **AdopcionesApplication (nube)** y pulsa **▶**.
3. Espera a ver **Started AdopcionesApplication** en la consola. Tarda unos 15 segundos.
4. Abre Chrome o Edge en una ventana nueva: **Ctrl + N**. Debe tener **una sola** pestaña.
5. Pon el zoom al 100 %: **Ctrl + 0**.
6. Cierra chats, correo y notificaciones.

### Pestaña 1: entra como la familia

1. Escribe **localhost:8081** en la barra y Enter.
2. Clic en **Inicio de sesión**, arriba a la derecha.
3. Usuario (1): `familia.demo@senniaf.test`
4. Contraseña (2): `FamiliaDemo2026`
5. Clic en **Entrar** (3).

### Pestaña 1: déjala así

1. Se abre sola *Mi proceso*. Déjala **arriba del todo**, sin bajar.
2. No hay que abrir nada más en esta pestaña.

### Pestaña 2: entra como Juez

1. **Ctrl + T** abre una pestaña nueva. No dupliques la anterior.
2. `localhost:8081` → **Inicio de sesión**.
3. Usuario `juez1`, contraseña `Juez123!`, **Entrar**.
4. Clic en la tarjeta **Consultar expedientes** (1).
5. Clic en **EXP-2026-0001** (2): es Emilia, la **última fila**.

### Pestaña 2: déjala así

1. Baja con la rueda, pasando *Etapa jurídica*, *Datos del menor*, *Salud* y *Documentos*.
2. Para cuando el título **Historial jurídico** quede arriba de la pantalla.
3. Si ves *Historial del expediente* arriba, te pasaste: sube un poco.

Queda así: Se ven las tres etapas y la resolución sin tener que bajar.

### Pestaña 3: entra como Técnico

1. **Ctrl + T**. `localhost:8081` → **Inicio de sesión**.
2. Usuario `tecnico1`, contraseña `Tecnico123!`, **Entrar**.
3. Clic en la tarjeta **Consultar expedientes** (1).
4. Clic en **EXP-2026-0001** (2), la **última fila**.

### Pestaña 3: déjala así

1. Baja muy poco: hasta que el título **Familias compatibles** quede arriba.
2. Las tres casillas con visto y el botón azul a la vista.
3. **No busques todavía.** Si ya buscaste, pulsa **F5** y vuelve a bajar.

Queda así: Filtros y botón azul se ven completos, sin tabla de resultados.

### Pestaña 4: entra como Admin

1. **Ctrl + T**. `localhost:8081` → **Inicio de sesión**.
2. Usuario `admin`, contraseña `Admin123!`, **Entrar**.
3. Déjala en el inicio. **No** entres a Auditoría: eso se hace en vivo.

Queda así: Se ven dos tarjetas.

### 2 minutos antes

1. **Ctrl + 1**, **F5**. Queda arriba del todo.
2. **Ctrl + 2**, **F5**. Baja a *Historial jurídico*.
3. **Ctrl + 3**, **F5**. Baja a *Familias compatibles*; 3 casillas con visto.
4. **Ctrl + 4**, **F5**. Dos tarjetas.
5. Vuelve a **Ctrl + 1** y empieza.

### No tocar

- Pestaña 2 · **Cambiar etapa**: No se deshace y Emilia se queda sin búsqueda.
- Pestaña 3 · **Actualizar** el estado: Está arriba a la derecha de la ficha de Emilia.
- **Abrir la solicitud completa**, al final de la ficha de Laura: ahí sí salen los ingresos.
- **Descargar resolucion.pdf**: el documento está en blanco.
- **Cerrar sesión** antes de terminar.

## La demo

### Paso 1 de 17 · Pestaña 1 (Familia) · Saluda y presenta el caso · 0:00

1. Desde la lámina 4, **Alt + Tab** para pasar al navegador.
2. Estás en la pestaña 1, arriba del todo. **No toques nada más.**

Se ve: La página de Sofía, *Mi proceso*.

> “Profesora, hoy usted es SENNIAF. Le voy a mostrar el caso de Emilia: tiene siete años, un hermano, y espera una familia. La vamos a seguir con las cuatro personas que usan el sistema. Todos los datos son ficticios.”

### Paso 2 de 17 · Pestaña 1 (Familia) · Quién es Sofía · 0:15

1. Sin hacer clic, pasa el mouse por **Hola, Sofía Méndez Demo** (1).
2. Luego por **Te acompaña: Técnico de Ejemplo** (2).

> “Empezamos por Sofía, que quiere adoptar. Se registró sola desde la página de inicio, sin ir a la oficina, y ya tiene un técnico asignado.”

### Paso 3 de 17 · Pestaña 1 (Familia) · En qué paso va · 0:30

1. Baja un poco con la rueda, hasta ver completo **Tu recorrido**.
2. Pasa el mouse por **¿Qué sigue?** (1) y por los cinco pasos (2). No hay clics.

Se ve: 2 pasos *Completado* y 3 *Pendiente*.

> “Aquí ve qué sigue y en qué paso va: lleva dos de cinco. Ya no tiene que llamar para preguntar.”

> “Y lo que no ve es a propósito: ni datos de niños, ni de otras familias.” ✂

### Paso 4 de 17 · Pestaña 2 (Juez) · El recorrido legal de Emilia · 0:50

1. Cambia a la pestaña 2: **Ctrl + 2**.
2. No bajes: ya está en **Historial jurídico**. Pasa el mouse por las tres etapas, de arriba a abajo (1, 2, 3).

> “Ahora el Juez. Este es el recorrido legal de Emilia: entró en protección, pasó a proceso judicial y fue declarada adoptable.”

### Paso 5 de 17 · Pestaña 2 (Juez) · La resolución del juzgado · 1:00

1. En la misma pantalla, señala el recuadro **Resolución N.º RES-0457-2026** (1), debajo de la tercera etapa.
2. **No** hagas clic en *Descargar resolucion.pdf*.

> “Para llegar ahí, el sistema exigió la resolución del juzgado, con su número, su fecha y el documento. Sin eso, no deja avanzar.”

> “Y estas líneas no se pueden editar ni borrar. Si mañana hay una auditoría, la respuesta está aquí.” ✂

### Paso 6 de 17 · Pestaña 3 (Técnico) · Los tres filtros · 1:20

1. Cambia a la pestaña 3: **Ctrl + 3**.
2. Pasa el mouse por las tres casillas (1). Todavía **no** las toques.

> “Como Emilia ya es adoptable, el Equipo Técnico puede buscarle familia. Los filtros vienen encendidos: sexo, hermanos y necesidades. Por defecto, los hermanos no se separan.”

### Paso 7 de 17 · Pestaña 3 (Técnico) · Buscar familias · 1:35

1. Clic en el botón azul **Buscar familias compatibles** (1), debajo de *Orden*.
2. Baja con la rueda hasta que ese botón quede arriba de la pantalla.

Se ve: La tabla aparece debajo del botón. Sigue en la próxima página.

### Paso 8 de 17 · Pestaña 3 (Técnico) · Salen 2 de 4 familias · 1:40

1. Señala la línea **Criterios** (1), donde dice *2 familias compatibles de 4*.
2. Luego la tabla: **Laura** y **Carlos** (2).

> “Hay cuatro familias esperando. Dos pueden recibir a Emilia y a su hermano. Las otras dos no, y el sistema dice por qué: una por sexo y otra por hermanos.”

### Paso 9 de 17 · Pestaña 3 (Técnico) · Por qué coincide Laura · 1:50

1. En la fila de Laura, señala las cuatro líneas de **Por qué coincide** (1).

> “Cada familia trae sus razones: la edad, la preferencia, los hermanos y cuánto lleva esperando. No es una caja negra.”

### Paso 10 de 17 · Pestaña 3 (Técnico) · Abrir la ficha de Laura · 2:05 ✂

1. Clic en **Ver ficha** (1), a la derecha de Laura.
2. Espera: la pantalla baja sola hasta la ficha.

Se ve: Un recuadro verde: *Laura Rodríguez Demo*.

> “Esta es la ficha de Laura: lo necesario para conversar la propuesta, sin documentos, sin ingresos y sin dirección exacta.” ✂

### Paso 11 de 17 · Pestaña 3 (Técnico) · Cerrar la ficha · 2:15 ✂

1. Clic en **Cerrar ficha** (1), arriba a la derecha de la ficha.
2. Sube con la rueda hasta ver el título **Familias compatibles** y las tres casillas.

Se ve: La ficha se esconde y vuelve la tabla.

### Paso 12 de 17 · Pestaña 3 (Técnico) · Apagar el filtro de hermanos · 2:15 ✂

1. Clic en la casilla **Grupo de hermanos** (1), la del medio. Queda **sin** visto.
2. Clic otra vez en **Buscar familias compatibles** (2).
3. Baja hasta que el botón azul quede arriba.

### Paso 13 de 17 · Pestaña 3 (Técnico) · Ahora salen 3, con aviso · 2:20 ✂

1. Señala *3 familias compatibles de 4* (1).
2. Luego el aviso amarillo (2).

> “¿Y si alguien apaga el filtro de hermanos? Puede, por ejemplo si lo ordena el juzgado. Pero el sistema avisa.” ✂

### Paso 14 de 17 · Pestaña 3 (Técnico) · Cada búsqueda queda escrita · 2:25

1. Baja hasta el final de la tabla y haz clic en **▶ Búsquedas anteriores de este menor** (1). Se abre una lista.
2. Señala la **primera línea**: es la de ahora, con usuario y hora.

> “Y cada búsqueda queda registrada: quién la hizo, con qué criterios y a qué hora. El sistema no asigna niños. Muestra y explica; decide el equipo.”

### Paso 15 de 17 · Pestaña 4 (Admin) · Entrar a la auditoría · 2:40

1. Cambia a la pestaña 4: **Ctrl + 4**.
2. Mientras hablas, clic en la tarjeta **Auditoría del sistema** (1), la de la derecha.

> “Por último, el Administrador. Crea las cuentas, pero no puede ver ni una ficha. Lo que sí ve es la auditoría.”

### Paso 16 de 17 · Pestaña 4 (Admin) · La búsqueda que acabas de hacer · 2:50

1. Señala la **primera fila** de la tabla (1), debajo de los filtros. Dice *Búsqueda de familias compatibles*, *tecnico1*, *EXP-2026-0001*.

> “Esta línea es la búsqueda que hice hace unos segundos. Todo lo que vimos quedó aquí, con usuario, rol, fecha y hora.”

### Paso 17 de 17 · Pestaña 4 (Admin) · Cierre · 3:05

1. Suelta el mouse y mira a la profesora. **No toques nada.**

> “En resumen: la familia sabe en qué va, el Juez decide con respaldo, el equipo encuentra familia en segundos y puede explicar por qué. Y todo queda escrito.”

> “Usted nos preguntó cómo mejorar la trazabilidad y los tiempos sin deshumanizar el proceso. Esta es nuestra respuesta: el sistema ordena, las personas deciden. Muchas gracias.”

Al terminar: vuelve a la presentación, lámina 5. Al final, **Cerrar sesión** en las 4 pestañas.

## Si algo falla

- **Tarda en cargar:** “La base está en la nube y despierta en unos segundos.” Espera y F5.
- **Pide iniciar sesión:** Pasaron 60 minutos. Entra de nuevo, como en la preparación.
- **La pestaña está en otro sitio:** F5 y vuelve a la foto de “déjala así”.
- **Salen 3 familias en la primera búsqueda:** El filtro de hermanos quedó apagado. Pulsa F5 y busca de nuevo.
- **Se cae el internet:** “Se lo muestro con las capturas.” Láminas 4, 5 y 6.
- **La app se detuvo:** IntelliJ ▶, 15 segundos, y sigue hablando mientras carga.

## Si preguntan

- **¿El sistema escoge la familia?** No. Filtra, explica y registra. La propuesta la hace el Equipo Técnico y decide una persona.
- **¿Por qué tiene 4 sesiones abiertas?** Solo para ir rápido en la demo. Cada pestaña tiene su propio acceso y el servidor revisa el rol en cada petición. En la oficina, cada quien entra desde su computadora.
- **¿Una familia puede ver expedientes?** No. Si escribe la dirección, vuelve a Mi proceso, y el servidor le responde 403.
- **¿Dónde están los datos?** En PostgreSQL, en la nube. La aplicación todavía corre en esta laptop y los documentos cifrados están en su disco. Es un riesgo conocido.
- **¿Qué tan probado está?** 139 pruebas automáticas, SonarCloud en A, ZAP sin riesgos altos y JMeter sin errores.
- **¿Hicieron pruebas E2E?** No quedaron automatizadas. El recorrido completo lo hicimos en el navegador, con los cuatro roles.
