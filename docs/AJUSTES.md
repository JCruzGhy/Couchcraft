# Ajustes de Couchcraft

Se abren con **Ctrl + Mayús + C** o desde el menú de pausa, en **Cooperativo local…**. Se guardan al cerrar la pantalla.

Los menús salen en español si Minecraft está en español; en cualquier otro idioma, en inglés.

**Jugadores** · quién juega
- **Mando**: el mando de cada jugador. Si ya lo tiene otro, se los intercambian.
- **Vibrar**: hace vibrar ese mando, para saber cuál es.
- **Pantalla**: qué parte de la pantalla le toca. Se cambia con quien la tenga.
- **Añadir jugador** / **Quitar**: añadir o quitar jugadores.

**Perfiles** · cada perfil guarda su inventario y su progreso en cada mundo
- **Nuevo perfil**: crear uno.
- **Renombrar**: cambiarle el nombre, sin perder nada, o borrarlo. No se puede mientras alguien juega con él.

**Mandos** · los mandos conectados. El punto se pone verde al pulsar un botón.

**Ajustes de los mandos** · iguales para todos los jugadores

| Ajuste | Qué hace | De fábrica |
| --- | --- | --- |
| Velocidad al mirar | Lo rápido que gira la cámara | 280°/s |
| Invertir cámara | Invierte arriba y abajo | No |
| Zona muerta | Súbela si la cámara se mueve sola | 16 % |
| Velocidad del cursor | La del cursor en los menús | 300 |
| Vibrar con el daño | El mando vibra al recibir daño | Sí |
| Aviso para entrar | Muestra «START para entrar» | Sí |
| 2 jugadores | Una pantalla encima de otra o lado a lado | Arriba/abajo |

Las opciones de Minecraft (distancia de visión, volumen, gráficos…) también son las mismas para todos. Si va lento con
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
