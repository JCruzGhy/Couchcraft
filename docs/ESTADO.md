# Estado de Couchcraft

**0.5.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.5.0` · 29 de diciembre de 2026

**Como en consola.** Se fabrica desde una lista, sin mover ingredientes, y cada perfil tiene su aspecto. Está probada con mandos virtuales en
Mac. Falta jugarla en Windows y con mandos físicos: es lo que decide la [0.5.0 estable](#050-estable--probada-en-el-salón).

## Cambios de la 0.5.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Fabricar desde una lista | En la mesa, o en cualquier sitio con la cruceta izquierda. A fabrica uno y X todo lo posible. Usa los menús y las órdenes de Minecraft, así que el servidor no nota nada nuevo. | `crafting`: de seis troncos a un pico de piedra, sin tocar una casilla |
| Skin por perfil | Las 18 de Minecraft o imágenes propias. Se nota al momento. | [ProfileStoreTest](../src/test/java/dev/couchcraft/profile/ProfileStoreTest.java) y `together`, con una de cada |
| Pantallas | La ancha de tres jugadores va en el lado que se quiera. Uno puede tener toda la ventana hasta que otro pulse un botón. | [ScreenPartTest](../src/test/java/dev/couchcraft/context/ScreenPartTest.java) y `together` |
| Opciones por jugador | Salto automático y campo de visión de cada invitado. | `together` |
| Más vibración | Al picar, al romper un bloque, con el arco y con las explosiones, menos cuanto más lejos. | [RumbleTest](../src/test/java/dev/couchcraft/input/RumbleTest.java) y `together`, que mide la fuerza. Falta sentirla en un mando real |
| Ir con un compañero | En el menú de pausa, también entre dimensiones. | `together` |

Decisiones tomadas:

- **Recetas sin desbloquear:** no salen, porque el servidor no las coloca. Se aprenden al coger un ingrediente, así que casi nunca se nota.
- **Skins y LAN:** quien entra por LAN ve la skin que Minecraft asigna a cada invitado. Para enseñarle la elegida haría falta que también
  tuviera el mod.
- **Otros mods:** no se ha copiado código. Legacy4J (MIT) es el más parecido a la idea, pero su versión más nueva en Modrinth es para 26.1.2.

## Cambios de la 0.4.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Continuar | Botón en el menú principal que abre el último mundo. Un mando libre puede pulsar START antes o mientras carga, y elige perfil en cuanto el mundo está abierto. | `return`: P1 sale, pulsa Continuar y P2 aparece sin tocar nada más |
| Cursor de los menús | El stick y la cruceta van de un botón o casilla al siguiente. El cursor sigue a lo que tiene debajo si se mueve, y empieza en el primer botón, o en No si hay que confirmar algo. L3 lo suelta. | [MenuTargetsTest](../src/test/java/dev/couchcraft/input/MenuTargetsTest.java), [MenuCursorTest](../src/test/java/dev/couchcraft/input/MenuCursorTest.java) y `menus`, que se juega con el stick |
| Cursor de P1 | Tiene el suyo cuando usa mando. El puntero del ratón se esconde y vuelve al moverlo. | `return` y `controllers`. Falta comprobar en Windows que el puntero se esconde y vuelve |
| Teclado en todas partes | Sale al pulsar A en cualquier texto: yunque, libros, buscadores y, en principio, los de otros mods. | [FloatingKeyboardTest](../src/test/java/dev/couchcraft/gui/FloatingKeyboardTest.java), `menus` y `return`, que escribe el nombre de un mundo nuevo |
| Pausa al perder un mando | La partida se detiene hasta que vuelve, se sustituye con START o alguien sigue sin esperar. No en un mundo abierto a LAN. Si el mando de P1 llevaba un minuto quieto, no cuenta. | Sesión y `return` |
| Botones en pantalla | Qué hace cada botón en ese momento, con los botones y símbolos de cada jugador. Se quita en sus controles. | `menus` |
| Ayuda para apuntar | La cámara gira a menos de la mitad de velocidad sobre una criatura, hasta 24 bloques y sin paredes por medio. Apagada de fábrica. | `menus`: 2,3 grados con ella y 5,0 sin ella en el mismo gesto |
| Dibujo del mando | Sale la primera vez que se juega con un perfil, y en sus controles. | [ProfileStoreTest](../src/test/java/dev/couchcraft/profile/ProfileStoreTest.java) y `controllers`, con los dos dibujos |
| Etapas de cada invitado | Eligiendo, entrando, jugando y fuera. Nombre, perfil e identificador cambian juntos. | [GuestStageTest](../src/test/java/dev/couchcraft/context/GuestStageTest.java) y todas las partidas |

## Cambios de la 0.3.0-beta.2

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Controles por perfil | Velocidad en cada eje, inversión, sticks intercambiados, zona muerta, cursor y vibración. Un perfil sin cambios usa los de P1. Los ajustes de versiones anteriores se conservan. Si dos jugadores abren los mismos, quien no toca nada no pisa los cambios del otro. | [CouchConfigTest](../src/test/java/dev/couchcraft/config/CouchConfigTest.java), [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) y en partida |
| Botones a elegir | Si el botón ya tiene una acción, se intercambian. START es fijo. | [ControlSettingsTest](../src/test/java/dev/couchcraft/config/ControlSettingsTest.java) y en partida |
| Símbolos del mando | Los avisos y los controles muestran los de Xbox, PlayStation o Nintendo, según el mando que detecta SDL. | [PadButtonTest](../src/test/java/dev/couchcraft/input/PadButtonTest.java). En partida solo se han visto los de Xbox. |
| Cruceta en los menús | Va al botón más cercano en esa dirección y desplaza las listas. En los inventarios sigue yendo de casilla en casilla. | [MenuTargetsTest](../src/test/java/dev/couchcraft/input/MenuTargetsTest.java) y en partida, con ocho perfiles |
| Teclado en pantalla | El de los nombres sirve también para el chat y los carteles, con acentos y signos. | En partida: P1 lee el mensaje de P2, y el cartel guarda lo escrito |
| Reconexión | Un mando que se desconecta vuelve solo a su jugador, también a P1. Si se le quitó en los ajustes, queda libre. | [ReturningControllerTest](../src/test/java/dev/couchcraft/context/ReturningControllerTest.java) y en partida |
| Segundo plano | Ajuste para que los mandos no hagan nada con otra ventana delante. De fábrica siguen funcionando. | En partida, avisando al juego de que la ventana pierde el foco |
| Batería | Se ve en la lista de mandos si el mando la indica. | Sin probar: los mandos virtuales no tienen batería |
| Créditos | Mantener A los acelera. | En partida |

## Cambios de la 0.3.0-beta.1

| Incidencia | Cambio | Comprobación |
| --- | --- | --- |
| [R1 · Perfiles](REVISION-26.4.1.md#r1-un-perfil-activo-se-puede-borrar) | Al confirmar se comprueban la identidad y el uso del perfil. Un selector antiguo no puede usar un perfil eliminado aunque se vuelva a crear con el mismo UUID. | [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) cubre el borrado, el cambio de nombre y la selección tardía. |
| [R2 · Pantallas](REVISION-26.4.1.md#r2-elegir-la-pantalla-de-un-jugador-que-acaba-de-salir-provoca-una-excepción) | El selector cancela el intercambio si cambia el reparto. Se validan los índices antes de modificar el orden. | [SwapScreensTest](../src/test/java/dev/couchcraft/context/SwapScreensTest.java) reproduce la baja del jugador y la desaparición del destino. |
| [R3 · Guardado](REVISION-26.4.1.md#r3-un-fallo-de-escritura-deja-el-perfil-solo-en-memoria) | Los cambios se confirman después de guardar. Si falla la escritura, se avisa al jugador y se conservan los valores previos. Hay dos [copias recuperables de perfiles](AJUSTES.md#si-falla-el-guardado). | Fallos de escritura, reintento, reapertura y recuperación del UUID en [perfiles](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) y [ajustes](../src/test/java/dev/couchcraft/config/CouchConfigTest.java). |
| [R5 · Idiomas](REVISION-26.4.1.md#r5-el-español-regional-puede-volver-al-inglés) | Se carga el español después del inglés y antes de las personalizaciones regionales. | [TranslationsTest](../src/test/java/dev/couchcraft/gui/TranslationsTest.java) usa el cargador de Minecraft con `es_mx`, `es_ar` y `es_es` y una traducción de usuario. |
| [R6 · Mandos](REVISION-26.4.1.md#r6-la-desconexión-de-un-mando-puede-dejar-un-clic-pendiente-o-asignar-mal-el-mando-nuevo) | Se liberan las bajas antes de ofrecer mandos nuevos. Cada jugador suelta su clic y reinicia la combinación de salida al cambiar de mando. | [SessionSuite](../src/dev/java/dev/couchcraft/dev/SessionSuite.java) prueba la reasignación con X pulsado, la desconexión con A y la sustitución con START en el mismo ciclo. |
| [R8 · Prism](REVISION-26.4.1.md#r8-el-despliegue-en-prism-puede-sobrescribir-otro-mod-con-el-mismo-nombre-de-archivo) | Se comprueba el JAR de destino antes de copiar y se usa un archivo provisional único. | [DeployModTest](../src/test/java/dev/couchcraft/tools/DeployModTest.java) verifica que otro mod, una versión superior y un archivo no identificable quedan intactos. |
| [R9 · Mundos de prueba](REVISION-26.4.1.md#r9-la-sesión-automática-puede-actuar-en-un-mundo-existente) | Los guiones usan `run/automated/` con sus propios ajustes, perfiles y mundos. Solo reabren mundos marcados para sesión o para arena, según corresponda. | [TestWorldTest](../src/test/java/dev/couchcraft/dev/TestWorldTest.java) comprueba marcas ausentes, incompletas e incompatibles. La sesión reabrió su propio mundo y rechazó otro sin marca. Los archivos de ese mundo y de perfiles conservaron el mismo SHA-256. |

### Cambios de la 0.3.0-beta.1 pendientes de comprobar en su entorno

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
| 0.5.0-beta.1 en macOS, Java 25 | `./gradlew build --offline`. Pasaron 592 ejecuciones de `test` y 118 de `compatTest`, sin omisiones. |
| Partidas de la 0.5.0-beta.1 | macOS, sin Sodium ni Iris y con mandos virtuales. Sin fallos en la última de cada una: 16 comprobaciones de `crafting`, 18 de `together`, 18 de la sesión, 25 de `return`, 24 de `controllers`, 27 de `menus` y 53 de `gameplay` (`screens`, `views`, `blocks` y `leaving`). `crafting` también en español. |
| JAR de la 0.5.0-beta.1 | `couchcraft-0.5.0-beta.1.jar` verificado sin las herramientas de pruebas o despliegue. |
| 0.4.0-beta.1 en macOS, Java 25 | `./gradlew build --offline`. Pasaron 293 ejecuciones de `test` y 108 de `compatTest`, sin omisiones. |
| Partidas de la 0.4.0-beta.1 | macOS, sin Sodium ni Iris y con mandos virtuales. Sin fallos: 18 comprobaciones de la sesión, 25 de `return`, 24 de `controllers`, 27 de `menus` y 53 de `gameplay` (`screens`, `views`, `blocks` y `leaving`). `controllers` y `menus` también en español. |
| JAR de la 0.4.0-beta.1 | `couchcraft-0.4.0-beta.1.jar` verificado sin las herramientas de pruebas o despliegue. |
| Beta 2 en macOS, Java 25 | `./gradlew build --offline --rerun-tasks`. Pasaron 268 ejecuciones de `test` y 102 de `compatTest`, sin omisiones. |
| Partidas de la beta 2 | macOS, Vulkan, en español, sin Sodium ni Iris y con mandos virtuales. Sin fallos: 33 comprobaciones de la sesión, 17 de `controllers` y 53 de `gameplay` (`blocks`, `views` y `dimensions`). |
| JAR de la beta 2 | `couchcraft-0.3.0-beta.2.jar` verificado sin las herramientas de pruebas o despliegue. |
| Beta 1 en macOS, Java 25 | `./gradlew build --offline --rerun-tasks`. Pasaron 241 ejecuciones de `test` y 98 de `compatTest`, sin omisiones. Las tareas comparten pruebas de mixins. |
| Sesión de la beta 1 | 33 comprobaciones correctas, 0 fallos en macOS, Vulkan y `es_mx`, con hasta cuatro jugadores y mandos SDL virtuales. Tras salir y volver a entrar, P2 conservó el UUID y la ranura seleccionada con el nuevo nombre Steve. |
| JAR de la beta 1 | `couchcraft-0.3.0-beta.1.jar` verificado sin las herramientas de pruebas o despliegue. |
| Revisión de la alfa `ac46d3c` | Pasaron 228 ejecuciones de `test` y 96 de `compatTest`. Las cinco reproducciones temporales de entonces ya tienen pruebas en el repositorio. |
| Partidas anteriores de esta rama | Mac, Vulkan, mandos virtuales y un paquete mínimo de shaders con cuatro jugadores en tres dimensiones. |
| [Port anterior, 24 de diciembre](PORTING-26.4.1.md) | Se documentaron 18 configuraciones, Vulkan y OpenGL, doce paquetes de shaders y dos mandos físicos en Prism. |

Para repetir la partida, ejecutar `./gradlew runClient -PcouchDev=Sesion` con Java 25. Con `-PcouchSuite=controllers`, `menus`, `return`,
`crafting` o `together` se juega cada una de las otras en un minuto más o menos. Los guiones se mueven por los menús con la cruceta o el stick, así que lo que no se alcanza
con el mando cuenta como fallo. Las capturas se guardan en `run/automated/couchcraft-dev/` y el registro en
`run/automated/logs/latest.log`. Los datos de este directorio son de prueba y pueden cambiar entre ejecuciones. Usar otro nombre de mundo
para `gameplay` y `shaders`.

### Validaciones pendientes en la rama actual

- [ ] Jugar en Windows y Linux. Comprobar la selección de pantalla con mando.
- [ ] Probar dos, tres y cuatro mandos físicos, incluida la vibración, las luces, la batería y la reconexión sin pulsar nada.
  En Windows, comprobar que un mando sin número de serie se reconoce al volver a conectarlo.
- [ ] Ver los símbolos con un mando real de PlayStation y con uno de Nintendo. Los de PlayStation ya se han visto con un mando virtual.
- [ ] Escribir un cartel colgante y un comando con sugerencias desde el mando.
- [ ] Repetir Vulkan y OpenGL donde estén disponibles, sin mods adicionales, con Sodium y con Sodium e Iris.
- [ ] Probar un paquete real de shaders y otro que falle en una sola dimensión. Comprobar que los demás conservan los shaders.
- [ ] Escuchar el sonido en varias dimensiones y la música de los créditos. Las sesiones automáticas anteriores iban en silencio.
- [ ] Comprobar los permisos con otra persona por LAN, incluido un nombre que coincida con el de un invitado.
- [ ] Ver en partida la fuente Unicode y el español regional con Fabric API. Los avisos de entrada rechazada y de guardado fallido ya se han visto.
- [x] Verificar la [compilación de Windows en GitHub Actions](../.github/workflows/build.yml). La de `cebb9c1` compiló y pasó `test` y
  `compatTest`. No abre el juego.
- [ ] Medir memoria, VRAM y tiempos de fotograma en una partida larga con entradas, salidas y cambios de dimensión.

## Mejoras ya incorporadas

### Partida y mandos

- Con cuatro jugadores, START permite sustituir un mando desconectado por otro. R6 cubre los casos simultáneos.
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

## Plan de versiones

**Meta:** que dos personas jueguen en la tele, con un PC con Windows, tan cómodas como en una consola, a inicios de febrero de 2027.
La referencia es [Splitscreen Co-op](https://www.curseforge.com/minecraft/mc-mods/splitscreen-co-op): igualarlo jugando con mando y
superarlo al fabricar.

Las versiones van por orden de importancia: si falta tiempo, se recorta por el final. Este plan sustituye al de la
[revisión de la alfa](REVISION-26.4.1.md#plan-de-versiones-propuesto).

### 0.5.0 estable · Probada en el salón

**Terminada cuando** dos personas jueguen una tarde entera en Windows, en la tele y con sus mandos, sin tocar el teclado ni el ratón y sin
fallos que corten la partida.

Qué probar esa tarde, con los dos mandos y sin mods de mando como Controlify:

- [ ] **Empezar.** Encender el mando de P1, pulsar un botón en el menú principal y abrir el mundo con Continuar. Pulsar START en el otro
  mientras carga.
- [ ] **Inventario.** Coger, mover, partir y tirar cosas, cambiar de pestaña y usar el libro de recetas, con el stick y con la cruceta.
- [ ] **Puntero de P1.** Comprobar que no se ve mientras usa el mando, y que vuelve al mover el ratón.
- [ ] **Escribir.** En un yunque, un libro y un buscador, y el nombre al crear un mundo.
- [ ] **Perder un mando.** Apagarlo en mitad de la partida y encenderlo otra vez. Repetir y seguir con START en otro, si hay.
- [ ] **Avisos.** Ver si los botones en pantalla se leen desde el sofá, si ayudan o estorban, y si los símbolos son los de cada mando.
- [ ] **Dibujo del mando.** Crear un perfil nuevo y ver si se entiende desde el sofá.
- [ ] **Apuntar.** Probar con la ayuda y sin ella, con espada y con arco.
- [ ] **Fabricar.** Empezar un mundo y llegar a las herramientas de piedra solo con la lista. Ver si se entiende sin explicarla.
- [ ] **Aspecto.** Elegir una skin para cada invitado y añadir una propia.
- [ ] **Encontrarse.** Alejarse e ir con el otro desde el menú de pausa. Dar toda la ventana a uno y volver.
- [ ] **Mandos.** Luces y batería, y si la vibración al picar gusta o cansa.
- [ ] **Salir.** Guardar y salir desde el mando, y volver al día siguiente con todo en su sitio.

Después:

- [ ] Apuntar aquí lo que falle o moleste. Lo que moleste va antes que la 0.6.0.
- [ ] Completar las [validaciones pendientes](#validaciones-pendientes-en-la-rama-actual) de Windows y de mandos físicos.
- [ ] Publicar la versión verificada.

### 0.6.0 · Rendimiento y calidad

- [ ] Medir el coste de cambiar de contexto, procesar sonidos, dibujar el cursor y mantener una vista de Iris por jugador.
- [ ] Probar resolución interna, distancia y partículas por jugador conservando la interfaz a resolución nativa.
- [ ] Separar las operaciones de perfiles del almacenamiento y reducir el estado estático compartido.
- [ ] Evaluar formato, análisis estático y cobertura. Los datos del menú ya usan tipos explícitos.
- [ ] Automatizar la [matriz de compatibilidad](REVISION-26.4.1.md#compatibilidad) con un comando.
- [ ] Añadir diagnóstico exportable de mods, versiones, motor gráfico y shaders. Evaluar primero Controlify.

### 0.7.0 · Con mods

**Terminada cuando** dos jugadores usen con mando los mods elegidos y esté escrito qué funciona y qué no en cada uno.

- [ ] **Menú radial.** Acceso desde el mando a las teclas que añaden otros mods. Hoy un invitado no puede usarlas.
- [ ] **Lista de mods.** Elegir los que se van a jugar y comprobar que existen para Fabric y Minecraft 26.4.1.
- [ ] **Mods de contenido.** Probar con dos jugadores animales, bloques, biomas y estructuras. Deberían dar pocos problemas.
- [ ] **Mods complicados.** Armas, Epic Fight, Create, Distant Horizons y parecidos. Suelen dar por hecho que hay un solo jugador.
  Ir de uno en uno y apuntar aquí los que pidan demasiado trabajo.
- [ ] Evaluar el resto de [integraciones candidatas](REVISION-26.4.1.md#próximas-integraciones-que-conviene-evaluar).

### Fuera del plan

Otras versiones de Minecraft, giroscopio y gatillos adaptativos. Es mucho mantenimiento y aporta poco a una partida en el sofá.
