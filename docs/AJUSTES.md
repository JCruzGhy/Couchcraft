# Ajustes de Couchcraft

Se abren con **Ctrl + Mayús + C** o desde el menú de pausa, en **Couch Co-op…**. Se guardan al cerrar la pantalla.

**Players** · quién juega
- **Controller**: el mando de cada jugador. Si ya lo tiene otro, se los intercambian.
- **Vibrate**: hace vibrar ese mando, para saber cuál es.
- **Screen**: qué parte de la pantalla le toca. Se cambia con quien la tenga.
- **Add player** / **Remove**: añadir o quitar jugadores.

**Profiles** · cada perfil guarda su inventario y su progreso en cada mundo
- **New profile**: crear uno.
- **Rename**: cambiarle el nombre, sin perder nada, o borrarlo. No se puede mientras alguien juega con él.

**Controllers** · los mandos conectados. El punto se pone verde al pulsar un botón.

**Controller settings** · iguales para todos los jugadores

| Ajuste | Qué hace | De fábrica |
| --- | --- | --- |
| Look speed | Velocidad al mirar | 280°/s |
| Invert look | Invierte arriba y abajo | No |
| Stick deadzone | Súbela si la cámara se mueve sola | 16 % |
| Menu cursor speed | Velocidad del cursor en los menús | 300 |
| Rumble on damage | Vibrar al recibir daño | Sí |
| Join hint | Aviso de «START to join» | Sí |
| 2 players | Stacked: arriba y abajo. Side by side: lado a lado | Stacked |

Las opciones de Minecraft (distancia de visión, volumen, gráficos…) también son las mismas para todos. Si va lento con
varios jugadores, baja primero la distancia de visión.

Hay un ajuste que solo está en el archivo `config/couchcraft.json`: con `"guestsInheritCheats": false`, los invitados no pueden usar
comandos aunque el mundo tenga los trucos activados.
