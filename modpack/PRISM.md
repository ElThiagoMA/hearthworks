# PrismLauncher — parámetros

No hay `.mrpack` listo: el entorno donde se armó no llega a `cdn.modrinth.com`, y ese formato necesita los hashes y
las URLs de cada archivo. La instancia se arma a mano en unos minutos.

## 1. Crear la instancia
1. **Add Instance → Vanilla**: *Minecraft* `1.21.1`; en *Mod loader* elige **NeoForge** y la versión `21.1.268`.
   Nombre sugerido: `Invierno eterno`.
2. En **Settings → Java** (de la instancia, con *Override* activado) usa **Java 21**. Si no la tienes, activa
   *Auto-detect* o *Download Java* en los ajustes globales; Prism descarga una 21 sola.

## 2. Memoria y argumentos de JVM (perfil para 8 GB de RAM)
Equipo de referencia: Core i5-8250U (4 núcleos, 8 hilos), 8 GB de RAM de los que Windows deja libres unos 3 GB con
programas abiertos. Con Create y ~20 mods el juego necesita 3 a 4 GB de heap. Darle más hace que Windows pase a
paginar al disco y el juego se traba más, no menos.

En **Settings → Java**:

| Campo | Valor |
| --- | --- |
| Minimum memory allocation | `2048` MiB |
| Maximum memory allocation | `4096` MiB |

No subas de 4096 aunque Prism lo permita. Si el juego se queda sin memoria (`OutOfMemoryError`), prueba `4608`, pero
solo con el navegador y demás programas cerrados.

**JVM arguments** (sin `-Xms`/`-Xmx`, Prism los toma de arriba):

```
-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20 -XX:G1HeapRegionSize=8M -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1
```

(El único cambio respecto a un equipo grande es `G1HeapRegionSize=8M` en vez de `16M`, que va mejor con un heap de 4 GB.)

### Ajustes del pack para este equipo
- **Mods:** no instales Sound Physics Remastered (gasta CPU y es alpha) ni LambDynamicLights ni Immersive Snow Reloaded.
  El resto de la lista sirve; Sodium, FerriteCore, ModernFix, ImmediatelyFast y Entity Culling ahorran justo lo que
  te falta.
- **Shader:** usa **MakeUp – Ultra Fast** (etiquetado *potato*) en vez de Complementary, o juega sin shader al
  principio. Con un i5 de 15 W y gráficos de notebook, Complementary solo va decente en su perfil más bajo.
  Con el shader activo, baja a 6 chunks de distancia.
- **Opciones de video:** distancia de renderizado 8 (6 con shader), distancia de simulación 6, nubes apagadas,
  partículas en *Decreased*, `Max framerate` 60, *Entity distance* 75 %.
- **Servidor integrado:** en un mundo local, el servidor corre dentro del mismo proceso y comparte esos 4 GB.
  Mantén pocos chunks cargados y no pre-generes el mapa con Chunky desde esta máquina.
- **Windows:** cierra el navegador y lo que ocupe RAM antes de jugar. En *Configuración → Sistema → Pantalla →
  Gráficos* añade `javaw.exe` de Java 21 y, si tu notebook tiene GPU NVIDIA además de la Intel integrada, ponlo en
  *Alto rendimiento*. Plan de energía en *Alto rendimiento* y con el cargador conectado.
- **Servidor dedicado aparte:** no corre en esta máquina junto con el cliente; si lo hacen en otra PC, 4 GB bastan.

## 3. Instalar los mods
**Edit → Mods → Download mods → Modrinth** y busca cada uno con la versión exacta de la tabla de `MODLIST.md`
(filtra por *1.21.1* y *NeoForge*). Prism resuelve las dependencias obligatorias.
Orden sugerido: núcleo, invierno, comida, rendimiento, estética y calidad de vida.

**Hearthworks** no está en Modrinth: compílalo (`./gradlew build`) y arrastra `hearthworks-0.2.0.jar` a la lista de
mods de la instancia (**Edit → Mods → Add file**).

## 4. Shader
Descarga `ComplementaryReimagined_r5.10.zip` desde Modrinth y ponlo en **Edit → Shader Packs → Add**
(o en `shaderpacks/`). Se activa en el juego desde *Opciones → Shaders*.

## 5. Configuración
Copia `modpack/config/hearthworks-common.toml` a `config/hearthworks-common.toml` de la instancia
(**Folder → Minecraft folder**). Esa carpeta se crea al primer arranque; abre el juego una vez, ciérralo y pégalo.
En el servidor dedicado, la misma config va en la carpeta `config` del servidor.

## 6. Mundo
Crea el mundo con **Hardcore** activado (solo se puede al crear). Dificultad Hard.
Los mods de lado *C* de la lista no van en el servidor dedicado.
