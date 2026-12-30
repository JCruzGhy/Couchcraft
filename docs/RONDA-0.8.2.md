# La ronda de la 0.8.2

30 de diciembre de 2026 · Minecraft 26.4.1, Fabric. Mods pequeños para que el mundo tenga más vida: expediciones, ruinas, nieve y cosas para hacer los dos. Se suman a
[la combinación completa](COMBINACION.md).

**Nada de esto se ha abierto todavía en el juego.** Se ha mirado cada mod en Modrinth o CurseForge, y los que entran se han leído por dentro, menos
Cycle Paintings, Nature Workshop y Fast Backups. De 45 propuestos se prueban 15, más tres que
no estaban: Wandering Traveler, Nature Workshop y Fast Backups. Cuando se prueben, lo que se vea va a [MODS.md](MODS.md) y este documento se borra.

## Los que se prueban

Cada etapa es una lista de `config/mods/`, con sus versiones exactas.

### 1. `friends` · Jugar en pareja

| Mod | Qué da | Qué hay que mirar |
| --- | --- | --- |
| [Revive Your Teammates](https://www.curseforge.com/minecraft/mc-mods/revive-your-teammates) 1.0.2 | Al caer no mueres: te arrastras 30 segundos y el otro te levanta manteniendo **LT** 8 segundos | **Fallará sin arreglo.** Guarda quién está caído una sola vez y lo borra al cambiar de mundo; con dos jugadores, eso es en cada paso. Clases `ClientState` y `ReviveClient` |
| [Ping Wheel](https://modrinth.com/mod/ping-wheel) 1.13.1 | Señalar un sitio, un bicho o un objeto para que el otro lo vea | Las marcas, la que se está mirando y la dimensión se guardan una vez: `PingManager`, `PingController`, `GameContext`. Probar con uno en el Nether |
| [BlazeandCave's Advancements](https://modrinth.com/datapack/blazeandcaves-advancements-pack) 1.22 | Más de mil retos, que pueden ser compartidos | Es un datapack: va en la carpeta `datapacks` del mundo. Que un reto de P2 le llegue a P1, y que los avisos no tapen la pantalla |
| [Better Advancements](https://modrinth.com/mod/better-advancements) 0.6.0.85, alfa | Una pantalla de avances más grande. Con mil retos hace falta | Moverse por ella y cambiar de pestaña con el mando, y uno abierto en cada mitad |

- **Señalar con el botón X.** Una rueda es lenta para señalar. Si la tecla de Ping Wheel se pone en la misma que «coger bloque», el propio mod coge el bloque si lo tienes cerca y señala si no. El
  botón **X** serviría para las dos cosas, sin gastar otro.
- **Rendirse** pide mantener una tecla 3 segundos, y la rueda solo da un toque. No es grave: a los 30 segundos se acaba solo.
- **Revive Your Teammates es de un autor nuevo**, con unas 300 descargas. Leído por dentro, no se conecta a ningún sitio. Sus enganches no avisan si fallan, así que hay que comprobar que de verdad te caes.
- **El modo compartido de los retos** se activa con `/function blazeandcave:config/coop_on`, que pide un mundo con trucos. Escribirlo una vez con el teclado basta.

### 2. `camp` · Expediciones y casa

| Mod | Qué da | Qué hay que mirar |
| --- | --- | --- |
| [Horseman](https://modrinth.com/mod/horseman) 1.7.9 | Atar el caballo sin bajarse, llamarlo con un cuerno, subirlo a un bote y no engancharse en las hojas | Al cambiar entre su inventario y el tuyo mueve el ratón de verdad (`SwitchInventory`): puede llevarse el cursor de P1. Que conviva con Horse Expert |
| [Followers Teleport Too](https://modrinth.com/mod/followers-teleport-too) 3.3 | Tus mascotas y tu montura viajan contigo por Waystones y portales | Que solo vayan las de quien viaja. Redomesticate tiene un encantamiento parecido: que no salgan dobles |
| [Healing Campfire](https://modrinth.com/mod/healing-campfire) 7.2 | Las hogueras curan a quien está cerca | Cura en 16 bloques y durante un minuto: con una hoguera en casa no haría falta comer. Probar con radio 6 y 10 segundos |
| [Areas](https://modrinth.com/mod/areas) 8.1 | Un cartel da nombre a un sitio, y sale al entrar y al salir | El mensaje y los sitios donde estás se guardan una vez: `GUIVariables` y `AreaVariables.enteredAreas`. Escribir el cartel con el mando |
| [Wandering Traveler](https://modrinth.com/mod/wandering-traveler) 2.0.0 | Un título al llegar a cada bioma y dimensión. En lugar de Traveler's Titles | Olvida todo cuando cambia de jugador, así que el título saldría sin parar: `TitleTracker` y `TitleState`. Sale arriba, donde los de Areas: mover uno |
| [Cycle Paintings](https://modrinth.com/mod/cycle-paintings) 5.0 | Elegir el cuadro sin romperlo y volverlo a poner | Poco: todo pasa en el servidor |
| [Nature Workshop](https://modrinth.com/mod/nature-workshop) 1.0.2 | Acuarios y terrarios con animales vivos dentro | Muchos objetos y pantallas propias. Que quepan los de Sea Life. Unas 3.000 descargas: si da guerra, fuera |

Wandering Traveler no tiene dibujos para los biomas de Terralith ni Biomes O' Plenty: los escribe con letras normales. Si queda raro, fuera, y se queda Areas.

### 3. `snow` · Invierno

| Mod | Qué da | Qué hay que mirar |
| --- | --- | --- |
| [Snow! Real Magic!](https://modrinth.com/mod/snow-real-magic) 26.4.4 | Nieve sobre escaleras, vallas, losas y hojas, que se acumula al nevar | La nieve de las hojas se guarda una vez para el juego entero (`SnowyLeaves`). Si P2 se aleja o va al Nether, los árboles de P1 pierden la suya |

- **Es el arreglo más difícil:** esos datos los leen también los hilos que preparan el terreno, y ahí no sirve cambiar de jugador. Mejor guardarlos por dimensión y no borrar lo que otro tiene cargado.
- **Probarlo con Serene Seasons y Snow Under Trees**, que ya lo conocen y traen código para él.
- Mirar la nieve sobre las vías y máquinas de Create, y sobre las vallas y muros en diagonal.

### 4. `ruins` · Sitios que encontrar

| Mod | Qué da | Qué hay que mirar |
| --- | --- | --- |
| [Epic Structures: Villages](https://modrinth.com/mod/epic-structures-villages) 2.0.1 | Cambia las cinco aldeas de Minecraft por ciudades medievales, cada 70 chunks | Los FPS dentro de una ciudad, con tanta gente. Que los aldeanos sigan con Villagers Tasks y Trading Post. Está hecho para versiones viejas: que no falten trozos |
| [Hopo Better Underwater Ruins](https://modrinth.com/mod/hopo-better-underwater-ruins) 1.2.10 | Ciudades hundidas, fósiles y tesoros | Llegar en barco y bajar |
| [Hopo Better Mineshaft](https://modrinth.com/mod/hopo-better-mineshaft) 1.3.9 | Minas distintas según el bosque de arriba | Se suman a las de siempre: que el subsuelo no quede hueco |
| [Structory: Towers](https://modrinth.com/mod/structory-towers) 1.0.20 | Torres y puestos, también en el Nether y el End | Ya hay torres de Structory, Towns and Towers y Dungeons and Taverns: que no salga una en cada colina |
| [Tidal Towns](https://modrinth.com/mod/tidal-towns) 2.0 | Pueblos flotantes en el mar | Es para la 26.3, pero no lleva código, solo edificios. Si no salen, fuera sin insistir |

Con tantas estructuras, contarlas: en un mundo nuevo, cuántas de cada mod hay en un cuadrado de 2.000 bloques. Si estorban, se quita primero Structory: Towers.

### Aparte: copias de seguridad

[Fast Backups](https://modrinth.com/mod/fastback) 0.37.0 (`fastback:dBNQ8Scp`) en lugar de Mochi Backup, que **no acepta la 26.4.1**: su archivo pide la 26.4 o anterior. Guarda solo lo que cambia. Entra si
hace la copia sola al salir del mundo, sin comandos después del primer día, y si se comprueba que **la copia se puede recuperar** con las cosas de los dos.

## Los que se descartan

Se podrían poner, pero no:

| Mod | Por qué |
| --- | --- |
| Pet Names | Innecesario: si queremos ponerle nombre a un animal, se lo ponemos |
| Villager Death Messages | Más avisos en pantalla para algo que casi no se notará |
| Snowballs Freeze Mobs | Una gracia de un día, y facilita demasiado las peleas |
| ChoiceTheorem's Overhauled Village | Towns and Towers ya pone aldeas distintas en cada bioma. Además usa el mismo hueco que Epic Structures, y con sus números saldría una ciudad de cada treinta aldeas. **Es el repuesto** si Epic Structures falla |
| Simple Revive | Más conocido, y se usa solo con agacharse. Pero mata de verdad y te hace reaparecer, así que Universal Graves haría una tumba con tus cosas en cada caída |
| ChessMod | El único ajedrez para la 26.4.1. En alfa, y guarda una sola partida para todo el juego: no sirve para dos en el mismo PC |
| Mailbox, Benched | Cartas para quien está en el mismo sofá, y bancos que ya tiene Skniro's Furniture |

## Los que no se pueden todavía

No tienen versión de Fabric para la 26.4. Se vuelve a mirar el [25 de enero](ESTADO.md#081--la-combinación-completa).

| Mod | Hasta dónde llega en Fabric | Mientras tanto |
| --- | --- | --- |
| **Guard Villagers** | 26.2. Para la 26.4.1 solo hay NeoForge | Nada parecido |
| **Let's Do** Vinery, Beachparty y HerbalBrews | 1.21.1. Vinery tiene una continuación de otro autor para la 26.3 | Kaleidoscope Tavern |
| Let's Do Bakery y Brewery | 1.20.1, marcados como antiguos | Farmer's Delight y Kaleidoscope Tavern |
| Farmer's Respite | En Modrinth, solo para Forge 1.20.1 | |
| Naturalist, Alex's Caves Continued | 26.3 | Friends & Foes, Re:Animal y The Sift |
| Fish of Thieves, Better Archeology | 26.3 | Sea Life y Hopo |
| Chalk, Wakes, Immersive Melodies | 26.3 | Music Maker, para lo último |
| Comforts | 26.2 | La mochila de Traveler's Backpack ya lleva saco de dormir |
| Supplementaries, Amendments, Artifacts, Traveler's Titles | 26.1.2 | Wandering Traveler, para lo último |
| Doggy Talents Next, Tide, Deeper and Darker, Handcrafted | 1.21 | Redomesticate y Skniro's Furniture |
| Immersive Weathering | 1.20.1, parado desde enero de 2025 | |

**Forzarlos no sirve.** Se ha comprobado con los seis que llegan a la 26.3 y llevan código: Chalk, Better Archeology, Fish of Thieves, Wakes, Naturalist e Immersive Melodies. Todos llaman a partes de
Minecraft que en la 26.4 cambiaron de sitio, como `SoundType` o `RenderPipelines`. **Los tres primeros dicen aceptar la 26.4.1, y no hay que creerles.** Vinery y Alex's Caves Continued no se han mirado así.

Tampoco hay nada para la 26.4.1 de dardos, billar, cartas, álbumes ni mantas de picnic.

## Cómo se prueba

1. **Etapa a etapa y en este orden**, cada una en un mundo nuevo de `run/automated`, con dos jugadores:

   ```powershell
   .\gradlew.bat --no-daemon runClient -PwithIris -PcouchDev=Friends -PcouchSuite=mods "-PwithMods=content,together,friends"
   ```

   Con las demás: `content,farm,camp` · `content,ambience,seasons,snow` · `content,world,ruins`. Revive Your Teammates se deja en `run/automated/mods/` y se quita al acabar.
2. **Lo que el guion no hace solo**, con una comprobación nueva: caer y que el otro te levante, señalar en las dos direcciones, entrar en un sitio con nombre mientras el otro sigue fuera, viajar con una mascota, y que
   nieve con cada uno en una dimensión.
3. **Todo junto**, con los archivos de `run/completo` más los nuevos, en una carpeta aparte.
4. **Medir a 4K** como en [lo que cuesta la combinación](MODS.md#lo-que-cuesta-la-combinación), y además dentro de una ciudad de Epic Structures. Hoy, con todo, son 30 y 34 FPS entre criaturas. Si la ronda entera quita más
   de 3, se busca cuál es y se decide con el usuario.

**`run/completo` ya tiene un mundo empezado: no se toca.** Los mods nuevos se le ponen cuando el usuario lo diga, con una copia del mundo hecha antes. En ese mundo, lo de `ruins` solo saldrá donde no se haya
estado todavía.
