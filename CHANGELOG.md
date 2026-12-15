# Changelog

## 0.3.0 — Green Edition
- Nuevos recursos (de las imágenes del usuario, con transparencia): `creeper_left`, `creeper_right`, `creeper_head`.
- Marco verde con brillo y adornos pixelados; Creepers laterales dimensionables; cabezas en las 4 esquinas con
  ciclo de explosión; hover y destello en tarjetas; anillo al pulsar.
- Pestaña APPEARANCE con ajustes visuales persistentes (`VisualSettings`) y RESET DESIGN.
- `HeadAnimation` (lógica pura) y pruebas `HeadAnimationTest` / `VisualSettingsTest`.
- Corrección: los botones de los paneles con scroll ya no se pueden pulsar fuera del área visible.
- Buscador y pestañas ya no se solapan en ventanas estrechas (etiquetas abreviadas).

## 0.2.1
- Nuevo módulo HUD *Active Modules* (indicador en pantalla de módulos activos).
- Nuevo atajo configurable para abrir el HUD Editor (Mayús derecha por defecto).
- Rendimiento: caché de 2 ms de las líneas de los módulos de texto HUD.
- Pruebas unitarias JUnit 5 de `Setting` (rango, paso, JSON, reset) y dependencias de prueba en `build.gradle`.

## 0.2.0 — Ultimate Update (sin compilar: ver README, "Estado real")

### Corregido
- Tarjetas: el botón OPTIONS (y=52) se superponía al nombre (y=48). Layout nuevo en tres bandas sin solape.
- Gradle: wrapper y workflow pasan de 9.6.0 a 9.7.1 (Loom 1.18.4 requiere Gradle Plugin API 9.7.0).
- Compatibilidad 26.3: `KeyMapping` con constantes GLFW (sin `InputConstants.Type.KEYSYM`) y `hideGui` leído por reflexión.

### Añadido
- Tarjetas compactas con tooltips, transición de color y destello al activar/desactivar, contador de módulos activos.
- HUD Editor: selección, arrastre con guías de centrado, escala, opacidad, color, fondo, centrar, ocultar, restablecer
  (elemento y global) y chips de visibilidad.
- Ajuste `Opacity` en todos los módulos HUD.
- `UnavailableModule`: Replay, Rewind, Bedwars y Skyblock visibles como N/A (sin simular funcionamiento).
- Workflow con permisos mínimos y paso de pruebas explícito.

### Sin cambios
- Fabric Loader 0.19.5, Fabric API 0.165.0+26.3, Minecraft 26.3, Java 25, Loom 1.18.4.

### Pendiente
- Pruebas automáticas (no existen), Replay/Rewind, Bedwars/Skyblock, iconos de efectos de poción.
