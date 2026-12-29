# Perfiles: que cualquiera pueda empezar la partida

Propuesta para la 0.8.0, del 29 de diciembre de 2026. Nada de esto está hecho todavía. Los nombres son de ejemplo.

## Qué se quiere

Ana y Luis comparten un mundo. Cualquiera de los dos lo abre con su mando, elige su perfil y sigue donde lo dejó, esté el otro o no. Si el
otro llega después, entra y se divide la pantalla. Si uno se va, el otro sigue.

## Qué hay ya y qué falta

| Situación | Hoy | Falta |
| --- | --- | --- |
| Un invitado elige perfil y conserva lo suyo en cada mundo | Sí | |
| Cada perfil tiene su skin, sus controles y sus botones | Sí | Su color: ahora depende del sitio, P1 o P2 |
| No se puede usar un perfil que ya está jugando | Sí | |
| El mando no decide quién eres: solo sugiere el último perfil | Sí | |
| Cambiar de mando, o recuperarlo si se desconecta | Sí | |
| Cualquier mando maneja el menú principal y abre el mundo | Sí | |
| **Quien abre el mundo elige quién es** | **No:** es siempre la cuenta de Minecraft | Pasos 1 a 3 |
| Un invitado se va y el otro sigue | Sí | |
| **Quien abrió el mundo se va y el otro sigue** | **No:** se cierra para todos | Paso 5 |

## Por qué ahora no se puede

Minecraft guarda en el mundo quién fue su dueño la última vez, y al dueño siguiente le da **sus** datos (`PlayerList.loadPlayerData`, con
`singleplayer_uuid`). Si Ana abriera el mundo de Luis como dueña, aparecería con el inventario de Luis. A los invitados no les pasa, porque
entran con su propio identificador.

## Cómo se haría

**P1 es un sitio, no una persona.** Es quien tiene el teclado y la mitad de arriba. Ese sitio podrá ocuparlo cualquier perfil. Así no hay que
rehacer el mod, que depende en todas partes de que P1 exista.

### Quién juega al abrir un mundo

Un solo ajuste, en vez de los cuatro del plan de partida:

| «Al abrir un mundo, juega…» | Para |
| --- | --- |
| **La cuenta de Minecraft** (de fábrica) | Como hasta ahora |
| **Siempre este perfil** | Una instalación individual de quien no tiene cuenta propia |
| **Preguntar** | La instalación cooperativa |

Un mundo se puede marcar como **cooperativo**: siempre pregunta, diga lo que diga el ajuste. La marca va en su carpeta, en `couchcraft.json`,
y viaja con él. Los mundos nuevos salen marcados si el ajuste es «Preguntar».

### La pantalla «¿Quién va a jugar?»

Sale después de elegir el mundo y antes de cargarlo, también con **Continuar**. Muestra una tarjeta por perfil, con su skin, su nombre y su
color, y **Nuevo perfil**. La maneja el mando que ha abierto el mundo.

El otro jugador pulsa START, como ahora, y elige el suyo en su mitad al entrar. No propongo que los dos elijan a la vez en la misma pantalla:
los menús de Minecraft tienen un solo cursor, costaría mucho y solo ahorraría unos segundos.

### El perfil de la cuenta

La cuenta de Minecraft aparece como un perfil más, creado solo, con su mismo identificador y su skin. Quien ya jugaba con ella no pierde nada.

### Cuando se va quien abrió el mundo

Con otro jugador dentro, **Guardar y salir** ofrecerá dos opciones: irse solo o cerrar para todos. Si se va solo, hay un **relevo**: se guarda
a los dos, y quien se queda vuelve a entrar en el sitio de P1 con la pantalla completa. El mundo no se cierra, pero verá unos segundos de carga.

Es lo más delicado. Minecraft apaga el mundo cuando sale su dueño, así que hay que cambiar de dueño justo antes. Se prueba primero suelto; si
no es seguro, se deja para otra versión, y se seguirá como hoy.

## Pasos

- [ ] **1. Jugar con un perfil siendo P1.** El mundo recibe el nombre y el identificador del perfil, y carga sus datos, no los del último dueño.
- [ ] **2. El ajuste y la marca del mundo.**
- [ ] **3. La pantalla para elegir**, con todo al alcance del mando.
- [ ] **4. El color de cada perfil** en su nombre, su marco y su marca, sin que coincidan dos a la vez.
- [ ] **5. El relevo.** Con prueba previa.
- [ ] **6. Cerrar Minecraft desde la pausa**, guardando antes, para volver a Playnite sin pasar por el menú principal.

Terminado cuando una partida automática nueva, `profiles`, compruebe esto en un mundo creado para ella:

1. Luis lo abre, guarda cosas y sale. Ana lo abre sola: no tiene nada de Luis. Luis entra y recupera lo suyo.
2. Lo mismo con los mandos cambiados y con el orden de entrada al revés.
3. Un mundo sin marcar se abre igual que en la 0.7.0, y uno marcado se puede abrir sin Couchcraft con la cuenta de siempre.
4. Tras el relevo, a nadie le falta ni le sobra nada: inventario, experiencia, posición y montura.

## Lo que dejaría fuera

- **Importar desde Prism.** Crear dos perfiles cuesta un minuto, y Prism solo conoce la cuenta, no a cada jugador.
- **Permitir o prohibir por mundo que entren o salgan jugadores.** Nadie lo ha necesitado, y entrar siempre exige pulsar START.
- **Exportar perfiles.** Basta con copiar juntas `saves/` y `config/`. Se explicará en [AJUSTES.md](AJUSTES.md).
- **Pasar un perfil a una cuenta de Minecraft.** Tiene sentido el día que haya una segunda cuenta.

## Que conviene saber

- Los nombres solo admiten letras sin tilde, números y `_`, de 3 a 16. Es un límite de Minecraft: «Rosalia», no «Rosalía».
- El mundo compartido debe estar en **una sola instalación**. No se comparte con enlaces entre varias, ni se abre desde dos a la vez.
- Jugar con un perfil no sustituye a la cuenta: Prism sigue necesitando una con Minecraft comprado.
