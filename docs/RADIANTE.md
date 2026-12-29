# Radiante con dos jugadores: plan de trabajo

29 de diciembre de 2026. Radiante 1.4.0, Minecraft 26.4.1, RTX 5080. Su código está en `Projects/Radiante`, al lado de Couchcraft.

**Aparte de la 0.8.0, y con otro plan.** Estos pasos eran para no tocar Radiante. Al leer su motor se ha visto que así no se quita el ruido, y que Flux
también fallaría con los jugadores separados. Se propone el plan B, en una [copia propia de Radiante](https://github.com/JCruzGhy/Radiante/blob/feat/1.4.0-couch.1/docs/couch/ESTADO.md).
Las medidas de aquí siguen valiendo.

## Conclusión, antes de leer el motor

**Se puede intentar desde Couchcraft, sin modificar Radiante.** Hay que usar su modo nuevo, **Flux**, en lugar del normal, **PT**. Flux casi no
tiene ruido con dos jugadores y es el único que llega a 4K sin reescalar. Quedan por arreglar los FPS, el terreno y dos detalles de imagen.

Flux es experimental, y Radiante cambia casi a diario. Lo que hagamos puede dejar de funcionar con una versión suya.

## Qué se ha medido

Un jugador, mirando al mismo bosque. FPS a resolución completa y, entre paréntesis, dibujando a menos y ampliando la imagen:

| | 1440p | 4K |
| --- | --- | --- |
| PT | 27 (137) | 10 (74) |
| Flux con el limpiador de DLSS | 102 (303) | 48 (193) |
| **Flux solo** | sin medir ahí | **108** |

Ruido: cuánto cambia la imagen de un fotograma a otro sin que se mueva nada, de 0 a 255.

| | Un jugador | Dos jugadores |
| --- | --- | --- |
| PT, suelo al sol | 0,07 | 2,55 |
| Flux solo, suelo al sol | 0,01 | 0,04 |
| Flux solo, habitación cerrada con antorchas | 0,77 | 0,46 |

Con dos jugadores a 1440p va a 23 FPS, también con Flux. La gráfica solo necesita 2,3 ms por vista: el resto del tiempo es el procesador.

Sin medir: dos jugadores a 4K, exteriores de noche, agua, lluvia y una partida larga.

## Qué falla con dos y dónde se arregla

| Fallo | Por qué | Dónde |
| --- | --- | --- |
| 23 FPS | Unos 20 ms por vista al preparar criaturas y nubes. Radiante solo rehace las nubes cuando la cámara cambia de zona, y con dos cámaras cambia siempre. Es la causa más probable, falta confirmarlo | Couchcraft |
| Se mezclan los mundos al separarse o cambiar de dimensión | Hay una sola rejilla de terreno, alrededor de una cámara | Couchcraft, con una idea sin probar |
| Rayas blancas en los bordes del suelo mientras el otro gira | Seguramente, la imagen anterior es la del otro jugador | Por averiguar |
| El brillo de uno cambia un poco, hasta un 4 %, según lo que mira el otro | Seguramente, la exposición automática es una para todos | Por averiguar. Radiante deja fijarla a mano |

## Pasos

Van en orden, y los dos primeros deciden si se sigue. Todo en `compat/radiante`, solo con mixins: Radiante es GPL-3.0 y Couchcraft MIT, así
que **se lee, pero no se copia**.

- [ ] **1. FPS.** Nubes y cachés propias de cada jugador (`CloudGeometry`, `BlockEntityCache`).
  Terminado cuando dos jugadores juntos pasen de 60 FPS a 4K con Flux solo.
- [ ] **2. Un terreno para cada jugador.** La rejilla de `ChunkManager` puede ser más alta: cada invitado usaría su propia franja de alturas, y
  su mundo se colocaría muy lejos a un lado, para que nadie vea el del otro. Hay que mover a la vez la cámara, los bloques y las criaturas, y
  corregir lo que depende de la altura, como la niebla.
  Terminado cuando cada uno vea lo suyo juntos, a 3000 bloques, y con uno en el Nether o en el End.
- [ ] **3. Rayas y brillo.** Buscar la causa. Si está dentro de su motor, decidir si se acepta o se pasa al plan B.
- [ ] **4. Lo que es de cada uno.** Radiante lo guarda una sola vez: la luz de lo que lleva en la mano, estar bajo el agua, el cielo de su
  dimensión, la lluvia, las huellas y las ondas.
- [ ] **5. PT con invitados.** Decidir qué hace Couchcraft si alguien entra con PT puesto: avisar o cambiar a Flux.
- [ ] **6. Que quede comprobado.** Radiante en `compatTest`, una parte propia en la partida `mods`, y una prueba con mandos de verdad.
- [ ] **7. El resto de la lista,** uno a uno y con dos jugadores: contenido, Continuity, ETF, EMF y Fresh Animations, ImmediatelyFast, Entity
  Culling, Sound Physics y Distant Horizons.
- [ ] **8. Physics Mod, el último.** Bloques en trozos, objetos, criaturas que caen y telas. Sin derrumbes de edificios ni de cuevas.

Si los pasos 1 o 2 no salen, se deja, y para dos jugadores se sigue con Sodium, Iris y Complementary.

## Plan B: modificar el motor de Radiante

Solo si las rayas no se pueden quitar de otra forma, o si se quiere PT con dos.

- **Qué cambiar:** en `native/src/prism`, que cada vista tenga su historial, su cámara y su terreno. Hoy `Renderer` es único. El autor ya tiene
  apuntado en `docs/dev/flux.md` que cada vista necesita su historial, para la realidad virtual.
- **Qué instalar:** Visual Studio 2026 con C++, el SDK de Vulkan, Python 3 y las librerías DLSS. `native/setup-windows.ps1` dice qué falta.
- **Sin instalar nada:** GitHub puede compilarlo en una copia propia del proyecto. Cuidado: allí, subir una rama `mc/...` publica una versión.
- **Mejor si lo acepta el autor.** Admite cambios de otros, y pide hablarlo antes si son grandes. Si no, habría que rehacerlo en cada versión.
- **Licencia:** si se comparte, hay que publicar su código con la misma, GPL-3.0.

## Para quien siga

- Se ha medido con la 1.4.0, de su página de GitHub. En Modrinth, para la 26.4.1, está la 1.2.2, que **no trae Flux**.
- Necesita Vulkan y Fabric API, y no puede ir con Sodium ni Iris. La primera vez tarda un minuto en preparar sus shaders.
- «Flux solo» es, en sus ajustes: Ray Tracer, **Radiante Flux**; Upscaler, **Native**.
- `RADIANTE_DEV_PROFILE=1` escribe en el registro en qué se va el tiempo.
- Cómo funciona por dentro, en [PORTING](PORTING-26.4.1.md#radiante-140-and-two-players-2026-12-29).
