# Cambios de Couchcraft

Qué se ha ido resolviendo en cada versión, cómo funciona y cómo se comprobó. Lo que falta está en [ESTADO.md](ESTADO.md).

## 0.8.4-beta.2

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Carteles de maderas de otros mods | Al colocar con mando un cartel de BetterEnd, el juego echaba a los dos del mundo: la pantalla de escribir buscaba su imagen entre las de Minecraft, con un nombre que no vale. Ahora la busca en su mod. | [PadSignScreenTest](../src/test/java/dev/couchcraft/gui/PadSignScreenTest.java), y `mods`, parte `menus`, con todos los mods |
| BetterNether y BetterEnd | Van con Incendium y Nullscape, repartiéndose el sitio. | [Qué se ha visto](MODS.md#betternether-y-betterend-el-2-de-enero-de-2027) |
| Guiones | `mods`, parte `biomes`, dice cuánto sale de cada mod en cada dimensión. | Las propias partidas |

## 0.8.4-beta.1

Antes de cerrarla se jugaron los once guiones sin mods, con dos y con cuatro jugadores, con Vulkan y dos de ellos también con OpenGL: 434 comprobaciones sin fallos. Lo que solo se ve con los mandos está en
[ESTADO.md](ESTADO.md).

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Elegir el mando en una pantalla | Cada clic en **Mando** pasaba al siguiente sin confirmar, y por el camino alguien podía quedarse sin nada con que jugar. Ahora abre una lista, dice qué pasa con cada uno, y no deja elegir el que dejaría a otro sin mando. P1 siempre tiene el teclado. La regla vale también fuera de ese menú. | [PadChangeTest](../src/test/java/dev/couchcraft/context/PadChangeTest.java), y `return`, con el mando: abrir, volver, cancelar y cambiar, y que los dos anden después |
| Añadir un jugador pide un mando | **Añadir jugador** y Ctrl + Mayús + J metían a alguien sin mando, mirando sin poder jugar. Ahora entra con uno libre; si hay varios, se elige. Sin ninguno, el botón sale apagado y dice que conectes otro. Se vuelve a mirar al entrar. | `return`: sin ninguno libre, con dos y con uno. El atajo de teclado usa lo mismo, pero **no se ha pulsado en el juego** |
| La cuenta de Minecraft elige su aspecto | Solo podían los demás perfiles. Ahora también quien juega con la cuenta, que suele ser P1, y vuelve a la suya con **La de mi cuenta**. Conserva su capa y sus élitros. Tus imágenes salen ahora antes que las de Minecraft. | [SkinsTest](../src/test/java/dev/couchcraft/profile/SkinsTest.java), [ProfileStoreTest](../src/test/java/dev/couchcraft/profile/ProfileStoreTest.java) y `together`: una de Minecraft, una imagen y la suya, vistas por P2. **Con una cuenta de verdad y con capa, sin probar**: los guiones juegan sin conexión |
| When Dungeons Arise en la 26.4.1 | No hay versión oficial. `arisePack` convierte en un mod el paquete de la comunidad para la 26.3 y arregla lo que traía mal: cofres vacíos, adornos y logros que faltaban, mapas de Minecraft que quitaba y avisos en el registro. **Sus construcciones no están ni pueden estar en este repositorio.** | [ArisePackTest](../src/test/java/dev/couchcraft/tools/ArisePackTest.java), las 40 construidas en un servidor de pruebas, y `mods`, partes `counting` y `dungeons`, con todos los mods: [cuántas, qué cuestan y qué falta](MODS.md#when-dungeons-arise-el-2-de-enero-de-2027) |
| Los guiones, con mando para todos | Metían invitados sin mando, que ya no existen. Ahora cada uno tiene uno virtual. | `session`, `controllers`, `return`, `profiles` y `together` |

## 0.8.3-beta.1

Lo que se vio jugando en la tele con los dos mandos el 31 de diciembre de 2026.

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Dos catálogos creativos | Separar las casillas y la pestaña no bastó. Cada jugador invalidaba el catálogo de 8.868 objetos del otro en cada actualización. Ahora cada uno conserva también los objetos de sus pestañas, la búsqueda y la página de Fabric. | `mods`, parte `catalogue`, con la [combinación completa](MODS.md#dos-inventarios-creativos). De 0,9 a 102,3 FPS con ambos abiertos. LB y RB también en el libro de recetas, probado en `menus` |
| Recetas de REI con mando | El cursor se mueve libremente y LB y RB cambian de categoría. Cada jugador tiene su historial, así que B devuelve a P2 a su propio inventario aunque P1 haya vuelto a abrir el suyo. | `catalogue` con `handy` y con la combinación completa |
| Inventario con mando, como en las consolas | Y mueve el montón entre el inventario y la barra rápida, y también en cofres, yunques y demás. X coge la mitad. En el catálogo creativo, Y copia un montón al primer hueco libre de la barra. | `menus` y `catalogue` |
| El mapa de P1 ya no deja a P2 a oscuras | Con el mapa abierto, Xaero deja de dibujar el mundo porque no se ve. Lo decidía una vez por fotograma, para todos. | `mods`, parte `maps`. Antes, la mitad de P2 en negro |
| Cada uno con su mapa grande | El mapa se dibuja en un lienzo que era de los dos: con los dos abiertos se veía dos veces el último, el de P2. También el zoom era común. Ahora cada uno tiene los suyos. | `maps`, con los dos abiertos |
| El otro, en los mapas | En el grande, una flecha de su color con su nombre, esté lejos o cerca. En el minimapa, una flecha en vez del punto blanco, si está cerca. Apuntan hacia donde mira. | `maps`, mirando cada uno a un lado |
| El minimapa se puede encoger | Xaero apuntaba qué tecla estaba pulsada una vez para todos: P2 lo agrandaba, y al soltar se encogía el de P1. Además pedía mantener la tecla. Con mando, una pulsación lo agranda y otra lo encoge. | `maps` comprueba el tamaño después |
| Menú de mods | **BACK** abre un menú y no hay que mantenerlo. Lo más usado va primero, dicho en claro. Sustituye a la rueda. [Cómo es](CONTROLES.md#las-teclas-de-otros-mods) | [ListButtonTest](../src/test/java/dev/couchcraft/input/ListButtonTest.java), [ModKeysTest](../src/test/java/dev/couchcraft/input/ModKeysTest.java) y `mods`, parte `keys` |
| Los mods dicen los botones del mando | Los avisos en pantalla de cualquier mod nombraban la tecla del teclado. Ahora, a quien juega con mando le dicen su botón, y con la marca del suyo. | `mods`, parte `doing`: Revive Your Teammates. **Sin jugar todavía** |
| Dos botones para quien ha caído | **X** se aprieta la herida, y mantener **cruceta ↓** es rendirse, que con mando no se podía. | `doing`. **Sin jugar todavía** |
| El mapa grande se mueve con el stick | El cursor saltaba entre los botones de los lados y para moverse había que soltarlo y arrastrar. Ahora se queda en el medio y se mueve el mapa. | `maps`. **Sin jugar todavía** |
| [Guía rápida](GUIA-RAPIDA.md) | Una página con los botones y lo que hace falta para el mapa, revivir y los mods. | |
| Los lados ya no se estiran | Con uno encima del otro, cada vista abarcaba 143° de lado a lado, y a pantalla completa son 112. Al girar, todo se ensanchaba dos o tres veces al irse a los bordes. Ahora son 120 como mucho, a cambio de ver menos por arriba y por abajo. | [FieldOfViewTest](../src/test/java/dev/couchcraft/render/FieldOfViewTest.java) y `mods`, parte `turning` |
| El brazo ya no se suelta | Al flotar o salir del agua, el paquete de animaciones inclina el cuerpo, y Entity Model Features inclinaba también el brazo que ves tú, que no tiene cuerpo detrás. Pasaba también jugando solo y sin Cadencia. | `mods`, parte `arms`: antes, suelto en los dos; ahora, en su sitio |
| Cada uno con su postura | A más de 20 bloques, Entity Model Features reutiliza la última postura de cada jugador, y no distinguía el brazo que ve uno del cuerpo que ve el otro. | [PoseOfEachViewTest](../src/test/java/dev/couchcraft/compat/entity_model_features/PoseOfEachViewTest.java). Leído en el código del mod: en el juego no se ha visto darse |

## 0.8.2-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Cambiar de jugador cuesta tres veces menos | Con todos los mods hay que guardar y poner unos 150 datos cada vez que se cambia de jugador, y se hacía con cada paquete que recibía un invitado. Ahora se leen y se escriben directamente, y los paquetes seguidos del mismo invitado se atienden juntos. | De 0,94 a 0,34 ms por fotograma entre criaturas. `StaticFieldsTest`, `TurnTest`, `SharedStateTest`, y los guiones `return`, `profiles`, `controllers`, `together` y `mods` con los 114 mods |
| Iris ya no puede confundir una textura con otra borrada | Con Vulkan, una textura nueva puede llevar el número de otra ya borrada, y entonces Iris no la ponía y la gráfica leía algo que ya no existía. Ahora no se fía de un fotograma para otro. Puede ser lo que deja el juego pillado al entrar en un mundo, [sin demostrar](ESTADO.md#a-vigilar). [Detalle](PORTING-26.4.1.md#a-texture-taken-for-one-that-is-gone-2026-12-31) | `VulkanSamplerHeapTest`, que falla sin el arreglo. En el juego no se ha visto darse el error |
| El juego ya no se cierra al hacer terreno | Casi todos los mods de estructuras traen edificios guardados con versiones viejas de Minecraft. Al convertirlos, un hilo podía ponerse a cargar otro edificio a la vez, y el juego se cerraba, también con un solo jugador. Ahora cada edificio se carga antes de apuntarlo. | Pasó en una de las once medidas a 4K, al crear el mundo con todo puesto. [LoadedOnceTest](../src/test/java/dev/couchcraft/LoadedOnceTest.java) lo reproduce. Después, trece mundos nuevos con todo puesto sin que se repita |
| Levantar al otro cuando cae | Revive Your Teammates olvidaba quién estaba caído en cada cambio de jugador, dos veces por instante: ni el caído lo sabía ni el otro podía ayudar. Ahora cada uno guarda lo suyo. | `mods`, parte `doing`: cae P1 y lo levanta P2, al revés, lo lleva a cuestas, se aprieta la herida, y nadie llega. **Sin el arreglo**, los dos morían |
| Señalar | Lo que señalaba P2 con Ping Wheel salía donde miraba P1. | `mods`: desde la rueda, con **X** y con P2 en el Nether. Antes, a 14 bloques de su sitio; ahora, en él |
| Señalar desde la rueda, también con vuestros ajustes | Si su tecla es la misma que la de coger bloques, que es lo que hace falta para señalar con **X**, Ping Wheel solo mira la de coger bloques, y elegirla en la rueda no hacía nada. Ahora señala, también lo que se tiene al alcance. | `KeyWheelTest`, y `mods` lo juega con la tecla suya y con la compartida |
| Sitios con nombre | Quien se quedaba fuera sacaba al otro del sitio, y los avisos salían a los dos. Al escribir el cartel con el mando, además, se entraba en un sitio nuevo con cada letra. | `mods`: P2 escribe el cartel, entra, y se va al Nether con P1 dentro |
| Título de cada bioma y dimensión | Con dos jugadores, el título volvía a empezar sin parar. | `mods`: solo lo ve quien llega, y una vez |
| El ratón de P1 se queda quieto | Al pasar del inventario del caballo al suyo, Horseman movía el ratón de P1. | `mods` mira dónde está el puntero antes y después |
| Nieve en los árboles | Snow! Real Magic! guarda la nieve de las hojas una sola vez para todo el juego. Ahora cada jugador tiene la suya, y los hilos que preparan el terreno la buscan en la de todos. | `mods`: P2 se va al Nether y los árboles de P1 siguen nevados. **Sin el arreglo**, se quedaban verdes hasta que el servidor volvía a mandar la nieve. También [SnowOfAllTest](../src/test/java/dev/couchcraft/compat/snowrealmagic/SnowOfAllTest.java) |
| Cada uno en su página de retos | Con más de mil, Better Advancements los reparte en páginas, y al pasar una cambiaba la del otro. | `compatTest`. En el juego se ha visto cambiar de pestaña; **pasar de página, no** |
| Quince mods más en la combinación | De los 17 de la ronda, fuera Nature Workshop. BlazeandCave's Advancements no es un mod: va dentro del mundo. | [Qué se ha visto](MODS.md#la-combinación-por-etapas) y [lo que cuesta](MODS.md#lo-que-cuesta-la-combinación) |
| Menos niebla | Con los ajustes de fábrica, Complementary borraba media vista. Dos opciones del shader la dejan solo donde acaba el terreno. | Capturas de antes y después, a 4K |
| Guiones | `mods` comprueba también caballos, mascotas, hogueras y cuadros, y cuenta las estructuras. `performance` mide dentro de una aldea. La comprobación final de `mods` daba por bueno que P2 estuviera muerto, y en una partida con `ambience` lo estaba. | Las propias partidas |

## 0.8.1-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Mundo compartido, a la vista | El botón solo estaba en los ajustes, con el mundo ya abierto. Ahora también al crear un mundo y al editarlo, con una explicación al ponerse encima. Al crearlo compartido ya pregunta quién juega. | `return`, con mando y a 1440p, donde menos sitio hay |
| Los mods principales | Qué instalar, con sus versiones, su orden y sus ajustes, para montar el juego de nuevo. El paquete de criaturas se hace con un programa pequeño. | [Lista y medidas](MODS.md#los-principales), a 4K y con dos jugadores |
| Lo que un mod deja para luego | Muchos mods abren sus menús en el fotograma siguiente, y entonces manda P1: el menú de P2 se abría en la pantalla de P1. Ahora cada tarea recuerda de quién es. Lo mismo con las capturas que devuelve la gráfica. | `controllers`, sin mods, y los menús de Create |
| Pilotar con el stick | El stick movía al jugador, pero no «pulsaba» las teclas de andar, y los barcos y trenes de los mods preguntan por ellas. Ahora sí. Un botón pulsa también las teclas de los mods que están en la misma tecla que la suya, como en un teclado. | `controllers`, y en `mods` P2 navega un barco, sube y baja un dirigible y carga un cofre con Carry On. **Los trenes, sin conducir** |
| Cada uno con lo suyo en más mods | Create, Exposure, Sails and Airships, Particular y Hands-On Delight guardan una sola vez lo que hace «el» jugador. Couchcraft lo cambia con el resto de su estado. | `mods`, parte `doing`: una foto, un cuadro, dos ollas a la vez y un barco. `compatTest` comprueba los nombres |
| REI ya no echa a P2 | Las recetas llegan en trozos a los dos a la vez, y se mezclaban en un sitio común. P2 salía expulsado nada más entrar. | `mods` con `handy` |
| Las fotos de P2 no se pierden | Se enviaban al servidor con la conexión de quien estuviera activo en ese instante. Si era P1, se tiraban y salían en blanco. | Cinco partidas, y el guion comprueba que se guarda |
| Pisadas y ambiente, una vez | Dos jugadores juntos oían cada pisada dos veces. El viento y los pájaros iban al doble de velocidad. Ahora el ambiente es el de donde está P1, porque hay un solo par de altavoces. | El guion cuenta los sonidos: 7 pisadas lejos y 7 juntos |
| Cierres de los propios mods | El interruptor de umbral de Create sin nada delante, el atril vacío de Skniro's Furniture y la taberna junto a Create β cerraban el juego o echaban a todos, también jugando solo. | `mods` con cada uno |
| Estaciones | Con Serene Seasons el juego se cerraba al entrar P2. | `mods` con `seasons` |
| Las partidas de prueba, como un juego instalado | Gradle abre el juego en modo desarrollo, y ahí Sails and Airships no arrancaba y con Cristel Lib no se podía crear ningún mundo. Ahora se comporta como uno instalado. También sale del mundo antes de cerrar: apagando de golpe, con el mapa de Xaero, a veces no terminaba. | `mods` con `world` y `together`, y cuatro cierres seguidos con todos los mods |

## 0.8.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Cualquiera abre el mundo | P1 es un sitio, no una persona: al abrir un mundo lo ocupa la cuenta de Minecraft, siempre el mismo perfil, o quien se elija en una pantalla con una tarjeta para cada uno. Cada perfil encuentra solo lo suyo. Un mundo se puede marcar para que pregunte siempre. | `profiles`: Luis lo abre, luego Ana, luego juntos, y con los mandos y el orden cambiados |
| El mundo sigue siendo de la cuenta | Minecraft da al dueño siguiente las cosas del anterior. Ahora solo cuenta como dueña la cuenta, así que ese mundo se puede abrir sin Couchcraft. | `profiles` lee el dueño en `level.dat` cada vez que se cierra. **Abrirlo de verdad sin el mod no se ha probado** |
| Irse sin cerrar el mundo | Si P1 guarda y sale con alguien más dentro, puede irse solo. El otro pasa a su sitio, con toda la ventana, su mando y su montura, en medio segundo. | `profiles`, con dos y con tres jugadores, y con todos los mods adaptados |
| Cerrar Minecraft desde la pausa | Guarda y cierra el juego, sin pasar por el menú principal. | `profiles` acaba así |
| El color va con el perfil | Hay ocho. Dos jugadores nunca llevan el mismo: el segundo recibe uno libre mientras tanto. | [PlayerColorTest](../src/test/java/dev/couchcraft/profile/PlayerColorTest.java) y capturas de `profiles` |
| La cuenta es un perfil | Se crea solo. A ella no le sale el dibujo de los botones la primera vez, como hasta ahora. | [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) |
| Lo que dejan los que se van | Cada invitado que salía dejaba en memoria lo que otros mods guardaban para él, como su minimapa. Ahora se libera. | `profiles` y `session` con todos los mods |
| Medir siempre lo mismo | La partida `performance` mide a dos jugadores entre criaturas y volando sobre terreno nuevo. | [Resultados](PORTING-26.4.1.md#the-slowest-frames) |
| Menos trabajo en cada fotograma | Copiar las teclas entre jugadores y buscar el perfil de cada skin ya no recorren mapas ni listas de más. | [KeyStateTest](../src/test/java/dev/couchcraft/context/KeyStateTest.java). `performance`, cuatro pasadas alternadas: sin diferencia, 88 FPS antes y 89 después |
| Partidas de dos en dos | Tras cambiar el código, una podía borrar las clases de la otra y las dos fallaban al empezar. Cada una tiene ya su propio historial de Gradle. | Las rondas de `profiles` a la vez |
| Partidas de prueba a 1440p | Se juegan a 2560 × 1440, más cerca de la tele 4K. Los FPS de versiones anteriores son a 1600 × 900 y no se pueden comparar. | `menus` y `session` |
| Pruebas para dos jugadores | `gradlew.bat matrix` juega 12 partidas en vez de 23. Las largas de cuatro se piden con `-PcouchPlayers=4`. | [PlayMatrixTest](../src/test/java/dev/couchcraft/tools/PlayMatrixTest.java) |
| Documentos | Cada uno dice solo lo que sigue vigente. Los cambios tienen el suyo, que es este. | Enlaces revisados |

## 0.7.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Teclas de otros mods | Mantener **BACK** saca una rueda con las teclas que añaden los mods, una página por mod. El stick de mirar elige y al soltar se pulsa, solo para ese jugador. Sin mods con teclas no cambia nada. | `KeyWheelTest`, que se fue con la rueda en la 0.8.3, [ModKeysTest](../src/test/java/dev/couchcraft/input/ModKeysTest.java), `controllers` y todas las teclas de los mods probados |
| Distant Horizons | Cada jugador tiene su horizonte. Antes, si se separaban, ninguno lo tenía; si uno iba al End, el del otro se quedaba a oscuras; y a veces, al entrar un invitado, la hierba lejana se quedaba gris para todos. | `mods`, parte `horizon`, que mide cuánto horizonte tiene cada uno, y `gameplay` con cuatro jugadores en tres mundos |
| Mapa del mundo de Xaero | Al entrar un invitado se cerraba el mapa de P1. Ahora sigue abierto, y los invitados ven ese mismo mapa: el mod no deja tener dos del mismo mundo. | `gradlew.bat compatTest` y una prueba aparte, con P2 lejos y en el Nether |
| Mods de contenido y gráficos | Probados con dos jugadores: [cuáles y qué se ha visto](MODS.md). No han necesitado cambios. | Partida nueva `mods`, que encuentra sola lo que añade cada mod |

Decisiones tomadas:

- **La lista de partida era para la 26.3.** Macaw's, Alex's Mobs y Caves, Create Fly, Sophisticated Backpacks, Naturalist y Better Combat no han
  salido para la 26.4. Donde había algo parecido se ha probado eso.
- **Teclas que hay que mantener:** la rueda da un toque. Mantener una pediría otro botón, y no queda ninguno libre.

## 0.6.1-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Controles y perfiles | Al volver de «Ver el mando» se sigue editando una copia. Si falla el guardado de la guía se avisa y se espera a la próxima entrada para enseñarla otra vez. Se conserva la prioridad del mando exacto sobre otro del mismo modelo. | [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) y `controllers` |
| Menús que siguen abiertos | Al confirmar se comprueba que el viaje sigue permitido, que el jugador sigue ahí y que el mando continúa conectado. Pulsar y soltar un botón usan el mismo clic, también al desconectar el mando. | `session`, `menus` y `together` |
| Partidas de prueba | Si falla la creación de perfiles, el paso falla sin quedarse en bucle. Los guiones comparten la conexión del mando y la espera de jugadores, esperan su identificador SDL y comprueban que se abre el selector de perfiles. | [PlayersTest](../src/test/java/dev/couchcraft/dev/PlayersTest.java), `controllers`, `return` y `endurance` |
| Fabricación | Al cambiar el recetario se actualizan las alternativas de cada objeto y desaparecen las recetas retiradas. Los objetos que siguen en la lista conservan sus botones y su orden relativo. | `crafting` con palos de bambú y de tablones |

## 0.6.0-beta.1

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Sonidos de cada mundo | Un sonido suena mientras quede alguien en alguno de los mundos donde está. Antes, cuando P1 cambiaba de dimensión, los demás dejaban de oír el agua, las vagonetas o un tocadiscos. | `gameplay` y [SoundCopiesTest](../src/test/java/dev/couchcraft/sound/SoundCopiesTest.java) |
| Viajar con shaders | Cada vez que alguien cambiaba de dimensión se paraba la imagen de todos más de un segundo. Ahora casi no se nota: de 2,1 s a 0,18 con dos viajando a la vez, en Vulkan. | `endurance` con Iris y Complementary |
| Entrar a la vez | Con Fabric API, si dos invitados entraban en el mismo instante, uno podía salir expulsado. Ahora entran de uno en uno, cada uno con su perfil ya reservado. | [GuestStageTest](../src/test/java/dev/couchcraft/context/GuestStageTest.java) y `endurance`, donde entran tres de golpe |
| Copiar diagnóstico | En los ajustes. Copia versiones, gráfica, shaders, mandos y mods. No dice quién juega, ni carpetas ni números de serie. | `return` |
| Todas las combinaciones con un comando | `gradlew.bat matrix` juega 18 partidas, de dos en dos, y deja una tabla con los resultados. | [PlayMatrixTest](../src/test/java/dev/couchcraft/tools/PlayMatrixTest.java) |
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

## 0.5.0-beta.1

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

## 0.4.0-beta.1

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

## 0.3.0-beta.2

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

## 0.3.0-beta.1

| Incidencia | Cambio | Comprobación |
| --- | --- | --- |
| Perfiles | Al confirmar se comprueban la identidad y el uso del perfil. Un selector antiguo no puede usar un perfil eliminado aunque se vuelva a crear con el mismo UUID. | [ProfileChangesTest](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) cubre el borrado, el cambio de nombre y la selección tardía. |
| Pantallas | El selector cancela el intercambio si cambia el reparto. Se validan los índices antes de modificar el orden. | [SwapScreensTest](../src/test/java/dev/couchcraft/context/SwapScreensTest.java) reproduce la baja del jugador y la desaparición del destino. |
| Guardado | Los cambios se confirman después de guardar. Si falla la escritura, se avisa al jugador y se conservan los valores previos. Hay dos [copias recuperables de perfiles](AJUSTES.md#si-falla-el-guardado). | Fallos de escritura, reintento, reapertura y recuperación del UUID en [perfiles](../src/test/java/dev/couchcraft/context/ProfileChangesTest.java) y [ajustes](../src/test/java/dev/couchcraft/config/CouchConfigTest.java). |
| Idiomas | Se carga el español después del inglés y antes de las personalizaciones regionales. | [TranslationsTest](../src/test/java/dev/couchcraft/gui/TranslationsTest.java) usa el cargador de Minecraft con `es_mx`, `es_ar` y `es_es` y una traducción de usuario. |
| Mandos | Se liberan las bajas antes de ofrecer mandos nuevos. Cada jugador suelta su clic y reinicia la combinación de salida al cambiar de mando. | [SessionSuite](../src/dev/java/dev/couchcraft/dev/SessionSuite.java) prueba la reasignación con X pulsado, la desconexión con A y la sustitución con START en el mismo ciclo. |
| Prism | Se comprueba el JAR de destino antes de copiar y se usa un archivo provisional único. | [DeployModTest](../src/test/java/dev/couchcraft/tools/DeployModTest.java) verifica que otro mod, una versión superior y un archivo no identificable quedan intactos. |
| Mundos de prueba | Los guiones usan `run/automated/` con sus propios ajustes, perfiles y mundos. Solo reabren mundos marcados para sesión o para arena, según corresponda. | [TestWorldTest](../src/test/java/dev/couchcraft/dev/TestWorldTest.java) comprueba marcas ausentes, incompletas e incompatibles. La sesión reabrió su propio mundo y rechazó otro sin marca. Los archivos de ese mundo y de perfiles conservaron el mismo SHA-256. |

### Lo que hubo que comprobar en su entorno

- **Teclado.** Solo el ratón real de P1 restaura las teclas físicas al cerrar un menú.
  Confirmado en Windows con teclas de verdad (`keyboard`), andando, saltando y agachado, con dos y con cuatro jugadores. Sin el cambio,
  P2 hacía lo mismo que P1 al cerrar su inventario: fallan 12 de las 29 comprobaciones. En Linux no se ha probado.
- **LAN.** El selector consulta la lista local de P1. El servidor comprueba de nuevo el nombre
  y el UUID en su propio hilo antes de admitir al invitado. Si lo rechaza, P1 recibe el motivo. Comprobado con otra copia del juego que
  entra por red con el mismo nombre que P2 (`lan`): no recibe sus permisos ni sus cosas, no expulsa a nadie, y P2 no puede volver
  mientras el nombre esté ocupado. Las dos copias estaban en el mismo PC y sin cuentas de Minecraft.
