# Revisión técnica de Couchcraft 0.3.0-alpha

**29 de diciembre de 2026** · Minecraft Java 26.4.1 · Fabric Loader 0.20.1 · Java 25

Rama `fix/revision-26.4.1` · Revisión `ac46d3c` · [Seguimiento en ESTADO.md](ESTADO.md)

> **Informe histórico de la alfa.** Para conocer los cambios de la beta, las pruebas realizadas y las
> validaciones pendientes, consulta [ESTADO.md](ESTADO.md). Los enlaces al código apuntan a la implementación actual.

**Recomendación para la próxima beta.** Proteger los perfiles y el reparto de pantallas antes de añadir funciones.
Un jugador puede confirmar una acción desde un menú que ha quedado desactualizado mientras otro entraba o salía.
Además, si el disco rechaza una escritura, el juego puede dar por guardado un perfil que desaparecerá al reiniciar.
En Windows y Linux conviene comprobar cuanto antes si las teclas de P1 afectan a los invitados al cerrar un menú.

Este informe recoge lo observado en el commit indicado. [ESTADO.md](ESTADO.md) mantiene la lista de trabajo
y debe actualizarse cuando se corrija o se descarte cada incidencia.

[Prioridad alta](#incidencias-de-prioridad-alta) · [Prioridad media](#incidencias-de-prioridad-media) ·
[Código](#calidad-del-código) · [Rendimiento](#rendimiento) · [Compatibilidad](#compatibilidad) ·
[Funcionalidades](#funcionalidades-propuestas) · [Versiones](#plan-de-versiones-propuesto)

## Alcance y resultados

Se revisaron la arquitectura del cliente, los jugadores, las conexiones locales, los perfiles, los mandos,
la interfaz, el renderizado, el sonido, las integraciones y las herramientas de desarrollo.

| Comprobación | Resultado | Qué demuestra |
| --- | --- | --- |
| `./gradlew build --offline --rerun-tasks` en macOS | Correcta | Compilación y generación del JAR con Temurin 25.0.5.1 |
| `test` | 228 de 228, sin omisiones | Lógica aislada y aplicación de mixins a las clases de Minecraft |
| `compatTest` | 96 de 96, sin omisiones | Aplicación de mixins con las dependencias opcionales y comprobaciones de integración |
| Pruebas temporales adicionales | Cinco problemas reproducidos | R1, R2, R3, R5 y R8, con datos y recursos de prueba |
| Inspección del código del mod y de Minecraft 26.4.1 | Cuatro áreas pendientes de validación | R4, R6 (dos casos de mandos), R7 y R9 |

Las dos tareas comparten pruebas de mixins. Las cifras cuentan ejecuciones y no equivalen a 324 escenarios distintos.
Las comprobaciones adicionales se hicieron fuera del repositorio y aún deben incorporarse como pruebas de regresión.
Durante esta revisión no se inició una partida gráfica nueva ni se probaron el audio o los mandos físicos.

El [informe del port](PORTING-26.4.1.md) documenta 18 configuraciones anteriores, Vulkan y OpenGL, doce paquetes
de shaders y una prueba con dos mandos reales en Prism. El registro previo de esta rama recoge partidas en Mac
con Vulkan, mandos virtuales y un paquete mínimo de shaders con cuatro jugadores en tres dimensiones.
Hay que repetir las combinaciones relevantes después de los cambios de esta rama.

## Incidencias de prioridad alta

### R1. Un perfil activo se puede borrar

**Reproducido en la lógica de perfiles.** Se asignó un perfil a un invitado, se comprobó que `Profiles.inUse`
devolvía `true` y se llamó a `delete`. El JSON quedó con `"profiles": []` y el invitado siguió usando el perfil.
Los datos del mundo permanecen en disco. Puede perderse la asociación con el UUID que da acceso a ellos,
especialmente después de un cambio de nombre.

Un escenario para probar en la interfaz es que P1 abra la edición de Steve mientras está libre y que P2 entre como
Steve antes de que P1 confirme el borrado. Los botones se habilitan al construir el menú. Al confirmar, el código
no vuelve a comprobar si alguien está usando el perfil.

- **Corrección propuesta.** Validar existencia, identidad y uso al renombrar o borrar. Al entrar, comprobar que el perfil
seleccionado sigue registrado. Si ha cambiado, refrescar la lista y explicar el motivo al jugador.
- **Prueba de cierre.** Con dos menús abiertos, ocupar el perfil antes de confirmar el borrado y el cambio de nombre.
Ambas operaciones deben rechazarse. Tras reiniciar, el UUID y el nombre originales deben seguir disponibles.

Código relacionado en [Profiles](../src/main/java/dev/couchcraft/profile/Profiles.java#L143),
[NameEntryScreen](../src/main/java/dev/couchcraft/gui/NameEntryScreen.java#L203) y
[ProfileSelectScreen](../src/main/java/dev/couchcraft/gui/ProfileSelectScreen.java#L87).

### R2. Elegir la pantalla de un jugador que acaba de salir provoca una excepción

**Reproducido en** `ScreenLayout.move`**.** Con tres jugadores, se quitó a P3 y se intentó mover su vista a la primera
posición. `indexOf` devolvió `-1` y el intercambio lanzó `ArrayIndexOutOfBoundsException: Index -1 out of bounds for length 2`.
La pantalla comprueba las bajas en `tick()`, pero el mando puede confirmar antes del siguiente tick.

- **Corrección propuesta.** Validar al confirmar que el jugador y el destino siguen presentes, antes de renumerar
las pantallas. Si cambió el reparto, cancelar la acción y actualizar el selector.
- **Prueba de cierre.** Retirar al jugador elegido o al destinatario con el selector abierto y confirmar en el mismo
fotograma. Los demás deben conservar el orden y la partida debe continuar sin excepción.

Código relacionado en [ScreenLayout](../src/main/java/dev/couchcraft/context/ScreenLayout.java#L49),
[ScreenSelectScreen](../src/main/java/dev/couchcraft/gui/ScreenSelectScreen.java#L73) y
[Couch.frameStart](../src/main/java/dev/couchcraft/context/Couch.java#L46).

### R3. Un fallo de escritura deja el perfil solo en memoria

**Reproducido con un directorio temporal.** Para impedir la escritura se creó un directorio en la ruta reservada
al archivo `couchcraft-profiles.json.tmp`. Al crear un perfil, el registro mostró primero el error y después la
confirmación de creación. El perfil figuraba en memoria y faltaba en disco. La interfaz carece de un aviso de fallo.

- **Corrección propuesta.** Propagar el resultado de la escritura hasta la interfaz. Confirmar los cambios solo
tras guardarlos o deshacerlos si fallan. Permitir reintentar y conservar copias rotativas recuperables del último
archivo válido. Mantener aparte la copia `.broken.json` de los archivos dañados.
- **Prueba de cierre.** Forzar fallos al crear, renombrar, borrar y guardar ajustes. Comprobar el aviso, el contenido
del archivo anterior y el estado después de reiniciar. Repetir con escritura habilitada y restaurar una copia.

Código relacionado en [ConfigFiles](../src/main/java/dev/couchcraft/config/ConfigFiles.java#L27),
[ProfileStore](../src/main/java/dev/couchcraft/profile/ProfileStore.java#L52) y
[Profiles](../src/main/java/dev/couchcraft/profile/Profiles.java#L115).

### R4. El teclado de P1 podría afectar a un invitado en Windows y Linux

**Riesgo identificado en el código.** En Minecraft 26.4.1, `MouseHandler.grabMouse()` llama a `KeyMapping.setAll()`
cuando `InputQuirks.RESTORE_KEY_STATE_AFTER_MOUSE_GRAB` está activo. En Windows y Linux se vuelve a leer el teclado
físico. En macOS esta ruta está desactivada. El mixin evita que el ratón del invitado controle el cursor del sistema,
pero permite esa lectura mientras el contexto del invitado está activo.

- **Prueba pendiente.** P1 mantiene W, P2 cierra el inventario con el mando y P1 suelta W. Con el stick centrado,
P2 debe permanecer quieto. Repetir con salto y agachado, con dos y cuatro jugadores, en Windows y Linux.
- **Corrección propuesta si se confirma.** Reservar la restauración del teclado físico al ratón real de P1.
Comprobar que P1 sigue recuperando sus teclas al cerrar su propio inventario.

Código relacionado en [MouseHandlerMixin](../src/main/java/dev/couchcraft/mixin/MouseHandlerMixin.java#L54),
[KeyState](../src/main/java/dev/couchcraft/context/KeyState.java) y
[CouchInput](../src/main/java/dev/couchcraft/input/CouchInput.java#L33).

## Incidencias de prioridad media

### R5. El español regional puede volver al inglés

**Reproducido con** `ClientLanguage.loadFrom` **y un gestor de recursos simulado.** La prueba usó los JSON reales del mod.
Se consultó `couchcraft.profiles.new` después de completar la carga de idiomas.

| Recursos disponibles | `es_es` | `es_mx` | `es_ar` |
| --- | --- | --- | --- |
| Solo la inyección de Couchcraft para los textos del mod | Nuevo perfil | Nuevo perfil | Nuevo perfil |
| También se cargan los JSON del mod como paquete | Nuevo perfil | New profile | New profile |

El mixin introduce las traducciones antes de cargar los recursos. El inglés de respaldo sobrescribe el español
y solo `es_es` tiene un archivo propio que lo vuelve a aplicar. La prueba actual comprueba `Translations.addTo`
de forma aislada y por eso no detecta el problema.

- **Corrección propuesta.** Aplicar el español común en el turno del idioma seleccionado, después del inglés y
antes de las personalizaciones regionales del usuario.
- **Prueba de cierre.** Verificar los tres idiomas con y sin los recursos del mod, incluida una traducción regional
de usuario que tenga que prevalecer. Comprobarlo también en partida con y sin Fabric API.

Código relacionado en [ClientLanguageMixin](../src/main/java/dev/couchcraft/mixin/ClientLanguageMixin.java#L20),
[Translations](../src/main/java/dev/couchcraft/gui/Translations.java#L24) y
[TranslationsTest](../src/test/java/dev/couchcraft/gui/TranslationsTest.java).

### R6. La desconexión de un mando puede dejar un clic pendiente o asignar mal el mando nuevo

**Dos riesgos identificados en el código.** Si desaparece el mando al arrastrar un objeto, `PadController` libera
las acciones del mundo, pero `MenuControls` puede conservar el botón pulsado. Además, `PadOwners.update` ofrece
los mandos libres antes de retirar los desconectados. Si ambos cambios se detectan juntos, START podría abrir
otra plaza o no devolver el mando al invitado que lo perdió.

- **Corrección propuesta.** Finalizar el clic en el contexto de su dueño, limpiar el estado de arrastre y de salida,
y desvincular primero los mandos ausentes. Después, resolver las reasignaciones y finalmente las nuevas entradas.
- **Prueba de cierre.** Desconectar durante un arrastre con A, X e Y. Reconectar con START en el mismo ciclo de
detección y en uno posterior, con dos y cuatro jugadores. Verificar que se conserva el dueño, que no aparece
otro jugador y que el siguiente clic funciona una sola vez.

Código relacionado en [PadController](../src/main/java/dev/couchcraft/input/PadController.java#L43),
[MenuControls](../src/main/java/dev/couchcraft/input/MenuControls.java#L68) y
[PadOwners](../src/main/java/dev/couchcraft/context/PadOwners.java#L18).

### R7. El cliente consulta la lista de jugadores del servidor integrado desde otro hilo

**Riesgo identificado en el código.** `Guests.profileProblem` consulta por nombre y UUID las colecciones que modifica
el servidor. Una entrada o salida por LAN puede coincidir con esa consulta. Falta reproducir el caso en partida.

- **Corrección propuesta.** Hacer la comprobación en el hilo del servidor y devolver el resultado al cliente
sin bloquear el renderizado. Volver a validar la solicitud antes de conectar y gestionar un rechazo posterior.
- **Prueba de cierre.** Hacer coincidir una conexión LAN y la selección de un perfil con el mismo nombre.
Verificar que nadie es expulsado, que se explica el rechazo y que los permisos siguen asociados al UUID correcto.

Código relacionado en [Guests](../src/main/java/dev/couchcraft/context/Guests.java#L62) y
[GuestIds](../src/main/java/dev/couchcraft/net/GuestIds.java).

### R8. El despliegue en Prism puede sobrescribir otro mod con el mismo nombre de archivo

**Reproducido en una carpeta desechable.** Se crearon dos JAR con el mismo nombre y distinto identificador en
`fabric.mod.json`. `DeployMod` sustituyó el archivo de destino antes de comprobar su identidad. La limpieza posterior
por identificador y versión no protege ese primer paso.

- **Corrección propuesta.** Inspeccionar el destino antes de copiar. Si es otro mod, una versión superior o un
archivo que no se puede identificar, detener la instalación y explicar el conflicto.
- **Prueba de cierre.** Comprobar que el archivo original queda idéntico en los tres casos y que sigue siendo
posible sustituir una versión anterior válida de Couchcraft.

Código relacionado en [DeployMod](../src/tools/java/dev/couchcraft/tools/DeployMod.java#L47) y
[DeployModTest](../src/test/java/dev/couchcraft/tools/DeployModTest.java).

### R9. La sesión automática puede actuar en un mundo existente

**Riesgo identificado en el código de desarrollo.** `TestWorld.open` exige una marca de prueba a las suites
con arena. La sesión predeterminada `session` puede abrir un mundo ya existente sin esa marca. El guion
teletransporta jugadores, ejecuta `kill`, renombra un perfil a Steve y modifica ajustes. La comprobación de
identidad del mundo durante la ejecución protege frente a un cambio de mundo posterior.

**Precaución mientras siga abierto.** Usar una instancia de desarrollo aislada, perfiles desechables y un nombre de
mundo nuevo para cualquier ejecución con `-PcouchDev`. El JAR distribuible no incluye estas herramientas.

- **Corrección propuesta.** Exigir una marca válida para todas las suites que escriben. Separar mundos, perfiles
y opciones de prueba de los habituales. Restaurar los ajustes también si se interrumpe el guion.
- **Prueba de cierre.** Preparar un mundo ficticio sin marca y verificar que las tres suites se detienen antes
de modificarlo. Comparar perfiles y opciones antes y después de una ejecución normal y otra interrumpida.

Código relacionado en [TestWorld](../src/dev/java/dev/couchcraft/dev/TestWorld.java#L84) y
[SessionSuite](../src/dev/java/dev/couchcraft/dev/SessionSuite.java#L180).

## Calidad del código

Mantendría la arquitectura de [PlayerContext](../src/main/java/dev/couchcraft/context/PlayerContext.java) y los
bloques `try-with-resources` de [Couch](../src/main/java/dev/couchcraft/context/Couch.java). Restauran el estado
del cliente al salir de cada contexto. La división entre `Couch`, `Guests`, `PadOwners` y `ScreenLayout` permite
corregir los problemas anteriores sin reescribir el cliente. También conservaría la separación de `main`, `dev`,
`test` y `tools`, los mixins opcionales, las pruebas contra clases reales y las notas técnicas del port.

| Cambio propuesto | Prioridad | Esfuerzo | Resultado esperado |
| --- | --- | --- | --- |
| Centralizar las reglas de perfiles | Alta | Bajo | Todas las pantallas rechazan las mismas operaciones inválidas, incluso al confirmar tarde. |
| Encapsular los campos mutables de `PlayerContext` | Alta | Medio | Nombre, perfil y UUID cambian juntos. |
| Representar las etapas de conexión de cada invitado | Alta | Medio | Se pueden rechazar entradas repetidas y acciones tardías durante la salida. |
| Separar almacenamiento y operaciones de perfiles | Media | Medio | Se pueden simular fallos de disco sin abrir el juego. |
| Reducir el estado estático compartido de forma gradual | Media | Alto | Es posible reiniciar una sesión y probar la siguiente sin arrastrar datos. |
| Automatizar formato y análisis estático | Media | Bajo | El equipo detecta problemas antes de revisar el código. |
| Sustituir `List<?>` en [CouchScreen.rows](../src/main/java/dev/couchcraft/gui/CouchScreen.java#L267) por un `record` | Baja | Bajo | La interfaz distingue el jugador, el UUID y la ocupación aunque no cambie el nombre visible. |

### Ciclo de vida del invitado

Hoy hay que interpretar a la vez `profile`, `connection`, `player` y `removed`. Una opción es representar el estado
explícitamente y concentrar las transiciones en `Guests`.

```java
public enum GuestState {
    SELECTING_PROFILE,
    CONNECTING,
    PLAYING,
    DISCONNECTING,
    REMOVED
}
```

Conviene probar la cancelación desde el selector, el rechazo durante la conexión y una segunda petición de salida.
Una vez en `REMOVED`, un paquete tardío no debe devolver al jugador a la partida ni afectar a P1.

### Herramientas propuestas

Adoptar Spotless para el formato, SpotBugs para errores habituales, JaCoCo para localizar rutas sin ejercitar y
NullAway para aprovechar las anotaciones `@Nullable`. Introducirlas por etapas y revisar primero los avisos en el
código propio, especialmente alrededor de campos opcionales, cambios de contexto y callbacks.

## Rendimiento

El [informe del port](PORTING-26.4.1.md) registró en una RX 9060 XT a 1600 × 900 unos 140 FPS con cuatro jugadores
en Vulkan sin shaders y unos 45 FPS con Complementary Reimagined. En escenas exigentes, cuatro vistas costaron
entre 3 y 4,5 veces el trabajo de una. Son cifras históricas de ese equipo.

Antes de optimizar, repetir una escena con uno, dos y cuatro jugadores. Registrar tiempos de fotograma medianos
y del percentil 95, memoria de vídeo, asignaciones de memoria y pausas al entrar, salir y cambiar de dimensión.
Comparar con la misma resolución, semilla, distancia de renderizado y paquete de shaders.

| Zona | Hipótesis que conviene medir |
| --- | --- |
| [KeyState](../src/main/java/dev/couchcraft/context/KeyState.java) | Coste de copiar cada asignación de tecla al cambiar de contexto, especialmente con muchos mods. |
| [Couch.forEachGuest](../src/main/java/dev/couchcraft/context/Couch.java) | Frecuencia y coste de copiar la lista. Mantener la seguridad frente a bajas durante el recorrido. |
| [SoundCopies](../src/main/java/dev/couchcraft/sound/SoundCopies.java) | Comparar la búsqueda lineal con un índice por `SoundKey` en escenas con muchos sonidos. |
| [Ear.nearest](../src/main/java/dev/couchcraft/sound/Ear.java) | Buscar el oyente más próximo en una pasada, sin listas intermedias y respetando la dimensión. |
| [CouchHud](../src/main/java/dev/couchcraft/render/CouchHud.java) | Comparar una textura de cursor con los rectángulos que se dibujan actualmente. |
| [IrisCompat](../src/main/java/dev/couchcraft/compat/iris/IrisCompat.java) | Medir picos de VRAM y bloqueos al crear o destruir las cadenas de renderizado de cada vista. |

## Compatibilidad

### Dependencias de la revisión

Las versiones proceden de [gradle.properties](../gradle.properties) y la selección de tareas de
[build.gradle](../build.gradle). `compatTest` carga el conjunto de dependencias. Que se puedan aplicar los mixins
no certifica todas las combinaciones de juego ni garantiza el funcionamiento de versiones posteriores.

| Componente | Versión fijada | Qué comprobar en partida |
| --- | --- | --- |
| Fabric API | `0.170.1+26.4.1` | Carga de recursos, idiomas regionales y eventos por jugador. El mod base puede ejecutarse sin Fabric API. |
| Sodium | `mc26.4-0.9.4-fabric` | Recarga de chunks, cambio de dimensión y liberación de recursos por vista. |
| Iris | `1.12.5+26.4.1-fabric` | Cambio de paquete en partida, fallo en una sola dimensión y consumo de VRAM. |
| Xaero’s Minimap | `fabric-26.4-26.6.4` | Cada jugador debe ver su propio minimapa. Incluir la integración con XaeroLib. |
| JourneyMap | `26.4.1-6.0.12+fabric` | Solo P1 genera el mapa y ve su minimapa. Vigilar el rendimiento en dimensiones distintas. |
| Sound Physics Remastered | `fabric-1.5.5+26.4.1` | Reverberación y oclusión se suspenden al dividir la pantalla y vuelven al jugar en solitario. |
| Dynamic Crosshair | `9.16+26.4-fabric` | Cada mira debe seguir al objetivo de su jugador. |

En OpenGL con Iris, compilar una vista puede congelar el juego durante varios segundos. Algunos ajustes de iluminación
de Iris son globales y pueden afectar a otras dimensiones. Conviene registrar por separado el tiempo de compilación,
los fallos visuales y los problemas de memoria.

### Próximas integraciones que conviene evaluar

Son candidatas sujetas a que exista una versión adecuada para Minecraft 26.4.1. La tabla no declara compatibilidad.

| Prioridad | Mod o familia | Prueba decisiva |
| --- | --- | --- |
| Muy alta | Controlify | Una pulsación debe producir una acción. Revisar la captura de mandos y la convivencia de dos sistemas de pantalla dividida. |
| Alta | Distant Horizons | Perspectiva, carga de terreno distante y memoria al separar jugadores entre dimensiones. |
| Alta | Chat de voz, por ejemplo Simple Voice Chat | Identidad, posición del audio y uso compartido del micrófono. |
| Media | ReplayMod | Grabación con varias conexiones y selección de cámara. |
| Media | Mod Menu | Acceso directo a los ajustes de Couchcraft. |
| Media | Xaero’s World Map | Coordenadas y dimensión correctas al cambiar de jugador. |
| Media | Figura y Customizable Player Models | Modelos y aspectos independientes por perfil. |
| Media | Mods de inventario y mapas | Aislamiento de interfaces, cursores y estado por jugador. |

### Diagnóstico y pruebas repetibles

[CompatMixinPlugin](../src/main/java/dev/couchcraft/compat/CompatMixinPlugin.java#L23) comprueba si el mod está
instalado. Una versión que cambie las firmas de un mixin obligatorio puede impedir el arranque. Mantener una lista
de versiones verificadas, distinguir las desconocidas de las incompatibles conocidas y dar instrucciones concretas
en el registro de inicio. Cuando el juego arranque, ofrecer una pantalla de diagnóstico con exportación de versiones,
motor gráfico, shaders y número de jugadores.

Automatizar con un comando los cuatro conjuntos de prueba de la tabla. Para cada uno, registrar sistema operativo,
versiones, motor gráfico y resultado. Separar las pruebas de carga de clases de las partidas gráficas.

| Conjunto | Validación mínima |
| --- | --- |
| Minecraft, Fabric Loader y Couchcraft | Entrada, salida, menús y recuperación del mando, de uno a cuatro jugadores. |
| Base con Sodium | Repetir lo anterior y comprobar cambios de dimensión y recarga de chunks. |
| Base con Sodium e Iris | Repetir sin shaders, con un paquete real y con otro que falle en una sola dimensión. |
| Todas las integraciones | Cuatro jugadores en tres dimensiones, mapas, sonido, miras, idiomas y salida del anfitrión. |

La [integración continua](../.github/workflows/build.yml) define una compilación en Windows. Revisar su resultado
en esta rama y reservar las validaciones de GPU y mandos para equipos que dispongan de ese hardware.

## Funcionalidades propuestas

Las estimaciones son relativas. El valor refleja el impacto esperado en una sesión local y el esfuerzo incluye
la dificultad de aislar los datos de cada jugador.

| Funcionalidad | Valor | Esfuerzo |
| --- | --- | --- |
| Sensibilidad, inversión, ejes, zona muerta y vibración por perfil | Muy alto | Medio |
| Reasignación de botones | Muy alto | Medio |
| Teclado virtual para chat y carteles | Muy alto | Medio |
| Reconexión automática del mando conocido | Muy alto | Medio |
| Símbolos de Xbox, PlayStation y Nintendo según el mando | Alto | Bajo |
| Aspecto o skin por perfil | Alto | Medio |
| Navegación con cruceta y selección de perfil sin cursor | Alto | Medio |
| Copia y restauración de perfiles desde la interfaz | Alto | Bajo |
| Ajustes gráficos individuales | Muy alto | Alto |
| Batería del mando cuando SDL pueda consultarla | Medio | Bajo |
| Más distribuciones para tres jugadores | Medio | Bajo |
| Opción para ignorar mandos con la ventana en segundo plano | Medio | Bajo |
| Pantalla completa temporal para un jugador | Alto | Medio |
| Diagnóstico exportable | Alto | Medio |
| Acelerar los créditos con el mando, además de saltarlos | Medio | Bajo |

### Ejemplo de preferencias por perfil

El siguiente fragmento ilustra campos opcionales. Se conservarían el UUID, el último dispositivo y la fecha de uso
del perfil actual. Las preferencias ausentes heredarían los ajustes globales para que los perfiles antiguos sigan
funcionando.

```json
{
  "name": "Steve",
  "skin": "steve.png",
  "controls": {
    "lookSpeedYaw": 280,
    "lookSpeedPitch": 190,
    "invertLookY": false,
    "stickDeadzone": 0.16,
    "rumble": true,
    "buttonLayout": "XBOX"
  }
}
```

Para el chat y los carteles, extraer el teclado de [NameEntryScreen](../src/main/java/dev/couchcraft/gui/NameEntryScreen.java).
Cada campo necesitará sus propias reglas de texto. El chat requiere espacios, signos y acentos que se excluyen al
editar un nombre de jugador. El foco y el envío deben corresponder al invitado que abrió el teclado.

## Plan de versiones propuesto

| Hito | Objetivo | Criterio para avanzar |
| --- | --- | --- |
| **0.3.0-beta.1** | Estabilidad y persistencia | Corregir los cinco fallos reproducidos, verificar los riesgos restantes, proteger los mundos de prueba y añadir regresiones. |
| **0.3.0-beta.2** | Experiencia con mando | Configurar dos perfiles distintos, reasignar botones, mostrar símbolos adecuados, reconectar, navegar y escribir sin depender del teclado de P1. |
| **0.3.0 estable** | Compatibilidad y confianza | Documentar resultados en Windows, Linux y macOS, con mandos reales, Vulkan y OpenGL donde estén disponibles, LAN, audio, partidas largas, diagnóstico y versiones verificadas. |
| **0.4.0** | Personalización y rendimiento | Validar skins, nuevas distribuciones, escalado y ajustes gráficos individuales con mediciones comparables. Incorporar integraciones según los resultados. |

Este plan es el que propuso la revisión. El vigente, las tareas abiertas y las comprobaciones concretas se siguen en
[ESTADO.md](ESTADO.md#plan-de-versiones).
