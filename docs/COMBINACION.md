# La combinación completa

30 de diciembre de 2026 · Minecraft 26.4.1, Fabric, con Couchcraft y [los mods principales](MODS.md#los-principales). Sale del listado del usuario, `Docs/Listado-mods-completo.md`, que no está en el repositorio.
Lo que hay que hacer con ella, en [ESTADO.md](ESTADO.md#081--la-combinación-completa).

**Jugada con el guion, y falta con los mandos de verdad.** Dos jugadores virtuales han pasado por todas las etapas y por la combinación entera en un mundo nuevo, el 30 de diciembre de 2026: sin
cierres y con cada uno viendo y manejando lo suyo. [Qué se ha visto y cuánto cuesta](MODS.md#la-combinación-por-etapas). De los 60 mods nuevos ha salido uno, Villager Linker.

**Lo siguiente** son 17 mods pequeños, sin probar todavía: [la ronda de la 0.8.2](RONDA-0.8.2.md).

## Lo que cambia respecto al listado

**No hace falta la 26.3 para tener Create y trenes.** El listado no encontró Create para la 26.4.1. Existe [Create β](https://www.curseforge.com/minecraft/mc-mods/create-beta), del 28 de
diciembre, y [Steam 'n' Rails](https://modrinth.com/mod/create-fly-steam-n-rails-continued) ya se apoya en él. La fábrica, los trenes, la granja y la casa caben en el mismo mundo.

## Qué lleva

Cada etapa es una lista de `Couchcraft/config/mods/`, con sus versiones exactas. Van de menos a más riesgo.

| | Etapa | Qué da | Mods |
| --- | --- | --- | --- |
| 0 | `content`, ya probada | Cocina, muebles, taberna, mochilas, viajes, biomas, estructuras y otra dimensión | Farmer's Delight, Storage Delight, Xerca's Kitchen y Building Blocks, Beautify, Skniro's Furniture, Kaleidoscope Tavern, Traveler's Backpack, Waystones, Biomes O' Plenty, Dungeons and Taverns, Friends & Foes, The Sift, Weapons Expanded |
| 1 | `handy` | Jugar cómodos: mapa, recetas, orden y atajos | REI, Jade, los dos Xaero, AppleSkin, Shulker Box Tooltip, Dynamic Crosshair, Mod Menu, Inventory Sorting, Easy Anvils, Easy Magic, FallingTree, RightClickHarvest, Double Doors, Carry On, Visual Workbench, Lithium, FerriteCore, spark, Chunky |
| 2 | `village` | Una casa mejor y una aldea con gente que trabaja | Diagonal Windows, Fences y Walls, Reconnectible Chains, Villagers Tasks, Villager Names, Trading Post |
| 3 | `farm` | Animales, mascotas, el mar y cocinar con las manos | Re:Animal, Redomesticate, Sea Life, Untitled Duck Mod, Horse Expert, Hands-On Delight, More Delight, Cosy Farms |
| 4 | `ambience` | Sonido y detalles que lo hacen creíble | AmbientSounds, Presence Footsteps, Particular, ItemPhysic Lite, Snow Under Trees, Euphoria Patches |
| 5 | `world` | Un mundo nuevo que explorar, con monstruos grandes | Terralith, Continents, Structory, Towns and Towers, Mutant Monsters, Incendium (Nether), Nullscape (End) |
| 6 | `together` | Cosas para hacer los dos | Sails and Airships, Exposure, Joy of Painting, Music Maker, Trailmark, Lootr, Universal Graves |
| 7 | `trains` | Máquinas, trenes y ordenadores | Create β, Steam 'n' Rails, CC: Tweaked, Tom's Simple Storage |
| 8 | Aparte | Ver el paisaje hasta muy lejos | Distant Horizons. Funciona, y **se queda fuera**: es lo que más FPS cuesta |
| 9 | `seasons` | Las estaciones del año | Serene Seasons, forzado: solo acepta la 26.4 |

Añadidos que no estaban en el listado: **Joy of Painting**, del autor de los otros Xerca, porque Immersive Paintings no está para la 26.4, y **Mutant Monsters**, porque no había ningún
enemigo grande. Particular, ItemPhysic Lite y Euphoria Patches ya se habían propuesto.

## Dónde había que mirar

| Mod | Qué ha pasado |
| --- | --- |
| **Create β** y los trenes | Va con Vulkan. Faltaba darle a cada jugador lo suyo. **No se ha conducido ningún tren**, y siguen abiertos dos fallos del mod: trenes que cierran el juego al [cruzar un portal](https://github.com/BlackBoxCreations/CreateBeta/issues) o al seguir un horario |
| **Exposure** y **Sails and Airships** | Movían la cámara o la barra del otro. Arreglado |
| **Hands-On Delight** | Con dos jugadores no abría nada. Arreglado: cada uno se inclina sobre su olla |
| **Trailmark**, **Joy of Painting**, **CC: Tweaked** | Se abren y se cierran con el mando. En el cuadro hay que soltar el cursor con **L3**. Escribir en un ordenador, sin probar |
| **AmbientSounds** | Suena lo de donde está P1 |
| **Nullscape** e **Incendium** | Se generan los dos. En el End mandan los biomas de Nullscape sobre los de Biomes O' Plenty |
| **Universal Graves** | Abre. No se ha muerto nadie para verlo |

**Create β es de un autor nuevo**, con el proyecto creado hace menos de tres semanas y pocas descargas. Mirado por encima, solo se conecta para bajar los dibujos de Create, y comprueba
que son los que tienen que ser. No es una garantía: por eso va el último y en una carpeta aparte.

**Se verá mezclado.** rotrBLOCKS solo tiene texturas de 128x para los bloques de Minecraft. Lo de Create, los muebles o los biomas de Biomes O' Plenty saldrá con la textura normal. La
etapa `world` no tiene ese problema: Terralith, Continents, Structory, Towns and Towers, Incendium y Nullscape construyen con bloques de siempre.

## Cómo probarla

**Siempre en un mundo nuevo.** La etapa `world` no se puede quitar de un mundo ya creado, y Create tampoco sin perder lo construido.

La partida está montada en `Couchcraft\run\completo`, con todo menos Distant Horizons, vuestros perfiles y los mismos ajustes. No toca la vuestra, que sigue en `run\iris`. En PowerShell:

```powershell
cd C:\Users\juanc\Desktop\Projects\Couchcraft
$env:JAVA_HOME = (Get-Item "$HOME\.jdks\jdk-25*" | Select-Object -First 1).FullName
.\gradlew.bat --no-daemon runClient -PwithIris --args="--username Jugador1 --width 2560 --height 1440 --gameDir C:/Users/juanc/Desktop/Projects/Couchcraft/run/completo"
```

La primera vez necesita internet, para los dibujos de Create.

Con el guion automático, que mira los menús, las teclas, las criaturas y los mundos de cada mod con dos jugadores, se prueba etapa a etapa:

```powershell
.\gradlew.bat --no-daemon runClient -PwithIris -PcouchDev=Etapa1 -PcouchSuite=mods "-PwithMods=content,handy"
```

Create β y Cosy Farms no están en Modrinth: para `trains` y `farm`, sus archivos se copian de `run\completo\mods` a `run\automated\mods`, y después se quitan. Para `seasons`, `config\mods\fabric_loader_dependencies.json`
se copia a la carpeta `config` de la partida.

De cada etapa hay que apuntar en [MODS.md](MODS.md) si abre, qué falla con dos jugadores y cuántos FPS cuesta. Lo que no se pueda arreglar, fuera.

## ¿Y bajar a la 26.3?

**No, de momento.** Mirado el 30 de diciembre de 2026 en Modrinth, con 27 mods de los que faltan:

- **La 26.4 tiene 22 días.** A la 26.3 llegaron los 27, y 24 de ellos en 54 días o menos. Ese plazo, contado desde la 26.4, acaba a finales de enero, antes de la fecha de la meta.
- **Esta vez van más lentos.** A los 22 días de la 26.3 ya habían llegado 20 de los 27. A la 26.4 solo Serene Seasons, que no acepta la 26.4.1 pero funciona forzándolo. No hay garantía de que lleguen.
- **El motivo más fuerte ya no está:** Create y los trenes tienen versión para la 26.4.1.
- **Cuesta más que cuando se estudió, en la 0.6.0.** Entonces no compilaban 19 de 141 archivos y fallaban 4 enganches. Hoy hay 173 archivos y 14 mixins más, entre ellos los de Distant
  Horizons y las cachés de Iris. No se ha vuelto a probar. Cadencia también habría que adaptarla.
- **Un mundo de la 26.4.1 no se abre en la 26.3**, y cada versión habría que probarla dos veces.

**Se vuelve a mirar el 25 de enero de 2027.** Solo se haría si para entonces faltan mods sin los que no se quiere jugar, como Alex's Caves o los Macaw's, y sería cambiarse del todo a la
26.3, no mantener las dos. Forzar los de la 26.3 no es un atajo: [de los seis que se miraron no sirve ninguno](RONDA-0.8.2.md#los-que-no-se-pueden-todavía).

## Lo que se queda fuera

| Mod | Por qué |
| --- | --- |
| Alex's Mobs y Alex's Caves, los Macaw's, Vinery, Better Archeology, Naturalist, Immersive Aircraft, Melodies y Paintings, Nature's y Explorer's Compass, Tectonic, Geophilic, Explorify, Stellarity, Wizards, Paladins, Wakes | No hay versión para la 26.4 |
| Create Aeronautics | Fabric llega a la 26.3. Sails and Airships cubre lo de volar |
| Villager Linker | Lleva dentro una copia vieja de Mod Menu: con los dos, el juego no llega al menú. Tampoco jugando solo |
| BuildCraft, Tech Reborn, Extended Drawers | Create y Tom's Simple Storage ya lo hacen |
| Aviation OG, PeterWolf's Planes, Shippy Ships | Una sola forma de volar y navegar para empezar |
| BetterNether y BetterEnd | Incendium y Nullscape usan bloques de Minecraft, y se verán en 128x |
| JourneyMap, EMI, WTHIT, Sophisticated Backpacks, Exline's, Humility y Valhelsia Furniture, Cooking for Blockheads, Enchanting Infuser | Repiten lo que ya hay |
| Entity Culling e ImmediatelyFast | Medidos: no dan FPS |
| Physics Mod | Dio errores con los bloques de otros mods |
| Sound Physics Remastered | Su eco se para con la pantalla partida |
| OS Weather, LambDynamicLights, Better Clouds, Visuality | Complementary y Particular ya cubren casi todo eso. Para más adelante |
| Concurrent Chunk Management Engine | En alfa. Solo si explorar da tirones |
