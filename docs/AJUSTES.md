# Ajustes de Couchcraft

Se abren con **Ctrl + Mayús + C** o desde el menú de pausa, en **Cooperativo local…**. Se guardan al cerrar la pantalla.

Los menús salen en español si Minecraft está en español; en cualquier otro idioma, en inglés.

**Jugadores** · quién juega
- **Mando**: el mando de cada jugador. Si ya lo tiene otro, se los intercambian.
- **Vibrar**: hace vibrar ese mando, para saber cuál es.
- **Controles…**: cómo responde el mando de ese jugador. Más abajo están todos.
- **Pantalla**: qué parte de la pantalla le toca. Se cambia con quien la tenga. También se puede dar toda la ventana a uno mientras los
  demás no están.
- **Aspecto…**: la skin de un invitado, entre las 18 de Minecraft o las tuyas. Para añadir una, pon su imagen `.png` en la carpeta que
  abre ese menú (`config/couchcraft-skins`). Quien entra por LAN no la ve: ve la que le asigna Minecraft.
- **Añadir jugador** / **Quitar**: añadir o quitar jugadores.

**Perfiles** · cada perfil guarda su inventario y su progreso en cada mundo
- **Nuevo perfil**: crear uno.
- **Renombrar**: cambiarle el nombre, sin perder nada, o borrarlo. No se puede mientras alguien juega con él.

**Mandos** · los mandos conectados y su batería, si el mando la indica. El punto se pone verde al pulsar un botón.

**Ajustes para todos**
- **Aviso para entrar**: muestra en pantalla qué botón pulsar para entrar.
- **2 jugadores**: una pantalla encima de otra o lado a lado.
- **3 jugadores**: en qué lado va la pantalla ancha.
- **Ir con otro jugador**: si se puede ir directamente con otro desde el menú de pausa.
- **Usar los mandos con otra ventana delante**: si lo quitas, los mandos no hacen nada mientras usas otro programa.
- **Copiar diagnóstico**: copia las versiones, la gráfica, los mandos y los mods, para pegarlo donde cuentes un problema. No dice quién juega.

## Controles de cada jugador

Cada jugador tiene su botón **Controles…** en la lista de jugadores. Los de los invitados se guardan en su perfil.
Un perfil que no ha cambiado nada usa los de P1.

| Ajuste | Qué hace | De fábrica |
| --- | --- | --- |
| Girar a los lados | Lo rápido que gira la cámara a izquierda y derecha | 280°/s |
| Subir y bajar | Lo rápido que sube y baja la cámara | 190°/s |
| Invertir cámara | Invierte arriba y abajo | No |
| Intercambiar sticks | Mirar con el izquierdo y moverse con el derecho | No |
| Zona muerta | Súbela si la cámara se mueve sola | 16 % |
| Velocidad del cursor | La del cursor libre de los menús (L3) | 300 |
| Vibración | Con el daño, al picar, al romper un bloque, con el arco y con las explosiones | Sí |
| Ayuda para apuntar | La cámara frena al pasar por una criatura. Nunca se mueve sola | No |
| Fabricar desde una lista | La mesa de trabajo abre la lista en vez de las casillas | Sí |
| Salto automático y campo de visión | Los de Minecraft, pero solo para ti. No salen en los de P1, que los cambia en Minecraft | Las de P1 |
| Mostrar los botones | Dice en pantalla qué hacen los botones en cada momento | Sí |

Debajo están los **botones**: elige una acción y pulsa el botón que quieras para ella. Si ya lo usa otra acción, se los
intercambian. **START** no se puede cambiar, y sirve para dejarlo como estaba. Los botones de los menús son fijos.

**Ver el mando** enseña un dibujo con lo que hace cada botón. Sale solo la primera vez que se juega con un perfil.

**Usar los de P1** quita los cambios de un perfil. En los de P1, ese botón es **Valores de fábrica**.

Las demás opciones de Minecraft (distancia de visión, volumen, gráficos…) son las mismas para todos. Si va lento con
varios jugadores, baja primero la distancia de visión.

Hay un ajuste que solo está en el archivo `config/couchcraft.json`: con `"guestsInheritCheats": false`, los invitados no pueden usar
comandos aunque el mundo tenga los trucos activados.

## Si falla el guardado

Si aparece un aviso al guardar, revisa el espacio libre y los permisos de escritura de la carpeta `config/`.
El cambio fallido se descarta. Vuelve a intentarlo después de corregir el problema.

Couchcraft guarda los perfiles en `config/couchcraft-profiles.json`. Si el archivo existe pero está dañado,
intenta conservar el original en `couchcraft-profiles.broken.json` y aprovechar las entradas válidas. Si no
puede leer ningún perfil, prueba primero `couchcraft-profiles.backup.json` y luego `couchcraft-profiles.previous.json`.
Una lista vacía válida se respeta.

Para recuperar manualmente un perfil borrado por error, cierra el juego antes de crear, borrar o renombrar otro
perfil. Guarda una copia de los archivos actuales en otra carpeta. La copia `couchcraft-profiles.previous.json`
contiene la lista anterior al último cambio de perfiles. Si contiene el perfil buscado, copia su contenido a
`couchcraft-profiles.json` y vuelve a abrir el juego. La restauración afecta a la lista completa.
