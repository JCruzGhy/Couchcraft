# Estado del proyecto

29 de diciembre de 2026, rama `fix/revision-26.4.1`. Recoge lo que salió de la revisión del código y de mirar las capturas.

## Solucionado

### Jugar

- **Mandos.** Con cuatro jugadores, quien pierde su mando lo recupera con START; antes no ocurría nada.
- **Entrar en la partida.** Si un perfil no puede entrar, se explica por qué y se puede elegir otro.
- **Agacharse.** Al abrir un menú ya no te levantas, y si pierdes el mando no te quedas agachado.
- **Elegir pantalla.** Solo se intercambian los dos jugadores afectados; antes se movían también los demás.
- **Aviso de «START to join».** Ya no se dibuja encima de la barra de objetos.
- **Tamaño de la interfaz.** El menú principal ya no se queda pequeño al salir con invitados. Corregido también con la fuente Unicode.
- **Sonido.** Ya no se pierden sonidos parecidos o seguidos, ni los que suenan a la vez en dos dimensiones.
- **Permisos.** Los trucos de los invitados del sofá ya no alcanzan a quien entra por LAN con el mismo nombre.

### El End

- **Créditos para todos.** Cuando un jugador cruza el portal tras vencer al dragón, los ven todos los del sofá que estén en el End. Cada uno
  los cierra con B y sigue donde estaba. A quien está en otra dimensión no se le interrumpe: los verá cuando cruce el portal.
- **Música de los créditos.** Suena una sola canción; antes volvía a empezar unas dos veces por segundo.
- **Poema final.** Cada jugador lee su propio nombre; antes todos leían el de P1.

### Perfiles y configuración

- No se crean perfiles duplicados, y los nombres antiguos se convierten sin perder la partida.
- Un archivo dañado ya no se pierde: se guarda una copia. Los valores imposibles se corrigen solos.

### Otros mods

- **Iris.** Si un paquete de shaders falla, se dice a qué jugador y en qué dimensión; antes el aviso les salía a todos.
- **Dynamic Crosshair.** Una prueba avisa si una actualización rompe la compatibilidad.
- **Controlify.** El README avisa de que no se ha probado junto a Couchcraft.

### Desarrollo

- Pruebas unitarias y pruebas que aplican cada mixin a Minecraft, solo y con los siete mods compatibles.
- Las partidas automáticas no tocan mundos ajenos y devuelven las opciones a como estaban.
- `deployToPrism` solo reemplaza versiones de Couchcraft y no instala en una carpeta inventada.
- La licencia va dentro del jar, `gradlew` se puede ejecutar y hay compilación automática en Windows preparada en GitHub.
- Las capturas tienen nombres que dicen lo que muestran, y las de los créditos esperan a que haya texto.

## Pendiente

### Por comprobar

Todo se ha probado en un Mac con Vulkan y mandos simulados. Falta:

- [ ] Jugar en **Windows**, que es donde se va a usar.
- [ ] Mandos reales, incluida la vibración.
- [ ] OpenGL.
- [ ] Shaders de Iris activados, después de estos cambios.
- [ ] Escuchar el sonido; las partidas de prueba van en silencio.
- [ ] Permisos con un amigo conectado por LAN.
- [ ] Los avisos al fallar la entrada y la fuente Unicode, vistos en el juego.
- [ ] La compilación automática de GitHub; se estrena al subir la rama.

### Mejoras para jugar

- [ ] Traducir el mod al español. Antes hay que llevar al archivo de idioma 35 textos y los errores al poner nombre a un perfil.
- [ ] Acelerar los créditos con el mando; ahora se pueden saltar, pero no acelerar.
- [ ] Sensibilidad, ejes y botones propios de cada jugador.
- [ ] Chat y carteles para los invitados, con teclado en pantalla.
- [ ] Mostrar los símbolos de cada mando; en los de Switch las letras no coinciden.
- [ ] Opción para ignorar los mandos cuando la ventana no está activa.
- [ ] Recuperar mandos sin pulsar START.
- [ ] Copia y recuperación de perfiles.
- [ ] Skin propia para cada perfil.
- [ ] Elegir perfil sin usar el cursor.

### Mejoras de compatibilidad

- [ ] Pantalla de diagnóstico con los mods detectados y sus versiones.
- [ ] Publicar qué versiones de cada mod están probadas.
- [ ] Repetir con un solo comando las pruebas de todas las combinaciones de mods.
- [ ] Un paquete de shaders de prueba que falle en una sola dimensión.

### Limpieza del código

- [ ] Dividir `Couch.java`, que tiene 780 líneas y varias responsabilidades.
- [ ] Sacar las herramientas de desarrollo del jar que se publica.
- [ ] Unir en `Layouts` los nombres de las pantallas y sus posiciones.
- [ ] Quitar coordenadas repetidas en `DevGameplay` y guardar el origen de la arena en la marca del mundo de pruebas.
- [ ] Hacer que una partida automática termine con error si falla alguna comprobación.
- [ ] Borrar `Couchcraft.MOD_ID`, que no se usa.
