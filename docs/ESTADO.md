# Estado de Couchcraft

**0.8.4-beta.2** · Minecraft 26.4.1 · Rama `feat/0.8.4` · 2 de enero de 2027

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
- [ ] **Creativo en la tele.** Abrir los dos a la vez, cambiar de pestaña y cerrar y volver a abrir uno mientras el otro sigue buscando bloques.
- [ ] **Entrada de P2.** El 31 de diciembre a las 21:32:41, Polymer intentó leer el UUID del jugador local cuando aún era nulo al recibir `ServerboundClientInformationPacket`. La conexión se cortó y el segundo intento funcionó. Ocurrió antes de abrir el inventario.
- [ ] **Escribir.** En un yunque, un libro, un buscador y el nombre de un mundo.
- [ ] **Avisos.** Si los botones en pantalla y el dibujo del mando se entienden desde el sofá, y si los símbolos son los de cada mando.
- [ ] **Apuntar.** Con la ayuda y sin ella, con espada y con arco.
- [ ] **Fabricar.** Llegar a las herramientas de piedra solo con la lista.
- [ ] **Aspecto.** Elegir una skin para cada invitado y añadir una propia.
- [ ] **Compartir un mundo.** Marcarlo, abrirlo un día cada uno, y que el que lo abrió se vaya mientras el otro sigue.
- [ ] **Encontrarse.** Ir con el otro desde el menú de pausa. Dar toda la ventana a uno y volver.
- [ ] **Sonido.** En dimensiones distintas, y la música de los créditos.
- [ ] **Con los mods elegidos.** Una tarde con [los principales](MODS.md#los-principales).
- [ ] **Salir.** Guardar desde el mando y volver al día siguiente con todo en su sitio.

Antes de publicarla, también:

- [ ] Los guiones `keyboard` y `lan`. No se repiten desde la 0.5.0 y la 0.6.1. La matriz entera, para cuatro, pasó en la 0.8.0.

Sin fecha, porque no hacen falta para la meta: tres y cuatro mandos físicos, mandos de PlayStation y Nintendo, LAN con otro PC y otra cuenta, y
Linux.

## 0.8.4 · Nadie sin mando, cada uno con su aspecto y mazmorras

**Terminada cuando** nadie que esté jugando pueda quedarse sin mando ni teclado por tocar un menú, la cuenta de Minecraft pueda elegir su aspecto y volver al suyo, y When Dungeons Arise
se genere junto a los demás mods, con dos jugadores, sabiendo qué cuesta. Va en la rama `feat/0.8.4`. Las dos primeras no esperan a la tercera.

- [x] **Elegir el mando** en una pantalla, sin dejar a otro sin nada con que jugar. Añadir un jugador pide un mando libre. [Cómo funciona](CAMBIOS.md#084-beta1).
- [ ] **Con los mandos de verdad**: en **Cooperativo local**, abrir **Mando**, ver si se entiende desde el sofá, encontrar uno con **Vibrar** y cambiarlo con el del otro. Apagar uno con esa lista abierta.
- [x] **El aspecto de la cuenta**, y volver al suyo.
- [ ] **Con tu cuenta de verdad**: en **Aspecto…**, que la primera cara sea la tuya, elegir otra, ver que la capa sigue si tienes, y volver.
- [x] **When Dungeons Arise**, convertido y probado en una copia con todos los mods: [qué se ha visto](MODS.md#when-dungeons-arise-el-2-de-enero-de-2027). Sus archivos son «All Rights Reserved»: aquí solo va el programa que los convierte.
- [x] **Puesto en `run/completo`** el arreglado, en lugar del primero.
- [x] **Los permisos del paquete**, mirados a mano el 2 de enero de 2027: su página no dice ninguna licencia. Sin licencia no hay permiso para repartirlo, así que se queda en este PC.
- [ ] **Recorrer una mazmorra los dos**, con los mandos: pelear, abrir el mismo cofre y ver que cada uno tiene su botín, y si va fluido.
- [ ] **Ctrl + Mayús + J**, sin ningún mando libre y con uno. El guion no lo pulsa.
- [ ] **BetterNether y BetterEnd con shaders**, junto a Incendium y Nullscape, en un mundo nuevo: si entra bien y va fluido. [Lo que se sabe](MODS.md#betternether-y-betterend-el-2-de-enero-de-2027).

## 0.8.3 · Lo que se vio en la tele

**Terminada cuando** no quede nada de la lista de la primera partida con los mandos. Va en la rama `feat/0.8.3`. [Qué se ha arreglado](CAMBIOS.md#083-beta1).

- [ ] **Con los mandos de verdad**, volver a mirar los mapas, el menú de **BACK**, el brazo al salir del agua y si el campo de visión es cómodo.
- El mapa grande solo se descubre por donde pasa P1: Xaero no deja que dos escriban en el mismo.

## 0.8.2 · Un mundo con más vida

**Terminada cuando** los 17 mods de la ronda que funcionen con dos jugadores estén en la combinación, y los demás descartados con su motivo. Va en la rama `feat/0.8.2-mods`, que sale
de la de la 0.8.1.

- [x] **Elegir.** De 45 propuestos, 15 a probar y dos más que no estaban. [Los descartados](COMBINACION.md#lo-que-se-queda-fuera) y [los que tienen que esperar](COMBINACION.md#los-que-tienen-que-esperar).
- [x] **Etapa a etapa.** 16 de los 17 funcionan con dos jugadores, siete de ellos con arreglos de Couchcraft. **Fuera Nature Workshop.** [Qué se ha visto](MODS.md#la-combinación-por-etapas).
- [x] **Todo junto**, en `run/completo`, [medido a 4K](MODS.md#lo-que-cuesta-la-combinación), también dentro de una ciudad. Es la única partida que queda: las de antes se han borrado.
- [ ] **Con los mandos de verdad**, lo que el guion no hace:
  - Caer peleando, y que el otro llegue a tiempo. Si 30 segundos son pocos, se cambia en `config/reviveteammates.properties`.
  - Subir un caballo a un bote.
  - Jugar un rato con los retos: si los avisos cansan.
  - Que nieve una tarde entera, y mirar la nieve sobre las vías de Create.
  - Bajar a una ciudad hundida y entrar en una mina.

## 0.8.1 · La combinación completa

**Terminada cuando** dos jugadores jueguen con [la combinación](COMBINACION.md) en un mundo nuevo, sin cierres y con cada uno viendo y manejando lo suyo. Lo que no se pueda arreglar se
quita. Todo va en la rama `feat/0.8.1-mods`.

- [x] **El botón de mundo compartido** al crear y editar mundos.
- [x] **Los mods principales**, escritos y medidos: [cuáles son](MODS.md#los-principales).
- [x] **Elegir los demás.** 60 mods en siete listas. Leídos por dentro, sin abrir el juego.
- [x] **Etapa a etapa.** Las siete abren y pasan con dos jugadores. [Qué se ha visto](MODS.md#la-combinación-por-etapas).
- [x] **Create β con Vulkan.** Funciona, y los trenes se quedan.
- [x] **Todo junto**, con los archivos de `run/completo`: 789 comprobaciones sin fallos ni cierres, y [medido](MODS.md#lo-que-cuesta-la-combinación). Entre criaturas, a 4K, 30 y 34 FPS, por 39 y 46 con solo `content`.
- [x] **Serene Seasons, añadido** a `run/completo`, forzándolo. Probado entero con `content`; con todos los demás a la vez, **sin acabar de probar**.
- [x] **Distant Horizons, fuera.** Funciona, pero quita entre un cuarto y dos quintos de los FPS.
- [ ] **Con los mandos de verdad**, lo que el guion no hace:
  - Montar un tren y conducirlo, cada uno el suyo y uno de pasajero.
  - Volar un dirigible con motor de ghast. El guion solo sube y baja.
  - Cocinar una receta entera en Hands-On Delight.
  - Escuchar: pisadas, ambiente y los instrumentos de Music Maker.
  - Morir, y recoger la tumba.
  - Escribir en un ordenador de CC: Tweaked, y seguir una misión de Trailmark.
- [ ] **El 25 de enero**, volver a buscar los mods que faltan y decidir si se sigue en la 26.4.1: [por qué no se baja a la 26.3](COMBINACION.md#y-bajar-a-la-263).

## 0.8.0 · Perfiles y optimización

**Terminada cuando** cualquiera de los dos abra el mundo compartido con su mando y siga donde lo dejó, y dos jugadores no noten tirones a 4K con
los mods elegidos.

- [x] **Perfiles.** Cualquiera abre el mundo con el suyo, y puede irse sin cerrarlo. [Qué hace](AJUSTES.md#quién-abre-los-mundos) y
  [cómo se comprobó](CAMBIOS.md). Falta lo que solo se ve jugando, arriba.
- [x] **Medir donde duele.** La partida `performance`, siempre igual, apunta FPS, los fotogramas más lentos y la carga de la gráfica.
- [x] **Quitar tirones.** Los peores no son del mod: son las pausas de Java al liberar memoria. Se acortan con
  [un ajuste de Java](AJUSTES.md#si-hay-tirones). **Falta notarlo en la tele.**
- [x] **Limpiar el código.** Lo que Couchcraft repetía en cada fotograma y se veía en las medidas, y `CouchScreen`, que hacía dos cosas.
- [x] **Jugar y medir con lo último.** Las 23 partidas de la matriz pasan, y la limpieza ni quita ni da FPS.
- [x] **Medir también con Entity Culling e ImmediatelyFast.** [No se notan](MODS.md#lo-que-cuesta).

Qué esperar a 4K, con Complementary y los mods de contenido: unos 180 FPS volando sobre terreno nuevo, donde manda la gráfica, y unos 90 entre
120 criaturas, donde manda un solo hilo del procesador, el que dibuja. Los demás hilos no le ayudan: Minecraft lo hace
así, y repartirlo pediría un mod aparte. Son [medidas](PORTING-26.4.1.md#the-slowest-frames). Con Distant Horizons se pierde alrededor de un tercio.

## Más adelante

- **Copias de seguridad, sin mod.** Prism Launcher puede ejecutar una orden al cerrar el juego (*Custom Commands*, *Post-exit*): un script que comprima `saves/` y `config/`, donde están los perfiles, y guarde
  solo las últimas copias. Se hace cuando el juego se monte en Prism, y **hay que probar a recuperar una**.
- **Radiante.** Trazado de rayos para dos jugadores. **Aparcado:** se juega con Iris y Complementary Unbound. Lo que Couchcraft necesita para él ya está en `main`, y no hace nada
  sin Radiante. [Lo hecho](RADIANTE.md).
- **LB y RB en más sitios.** En creativo cambian entre las pestañas de la página que se ve; las flechas de las demás páginas que añaden los mods se pulsan con el cursor. En los logros, que tienen pestañas propias, aún no hacen nada.
- **Physics Mod.** Bloques en trozos, objetos, criaturas que caen y telas, sin derrumbes. Hoy da errores con bloques de otros mods.
- **Pasar un perfil a una cuenta de Minecraft.** Tendrá sentido el día que haya una segunda.
- **Mods que no han salido para la 26.4.1.** Volver a buscar [los que faltan](MODS.md#no-están-para-la-2641).

## Límites que se aceptan

- Las recetas sin desbloquear no salen en la lista de fabricar, porque el servidor no las coloca.
- Quien entra por LAN ve la skin que Minecraft da a cada invitado, no la elegida.
- El menú de teclas da un toque. Mantener una pediría otro botón, y no queda ninguno libre.
- Con shaders, la primera vez que alguien va a cada dimensión la imagen se para unos segundos.

## A vigilar

- **El juego se cierra o se queda pillado al entrar en el mundo**, a veces, con todos los mods y shaders: 6 de 58 partidas, también con un solo juego abierto. **La causa no está demostrada.** Iris con Vulkan tiene un error que lo explicaría, arreglado en la rama
  0.8.2: [cuál](PORTING-26.4.1.md#a-texture-taken-for-one-that-is-gone-2026-12-31). **No lo cura:** ha vuelto a pasar con él puesto, el 31 a las 16:56 y a las 17:07, en dos pruebas. Antes, y desde que se reinició el PC, no había fallado ninguna de unas 37 con todos los mods. Las dos vinieron
  después de cerrar otra prueba a la fuerza mientras cargaba, y podría tener que ver: si el juego se cierra mal, **reiniciar el PC antes de seguir jugando**. La segunda dejó por fin [el punto exacto](PORTING-26.4.1.md#a-texture-taken-for-one-that-is-gone-2026-12-31). Lo que dejó está en `run/completo-measures/freezes`. `enter.sh` entra en el mundo tantas veces como se le pida. **Lo siguiente sería apagar la luz de colores de Complementary** (`COLORED_LIGHTING`), que es lo que Iris hace justo después
  de donde se para la gráfica, y después, jugar con OpenGL.
  El 2 de enero de 2027 volvió a pasar, a las 20:59, en la copia de pruebas y antes de que empezara el guion: `VK_ERROR_DEVICE_LOST`, con todos los mods, shaders, BetterNether y BetterEnd. Ese día, con shaders, falló una de ocho partidas.
- **Un juego pillado puede no cerrarse** ni desde el Administrador de tareas, porque lo retiene el controlador de la gráfica. Entonces hay que reiniciar el PC. Y tras un cierre con error, Xaero's World Map puede dejar la ventana
  abierta para siempre: esa sí se cierra desde el Administrador de tareas.
- **Una vez de tres, el caballo no acudió al cuerno** en `mods`, en 30 segundos. En las otras llegó, con el mismo código del mod. No se sabe por qué.
- **El guion usa el ratón de verdad para P1.** Si se pasa por encima de la ventana, le quita el cursor al mando, y `return` se queda esperando para siempre.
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
