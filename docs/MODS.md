# Mods probados con Couchcraft

Minecraft 26.4.1, Fabric, 29 de diciembre de 2026. Windows 11, RTX 5080, Vulkan y dos jugadores con mandos virtuales. **Falta jugarlos con
mandos de verdad**, una tarde entera.

Las versiones exactas están en [config/mods](../config/mods). Se pueden tener todos a la vez, y ninguno es obligatorio.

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
| Traveler's Backpack | La mochila de P2 no enseña nada a P1 y conserva lo guardado. Se abre en la mano o desde la [rueda](CONTROLES.md#las-teclas-de-otros-mods). Sustituye a Sophisticated Backpacks |
| Waystones | P2 elige destino con el mando y viaja solo; P1 no se mueve |
| Biomes O' Plenty | P2 en uno de sus biomas mientras P1 sigue en casa |
| Dungeons and Taverns | P2 sobre una de sus estructuras. No se ha recorrido por dentro |
| Friends & Foes | Sus diez criaturas, vistas por los dos, y una estructura. Sustituye a Alex's Mobs |
| Mielon's The Sift | Sus criaturas, y P2 en su dimensión con P1 fuera de ella |

También Weapons Expanded: carga, y su tecla para cambiar de arma se pulsa desde la rueda. No se ha peleado con sus armas.

## Gráficos y rendimiento

| Mod | Qué se ha visto |
| --- | --- |
| Sodium e Iris, con Complementary | Ya funcionaban. Repetidos con los de esta lista |
| Distant Horizons | **Necesitaba arreglos, que ya lleva Couchcraft.** Cada jugador tiene su horizonte, también lejos del otro o en otra dimensión |
| Continuity | El cristal unido, en todas las vistas |
| ETF, EMF y Fresh Animations | Las criaturas se mueven con sus animaciones en las cuatro vistas |
| ImmediatelyFast | Ningún texto ni barra se cruza de una vista a otra |
| Entity Culling | Cada uno ve a sus criaturas, mirando a sitios distintos |
| FerriteCore y Lithium | Entrar, morir, viajar y salir sin diferencias |
| Sound Physics Remastered | Como antes: su eco se detiene mientras la pantalla está dividida |

Con Distant Horizons, en un sitio nuevo el paisaje lejano aparece por zonas y al principio se ven cortes. Uno solo lo tiene entero en 25 segundos,
y dos separados, los dos a la vez en 50. Después queda guardado.

Es con diferencia el que más pesa: jugando solo, de 600 FPS a 206, y con cuatro jugadores, de 250 a 88. Con dos, y con todos los mods gráficos, 221,
todo a 1600 × 900. El arreglo no añade coste. Si a 4K se queda corto, es el primero que conviene quitar.

## Radiante, en lugar de Sodium e Iris

**No sirve para dos jugadores.** Probada la 1.4.0 el 29 de diciembre de 2026, a 2560 × 1440. Carga y nadie se queda fuera, pero:

| Qué pasa con dos | Cuánto | ¿Se puede arreglar desde Couchcraft? |
| --- | --- | --- |
| Mucho ruido en la imagen | Más de diez veces el de un jugador | **No.** Radiante lo limpia con los fotogramas anteriores y solo guarda los de una vista |
| Se mezclan los mundos | Si se alejan o cambian de dimensión, faltan trozos de terreno o salen los del otro | Parece que sí, sin probar |
| Van a tirones | De 140 FPS a 25 | En parte: por lo que dice su código, rehace las nubes para cada vista |

Tampoco le sobra potencia con uno. De fábrica dibuja a 853 × 480 y amplía la imagen; a resolución completa, en la RTX 5080, va a 27 FPS.

Sustituye a Sodium, Iris y los shaders, así que no puede estar en la misma instancia que ellos.

## Mapas, inventario y otros

P2 ha pulsado todas las teclas de estos mods desde la rueda, sin cierres y sin que a P1 se le abriera nada. Algunas cambian algo para todos,
como la de esconder el minimapa.

| Mod | Qué se ha visto |
| --- | --- |
| Xaero's World Map | **Necesitaba arreglos, que ya lleva Couchcraft.** Hay un solo mapa, el de lo que ve P1, y los demás pueden abrirlo. Cada uno conserva su minimapa |
| Xaero's Minimap, JourneyMap y Dynamic Crosshair | Ya funcionaban. Repetidos con los de esta lista |
| Mod Menu, Jade y REI | Cada uno abre sus menús en su parte de la pantalla |
| Simple Voice Chat | Carga y abre sus menús. No se ha hablado: hay un solo micrófono, y en el sofá no hace falta |
| Custom Player Models | Carga y abre su menú de gestos. No se ha cambiado ningún modelo |
| Physics Mod | Carga y abre su menú, pero dejó dos errores en el registro al dibujar un bloque de otro mod. Mejor sin él |

## No están para la 26.4.1

Mirado en Modrinth el 29 de diciembre de 2026.

| Mod | Hasta qué versión llega | En su lugar |
| --- | --- | --- |
| Macaw's Furniture, Windows, Doors y Bridges | 26.3 | Skniro's Furniture y Storage Delight, para los muebles. Para ventanas, puertas y puentes no hay nada parecido |
| Alex's Mobs Continued y Naturalist | 26.3 | Friends & Foes |
| Alex's Caves Continued | 26.3 | Nada parecido. The Sift añade otro mundo que explorar |
| Create Fly | 26.3 | Nada parecido |
| Sophisticated Backpacks | En 26.4.1 solo para NeoForge | Traveler's Backpack |
| Serene Seasons | 26.4 exacta: no arranca en la 26.4.1 | Esperar a la siguiente |
| Valhelsia Furniture | Necesita una biblioteca que no está para Fabric 26.4.1 | Skniro's Furniture |
| Let's Do Vinery | 1.21.1 | Kaleidoscope Tavern |
| Better Combat · Epic Fight | 26.3 · 1.21.1, sin Fabric | Weapons Expanded |
| ReplayMod · Figura | 26.3 · 1.21.4 | Custom Player Models, para los modelos |

The Twilight Forest Re26 sí está, pero no se ha probado: la lista de partida ya recomendaba dejarlo fuera del mundo principal.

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
