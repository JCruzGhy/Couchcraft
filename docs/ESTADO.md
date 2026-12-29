# Estado de Couchcraft

**0.3.0-beta.1** · Minecraft 26.4.1 · Rama `fix/revision-26.4.1` · 29 de diciembre de 2026

**Beta local de estabilidad.** Se han corregido los cinco fallos reproducidos en la [revisión de la alfa](REVISION-26.4.1.md). También se ha reproducido y corregido una reconexión que entregaba el mando de P2 a P3.
La validación de teclado en Windows y Linux y la prueba con otra persona por LAN siguen abiertas.

## Cambios de la beta

| Incidencia | Cambio | Comprobación |
| --- | --- | --- |
| [R1 · Perfiles](REVISION-26.4.1.md#r1-un-perfil-activo-se-puede-borrar) | Al confirmar se comprueban la identidad y el uso del perfil. Un selector antiguo no puede usar un perfil eliminado aunque se vuelva a crear con el mismo UUID. | [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) cubre el borrado, el cambio de nombre y la selección tardía. |
| [R2 · Pantallas](REVISION-26.4.1.md#r2-elegir-la-pantalla-de-un-jugador-que-acaba-de-salir-provoca-una-excepción) | El selector cancela el intercambio si cambia el reparto. Se validan los índices antes de modificar el orden. | [SwapScreensTest](../src/test/java/dev/couchcraft/context/SwapScreensTest.java) reproduce la baja del jugador y la desaparición del destino. |
| [R3 · Guardado](REVISION-26.4.1.md#r3-un-fallo-de-escritura-deja-el-perfil-solo-en-memoria) | Los cambios se confirman después de guardar. Si falla la escritura, se avisa al jugador y se conservan los valores previos. Hay dos [copias recuperables de perfiles](AJUSTES.md#si-falla-el-guardado). | Fallos de escritura, reintento, reapertura y recuperación del UUID en [perfiles](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) y [ajustes](../src/test/java/dev/couchcraft/config/CouchConfigTest.java). |
| [R5 · Idiomas](REVISION-26.4.1.md#r5-el-español-regional-puede-volver-al-inglés) | Se carga el español después del inglés y antes de las personalizaciones regionales. | [TranslationsTest](../src/test/java/dev/couchcraft/gui/TranslationsTest.java) usa el cargador de Minecraft con `es_mx`, `es_ar` y `es_es` y una traducción de usuario. |
| [R6 · Mandos](REVISION-26.4.1.md#r6-la-desconexión-de-un-mando-puede-dejar-un-clic-pendiente-o-asignar-mal-el-mando-nuevo) | Se liberan las bajas antes de ofrecer mandos nuevos. Cada jugador suelta su clic y reinicia la combinación de salida al cambiar de mando. | [SessionSuite](../src/dev/java/dev/couchcraft/dev/SessionSuite.java) prueba la reasignación con X pulsado, la desconexión con A y la sustitución con START en el mismo ciclo. |
| [R8 · Prism](REVISION-26.4.1.md#r8-el-despliegue-en-prism-puede-sobrescribir-otro-mod-con-el-mismo-nombre-de-archivo) | Se comprueba el JAR de destino antes de copiar y se usa un archivo provisional único. | [DeployModTest](../src/test/java/dev/couchcraft/tools/DeployModTest.java) verifica que otro mod, una versión superior y un archivo no identificable quedan intactos. |
| [R9 · Mundos de prueba](REVISION-26.4.1.md#r9-la-sesión-automática-puede-actuar-en-un-mundo-existente) | Los guiones usan `run/automated/` con sus propios ajustes, perfiles y mundos. Solo reabren mundos marcados para sesión o para arena, según corresponda. | [TestWorldTest](../src/test/java/dev/couchcraft/dev/TestWorldTest.java) comprueba marcas ausentes, incompletas e incompatibles. La sesión reabrió su propio mundo y rechazó otro sin marca. Los archivos de ese mundo y de perfiles conservaron el mismo SHA-256. |

### Cambios pendientes de comprobar en su entorno

- [ ] **[R4 · Teclado](REVISION-26.4.1.md#r4-el-teclado-de-p1-podría-afectar-a-un-invitado-en-windows-y-linux).** Solo el ratón real de P1 restaura las teclas físicas al cerrar un menú.
  Reproducido en Mac imitando a Windows: sin el cambio, P2 se quedaba andando al cerrar el inventario si P1 mantenía W; con él, no.
  Falta confirmarlo en Windows y Linux, también con salto y agachado.
- [ ] **[R7 · LAN](REVISION-26.4.1.md#r7-el-cliente-consulta-la-lista-de-jugadores-del-servidor-integrado-desde-otro-hilo).** El selector consulta la lista local de P1. El servidor comprueba de nuevo el nombre
  y el UUID en su propio hilo antes de admitir al invitado. Si lo rechaza, P1 recibe el motivo. Simulado con un nombre que ya
  estaba en el servidor y que P1 aún no conocía: se rechaza y no se expulsa a nadie. Falta probarlo con otra persona por LAN
  y verificar que no comparte permisos con los invitados.

## Qué se ha comprobado

| Alcance | Resultado registrado |
| --- | --- |
| Beta local en macOS, Java 25 | `./gradlew build --offline --rerun-tasks`. Pasaron 241 ejecuciones de `test` y 98 de `compatTest`, sin omisiones. Las tareas comparten pruebas de mixins. |
| Sesión de la beta | 33 comprobaciones correctas, 0 fallos en macOS, Vulkan y `es_mx`, con hasta cuatro jugadores y mandos SDL virtuales. Tras salir y volver a entrar, P2 conservó el UUID y la ranura seleccionada con el nuevo nombre Steve. |
| JAR de la beta | `couchcraft-0.3.0-beta.1.jar` verificado sin las herramientas de pruebas o despliegue. |
| Revisión de la alfa `ac46d3c` | Pasaron 228 ejecuciones de `test` y 96 de `compatTest`. Las cinco reproducciones temporales de entonces ya tienen pruebas en el repositorio. |
| Partidas anteriores de esta rama | Mac, Vulkan, mandos virtuales y un paquete mínimo de shaders con cuatro jugadores en tres dimensiones. |
| [Port anterior, 24 de diciembre](PORTING-26.4.1.md) | Se documentaron 18 configuraciones, Vulkan y OpenGL, doce paquetes de shaders y dos mandos físicos en Prism. |

Para repetir la partida, ejecutar `./gradlew runClient -PcouchDev=BetaSession` con Java 25. Las capturas se guardan en
`run/automated/couchcraft-dev/` y el registro en `run/automated/logs/latest.log`. Los datos de este directorio
son de prueba y pueden cambiar entre ejecuciones. Usar otro nombre de mundo para `gameplay` y `shaders`.

### Validaciones pendientes en la rama actual

- [ ] Jugar en Windows y Linux. Comprobar la selección de pantalla con mando.
- [ ] Probar dos, tres y cuatro mandos físicos, incluida la vibración, las luces y la reconexión.
- [ ] Repetir Vulkan y OpenGL donde estén disponibles, sin mods adicionales, con Sodium y con Sodium e Iris.
- [ ] Probar un paquete real de shaders y otro que falle en una sola dimensión. Comprobar que los demás conservan los shaders.
- [ ] Escuchar el sonido en varias dimensiones y la música de los créditos. Las sesiones automáticas anteriores iban en silencio.
- [ ] Comprobar los permisos con otra persona por LAN, incluido un nombre que coincida con el de un invitado.
- [ ] Ver en partida la fuente Unicode y el español regional con Fabric API. Los avisos de entrada rechazada y de guardado fallido ya se han visto.
- [ ] Verificar el resultado de la [compilación de Windows en GitHub Actions](../.github/workflows/build.yml).
- [ ] Medir memoria, VRAM y tiempos de fotograma en una partida larga con entradas, salidas y cambios de dimensión.

## Mejoras ya incorporadas

### Partida y mandos

- Con cuatro jugadores, START permite recuperar un mando desconectado después de que se detecte la baja. R6 cubre los casos simultáneos.
- El selector avisa de conflictos de perfil al intentar entrar. El estado de agachado se conserva al abrir menús y se limpia al perder el mando.
- La selección de pantalla intercambia solo las dos vistas elegidas mientras ambos jugadores siguen presentes.
- El español regional respeta las traducciones del paquete de recursos del jugador.
- El aviso de entrada deja espacio para la barra de objetos. Al salir con invitados se recalcula la escala del menú principal, incluida la lógica de fuente Unicode.
- El sonido distingue repeticiones cercanas y dimensiones. Los permisos de los invitados se comprueban por UUID.

### El End

- Quienes están en el End ven los créditos juntos al cruzar el portal por primera vez. Cada jugador puede cerrarlos con B.
  Quien está en otra dimensión sigue jugando y los verá al cruzar el portal.
- Los créditos comparten música y el poema usa el nombre de cada lector.

### Perfiles, ajustes e integraciones

- La carga filtra duplicados y migra los nombres antiguos conservando sus identificadores. Las operaciones desde menús abiertos se revisan en R1.
- Se limitan los valores fuera de rango y se intenta copiar el contenido inválido a `.broken.json`. Si no se puede escribir, se descarta la edición y se muestra un aviso.
- Iris identifica en el registro al jugador y la dimensión cuando falla un paquete. Una prueba verifica los campos que necesita Dynamic Crosshair.
- El README avisa de que la convivencia con Controlify sigue sin comprobarse.

### Desarrollo

- `Couch`, `Guests`, `PadOwners` y `ScreenLayout` separan el contexto activo, las entradas y salidas, los mandos y las vistas.
  Se ha reducido la duplicación en menús y controles.
- Hay pruebas unitarias, de traducciones y de aplicación de mixins con y sin las dependencias opcionales.
- El JAR incluye la licencia. Las herramientas de `src/dev` y `src/tools` quedan fuera. El wrapper `gradlew` es ejecutable.
- Las sesiones automáticas finalizan con error si una comprobación falla. La arena se puede ejecutar por partes.
  Las capturas usan nombres descriptivos y las de los créditos esperan a que aparezca texto.
- Todas las suites verifican la marca del mundo antes de reabrirlo.
- `deployToPrism` comprueba que la carpeta existe y limpia versiones por identificador. R8 cubre las colisiones de nombre antes de copiar.

## Siguientes mejoras propuestas

El [plan de versiones](REVISION-26.4.1.md#plan-de-versiones-propuesto) es orientativo.

### 0.3.0-beta.2 · Experiencia con mando

- [ ] Guardar sensibilidad, ejes, inversión, zona muerta, vibración y asignación de botones por perfil.
- [ ] Mostrar símbolos de Xbox, PlayStation o Nintendo y permitir navegar y elegir perfil con la cruceta.
- [ ] Reutilizar el teclado en pantalla para chat y carteles de invitados.
- [ ] Recuperar automáticamente mandos conocidos y ofrecer una opción para ignorarlos en segundo plano.
- [ ] Mostrar batería cuando el mando lo permita y acelerar los créditos con el mando.

### 0.3.0 estable · Calidad y compatibilidad

- [ ] Encapsular el estado de cada invitado, modelar las etapas de conexión y separar las operaciones de perfiles del almacenamiento.
- [ ] Reducir el estado estático compartido y evaluar formato, análisis estático y cobertura. Los datos del menú ya usan tipos explícitos.
- [ ] Publicar versiones verificadas y automatizar la [matriz de compatibilidad](REVISION-26.4.1.md#compatibilidad) con un comando.
- [ ] Añadir diagnóstico exportable de mods, versiones, motor gráfico y shaders. Evaluar primero Controlify.
- [ ] Completar las validaciones de plataforma, hardware y partidas largas indicadas arriba.

### 0.4.0 · Personalización y rendimiento

- [ ] Añadir skins por perfil, más distribuciones para tres jugadores y pantalla completa temporal para uno.
- [ ] Medir el coste de cambiar de contexto, procesar sonidos, dibujar el cursor y mantener una vista de Iris por jugador.
- [ ] Probar resolución interna, distancia y partículas por jugador conservando la interfaz a resolución nativa.
- [ ] Evaluar las [integraciones candidatas](REVISION-26.4.1.md#próximas-integraciones-que-conviene-evaluar) según la disponibilidad de versiones.
