# Estado de Couchcraft

**0.8.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.8.0` · 29 de diciembre de 2026

**Meta:** que dos personas jueguen en la tele, con un PC con Windows, tan cómodas como en una consola, a inicios de febrero de 2027.

Aquí está lo que falta. Lo que se ha ido resolviendo en cada versión está en [CAMBIOS.md](CAMBIOS.md).

## Estable · Falta probarla en el salón

**Terminada cuando** dos personas jueguen una tarde entera en la tele y con sus mandos, sin tocar el teclado ni el ratón y sin fallos que corten
la partida.

Las partidas automáticas usan mandos virtuales y van en silencio. Esto solo se puede comprobar jugando:

- [ ] **Empezar.** Encender el mando, abrir el mundo con Continuar y pulsar START en el otro mientras carga.
- [ ] **Perder un mando.** Apagarlo en mitad de la partida y encenderlo. Repetirlo y seguir con START en otro, si hay.
- [ ] **Vibración, luces y batería.** Si la vibración al picar gusta o cansa.
- [ ] **Inventario.** Coger, mover, partir y tirar cosas, y usar el libro de recetas, con el stick y con la cruceta.
- [ ] **Escribir.** En un yunque, un libro, un buscador y el nombre de un mundo.
- [ ] **Avisos.** Si los botones en pantalla y el dibujo del mando se entienden desde el sofá, y si los símbolos son los de cada mando.
- [ ] **Apuntar.** Con la ayuda y sin ella, con espada y con arco.
- [ ] **Fabricar.** Llegar a las herramientas de piedra solo con la lista.
- [ ] **Aspecto.** Elegir una skin para cada invitado y añadir una propia.
- [ ] **Compartir un mundo.** Marcarlo, abrirlo un día cada uno, y que el que lo abrió se vaya mientras el otro sigue.
- [ ] **Encontrarse.** Ir con el otro desde el menú de pausa. Dar toda la ventana a uno y volver.
- [ ] **Sonido.** En dimensiones distintas, y la música de los créditos.
- [ ] **Con los mods elegidos.** Una tarde con los de [MODS.md](MODS.md).
- [ ] **Salir.** Guardar desde el mando y volver al día siguiente con todo en su sitio.

Antes de publicarla, también:

- [ ] La matriz entera, con `-PcouchPlayers=4`, y los guiones `keyboard` y `lan`. En la 0.7.0 pasaron 20 de sus 21 partidas a la primera y la otra
  al repetirla. `keyboard` y `lan` no se repiten desde la 0.5.0 y la 0.6.1.

Sin fecha, porque no hacen falta para la meta: tres y cuatro mandos físicos, mandos de PlayStation y Nintendo, LAN con otro PC y otra cuenta, y
Linux.

## 0.8.0 · Perfiles y optimización

**Terminada cuando** cualquiera de los dos abra el mundo compartido con su mando y siga donde lo dejó, y dos jugadores no noten tirones a 4K con
los mods elegidos.

- [x] **Perfiles.** Cualquiera abre el mundo con el suyo, y puede irse sin cerrarlo. [Qué hace](AJUSTES.md#quién-abre-los-mundos) y
  [cómo se comprobó](CAMBIOS.md). Falta lo que solo se ve jugando, arriba.
- [x] **Medir donde duele.** La partida `performance`, siempre igual, apunta FPS, los fotogramas más lentos y la carga de la gráfica.
- [x] **Quitar tirones.** Los peores no son del mod: son las pausas de Java al liberar memoria. Se acortan con
  [un ajuste de Java](AJUSTES.md#si-hay-tirones). **Falta notarlo en la tele.**
- [x] **Limpiar el código.** Lo que Couchcraft repetía en cada fotograma y se veía en las medidas, y `CouchScreen`, que hacía dos cosas.
- [ ] **Jugar y medir con lo último.** Después de la limpieza no se ha jugado nada. Primero `performance`, que además dice si se ha ganado algo, y
  luego la matriz: `profiles` con todos los mods es la que falta por pasar entera.
- [ ] **Medir también con Entity Culling e ImmediatelyFast.** Ya están en la lista de [gráficos](MODS.md#gráficos-y-rendimiento) y alivian el hilo que
  dibuja, pero las medidas a 4K se hicieron sin ellos. No hay para la 26.4.1 ningún mod que reparta el dibujo entre hilos.

Qué esperar a 4K, con Complementary y los mods de contenido: unos 180 FPS volando sobre terreno nuevo, donde manda la gráfica, y unos 90 entre
120 criaturas, donde manda un solo hilo del procesador, el que dibuja. Los demás hilos no le ayudan: Minecraft lo hace
así, y repartirlo pediría un mod aparte. Son [medidas](PORTING-26.4.1.md#the-slowest-frames). Con Distant Horizons se pierde alrededor de un tercio.

## Más adelante

- **Radiante.** Trazado de rayos para dos jugadores. Se modifica Radiante, y aquí va en la rama `feat/compatibility-radiante-0.8.0-beta.1`: [plan](RADIANTE.md).
- **Physics Mod.** Bloques en trozos, objetos, criaturas que caen y telas, sin derrumbes. Hoy da errores con bloques de otros mods.
- **Pasar un perfil a una cuenta de Minecraft.** Tendrá sentido el día que haya una segunda.
- **Mods que no han salido para la 26.4.1.** Volver a buscar [los que faltan](MODS.md#no-están-para-la-2641).

## Límites que se aceptan

- Las recetas sin desbloquear no salen en la lista de fabricar, porque el servidor no las coloca.
- Quien entra por LAN ve la skin que Minecraft da a cada invitado, no la elegida.
- La rueda de teclas da un toque. Mantener una pediría otro botón, y no queda ninguno libre.
- Con shaders, la primera vez que alguien va a cada dimensión la imagen se para unos segundos.

## A vigilar

- En la 0.6.1, una vez de cuatro, `together` falló en `whole-window` porque P1 tenía la pausa abierta. No se sabe por qué: quizá un Esc del teclado.

## Descartado

Para no volver a proponerlo:

- **Convivir con Controlify.** Lee los mismos mandos, y lo que hace ya lo hace Couchcraft.
- **Bajar la resolución** o limitar la distancia o las partículas. Siempre las de Minecraft, al 100 %.
- **Ajustes gráficos para cada jugador.** Con la mitad de distancia para un invitado se gana alrededor de un 5 %.
- **Error Prone, NullAway y SpotBugs.** 147 avisos y ningún fallo real, porque no entienden los mixins.
- **Importar perfiles de Prism, o exportarlos.** Crear dos cuesta un minuto, y para llevarlos a otro PC basta copiar `saves/` y `config/`.
- **Permitir o prohibir en cada mundo que entren o salgan jugadores.** Entrar ya exige pulsar START.
- **Que los dos elijan perfil a la vez al abrir.** Los menús de Minecraft tienen un solo cursor: costaría mucho y ahorraría unos segundos.
- **Repartir el trabajo de cada jugador en fotogramas distintos.** Hecho y medido tres veces: no se nota.
- **Que dos jugadores juntos compartan el terreno.** Hoy se prepara dos veces, pero en hilos libres, y juntos o separados va igual.
- **Otras versiones de Minecraft, giroscopio y gatillos adaptativos.** Mucho mantenimiento para lo que aportan.
