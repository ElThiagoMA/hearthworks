# Invierno eterno técnico — lista de mods

Minecraft **1.21.1** · **NeoForge 21.1.268** · Java 21 · modo **Hardcore** (se elige al crear el mundo)

Versiones consultadas en la API de Modrinth el 1 de diciembre de 2026. Los parámetros de PrismLauncher están en
[`PRISM.md`](PRISM.md). NeoForge 21.1.219 o superior lo exige Create; la 21.1.268 es la última publicada.
Create 6.0.10 ya incluye Flywheel, Ponder y Registrate dentro de su jar (verificado abriéndolo), así que no se
instalan aparte.

Columna **Lado**: *C+S* = cliente y servidor; *C* = solo cliente (no va en el servidor dedicado).

## Núcleo
| Mod | Versión | Lado | Nota |
| --- | --- | --- | --- |
| Create | 6.0.10+mc1.21.1 | C+S | Oficial para NeoForge 1.21.1. Elegida sobre la 6.0.9 (ver abajo) |
| Create: Steam 'n' Rails (NeoForge) | 0.3.0-beta | C+S | Port no oficial, **opcional** (trenes). Corrige el crash con Create 6.0.10 |

## Invierno y supervivencia
| Mod | Versión | Lado | Nota |
| --- | --- | --- | --- |
| Everlasting Winter | 1.2.0 (NeoForge 1.21.1) | C+S | Nevada continua en los biomas que elijas (40 por defecto). TAN ignora su cambio de temperatura de bioma, por eso hace falta Hearthworks |
| Snow! Real Magic! | 12.2.0 | C+S | Acumulación de nieve en capas |
| Tough As Nails | 10.1.0.13 | C+S | Última build para NeoForge 1.21.1 (beta) |
| **Hearthworks** | 0.2.0 | C+S | El mod propio: calor de Create hacia TAN, tope de frío al aire libre, congelamiento de máquinas, Guardahielo |

Config de Hearthworks para el pack: `config/hearthworks-common.toml` con `winter.mode = "ALWAYS"`
(archivo listo en `modpack/config/`).

## Comida e invernadero
| Mod | Versión | Lado | Nota |
| --- | --- | --- | --- |
| Farmer's Delight | 1.21.1-1.3.4 | C+S | Cocina y cultivos. Sin dependencias |
| Botany Pots | 21.1.44 | C+S | Macetas que cultivan en interiores, sin depender de la nieve. Requiere Bookshelf y Prickle |
| Bookshelf | la que pida Botany Pots | C+S | Dependencia (Modrinth la resuelve sola) |
| Prickle | la que pida Botany Pots | C+S | Dependencia (Modrinth la resuelve sola) |

Con Everlasting Winter, `breakCropsAndFarmland` viene activado. Por los nombres de método del bytecode
(`findSnowTarget`, `snowPossibleAtPosition`) actúa donde cae la nieve, es decir en el bloque expuesto más alto, así
que un cultivo bajo techo no debería verse afectado. **No lo probé en el juego**: hay que comprobarlo con un
invernadero con techo de vidrio. Botany Pots no depende de eso: las macetas funcionan en cualquier interior.

Opcional, a probar solo si quieres más profundidad: **Biome Based Crops** (la plantas crecen según clima, de `ICY`
a `HOT`, y se necesitan invernaderos; menciona compatibilidad opcional con Tough As Nails). Es chico (cientos de
descargas) y su página no menciona Everlasting Winter, así que no se incluye en la base.

## Rendimiento y gráficos
| Mod | Versión | Lado | Nota |
| --- | --- | --- | --- |
| Sodium | 0.8.12 (mc1.21.1) | C | Backport a 1.21.1 |
| Iris | 1.8.14-beta.1+1.21.1-neoforge | C | Para shaders. Su changelog dice "actualiza a Sodium 0.8". Si da problemas, 1.8.12 es la anterior estable |
| Sodium Extra | mc1.21.1-0.9.5+neoforge | C | Opciones extra de Sodium. Hay una 0.9.6-beta.1, no usada |
| ImmediatelyFast | 1.6.2 | C | |
| FerriteCore | 7.0.3 | C+S | |
| ModernFix | 5.25.0 | C+S | |
| Entity Culling | 1.12.2 | C | |
| Sound Physics Remastered | 1.5.1 | C | Alpha en NeoForge 1.21.1. **Omitir en equipos con 8 GB / CPU de 15 W** (ver PRISM.md) |

Reese's Sodium Options se descartó: solo da otro menú de video, Sodium 0.8 ya trae el suyo, y las únicas versiones
para 1.21.1 que vi son beta.

## Estética
| Mod / pack | Versión | Lado | Nota |
| --- | --- | --- | --- |
| Complementary Shaders – Reimagined | r5.10 | C | Shader (`.zip` en `shaderpacks/`). Etiquetas de rendimiento desde *potato* hasta *high*. **Para el equipo de 8 GB: MakeUp – Ultra Fast** (etiqueta *potato*), ver PRISM.md |
| Immersive Snow Reloaded | 1.2.6+1.21.1-neoforge | C+S | **Opcional, a probar.** Detalles de nieve; su changelog menciona compatibilidad con Snow! Real Magic!, pero no con Everlasting Winter |
| LambDynamicLights | 4.8.11+1.21.1 | C | **Opcional.** Luz dinámica (antorcha en la mano). Modrinth le marca como requerida a Fabric API en el archivo de NeoForge, algo raro: probar primero sin nada extra |

**ProtoManly's Weather: no.** Es alpha en todas sus versiones (la última, 0.17.17-alpha), su propia página dice que
**no funciona con shaders**, pide una GPU de gama media (mínimo GTX 1650 SUPER) y añade tornados que destruyen
construcciones, lo que en Hardcore con un mundo de máquinas es un riesgo grande. Además avisa al cargar un mundo con
Iris, y su licencia es de derechos reservados. Choca de frente con el shader, que es la parte estética del pack.
La nieve y la oscuridad ya las ponen Everlasting Winter y el shader.

La escarcha en pantalla ya existe, ver README y sección "Escarcha" abajo.

## Calidad de vida
| Mod | Versión | Lado |
| --- | --- | --- |
| JEI | 19.76.1.484 (beta; MezzConfig es dependencia obligatoria) | C+S |
| Jade | 15.10.6+neoforge | C+S |
| AppleSkin | 3.0.9+mc1.21 | C+S |
| Chunky | 1.4.23 | C+S |

## Escarcha en pantalla y botas
Verificado leyendo el código fuente de TAN 10.1.0.13:
- Cuando la temperatura del jugador llega a **`ICY`**, TAN le suma 2 ticks de congelamiento por tick. Eso activa
  el mismo efecto de pantalla que la nieve en polvo de vainilla y, al llenarse, el daño por congelamiento. No hace
  falta caer en nieve en polvo: basta estar al aire libre en el invierno eterno sin abrigo.
- La nieve en polvo además resta 2 niveles de temperatura (`immersion.powdered_snow_temperature_change`, por defecto -2).
  Everlasting Winter la genera con su opción `enablePowderSnow` (y `powderSnowChance`); no verifiqué el valor por defecto.
- **Botas:** las de cuero de vainilla dejan caminar sobre nieve en polvo y las prendas de cuero son inmunes al
  congelamiento de ese tipo, pero el código de TAN para `ICY` no consulta esa inmunidad. Lo que sí protege del frío de
  TAN es la ropa de lana de TAN (cada 2 piezas sube 1 nivel; cuatro piezas, 2), el encantamiento *Thermal Tuning*
  (lleva a `NEUTRAL`), el efecto de resistencia al hielo, y el calor (Blaze Burner con Hearthworks).

## Por qué Create 6.0.10 y no 6.0.9
Comparadas las dos clase por clase. La API cinética (`KineticBlockEntity`) es idéntica, así que lo que se haga para
congelar máquinas vale para ambas, pero la 6.0.10 corrige dos cosas que importan cuando la velocidad cambia sola:
- `RotationPropagator.propagateNewSource` comparaba velocidades de punto flotante con igualdad exacta; ahora usa una
  tolerancia de 0.0001.
- La Mechanical Mixer ahora gestiona bien el caso de velocidad no nula pero insuficiente.
Además, Steam 'n' Rails 0.3.0-beta corrige un crash de arranque con Create 6.0.10.

Create declara incompatibles a **Radium** y **Palladium** (no los agregues). Son opcionales Sodium 0.6.9+ y Lithium 0.14.7+.

## Descartado
- **Frostiful**: es un sistema de temperatura propio, redundante con Tough As Nails. Elige uno.
- **Eternal Winter** (nombre parecido a Everlasting Winter): solo activa nieve en todos los biomas, no fuerza el clima.
- **Oculus / Rubidium / Embeddium**: son los ports de Forge. Con NeoForge se usa Sodium + Iris.
- **Frosty Leaves**: Everlasting Winter 1.2.0 ya trae hojas escarchadas (`frostedLeaves`).
- **ProtoManly's Weather** y **Reese's Sodium Options**: ver arriba.

## Zombis y esqueletos sin quemarse
Everlasting Winter 1.2.0 (`MobMixin`) evita que se quemen de día. No vi interruptor en su config. Es coherente con el
mundo (nieve, cielo cubierto) y endurece el Hardcore; se deja así.

## Cosas a probar al armar el pack
1. Sodium 0.8 con Iris 1.8.14-beta.1 y con Complementary: son versiones recientes y beta.
2. Que la nevada de Everlasting Winter cubra los biomas que quieres (su lista por defecto trae 40, incluidos desierto y jungla).
3. Que Tough As Nails marque `ICY` al aire libre y que un Blaze Burner con combustible lo suba.
4. Que Hearthworks arranque sin errores de mixin y que las máquinas de Create se congelen y se descongelen (checklist en el README).
5. Invernadero: un cultivo bajo techo de vidrio y Botany Pots dentro de una habitación calefaccionada.
