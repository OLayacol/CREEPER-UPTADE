# CREEPER CLIENT

Cliente/mod del lado del jugador para **Minecraft Java 26.3**, inspirado en Lunar Client.

| Componente | Versión |
|---|---|
| Minecraft | 26.3 |
| Fabric Loader | 0.19.5 |
| Fabric API | 0.165.0+26.3 |
| Java | 25 |
| Loom (desarrollo) | 1.18.4 |
| Gradle (desarrollo) | 9.7.1 (Loom 1.18.4 exige Gradle Plugin API 9.7.0+; **no usar 9.6.0**) |

`fabric.mod.json` exige `fabricloader >=0.19.5`, `minecraft ~26.3`, `java >=25` y `fabric-api >=0.165.0`
(no pide nada superior a tu instalación).

## ESTADO REAL (léelo primero)

**Este código todavía NO se ha compilado ni probado dentro del juego.** Quien lo preparó no tenía acceso a
Gradle, a Loom ni a los fuentes de Minecraft 26.3 (sin red), así que ninguna de las 15 pruebas de tu lista
se pudo ejecutar. Lo único comprobado: llaves y paréntesis equilibrados en los 36 `.java`, JSON válidos,
PNG con transparencia y coherencia de versiones entre `gradle.properties`, wrapper, workflow y `fabric.mod.json`.

Puntos de compatibilidad con 26.3 que **dependen del compilador** y pueden requerir un ajuste tras la primera ejecución:

- `new KeyMapping(nombre, int, categoria)` con constantes `GLFW` (sustituye a `InputConstants.Type.KEYSYM`).
- `GuiGraphicsExtractor` (`fill`, `outline`, `text`, `blit`), `MouseButtonEvent`, `KeyEvent`, `HudElementRegistry`.
- `mc.options.hideGui` se lee ahora por reflexión (`Mc.hideGui()`), así sirve sea campo o método.
- Los mixins (`getFov`, `setRotation`, `turn`) usan `require = 0`: si un nombre cambió, el módulo se muestra
  como **HOOK INACTIVO** en lugar de aparentar que funciona.

Si **Run workflow** falla, copia el log completo y se corrige en la siguiente iteración.

## Compilar en GitHub

1. Crea un repositorio en GitHub y sube **el contenido** de esta carpeta (que `build.gradle` quede en la raíz).
2. Ve a **Actions → Build Creeper Client → Run workflow**.
3. Al terminar, descarga el artifact **creeper-client-jar** (contiene `creeper-client-0.3.0.jar`).

## Instalación en Windows

1. Instala Minecraft 26.3 con Fabric Loader 0.19.5 (instalador de fabricmc.net) y usa Java 25.
2. Copia `fabric-api-0.165.0+26.3.jar` y `creeper-client-0.3.0.jar` a `%appdata%\.minecraft\mods`.
3. Abre el juego con el perfil de Fabric y pulsa **U** dentro de un mundo.

Las teclas (menú U, zoom C, freelook Alt izquierdo, editor HUD Mayús derecha) se cambian en *Opciones → Controles → Creeper Client*.

## Módulos implementados

| Módulo | Qué hace de verdad |
|---|---|
| FPS | Cuenta los fotogramas dibujados cada segundo. |
| CPS | Clics por segundo (izq./der.), muestreados en cada fotograma. Un clic más corto que un fotograma podría no contarse. |
| Coordinates | X, Y, Z con decimales configurables. |
| Direction | Punto cardinal y grados según tu yaw. |
| Ping | Latencia del jugador en la lista del servidor (0 o `--` en un mundo local). |
| Clock | Hora del sistema, 12/24 h, segundos opcionales. |
| Potion Effects | Efectos activos con nivel y duración (solo texto, sin iconos). |
| Keystrokes | WASD, ratón y espacio según tus teclas reales. |
| Armor Status | Icono y durabilidad (número o porcentaje). |
| Performance | Tiempo de fotograma y RAM usada. |
| Server Info | Dirección del servidor y jugadores conectados. |
| Toggle Sprint | Usa la opción nativa "Sprint: alternar" o sprint permanente al avanzar. |
| Toggle Sneak | Usa la opción nativa "Agacharse: alternar". |
| Zoom | Reduce el FOV por mixin; nivel 2x–10x, mantener/alternar, transición suave. |
| Freelook | Gira solo la cámara; la rotación real del jugador no cambia y no se tocan paquetes. |
| Full Bright | Efecto de visión nocturna local (el servidor no lo ve). |
| Particles | Fija el nivel de partículas con la opción nativa y lo restaura al desactivar. |
| Render Tweaks | Distancia de renderizado/entidades con opciones nativas (compatible con Sodium porque usa las mismas opciones). No promete más FPS. |

Todos los módulos HUD tienen: interruptor, escala (50–300 %), color de texto, fondo, sombra, posición
(arrastrable en **EDIT HUD LAYOUT**) y se guardan por perfil.

Menú: pestañas ALL/NEW/HUD/SERVER/MECHANIC, buscador, tarjetas compactas con OPTIONS y ENABLED/DISABLED, iconos distintos
por módulo, animaciones de apertura/cierre/cambio de pestaña, fondo = mundo real (solo se oscurece), perfiles
(clic = cambiar, clic derecho = borrar), temas (CREEPER/LIME/EMERALD/AQUA), exportar/importar.

- **Exportar** copia el perfil activo a `config/creeperclient/exports/`.
- **Importar** crea un perfil por cada `.json` de `config/creeperclient/imports/`.

Si un hook de mixin no se activa en 26.3 (nombres internos distintos), la tarjeta muestra **HOOK INACTIVO** en
lugar de aparentar que funciona.

## GREEN EDITION (v0.3.0): novedades visuales

- **Tus imágenes, recortadas con transparencia real:** `creeper_left.png` (creeper pixelado, izquierda),
  `creeper_right.png` (creeper de caricatura, derecha) y `creeper_head.png` (cara, 64×64 redimensionada de tu
  imagen). Las originales venían con fondo blanco / damero pintado y marca de agua: se les quitó el fondo y se
  recortó la marca; **los dibujos no se han redibujado ni sustituido**. Proporciones conservadas.
- **Creepers laterales** en el hueco libre a cada lado del panel; si no caben con el tamaño pedido se reducen, y si
  quedarían diminutos no se dibujan (nunca tapan el panel). Flotan suavemente.
- **Marco verde** adaptable (se dibuja con rectángulos, no se deforma): halo de brillo, borde definido, línea
  interior oscura y adornos pixelados. El brillo late muy ligeramente (sin parpadeos).
- **Cabezas de Creeper en las 4 esquinas** (12 px, mitad fuera del panel para no pisar contenido) con destello al
  abrir. **Cada pocos segundos una explota** (se hincha, parpadea en blanco, estalla en píxeles y reaparece); las
  cuatro esquinas están desfasadas. Es una animación calculada por código, no un GIF (Minecraft no reproduce GIF).
  Durante la explosión las partículas pueden rozar un instante el borde del panel.
- **Tarjetas:** borde verde fino, efecto al pasar el cursor, transición y destello al activar.
- **Efecto al pulsar:** anillo que se expande donde haces clic.
- **Pestaña APPEARANCE** (en pantallas estrechas se muestra como LOOK): intensidad del verde, brillo del borde,
  tamaño de los Creepers, mostrar/ocultar Creepers laterales, cabezas de esquina, explosión de cabezas,
  transparencia del panel, animaciones y **RESET DESIGN**. Se guarda en `config/creeperclient/config.json`
  (global, no por perfil).
- No se creó `creeper_border.png`: el borde se dibuja por código para que se adapte a cualquier resolución.
- Con *Animations* desactivado el menú abre/cierra al instante y no hay brillo pulsante, explosiones ni efectos.

**Sin comprobar:** el aspecto real en el juego (tamaños, solapes, nitidez al reducir las imágenes) no se ha visto,
porque no hay compilación ni Minecraft aquí. Los `.png.mcmeta` piden filtrado suave (`blur`) al reducir las
imágenes; si en 26.3 ese metadato no se respeta, se verán más pixeladas pero funcionarán.

## Novedades anteriores (v0.2.1)

- **Tarjetas rediseñadas:** icono pequeño, nombre completo, descripción, botón OPTIONS pequeño e interruptor
  ENABLED/DISABLED compacto en una fila inferior. Tres bandas que no se superponen; si un nombre no cabe se recorta
  con `..` y el **tooltip** (al pasar el ratón) muestra nombre y descripción completos. El número de columnas se adapta
  a la resolución.
- **Interruptores:** un único punto (`toggleModule`) cambia el estado real del módulo, anima la transición rojo→verde,
  muestra un destello y escribe el aviso en la cabecera. La cabecera muestra cuántos módulos hay activos.
- **HUD Editor:** selección con clic, arrastre con guías de centrado, rueda para cambiar tamaño, panel con sliders de
  **escala** y **opacidad**, paleta de **color**, fondo ON/OFF, **CENTER**, **HIDE**, **RESET**, chips para
  mostrar/ocultar cada elemento, RESET ALL y DONE. Posición (fracción de pantalla), escala, opacidad, color y
  visibilidad se guardan por perfil.
- **Active Modules:** nuevo módulo HUD que lista en pantalla los módulos realmente activados (indicador visual).
- **Atajo configurable para el HUD Editor** (por defecto Mayús derecha; se cambia en Opciones → Controles).
- **Rendimiento:** los módulos de texto ya no recalculan sus líneas 3 veces por fotograma.
- **Pruebas automáticas:** `SettingTest` (JUnit 5) cubre rangos, pasos, JSON y reinicio de los ajustes.
  Se ejecutan en el paso `gradle test` del workflow; **aún no se han ejecutado**.
- **Gradle/CI:** wrapper y workflow en Gradle 9.7.1 (antes 9.6.0, incompatible con Loom 1.18.4).
- **Replay, Rewind, Bedwars y Skyblock** aparecen en el menú como **N/A** (no disponibles): no se pueden activar
  ni se guardan como activados.

### Equivalencia con el sistema de módulos pedido

| Pedido | Implementación real |
|---|---|
| `onEnable()` / `onDisable()` | `Module.onEnable()` / `Module.onDisable()` (llamados desde `setEnabled`) |
| `onTick()` | `Module.onTick(Minecraft)` vía `ClientTickEvents.END_CLIENT_TICK` |
| `onRender()` | `HudModule.render(...)` vía `HudElementRegistry` |
| `saveConfig()` / `loadConfig()` | `Module.toJson()` / `Module.fromJson()` + `ConfigManager.save()/load()` (autoguardado a los 3 s) |

## NO implementado todavía (no hay botones falsos para ello)

- **Replay / Rewind:** (visibles como N/A) requiere grabar y reproducir el flujo de paquetes del mundo; es un subsistema grande y
  no se ha empezado. No aparece en el menú.
- **Bedwars / Skyblock** (visibles como N/A)**, PvP, Survival:** no hay información fiable del servidor para detectarlas
  sin inventar datos. Solo existe *Server Info*.
- Iconos de efectos de poción en el HUD.
- Pruebas de interfaz y de juego (solo hay pruebas unitarias de los ajustes).

## Estructura

```
src/main/java/com/creeperclient/
  CreeperClient.java      entrada, teclas, HUD, ticks
  config/                 Setting, ConfigManager (perfiles, autoguardado), Theme
  modules/                Module, ModuleManager, UnavailableModule
  hud/                    módulos HUD
  movement/ combat/ optimization/   módulos mecánicos
  gui/                    menú, editor de HUD, iconos
  mixin/                  Camera, Entity, GameRenderer
  utilities/              Mc (acceso a Minecraft), Metrics, Hooks
```

Los recursos gráficos (`logo.png`, `creeper_left.png`, `creeper_right.png`) se recortaron de la imagen de
referencia con transparencia; los bordes pueden necesitar retoque manual.

## Cómo actualizar tu versión anterior

1. Haz copia de tu carpeta actual.
2. Descomprime este ZIP y **reemplaza** el contenido de tu repositorio por el de la carpeta `creeper-client/`
   (incluida `.github/workflows/build.yml` y `gradle/wrapper/gradle-wrapper.properties`).
3. Sube los cambios a la rama principal (`main`); el workflow solo aparece en **Actions → Build Creeper Client → Run
   workflow** si `.github/workflows/build.yml` está en la raíz del repositorio y en la rama por defecto.
4. Tus perfiles en `.minecraft/config/creeperclient/` siguen siendo válidos (los ajustes nuevos, como la opacidad,
   toman su valor por defecto).

## Limitaciones conocidas

- El **escalado de la interfaz del menú** lo marca la opción *Escala de GUI* de Minecraft; no hay un control propio.
- **CPS** se muestrea una vez por fotograma: un clic más corto que un fotograma podría no contarse.
- **Render Tweaks / Particles / Toggle Sprint / Toggle Sneak** reaplican su valor cada tick mientras están activos
  (si cambias esa opción en los ajustes de Minecraft, el módulo la vuelve a fijar hasta que lo desactives).
