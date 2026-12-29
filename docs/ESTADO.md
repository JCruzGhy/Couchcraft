# Estado de Couchcraft

**0.8.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.8.0` · 29 de diciembre de 2026

**Perfiles y optimización, por empezar.** Sigue faltando jugar con mandos físicos para decidir la [versión estable](#estable--probada-en-el-salón).

## Cambios de la 0.8.0-beta.1

- **Lo que viene:** que [cualquiera pueda empezar la partida](PERFILES.md) y [optimizar](#080--perfiles-y-optimización). Es una propuesta, sin hacer.
- **Radiante va aparte.** Con dos jugadores va a unos 25 FPS y mezcla los mundos si se separan: [medidas y plan de trabajo](RADIANTE.md).
- Las partidas de prueba se juegan a 2560 × 1440. Los FPS de versiones anteriores son a 1600 × 900 y no se pueden comparar.
- `gradlew.bat matrix` juega 10 partidas en vez de 21. Las largas para cuatro jugadores se piden con `-PcouchPlayers=4`, y hacen falta antes de
  publicar una versión: cuatro jugadores tienen que seguir funcionando.

## Cambios de la 0.7.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Teclas de otros mods | Mantener **BACK** saca una rueda con las teclas que añaden los mods, una página por mod. El stick de mirar elige y al soltar se pulsa, solo para ese jugador. Sin mods con teclas no cambia nada. | [KeyWheelTest](../src/test/java/dev/couchcraft/input/KeyWheelTest.java), [ModKeysTest](../src/test/java/dev/couchcraft/input/ModKeysTest.java), `controllers` y todas las teclas de los mods probados |
| Distant Horizons | Cada jugador tiene su horizonte. Antes, si se separaban, ninguno lo tenía; si uno iba al End, el del otro se quedaba a oscuras; y a veces, al entrar un invitado, la hierba lejana se quedaba gris para todos. | `mods`, parte `horizon`, que mide cuánto horizonte tiene cada uno, y `gameplay` con cuatro jugadores en tres mundos |
| Mapa del mundo de Xaero | Al entrar un invitado se cerraba el mapa de P1. Ahora sigue abierto, y los invitados ven ese mismo mapa: el mod no deja tener dos del mismo mundo. | `gradlew.bat compatTest` y una prueba aparte, con P2 lejos y en el Nether |
| Mods de contenido y gráficos | Probados con dos jugadores: [cuáles y qué se ha visto](MODS.md). No han necesitado cambios. | Partida nueva `mods`, que encuentra sola lo que añade cada mod |

Decisiones tomadas:

- **La lista de partida era para la 26.3.** Macaw's, Alex's Mobs y Caves, Create Fly, Sophisticated Backpacks, Naturalist y Better Combat no han
  salido para la 26.4. Donde había algo parecido se ha probado eso.
- **Teclas que hay que mantener:** la rueda da un toque. Mantener una pediría otro botón, y no queda ninguno libre.

## Cambios de la 0.6.1-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Controles y perfiles | Al volver de «Ver el mando» se sigue editando una copia. Si falla el guardado de la guía se avisa y se espera a la próxima entrada para enseñarla otra vez. Se conserva la prioridad del mando exacto sobre otro del mismo modelo. | [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) y `controllers` |
| Menús que siguen abiertos | Al confirmar se comprueba que el viaje sigue permitido, que el jugador sigue ahí y que el mando continúa conectado. Pulsar y soltar un botón usan el mismo clic, también al desconectar el mando. | `session`, `menus` y `together` |
| Partidas de prueba | Si falla la creación de perfiles, el paso falla sin quedarse en bucle. Los guiones comparten la conexión del mando y la espera de jugadores, esperan su identificador SDL y comprueban que se abre el selector de perfiles. | [PlayersTest](../src/test/java/dev/couchcraft/dev/PlayersTest.java), `controllers`, `return` y `endurance` |
| Fabricación | Al cambiar el recetario se actualizan las alternativas de cada objeto y desaparecen las recetas retiradas. Los objetos que siguen en la lista conservan sus botones y su orden relativo. | `crafting` con palos de bambú y de tablones |

## Cambios de la 0.6.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Sonidos de cada mundo | Un sonido suena mientras quede alguien en alguno de los mundos donde está. Antes, cuando P1 cambiaba de dimensión, los demás dejaban de oír el agua, las vagonetas o un tocadiscos. | `gameplay` y [SoundCopiesTest](../src/test/java/dev/couchcraft/sound/SoundCopiesTest.java) |
| Viajar con shaders | Cada vez que alguien cambiaba de dimensión se paraba la imagen de todos más de un segundo. Ahora casi no se nota: de 2,1 s a 0,18 con dos viajando a la vez, en Vulkan. | `endurance` con Iris y Complementary |
| Entrar a la vez | Con Fabric API, si dos invitados entraban en el mismo instante, uno podía salir expulsado. Ahora entran de uno en uno, cada uno con su perfil ya reservado. | [GuestStageTest](../src/test/java/dev/couchcraft/context/GuestStageTest.java) y `endurance`, donde entran tres de golpe |
| Copiar diagnóstico | En los ajustes. Copia versiones, gráfica, shaders, mandos y mods. No dice quién juega, ni carpetas ni números de serie. | `return` |
| Todas las combinaciones con un comando | `gradlew.bat matrix` juega 18 partidas, de dos en dos, y deja una tabla con los resultados. | [PlayMatrixTest](../src/test/java/dev/couchcraft/tools/PlayMatrixTest.java) y la [tabla de abajo](#qué-se-ha-comprobado) |
| Reglas de estilo | Las de `.claude/rules/code.md` que se pueden comprobar rompen la compilación. | Un archivo mal escrito a propósito |

## Primera ronda en Windows, después de la 0.5.0-beta.1

Todas las partidas automáticas, en un PC con Windows 11 y una RTX 5080. Lo que salió:

| Incidencia | Cambio | Comprobación |
| --- | --- | --- |
| Cada invitado que se iba, o cambiaba de dimensión, podía dejar en memoria su mundo entero, unos 47 MB, y su sonido seguía para siempre: si se iba buceando, el agua no callaba | Lo que suena en un mundo termina cuando ya no hay nadie en él. No depende de Windows: viene de la 0.1.0 del mod original. | `endurance`, que mide la memoria en cada vuelta, y `gameplay`, donde P2 se va buceando |
| Un mando de Xbox o parecido que se desconecta podía no volver a su jugador | Windows no da su número de serie ni dónde está enchufado, solo un turno del 0 al 3 que puede ser otro al reconectar. Ahora basta con que sea el mismo modelo y acabe de conectarse. Uno igual que ya estaba en la mesa no cuenta. El perfil se propone igual. | [DeviceKeyTest](../src/test/java/dev/couchcraft/input/DeviceKeyTest.java), [ReturningControllerTest](../src/test/java/dev/couchcraft/context/ReturningControllerTest.java) y [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java). **Falta hacerlo con un mando real** |
| En los ajustes, un mando salía con dos números: «1 · XInput Controller #2» | Solo sale el de la lista. | [GamepadsTest](../src/test/java/dev/couchcraft/input/GamepadsTest.java) |
| Al escribir en el chat con mando, las ayudas de los botones tapaban el texto | Mientras se escribe, van arriba, junto al teclado. | Capturas de `controllers` |
| Con el mando no se podía elegir un comando sugerido | Tecla **Completar** en el teclado del chat. | `controllers`: con «/see» y Completar sale «/seed» |
| «Espacio» no cabía en su tecla si había seis en la fila | Cada tecla ocupa según lo que dice. | Capturas de `controllers` y `menus` |
| El aviso «Mando: START…» tapaba botones, como Cancelar al crear un mundo | Solo sale sin menús abiertos, en el menú principal y mientras carga un mundo. | Capturas de `return` y `gameplay` |

Tres partidas nuevas: `keyboard` pulsa las teclas y mueve el ratón del ordenador, `lan` juega con otra copia del juego que entra por red y
`endurance` repite entradas, viajes y salidas midiendo la memoria.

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
| Cursor de P1 | Tiene el suyo cuando usa mando. El puntero del ratón se esconde y vuelve al moverlo. | `return`, `controllers` y, con el ratón de verdad en Windows, `keyboard` |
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

### Cambios de la 0.3.0-beta.1 que había que comprobar en su entorno

- [x] **[R4 · Teclado](REVISION-26.4.1.md#r4-el-teclado-de-p1-podría-afectar-a-un-invitado-en-windows-y-linux).** Solo el ratón real de P1 restaura las teclas físicas al cerrar un menú.
  Confirmado en Windows con teclas de verdad (`keyboard`), andando, saltando y agachado, con dos y con cuatro jugadores. Sin el cambio,
  P2 hacía lo mismo que P1 al cerrar su inventario: fallan 12 de las 29 comprobaciones. En Linux no se ha probado.
- [x] **[R7 · LAN](REVISION-26.4.1.md#r7-el-cliente-consulta-la-lista-de-jugadores-del-servidor-integrado-desde-otro-hilo).** El selector consulta la lista local de P1. El servidor comprueba de nuevo el nombre
  y el UUID en su propio hilo antes de admitir al invitado. Si lo rechaza, P1 recibe el motivo. Comprobado con otra copia del juego que
  entra por red con el mismo nombre que P2 (`lan`): no recibe sus permisos ni sus cosas, no expulsa a nadie, y P2 no puede volver
  mientras el nombre esté ocupado. Las dos copias estaban en el mismo PC y sin cuentas de Minecraft.

## Qué se ha comprobado

| Alcance | Resultado registrado |
| --- | --- |
| 0.7.0-beta.1 en Windows 11, Java 25 | `gradlew.bat build` en cada commit. Al final, 634 ejecuciones de `test` y 144 de `compatTest`, sin omisiones. El JAR no lleva las herramientas de pruebas ni de despliegue. |
| Partidas de la 0.7.0-beta.1 | Windows 11, RTX 5080 y mandos virtuales. `gradlew.bat matrix` entero, 21 rondas: las 18 de siempre y tres con mods, con 236 comprobaciones los de contenido, 68 los gráficos y 43 los extras. Pasaron 20 a la primera. La otra, `gameplay` con Sodium en OpenGL, se cerró porque la segunda partida recompiló las clases que usaba. Repetida, sus 85 sin fallos. Desde entonces cada partida tiene sus propias clases, y con ese cambio no se ha repetido la matriz. |
| Sin repetir en la 0.7.0-beta.1 | `keyboard` y `lan`. Tampoco se han usado mandos físicos, ni se ha jugado con sonido. |
| 0.6.1-beta.1 en Windows 11, Java 25 | `gradlew.bat build --rerun-tasks`. Pasaron 623 ejecuciones de `test` y 126 de `compatTest`, sin omisiones. El JAR no lleva las herramientas de pruebas ni de despliegue. |
| Partidas de la 0.6.1-beta.1 | Windows 11, RTX 5080 y mandos virtuales. `gradlew.bat matrix` entero, 18 de 18 sin fallos: 19 comprobaciones de la sesión, 28 de `controllers`, 27 de `menus`, 26 de `return`, 16 de `crafting`, 19 de `together`, 85 de `gameplay` (89 con todos los mods), 9 de `endurance` y 28 de `shaders`. `gameplay` en Vulkan y OpenGL, sin mods y con Sodium, y en Vulkan con Iris y con todos los mods. Después de juntar la espera de jugadores se repitieron siete, y se jugó `lan`, 6 comprobaciones con las dos copias en el mismo PC. |
| Un fallo sin explicar en la 0.6.1-beta.1 | En una partida de `together`, P1 tenía la pausa abierta y falló `whole-window`. No se ha repetido en las tres siguientes. El guion no pulsa START en el mando de P1 y la pausa al perder el foco estaba desactivada: lo más probable es un Esc del teclado con esa ventana delante, pero no está demostrado. |
| Sin repetir en la 0.6.1-beta.1 | `keyboard`, que usa el teclado y el ratón de verdad: se jugó por última vez en la rama de Windows. Tampoco se han usado mandos físicos. |
| 0.6.0-beta.1 en Windows 11, Java 25 | `gradlew.bat build`. Pasaron 620 ejecuciones de `test` y 126 de `compatTest`, sin omisiones. |
| Partidas de la 0.6.0-beta.1 | Windows 11, RTX 5080, Vulkan y mandos virtuales. Sin fallos en la última de cada una: 18 comprobaciones de la sesión, 27 de `controllers`, 27 de `menus`, 26 de `return`, 16 de `crafting`, 18 de `together`, 85 de `gameplay` y 9 de `endurance`. Con todos los mods de la [tabla de dependencias](REVISION-26.4.1.md#dependencias-de-la-revisión) a la vez, 89 de `gameplay` y 9 de `endurance`. Con Iris y Complementary, en Vulkan y OpenGL, `endurance` y 28 de `shaders` en cada uno. |
| Sin repetir en la 0.6.0-beta.1 | `keyboard`, `lan`, y `gameplay` con Sodium, con Iris o en OpenGL: se jugaron por última vez en la rama de Windows. |
| Rama `fix/windows-0.5.0-beta.1` en Windows 11, Java 25 | `gradlew.bat build` en cada commit. Al final, 604 ejecuciones de `test` y 118 de `compatTest`, sin omisiones. |
| Partidas de `fix/windows-0.5.0-beta.1` | Windows 11, RTX 5080, mandos virtuales y un 8BitDo real conectado sin usarlo. Sin fallos en la última de cada una: 18 comprobaciones de la sesión, 25 de `return`, 27 de `controllers`, 27 de `menus`, 16 de `crafting`, 18 de `together`, 29 de `keyboard`, 6 de `lan` y 9 de `endurance`. `controllers` y `menus` también en `es_mx`, con la fuente Unicode y Fabric API. |
| Motores gráficos en Windows | `gameplay` entero, 81 comprobaciones: sin mods y con Sodium, en Vulkan y OpenGL, y con Iris y Complementary en Vulkan. Después de arreglar los sonidos solo se ha repetido sin mods en Vulkan, con una comprobación más. `shaders`, 28 comprobaciones, en Vulkan y OpenGL. |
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

- [x] Jugar en Windows. La selección de pantalla con mando va en `gameplay` y `together`.
- [ ] Jugar en Linux.
- [ ] Probar dos, tres y cuatro mandos físicos, incluida la vibración, las luces y la reconexión sin pulsar nada. En Windows ya se ha usado
  un 8BitDo real: entra con START y A, se mueve por los menús y se ve su batería. Falta apagarlo y encenderlo en mitad de la partida.
- [ ] Ver los símbolos con un mando real de PlayStation y con uno de Nintendo. Los de PlayStation ya se han visto con un mando virtual.
- [x] Escribir un cartel colgante y un comando con sugerencias desde el mando. Los dos van en `controllers`.
- [x] Repetir Vulkan y OpenGL donde estén disponibles, sin mods adicionales, con Sodium y con Sodium e Iris.
- [x] Probar un paquete real de shaders y otro que falle en una sola dimensión. Comprobar que los demás conservan los shaders. Van en
  `shaders`, que escribe el paquete roto. El real fue Complementary Reimagined r5.10.1.
- [ ] Escuchar el sonido en varias dimensiones y la música de los créditos. Las sesiones automáticas anteriores iban en silencio.
- [ ] Jugar por LAN con otra persona, en otro ordenador y con su cuenta. Los permisos y los nombres repetidos ya van en `lan`.
- [x] Ver en partida la fuente Unicode y el español regional con Fabric API: `menus` y `controllers` en `es_mx`.
- [x] Verificar la [compilación de Windows en GitHub Actions](../.github/workflows/build.yml). La de `cebb9c1` compiló y pasó `test` y
  `compatTest`. No abre el juego.
- [x] Medir memoria, VRAM y tiempos de fotograma en una partida larga con entradas, salidas y cambios de dimensión. En `endurance`, tras ocho
  vueltas con cuatro jugadores: 780 MB en uso, y 725 tras la primera. La memoria gráfica sube hasta 1252 MB y vuelve a 483 cuando P1 se queda
  solo. El 95 % de los fotogramas tarda menos de 6 ms, a 1600 × 900 y sin shaders. Una tarde de verdad sigue sin medirse.
- [x] Sonidos que siguen a algo, como una vagoneta o el agua. Cuando P1 viaja, los invitados conservan los suyos. Si dos oyen la misma
  vagoneta y se va uno, el otro la sigue oyendo. Va en `gameplay`: con el código anterior, P2 se quedaba en silencio.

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
- El README avisa de que no se use junto a Controlify.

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

### Estable · Probada en el salón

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

- [ ] Apuntar aquí lo que falle o moleste. Lo que moleste va antes que la 0.7.0.
- [ ] Completar las [validaciones pendientes](#validaciones-pendientes-en-la-rama-actual) de Windows y de mandos físicos.
- [ ] Publicar la versión verificada.

### 0.6.0 · Rendimiento y calidad

- [x] Medir el coste de cambiar de contexto, procesar sonidos y dibujar el cursor. El código del mod ocupa el 1,9 % del tiempo de cada
  fotograma, y la gráfica va al 17 %: el resto es Minecraft dibujando el mundo una vez por jugador. No hay nada que optimizar en el mod.
  Los [números](PORTING-26.4.1.md#where-the-time-goes-2026-12-29).
- [x] Medir lo que cuesta mantener una vista de Iris por jugador. Unos 500 MB de memoria gráfica cada una, que se recuperan al salir. Lo que
  fallaba eran los viajes, y está arreglado. El primero a cada dimensión todavía para la imagen unos segundos, mientras Iris traduce el
  paquete por primera vez.
- [x] Probar distancia y partículas por jugador. Descartado, y el mod no limita ninguna de las dos: todos tienen las de Minecraft. Solo se
  bajaron para medir: con la mitad de distancia para los cuatro se gana un 19 %, y con las partículas al mínimo, un 10 %. Para un invitado,
  la cuarta parte. La resolución tampoco se toca: siempre la del juego, al 100 %.
- [x] Separar las operaciones de perfiles del almacenamiento. Ya lo estaban, y se ha quitado lo que se repetía. El estado estático compartido
  se queda: cambiarlo tocaría casi todo el mod y no arregla ningún fallo conocido.
- [x] Evaluar formato, análisis estático y cobertura. Las reglas de estilo se comprueban al compilar, con Checkstyle. Error Prone, NullAway y
  SpotBugs se descartan: 147 avisos y ningún fallo real, porque no entienden los mixins. La cobertura de las pruebas es del 17 %: lo que se
  guarda en disco está al 76-86 %, y casi todo lo demás lo comprueban las partidas, que no cuentan ahí.
- [x] Automatizar la [matriz de compatibilidad](REVISION-26.4.1.md#compatibilidad) con un comando: `gradlew.bat matrix`.
- [x] Añadir diagnóstico exportable de mods, versiones, motor gráfico y shaders: **Copiar diagnóstico**, en los ajustes.

### 0.7.0 · Con mods

**Terminada cuando** dos jugadores usen con mando los mods elegidos y esté escrito qué funciona y qué no en cada uno.

- [x] **Menú radial.** Mantener BACK saca las teclas que añaden otros mods, y cada jugador pulsa las suyas.
- [x] **Lista de mods.** Buscados uno a uno para la 26.4.1. Están en [config/mods](../config/mods), y los que faltan, en [MODS.md](MODS.md#no-están-para-la-2641).
- [x] **Mods de contenido.** Trece, con dos jugadores: muebles, cocina, mochilas, viajes, biomas, criaturas y una dimensión.
- [x] **Mods complicados.** Distant Horizons, arreglado. Epic Fight, Better Combat y Create no están para esta versión.
- [x] Evaluar el resto de [integraciones candidatas](REVISION-26.4.1.md#próximas-integraciones-que-conviene-evaluar). ReplayMod y Figura no están. Las
  demás funcionan, con los límites que dice [MODS.md](MODS.md#mapas-inventario-y-otros).
- [ ] Jugar una tarde con ellos y con mandos de verdad. Es lo único que falta para darla por terminada.
- [ ] Volver a buscar Macaw's, Alex's Mobs y Caves, Create Fly y Serene Seasons cuando salgan para la 26.4.1.

### 0.8.0 · Perfiles y optimización

**Terminada cuando** cualquiera de los dos abra el mundo compartido con su mando y siga donde lo dejó, y dos jugadores no noten tirones a 4K con
los mods elegidos.

- [ ] **Perfiles.** [Propuesta y pasos](PERFILES.md).
- [ ] **Medir donde duele.** Una partida fija que apunte FPS, el 5 % de fotogramas más lentos y la carga de la gráfica: dos jugadores a 4K, con los
  mods de contenido, criaturas y terreno cargándose.
- [ ] **Quitar tirones.** Buscar qué hace los fotogramas más lentos y arreglar lo que sea del mod. Mirar si dos jugadores juntos preparan dos
  veces el mismo terreno, y si se puede evitar sin riesgo.
- [ ] **Limpiar el código.** Lo repetido, lo que se busca o se copia en cada fotograma y las clases que hacen dos cosas. Sin cambiar nada de lo
  que se ve, y midiendo antes y después.

Qué esperar: a 4K con Complementary, dos jugadores van a unos 155 FPS, y a 104 con todos los mods que Couchcraft adapta. La gráfica está casi al
100 %, así que optimizar el mod no subirá esa cifra: puede quitar tirones. Lo que más ahorra es prescindir de Distant Horizons, un tercio.
Son [medidas](PORTING-26.4.1.md#where-the-time-goes-2026-12-29) en un sitio despejado y sin criaturas.

### Radiante · Sin versión

Trazado de rayos para dos jugadores. Se decide aparte, con su propio [plan](RADIANTE.md). Physics Mod iba al final de ese plan.

### Fuera del plan

Otras versiones de Minecraft, giroscopio y gatillos adaptativos. Es mucho mantenimiento y aporta poco a una partida en el sofá.

Convivir con Controlify: con lo que ya hace el mod no hace falta. Cambiar la resolución del juego: siempre es la suya, al 100 %.
