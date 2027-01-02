# Ajustes de Couchcraft

Se abren con **Ctrl + Mayús + C** o desde el menú de pausa, en **Cooperativo local…**. Se guardan al cerrar la pantalla.

Los menús salen en español si Minecraft está en español; en cualquier otro idioma, en inglés.

**Jugadores** · quién juega
- **Mando**: abre una lista para elegir el de ese jugador. Nada cambia hasta que se elige. Si ya lo tiene otro, se los intercambian, y lo dice antes. El que dejaría a
  otro sin nada con que jugar sale apagado. P1 puede quedarse con **Solo teclado**.
- **Vibrar**: hace vibrar ese mando, para saber cuál es.
- **Controles…**: cómo responde el mando de ese jugador. Más abajo están todos.
- **Pantalla**: qué parte de la pantalla le toca. Se cambia con quien la tenga. También se puede dar toda la ventana a uno mientras los
  demás no están.
- **Color**: el de su cursor, su nombre, la línea sobre su pantalla y la luz de su mando. Va con el perfil. Si otro ya juega con ese
  color, el segundo lleva uno libre mientras tanto.
- **Aspecto…**: la skin de un perfil, entre las 18 de Minecraft o las tuyas. La cuenta de Minecraft también puede elegir, conserva su capa, y vuelve a la suya con la primera cara, **La de mi
  cuenta**. Para añadir una, pon su imagen `.png` en la carpeta que abre ese menú (`config/couchcraft-skins`). Solo se ve en este PC: la cuenta no se toca, y quien entra por LAN ve la de siempre.
- **Añadir jugador** / **Quitar**: añadir o quitar jugadores. Para añadir uno hace falta un mando libre: se elige el perfil y, si hay varios libres, también el mando.

**Perfiles** · cada perfil guarda su inventario y su progreso en cada mundo
- La **cuenta de Minecraft** es uno más, que se crea solo. Se llama como ella y no se puede borrar.
- **Nuevo perfil**: crear uno. El nombre solo admite letras sin tilde, números y `_`, de 3 a 16: «Lucia», no «Lucía».
- **Renombrar**: cambiarle el nombre, sin perder nada, o borrarlo. No se puede mientras alguien juega con él.

**Mandos** · los mandos conectados y su batería, si el mando la indica. El punto se pone verde al pulsar un botón.

**Ajustes para todos**
- **Al abrir un mundo, juega**: [quién lo abre](#quién-abre-los-mundos).
- **Mundo compartido**: solo sale dentro de un mundo. Hace que pregunte siempre quién juega. También está [al crearlo y al editarlo](#quién-abre-los-mundos).
- **Aviso para entrar**: muestra en pantalla qué botón pulsar para entrar.
- **2 jugadores**: una pantalla encima de otra o lado a lado.
- **3 jugadores**: en qué lado va la pantalla ancha.
- **Ir con otro jugador**: si se puede ir directamente con otro desde el menú de pausa.
- **Usar los mandos con otra ventana delante**: si lo quitas, los mandos no hacen nada mientras usas otro programa.
- **Copiar diagnóstico**: copia las versiones, la gráfica, los mandos y los mods, para pegarlo donde cuentes un problema. No dice quién juega.

## Quién abre los mundos

| Al abrir un mundo, juega… | Para |
| --- | --- |
| **Cuenta de Minecraft** (de fábrica) | Quien juega con su propia cuenta |
| **Siempre** un perfil | Quien usa una cuenta que no es suya |
| **Preguntar** | Un PC en el que juegan varios |

Con **Preguntar**, antes de cargar el mundo sale una tarjeta por perfil, y el cursor empieza en el último que jugó con ese mando.

Un **mundo compartido** pregunta siempre, diga lo que diga este ajuste. El botón **Mundo compartido** está en tres sitios:

- Al **crear** un mundo, en la primera pestaña. Con **Preguntar**, empieza puesto.
- Al **editarlo**, desde la lista de mundos. Se guarda al pulsarlo, aunque luego se cancele.
- Con el mundo abierto, en estos ajustes.

La marca va en la carpeta del mundo, en `couchcraft.json`, y viaja con él.

Cada perfil tiene lo suyo en cada mundo, lo abra quien lo abra. Un mundo compartido también se puede abrir sin Couchcraft: entonces juega la
cuenta, con lo de la cuenta.

- El mundo compartido debe estar en **una sola instalación**, y no se puede abrir desde dos a la vez.
- Para llevarlo a otro PC, copia juntas las carpetas `saves/` y `config/`: sin los perfiles, nadie encuentra sus cosas.
- Jugar con un perfil no sustituye a la cuenta: hace falta una con Minecraft comprado.

## Controles de cada jugador

Cada jugador tiene su botón **Controles…** en la lista de jugadores, y se guardan en su perfil.
Un perfil que no ha cambiado nada usa los de la cuenta de Minecraft.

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
| Salto automático y campo de visión | Los de Minecraft, pero solo para ti. No salen en los de la cuenta, que los cambia en Minecraft. Con uno encima del otro se ve algo menos por arriba y por abajo, para que los lados no salgan estirados; quien elija aquí el suyo tiene justo ese | Las de todos |
| Mostrar los botones | Dice en pantalla qué hacen los botones en cada momento | Sí |

Debajo están los **botones**: elige una acción y pulsa el botón que quieras para ella. Si ya lo usa otra acción, se los
intercambian. **START** no se puede cambiar, y sirve para dejarlo como estaba. Los botones de los menús son fijos.

**Ver el mando** enseña un dibujo con lo que hace cada botón. Sale solo la primera vez que se juega con un perfil.

**Usar los de** la cuenta quita los cambios de un perfil. En los de la cuenta, ese botón es **Valores de fábrica**.

Las demás opciones de Minecraft (distancia de visión, volumen, gráficos…) son las mismas para todos. Si va lento con
varios jugadores, baja primero la distancia de visión.

Hay un ajuste que solo está en el archivo `config/couchcraft.json`: con `"guestsInheritCheats": false`, los invitados no pueden usar
comandos aunque el mundo tenga los trucos activados.

## Si hay tirones

Java para el juego un instante cada vez que libera memoria. Si tu procesador va sobrado y tienes 16 GB o más, puede hacerlo en los hilos que
no se usan. En Prism, en **Editar instancia → Ajustes → Java**:

- **Memoria máxima**: 8192 MB
- **Argumentos de Java**: `-XX:+UseZGC`

Medido con dos jugadores a 4K, sombras y mods, en pocas pasadas: volando sobre terreno nuevo, los fotogramas más lentos tardan entre un 10 y un 17 % menos. A cambio, entre
muchas criaturas se pierde un 4 % de FPS. Si no notas diferencia, quítalo.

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
