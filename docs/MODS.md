# Mods probados con Couchcraft

Minecraft 26.4.1, Fabric, 29 de diciembre de 2026. Windows 11, RTX 5080, Vulkan y dos jugadores con mandos virtuales. Con mandos de
verdad, [falta](ESTADO.md#estable--falta-probarla-en-el-salón).

**[Los principales](#los-principales)** son con los que se juega: si hay que montar el juego de nuevo, son esos. El resto son los demás que se han probado, por si se quieren
añadir. Las versiones exactas de estos están en [config/mods](../config/mods). Se pueden tener todos a la vez.

## Los principales

Elegidos el 30 de diciembre de 2026, después de comparar con Radiante. Los ha jugado una persona sola un rato, y dos jugadores con mandos virtuales.
**Falta jugarlos los dos, con los mandos de verdad.** Todo está en Modrinth, menos Couchcraft.

### Mods

Con Fabric Loader 0.20.1 o posterior y Java 25, en `mods/`:

| Mod | Versión | Para qué |
| --- | --- | --- |
| **Couchcraft** | 0.8.3-beta.1, de `build/libs/` | Jugar los dos |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 0.170.1+26.4.1 | La necesitan los demás |
| [Sodium](https://modrinth.com/mod/sodium) | mc26.4-0.9.4-fabric | Dibuja el mundo más rápido. Lo necesita Iris |
| [Iris](https://modrinth.com/mod/iris) | 1.12.5+26.4.1-fabric | Los shaders |
| [Continuity](https://modrinth.com/mod/continuity) | 3.0.1+26.3 | Une el cristal, y los bordes de hierba y arena de rotrBLOCKS |
| [Entity Texture Features](https://modrinth.com/mod/entitytexturefeatures) (ETF) | 7.2.11-fabric-26.4 | Las texturas de las criaturas |
| [Entity Model Features](https://modrinth.com/mod/entity-model-features) (EMF) | 3.3.17-fabric-26.4 | Sus animaciones |

### Shader

[Complementary Unbound](https://modrinth.com/shader/complementary-unbound) r5.10.1, en `shaderpacks/`. En sus ajustes (`I`), tres cosas:

- **Perfil:** *Very High*.
- **RP Support:** *labPBR*. Viene en otro modo, y sin esto no se ven el relieve ni los brillos de rotrBLOCKS.
- **Atmosphere → Fog:** *Atmospheric Fog* en *Very Subtle* y *Atmospheric Fog Distance* en 300. De fábrica, la niebla borra media vista. La del borde se deja: tapa donde acaba el terreno cargado.

### Paquetes de recursos

En `resourcepacks/`, y en el menú **en este orden, de arriba abajo**. El de arriba manda sobre los demás:

| | Paquete | Versión | Qué pone |
| --- | --- | --- | --- |
| 1 | [Fresh Animations: Player Extension](https://modrinth.com/resourcepack/fa-player-extension) | 1.1 | Cómo os movéis vosotros |
| 2 | Criaturas ModernArch + Fresh Animations | Se hace, abajo | Animales, aldeanos y monstruos |
| 3 | [rotrBLOCKS: Emiores](https://modrinth.com/resourcepack/rotrblocks-emiores) | 26.1-1.13, 128x | Minerales que brillan |
| 4 | [rotrBLOCKS: Dense Grass](https://modrinth.com/resourcepack/rotrblocks-dense-grass) | 26.1-1.13 | Hierba espesa |
| 5 | [rotrBLOCKS: CTM](https://modrinth.com/resourcepack/rotrblocks-ctm) | 26.1-1.13, 128x | Bordes que se unen |
| 6 | [rotrBLOCKS](https://modrinth.com/resourcepack/rotrblocks) | V89, **3D Foliage**, 128x | Los bloques, y las hojas con volumen |

128x es lo más que rotrBLOCKS da gratis. Si va justo de FPS, el *2D Foliage* en lugar del *3D Foliage*: con dos jugadores a 1440p, en un bosque, 145 FPS en vez de 87.

**El de las criaturas** no se descarga: sale de juntar tres, porque enteros cambiarían también los bloques. Se bajan a una carpeta
[ModernArch](https://modrinth.com/resourcepack/modernarch) 5.0.2 de 128x, su [FA Extension](https://modrinth.com/resourcepack/modernarch-fa-extension) 2.1 y
[Fresh Animations](https://modrinth.com/resourcepack/fresh-animations) 1.11.3, y con Python:

```powershell
python config\packs\creatures.py <carpeta> "Criaturas ModernArch + Fresh Animations.zip"
```

**Es solo para casa:** sus autores no dejan repartirlo cambiado.

### Ajustes del juego

Distancia de dibujado 16, de simulación 12, sin VSync y con los FPS sin límite. Memoria de Java, 8 GB.

### Lo que cuesta

Dos jugadores a 4K con todo lo anterior, cambiando una sola cosa cada vez. Doce segundos por medida, una pasada de cada una y dos de la primera. Entre dos pasadas iguales hay
hasta 2 FPS de diferencia.

| | Entre 120 criaturas | Al volver a verlas | En un bosque |
| --- | ---: | ---: | ---: |
| **Tal cual** | **42** | **48** | **66** |
| Los objetos con la textura de Minecraft, no la de 128x | 56 | 67 | |
| Sin EMF ni ETF: criaturas sin animar | 60 | 64 | |
| Sombras a 128 bloques en vez de 192 | 47 | 55 | 67 |
| Con Entity Culling | 43 | 49 | |
| Con ImmediatelyFast | 41 | 47 | |

- **Los objetos a 128x** pesan mucho aunque haya pocos a la vista: Minecraft les pone una cara por cada trozo de borde, y pasan de unas 34 a unas 300. Es lo primero que quiere
  arreglar [Cadencia](https://github.com/JCruzGhy/Cadencia), sin cambiar cómo se ven.
- **EMF y ETF no se quitan**, aunque den FPS. Las texturas de vaca, cerdo, aldeano y demás animados tienen los ojos aparte, y sin ellos se quedan vacíos.
- **Entity Culling e ImmediatelyFast** no se notan aquí. No hacen falta.
- **En el bosque** manda la gráfica, por las hojas 3D.

### Lo que se podría añadir

Tienen versión para la 26.4. Salvo el primero, **no se han probado** con dos jugadores.

| | Qué daría |
| --- | --- |
| [Distant Horizons](#gráficos-y-rendimiento) | Ver el paisaje hasta muy lejos. Probado: funciona, y es lo que más FPS cuesta |
| [Particular Reforged](https://modrinth.com/mod/particular-reforged) | Salpicaduras, bruma en las cascadas, hojas que caen, vaho |
| [AmbientSounds](https://modrinth.com/mod/ambientsounds) | Viento, pájaros, grillos y mar |
| [Euphoria Patches](https://modrinth.com/mod/euphoria-patches) | Más efectos para Complementary, que se eligen uno a uno |
| [ItemPhysic Lite](https://modrinth.com/mod/itemphysic-lite) | Los objetos se quedan en el suelo en vez de flotar |
| [Terralith](https://modrinth.com/mod/terralith) | Paisajes más variados, con los bloques de siempre. Solo en un mundo nuevo |

### La combinación completa

Además de los de arriba, [más de 100 mods](COMBINACION.md) que se pueden tener todos a la vez. Jugados el 30 y el 31 de diciembre de 2026 con el guion, dos jugadores y mandos virtuales, con cada uno
en lo suyo. **Falta jugarla con los mandos de verdad.** [Qué se ha visto en cada etapa](#la-combinación-por-etapas) y [lo que cuesta](#lo-que-cuesta-la-combinación).

## Casa, cocina y exploración

Funcionan los 13. Cada jugador abre lo suyo, aunque los dos usen el mismo tipo de mueble a la vez, y todo se maneja con el mando.

| Mod | Qué se ha visto con dos jugadores |
| --- | --- |
| Farmer's Delight Refabricated | La olla, el armario y la cesta, una para cada uno |
| Storage Delight | Los nueve muebles que guardan cosas |
| Xerca's Kitchen | Las tartas, el queso, la pizza y la cuba se colocan y se usan. No se ha seguido ninguna receta |
| Xerca's Building Blocks | La librería y el banco de talla, uno para cada uno |
| Beautify Refabricated | Lámparas, persianas, cuadros y macetas se colocan y se usan |
| Skniro's Furniture | Doce muebles con menú, del horno a la nevera. Sillas, sofás y camas también se usan. Sustituye a Macaw's Furniture |
| Kaleidoscope Tavern | Escribir en el cartel, y las estanterías y taburetes. No se ha hecho vino ni cócteles |
| Traveler's Backpack | La mochila de P2 no enseña nada a P1 y conserva lo guardado. Se abre en la mano o desde el [menú de **BACK**](CONTROLES.md#las-teclas-de-otros-mods). Sustituye a Sophisticated Backpacks |
| Waystones | P2 elige destino con el mando y viaja solo; P1 no se mueve |
| Biomes O' Plenty | P2 en uno de sus biomas mientras P1 sigue en casa |
| Dungeons and Taverns | P2 sobre una de sus estructuras. No se ha recorrido por dentro |
| Friends & Foes | Sus diez criaturas, vistas por los dos, y una estructura. Sustituye a Alex's Mobs |
| Mielon's The Sift | Sus criaturas, y P2 en su dimensión con P1 fuera de ella |

También Weapons Expanded: carga, y su tecla para cambiar de arma se pulsa desde el menú de **BACK**. No se ha peleado con sus armas.

## La combinación, por etapas

30 de diciembre de 2026, cada una con `content`, en un mundo nuevo, con Iris y Complementary Unbound. El guion coloca y usa los bloques, pulsa las teclas, y mira las criaturas, los biomas y las
estructuras. Los arreglos, en [CAMBIOS](CAMBIOS.md#081-beta1).

| Etapa | ¿Abre? | Qué se ha visto con dos jugadores |
| --- | --- | --- |
| `handy` | Sí | **Necesitaba un arreglo:** REI echaba a P2 al entrar. Cada uno abre sus recetas, su mapa, Jade y el ordenador de inventario |
| `village` | Sí | Sin fallos. **Fuera Villager Linker:** lleva dentro una copia vieja de Mod Menu, y con los dos el juego no llega ni al menú |
| `farm` | Sí | Todos los animales, vistos por los dos. **Hands-On Delight necesitaba arreglos:** cada uno cocina en su olla, con su cursor, y uno sigue cuando el otro se va |
| `ambience` | Sí | **Necesitaba arreglos:** pisadas dobles y ambiente acelerado. El ambiente es el de donde está P1. Comprobado contando sonidos, **sin escucharlo** |
| `world` | Sí | Los biomas, estructuras y monstruos de cada mod, también en el Nether y el End. En el End salen los de Nullscape y no los de Biomes O' Plenty |
| `together` | Sí | **Necesitaba arreglos.** P2 hace una foto, pinta un cuadro, navega un barco y sube y baja un dirigible sin que a P1 le cambie nada. También los instrumentos, los cofres de Lootr y el libro de Trailmark |
| `trains` | Sí | **Create β funciona con Vulkan.** Todos sus menús, los ordenadores de CC: Tweaked y Tom's Storage, uno para cada uno. Kaleidoscope Tavern no dejaba abrir el juego con Create β: arreglado. **No se ha montado ni conducido ningún tren** |
| `seasons` | Sí, forzado | Serene Seasons solo acepta la 26.4: hace falta [este archivo](../config/mods/fabric_loader_dependencies.json) en `config/`. **Necesitaba un arreglo.** Las hojas y la hierba cambian con la estación en las dos vistas |

Las cuatro de la 0.8.2, el 31 de diciembre de 2026. Los arreglos, en [CAMBIOS](CAMBIOS.md#082-beta1):

| Etapa | ¿Abre? | Qué se ha visto con dos jugadores |
| --- | --- | --- |
| `friends` | Sí | **Necesitaba arreglos.** Cae uno y el otro lo levanta, en los dos sentidos; lo lleva a cuestas; se aprieta la herida desde el menú; y si nadie llega, muere solo él. Se señala desde el menú o con **X**. Con los retos compartidos, lo que consigue P2 le llega a P1, y cada uno mira los suyos |
| `camp` | Sí | **Necesitaba arreglos.** P2 monta, cambia de un inventario a otro, ata el caballo a una valla y lo llama con el cuerno. Su lobo viaja con él y el de P1 se queda. La hoguera cura solo a quien está al lado. P2 escribe un cartel con el mando, y cada uno recibe sus avisos. Los dos ven el cuadro que cambia P2. **Fuera Nature Workshop** |
| `snow` | Sí | **Necesitaba un arreglo.** Los árboles nevados en las dos vistas, y los de P1 lo siguen con P2 en el Nether. También se cubren vallas, escaleras, losas y muros. **No se ha mirado sobre las vías de Create ni en vallas en diagonal** |
| `ruins` | Sí | P2 sobre una estructura de cada mod, también las torres del Nether y del End. Tidal Towns, hecho para la 26.3, sale bien. No se ha entrado en las minas ni en las ciudades hundidas |

**Cuántas estructuras hay** en un cuadrado de 2.000 bloques, con `content`, `world` y `ruins`: unas 240, la mayoría bajo tierra. De las nuevas: una ciudad de Epic Structures, 5 minas de Hopo junto a 52 de las de siempre,
19 ruinas y fósiles en el mar y 2 torres. No estorban, así que Structory: Towers se queda. Es la cuenta de un solo mundo.

**Más vida en el mundo, el 2 de enero de 2027.** Jugando se sentía vacío. Contado en 6 × 6 km del mismo mundo, con todos los mods de `run/completo`: 2.570 estructuras, pero casi todas bajo tierra, en el mar o muy
pequeñas. Con Cristel Lib se ha cambiado la separación de 27 grupos, en `config/cristellib`, `config/towns_and_towers` y `config/vanilla_structures`. Cuanto más baja, más hay:

| | Antes | Ahora |
| --- | ---: | ---: |
| Aldeas, ciudades y tabernas | 24 | 68 |
| De media, hasta la más cercana | 476 bloques | 322 bloques |
| Construcciones que se pisan | 46 | 111 |

- **Solo cambia el terreno que aún no se ha visitado.** Minas, cuevas, campamentos de saqueadores, el Nether y el End siguen igual.
- Subirlo más da 96 aldeas, pero se pisan 195 construcciones. «Pisarse» es que se cruzan sus cajas: no siempre se nota.
- **No se han medido los FPS** ni se ha paseado por el resultado. Una ciudad de Epic Structures va a 49 FPS, y ahora salen más.
- Los ajustes de antes están en `run/completo/config-antes-de-mas-aldeas`. Para volver, se copia lo que hay dentro sobre `run/completo/config`.

#### When Dungeons Arise, el 2 de enero de 2027

Mazmorras enormes: barcos, torres, palacios y fortalezas que vuelan. **Puesto en `run/completo`, ya arreglado**, el 2 de enero de 2027. Sustituye al primero, que iba sin arreglar. Solo salen en el terreno que aún no se ha visitado.

**No hay versión oficial para la 26.4.1.** Se parte del [paquete de la comunidad para la 26.3](https://www.planetminecraft.com/data-pack/when-dungeons-arise-datapack-26-3/), y `gradlew arisePack` lo convierte en un mod.
**Sus construcciones son «All Rights Reserved»:** ni el paquete ni el mod pueden estar en el repositorio ni en una release. Se baja a mano, a `run/packs/When Dungeons Arise 26.3.zip`, y el resultado sale al lado. Su
página no dice ninguna licencia, mirada a mano el 2 de enero de 2027, y eso no es un permiso para repartirlo.

Lo que arregla el convertidor:

| Fallo del paquete | Ahora |
| --- | --- |
| Criaturas con datos de Forge: más de 400 avisos en el registro | Se quitan. Su vida y su daño propios no se perdían, y siguen |
| Cofres que apuntaban a botines que no existen, en Bandit Towers, Illager Fort y Mushroom House: salían vacíos | Tienen los de su propia mazmorra. Elegidos por el nombre; **no se han abierto en el juego** |
| Dos adornos que faltaban, en Foundry y Mechanical Nest | Salen |
| Dos logros que no cargaban | Cargan |
| Tres mapas del cartógrafo de Minecraft (jungla, cabaña de la bruja y aldea), sustituidos por los suyos | Los vende todos |
| Las pequeñas no se apartaban de las grandes | La regla está en su sitio |
| Piezas guardadas con versiones viejas, que el juego ponía al día cada vez | Ya convertidas: construir las 40 seguidas baja de unos 97 a 68 segundos |

**Cuántas hay**, con todos los mods y el mundo del guion: 56 en 6 × 6 km, y la más cercana está a 352 bloques de media. En 20 × 20 km salen todos los tipos menos Mushroom Mines. Aviary no cuenta: solo sale en el End. Más de la mitad son barcos y
otras del mar. Giant Mushroom y Mining System no salen nunca solas, tampoco en el paquete original.

**No estorban.** Sobre el terreno, las parejas que se pisan pasan de 99 a 108. La separación se queda como viene. Esta cuenta deja fuera lo que está bajo tierra y bajo el mar, y no es la misma que la de arriba.

**Lo que cuestan**, a 4K, con dos jugadores, Iris, Complementary y los paquetes de siempre, en FPS. Una pasada:

| | Fuera | Dentro | Dentro, con sus enemigos |
| --- | ---: | ---: | ---: |
| Keep Kayra | 123 | 123 | 131 |
| Shiraz Palace | 124 | 155 | |
| Mechanical Nest | 111 | 105 | 92 |
| Kisegi Sanctuary | 122 | 128 | |
| Infested Temple | 138 | 165 | |

| El mismo sitio, una pasada de cada | Sin ellas | Con ellas |
| --- | ---: | ---: |
| En una aldea | 107 | 98 |
| Volando juntos sobre terreno nuevo | 118 | 119 |
| Volando separados | 133 | 130 |

- En la aldea hay 9 FPS de diferencia con una sola pasada: puede ser casualidad, y habría que repetirla para saberlo. No es la ciudad que iba a 49.
- «Con sus enemigos» es medio minuto en supervivencia al lado de un generador, sin pelear: en Keep Kayra pasan de 23 a 31 criaturas, y en Mechanical Nest, de 27 a 38.
- **Al llegar de golpe**, teletransportándose, el servidor se retrasa entre 2,5 y 3,5 segundos mientras hace el terreno. La imagen no se para: el peor fotograma, 119 ms. Volando no pasa.
- **Los cofres, barriles y vasijas con botín son de Lootr**, así que cada jugador tiene el suyo.
- Los logros de encontrarlas los reciben los dos. Están en inglés.
- El mapa de un cartógrafo hacia la más rara para el juego medio segundo.

**Sin probar:** recorrer una entera jugando, sus encantamientos y sus jefes.

**Ningún mod sobra por su culpa.** En los mismos 6 × 6 km, sobre el terreno:

| Mod | Cuántas | Parejas en que se pisa con otra |
| --- | ---: | ---: |
| When Dungeons Arise | 56 | 9 |
| Dungeons and Taverns | 130 | 58 |
| Structory | 146 | 25 |
| Towns and Towers | 71 | 37 |
| Structory: Towers | 61 | 17 |
| Tidal Towns | 9 | 4 |

#### BetterNether y BetterEnd, el 2 de enero de 2027

**Puestos en `run/completo`**, junto a Incendium y Nullscape. Son las versiones beta 26.401.4, con tres bibliotecas: BCLib, World Weaver y WunderLib.

**Conviven los cuatro.** World Weaver pone su generador en el Nether y en el End, aunque Incendium y Nullscape pongan el suyo, y reparte el sitio entre los biomas de todos. Medido en un mundo nuevo, en 12 × 12 km:

| | Sin ellos | Con ellos |
| --- | --- | --- |
| Nether | Biomes O' Plenty 42 %, Minecraft 37 %, Incendium 21 % | BetterNether 41 %, Incendium 34 %, Biomes O' Plenty 15 %, Minecraft 10 % |
| End | Minecraft 72 %, Nullscape 28 % | BetterEnd 53 %, Minecraft 32 %, Nullscape 8 %, Biomes O' Plenty 7 % |

- **Hace falta un mundo nuevo.** Al abrir uno de antes, el guion se quedó esperando, seguramente a una pregunta en pantalla. No se ha mirado más.
- **Con dos jugadores:** 639 comprobaciones de menús, 95 de criaturas y 32 de biomas y estructuras, sin fallos. Encontraron [un fallo de Couchcraft con los carteles](CAMBIOS.md#084-beta2), ya arreglado.
- **FPS a 4K, con shaders y dos jugadores:** 116 en el Nether y 116 en el End, **sin Incendium ni Nullscape**. Con los cuatro solo se ha medido sin shaders, a 1440p: 326 y 606, en una pasada.
- Con los cuatro y shaders, la única partida se cayó al entrar en el mundo, con [el fallo de siempre](ESTADO.md#a-vigilar). Con una sola no se sabe si tienen que ver.
- **Sin probar:** los rituales de BetterEnd, sus portales y matar al dragón.

Lo que conviene saber de estos:

- **Mascotas:** viajan con quien se teletransporta. **Por un portal solo pasan si entran en él**, como siempre: el mod no lo mira. Se ha visto con un comando; con Waystones debería ir, porque usa lo mismo, pero no se ha probado. Con Redomesticate solo
  viajan las que tienen puesto que te sigan.
- **El botón de Horseman** que va de tu inventario al del caballo quedaba debajo de la lista de REI. En `run/completo` está movido a la izquierda, en `config/horseman-client.toml`.
- **Hogueras:** en `run/completo` curan a 6 bloques y durante 10 segundos. De fábrica son 16 bloques y un minuto, y con una en casa no haría falta comer.
- **Señalar con X** pide poner la tecla de Ping Wheel en el botón central del ratón. En `run/completo` ya está.
- **Revive Your Teammates** dice los botones del mando, y tiene dos propios para quien ha caído: [cuáles son](GUIA-RAPIDA.md#si-uno-cae). Los mensajes que dicen «clic derecho» los trae así el mod: es **LT**.
- **Los retos y los títulos de los biomas están en inglés.** Para los retos hay un [paquete en español](https://modrinth.com/resourcepack/bacap-language-pack), sin probar.
- **Los avisos de Areas** se han puesto en español en `config/serilum/areas.json`. No tapan los títulos de Wandering Traveler, que salen debajo.

Cosas que se notan y no son fallos:

- La terminal de Tom's Storage es muy alta: con la pantalla partida en horizontal se sale un poco por arriba y por abajo.
- En el ordenador de inventario, abrir los ajustes y ordenar están en la misma tecla. Desde el menú de **BACK** siempre abre los ajustes: para ordenar, el botón del propio inventario.
- Aparcar el dirigible pide mantener su tecla, y el menú de **BACK** solo da un toque.
- El registro se queja de dos recetas de Create para flores de Biomes O' Plenty y de que Jade no puede leer Exposure. No se nota jugando.

### Dos inventarios creativos

El 31 de diciembre de 2026, con dos mandos virtuales, a 3440 × 1440, uno al lado del otro, con Iris y Complementary Unbound.
En `run/trial-full` se comprobaron los 115 archivos de `mods` contra los de `run/completo`. Coincidían todos. Se usaron mundos de prueba nuevos con la misma semilla.

| Prueba en la arena | FPS medios | Peor fotograma |
| --- | ---: | ---: |
| Los dos abren a la vez, antes del arreglo | 0,9 | 1.181 ms |
| Los dos abren a la vez, con cachés separadas | 102,3 | 22 ms |
| P1 cierra y vuelve a entrar mientras P2 sigue dentro | 117,6 | 20 ms |

El guion `mods`, parte `catalogue`, mide cuatro segundos con los dos menús abiertos y tres tras volver a entrar.
Además comprueba que cada uno conserva su lista de búsqueda durante esos segundos. Antes se rehacían las listas aunque nadie tocara el mando.
Pasaron las 15 comprobaciones, incluida la vuelta de REI al inventario de P2 después de que P1 volviera a abrir el suyo.

### Lo que cuesta la combinación

Dos jugadores a 4K, con los paquetes y ajustes de [los principales](#los-principales), en FPS. Una pasada de cada etapa, dos de la primera y tres de «todo junto». Entre dos pasadas iguales hay
hasta 3 FPS de diferencia entre criaturas y hasta 11 volando, así que una etapa que cambia menos de eso no se nota.

| | Entre 120 criaturas | Al volver a verlas | Volando juntos | Volando separados |
| --- | ---: | ---: | ---: | ---: |
| **`content`** | **39** | **46** | **71** | **71** |
| Con `handy` | 36 | 42 | 66 | 69 |
| Con `village` | 38 | 47 | 71 | 78 |
| Con `farm` | 33 | 45 | 71 | 79 |
| Con `ambience` | 37 | 45 | 72 | 71 |
| Con `together` | 35 | 41 | 71 | 68 |
| Con `trains` | 32 | 43 | 71 | 74 |
| Con `world` | 39 | 46 | 131 (otro terreno) | 153 (otro terreno) |
| Con `seasons` | 37 | 45 | 71 | 72 |
| **Todo junto** | **30** | **34** | **107 (otro terreno)** | **127 (otro terreno)** |
| Todo junto y Distant Horizons | 19 | 23 | 63 | 99 |

**Con lo de la 0.8.2**, el 31 de diciembre de 2026, medido otra vez todo el mismo día. Entre criaturas y en una aldea, alternando con y sin lo nuevo. Entre paréntesis, de la pasada peor a la mejor:

| | Entre 120 criaturas | Al volver a verlas | Volando juntos | Volando separados | En una aldea |
| --- | ---: | ---: | ---: | ---: | ---: |
| **`content`**, 2 pasadas | 37 | 44 | 68 | 69 | |
| Con `friends` | 38 | 45 | 69 | 72 | |
| Con `camp` | 36 | 44 | 70 | 71 | |
| Con `snow` | 37 | 46 | 73 | 84 | |
| Con `ruins` | 35 | 47 | 73 | 76 | |
| **Todo, sin lo nuevo** | **29** (27 a 31) | **34** (32 a 36) | **104** | **120** | **71** (69 a 74) |
| **Todo, con lo nuevo** | **28** (24 a 31) | **33** (32 a 34) | **93** | **135** | **49** (48 a 49), en una ciudad |

Cinco pasadas sin lo nuevo y siete con ello entre criaturas; tres y cinco en la aldea; volando, dos y dos.

- **Entre criaturas, la ronda quita alrededor de 1 FPS**, menos de lo que cambia de una pasada a otra. Ninguna etapa destaca.
- **Una ciudad de Epic Structures va a 49 FPS**, y sus fotogramas más lentos, a unos 25. No es el mismo sitio que la aldea con la que se compara: hay más casas, más gente y más hojas a la vista. Sale una cada
  70 chunks más o menos.
- **Volando juntos** se pierden unos 10 FPS, y separados se ganan 15. Las pasadas de cada lado coinciden, así que no es casualidad, pero no se ha mirado por qué.
- **Quitar la niebla no cuesta FPS:** 28 y 27 entre criaturas, y 49 y 48 en la ciudad.

De las dos tablas:

- **`world` cambia el terreno**, así que volando no se puede comparar con las demás: «todo junto» solo con «todo junto y Distant Horizons».
- **Entre criaturas manda el procesador**, no la gráfica, que va al 30 %. Ninguna etapa cuesta mucho por sí sola: se van sumando.
- **Memoria:** de 3 a 5 GB de los 8 que tiene Java. **Abrir:** 50 segundos hasta el menú, por 23 con `content`, y 15 más para un mundo nuevo.

**Distant Horizons.** Con todo puesto, los dos separados y quietos en lo alto, con el horizonte ya hecho: de 118 a 69 FPS, y de 102 a 79 con P2 en el End. Mientras lo prepara, entre criaturas quita un
tercio, y hay parones de hasta tres décimas al entrar P2. En un sitio nuevo tarda minuto y medio en estar hecho para los dos.

## Gráficos y rendimiento

| Mod | Qué se ha visto |
| --- | --- |
| Sodium e Iris, con Complementary | Ya funcionaban. Repetidos con los de esta lista |
| rotrBLOCKS y sus complementos, ModernArch y Fresh Animations: Player Extension | Bloques, criaturas y jugadores, bien en las dos vistas. El registro solo se queja de una imagen de rotrBLOCKS con mayúsculas en el nombre, y no se nota |
| Distant Horizons | **Necesitaba arreglos, que ya lleva Couchcraft.** Cada jugador tiene su horizonte, también lejos del otro o en otra dimensión |
| Continuity | El cristal unido, en todas las vistas |
| ETF, EMF y Fresh Animations | Las criaturas se mueven con sus animaciones en las cuatro vistas |
| ImmediatelyFast | Ningún texto ni barra se cruza de una vista a otra. [No da FPS](#lo-que-cuesta) |
| Entity Culling | Cada uno ve a sus criaturas, mirando a sitios distintos. [No da FPS](#lo-que-cuesta) |
| FerriteCore y Lithium | Entrar, morir, viajar y salir sin diferencias |
| Sound Physics Remastered | Como antes: su eco se detiene mientras la pantalla está dividida |

Con Distant Horizons, en un sitio nuevo el paisaje lejano aparece por zonas y al principio se ven cortes. Uno solo lo tiene entero en 25 segundos,
y dos separados, los dos a la vez en 50. Después queda guardado.

Es con diferencia el que más pesa: jugando solo, de 600 FPS a 206, y con cuatro jugadores, de 250 a 88. Con dos, y con todos los mods gráficos, 221,
todo a 1600 × 900. El arreglo no añade coste. Si a 4K se queda corto, es el primero que conviene quitar.

## Radiante, en lugar de Sodium e Iris

Sustituye a los dos y a los shaders: no puede estar en la misma instancia. La versión de Modrinth no sirve para dos jugadores. [La nuestra](https://github.com/JCruzGhy/Radiante),
la 1.4.0-couch.4, sí, y lleva DLSS para cada uno. **Aparcada:** se ha elegido Complementary Unbound, que se ve como se quería y va parecido. Quedó sin mirar que el agua vista
desde arriba hace cosas raras. Con ella no sirven las hojas 3D de rotrBLOCKS.

Lo medido, en [RADIANTE.md](RADIANTE.md).

## Mapas, inventario y otros

P2 ha pulsado todas las teclas de estos mods desde la rueda, sin cierres y sin que a P1 se le abriera nada. Algunas cambian algo para todos,
como la de esconder el minimapa.

| Mod | Qué se ha visto |
| --- | --- |
| Xaero's World Map | **Necesitaba arreglos, que ya lleva Couchcraft.** Hay un solo mapa, y solo se descubre por donde pasa P1. Lo pueden abrir los dos a la vez, cada uno mirando donde quiera, y sale también el otro |
| Xaero's Minimap | **Necesitaba arreglos, que ya lleva Couchcraft.** Cada uno tiene el suyo, y ve al otro como una flecha de su color si está cerca |
| JourneyMap y Dynamic Crosshair | Ya funcionaban. Repetidos con los de esta lista |
| Mod Menu, Jade y REI | Cada uno abre sus menús en su parte de la pantalla. En REI se comprobó que P2 mueve el cursor, cambia de categoría con LB y RB y vuelve a su inventario con B |
| Simple Voice Chat | Carga y abre sus menús. No se ha hablado: hay un solo micrófono, y en el sofá no hace falta |
| Custom Player Models | Carga y abre su menú de gestos. No se ha cambiado ningún modelo |
| Physics Mod | Carga y abre su menú, pero dejó dos errores en el registro al dibujar un bloque de otro mod. Mejor sin él |

## No están para la 26.4.1

Mirado en Modrinth el 29 de diciembre de 2026. Otros veinte, mirados el 30, en [los que tienen que esperar](COMBINACION.md#los-que-tienen-que-esperar).

| Mod | Hasta qué versión llega | En su lugar |
| --- | --- | --- |
| Macaw's Furniture, Windows, Doors y Bridges | 26.3 | Skniro's Furniture y Storage Delight, para los muebles. Para ventanas, puertas y puentes no hay nada parecido |
| Alex's Mobs Continued y Naturalist | 26.3 | Friends & Foes |
| Alex's Caves Continued | 26.3 | Nada parecido. The Sift añade otro mundo que explorar |
| Create Fly | 26.3 | Nada parecido |
| Sophisticated Backpacks | En 26.4.1 solo para NeoForge | Traveler's Backpack |
| Valhelsia Furniture | Necesita una biblioteca que no está para Fabric 26.4.1 | Skniro's Furniture |
| Let's Do Vinery | 1.21.1 | Kaleidoscope Tavern |
| Better Combat · Epic Fight | 26.3 · 1.21.1, sin Fabric | Weapons Expanded |
| ReplayMod · Figura | 26.3 · 1.21.4 | Custom Player Models, para los modelos |

## Probar otro mod

Hay una partida automática que mira cualquier mod sin tocar el proyecto: se deja su JAR en `run/automated/mods/`, con lo que necesite, y

```powershell
.\gradlew.bat runClient -PcouchDev=MiMod -PcouchSuite=mods
```

Los dos jugadores usan a la vez sus bloques con menú, P2 pulsa todas sus teclas, y se ven sus criaturas, dimensiones, biomas y estructuras. Las
capturas quedan en `run/automated/couchcraft-dev/`: **hay que mirarlas**, porque que no falle nada no quiere decir que se vea bien.

Para jugar uno mismo, con mandos de verdad y con sonido:

```powershell
.\gradlew.bat runClient "-PwithMods=content,graphics,extras" -PwithAllMods
```
