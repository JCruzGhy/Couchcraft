# Radiante con dos jugadores: la parte de Couchcraft

**Aparcado:** se juega con [Iris y Complementary Unbound](MODS.md#los-principales). Lo de aquí ya está en `main`, y no hace nada sin Radiante.

30 de diciembre de 2026 · Con nuestra copia de Radiante, 1.4.0-couch.4, Minecraft 26.4.1 y una RTX 5080.

**Funciona con dos y con cuatro jugadores.** A 4K, dos van entre 107 y 150 FPS con Flux y DLSS en Quality, entre 120 criaturas y volando. En algún sitio muy cargado, con cada uno lejos del otro, se han visto 70. Lo medido y lo probado está en el
[estado de nuestra copia](https://github.com/JCruzGhy/Radiante/blob/feat/1.4.0-couch.2/docs/couch/ESTADO.md).

## Decidido

**Se modifica Radiante**, en una [copia propia](https://github.com/JCruzGhy/Radiante/blob/feat/1.4.0-couch.2/docs/couch/ESTADO.md). Desde Couchcraft no se puede quitar
el ruido, que está en su motor, y su modo Flux también fallaría con los jugadores separados.

- **Radiante** guarda una vista para cada jugador, con su imagen anterior, su terreno y sus cachés.
- **Couchcraft** le dice a quién le toca dibujar, quién entra y quién sale. Es lo que ya hace con Iris.

Por qué falla hoy, en [VIEWS.md](https://github.com/JCruzGhy/Radiante/blob/feat/1.4.0-couch.2/docs/couch/VIEWS.md) (en inglés).

## Qué se midió con el Radiante original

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

Con el Radiante original, dos jugadores a 1440p van a 23 FPS, también con Flux. La gráfica solo necesita 2,3 ms por vista: el resto del tiempo es el
procesador. Lo medido desde entonces, en el [estado de nuestra copia](https://github.com/JCruzGhy/Radiante/blob/feat/1.4.0-couch.2/docs/couch/ESTADO.md).

## Pasos de Couchcraft

Los números son los del plan común, así que faltan los que solo tocan Radiante.

- [x] **0. Una prueba fija** que mide FPS y ruido en el mismo sitio, con uno y con dos jugadores: `-PcouchSuite=radiante`. Repetida, con dos jugadores da
  lo mismo. Con uno varía más, así que para eso está la parte `alone`.
- [x] **1. `compat/radiante`.** Llama a Radiante al cambiar de jugador, al entrar y al salir (`ContextCompat`). Lo busca por su nombre: Couchcraft compila
  y funciona sin él. Si el instalado es el original, que no vale para dos, lo dice en pantalla al entrar alguien.
- [x] **4. Una partida normal.** Con el trazado puesto pasan `endurance`, `session`, `return`, `profiles`, `together` y `controllers`. En `menus` fallan tres comprobaciones de las
  ayudas, porque Radiante añade teclas y sale «Mantener: mods», como con cualquier mod que las tenga.
  Con PT puesto se puede entrar igual: va más lento (45 FPS a 4K), pero limpio.
- [ ] **5. Que quede comprobado.** Con cuatro jugadores funciona. Falta una ronda con Radiante en `matrix`, y **una tarde con mandos de verdad**.
- [ ] **6. El resto de los mods,** uno a uno y con dos jugadores.
  - [x] Distant Horizons: cada uno tiene su paisaje lejano, a 40.000 bloques del otro, a 200 FPS a 1440p.
  - [x] Los de contenido (`config/mods/content.txt`): criaturas, mochilas, Waystones y biomas se ven y se usan bien. Pasan las 29 comprobaciones de `creatures` y `belongings`.
  - [ ] Los de gráficos (`graphics.txt`): con ellos y dos jugadores el juego abre y no da errores, pero no se ha mirado cómo se ven. Radiante no puede ir con Sodium ni Iris.
  - [ ] Sound Physics. Physics Mod, el último.

## Para quien siga

- Radiante es GPL-3.0 y Couchcraft MIT: **se lee, pero no se copia**. Couchcraft solo usa lo que haya en `com.g2806.radiante.api`.
- Se ha medido con la 1.4.0, de su página de GitHub. En Modrinth, para la 26.4.1, está la 1.2.2, que **no trae Flux**.
- Necesita Vulkan y Fabric API, y no puede ir con Sodium ni Iris. La primera vez tarda un minuto en preparar sus shaders.
- «Flux solo» es, en sus ajustes: Ray Tracer, **Radiante Flux**; Upscaler, **Native**. Para jugar, mejor **DLSS** en *Quality*, sin *Ray Reconstruction*: más FPS, y las hojas lejanas no parpadean.
- `RADIANTE_DEV_PROFILE=1` escribe en el registro en qué se va el tiempo.
