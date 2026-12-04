# Hearthworks

Puente entre **Create** y **Tough As Nails** (TAN) para un survival de invierno eterno.
NeoForge 1.21.1 · Create 6.0.x · Tough As Nails 10.1.x

## Qué hace

1. **El calor de Create calienta de verdad.**
   Create no tiene integración con TAN, y el Blaze Burner no está en el tag `heating_blocks` de TAN.
   Hearthworks lee el registro `BoilerHeater` de Create (el mismo que usan las calderas), así que funciona con el
   Blaze Burner y con cualquier addon que registre su propio calentador.
   - Quemador con combustible (calor 1): sube 1 nivel de temperatura.
   - Quemador superhelado (calor 2): sube 2 niveles, igual que el termorregulador de TAN.
   - El calor no atraviesa paredes: usa el mismo relleno de aire conectado que usa TAN para la fogata.
   - Lo que TAN ya cuenta (fogata, lava, magma...) no se suma dos veces.

2. **El invierno se nota en TAN, venga la nieve de donde venga.**
   TAN decide el nivel de cada bioma primero por sus propios tags (neutral, cálido, caliente...) y solo después por la
   temperatura climática, y cuando nieva resta 1 nivel. Everlasting Winter baja la temperatura climática de sus
   biomas a -1.0, pero 39 de sus 40 biomas por defecto están fijados por tags de TAN, así que TAN ignora ese cambio
   (verificado leyendo el jar). Solo queda el -1 por nevada: llanura y bosque quedan en `COLD`, el desierto en `WARM`
   y la jungla en `NEUTRAL`. Hearthworks pone un tope por su cuenta:
   mientras haya invierno, las posiciones abiertas al cielo no pasan del nivel configurado (por defecto `ICY`).
   Bajo techo rigen las reglas normales de TAN, así que techar importa.

3. **Las máquinas de Create se congelan (0.2.0).**
   Toda máquina cinética de Create abierta al cielo durante el invierno acumula escarcha, del 0 % al 100 %.
   - **Qué la frena:** un techo (cualquier bloque que tape el cielo) detiene el avance. Calor de Create (un Blaze
     Burner con combustible a menos de 3 bloques) o un **Guardahielo** (*Frost Ward*, a menos de 5 bloques) la derrite
     rápido. Bajo techo y sin calor se derrite lento.
   - **Qué le hace a cada máquina:** una **fuente** de fuerza (rueda hidráulica, molino, motor, motor de vapor...)
     pierde capacidad de estrés en proporción a la escarcha: al 100 % está congelada y no da nada. Un **consumidor**
     (prensa, mezcladora, taladro...) necesita más estrés (hasta 3×), lo que sobrecarga la red. Ejes y engranajes no
     piden estrés, así que la escarcha no los afecta.
   - **Por qué este diseño y no solo uno de los dos:** en un invierno de verdad lo que se bloquea es lo que queda
     a la intemperie (la nieve y el hielo se acumulan arriba, lo que está al aire libre se endurece), y el frío
     también agarrotaría lo que ya está en movimiento. Congelar solo las fuentes dejaría a los consumidores
     expuestos sin ningún riesgo; sobrecargar solo la red haría que una rueda congelada siga entregando como si
     nada. Con los dos efectos la presión es gradual y legible: la red pierde empuje de a poco y los lentes de
     ingeniero lo muestran.
   - **Aviso en los lentes (goggles):** con las Engineer's Goggles puestas, mirar la máquina muestra `Escarcha: N %`
     y, a partir del 75 %, `¡A punto de congelarse!` con la pista de qué hacer; al 100 %, `Congelada`. Pensado para
     que el espectador de la serie entienda qué pasa. Se ven además copos de nieve sobre las máquinas desde el 50 %.
   - **Guardahielo:** receta de 4 lingotes de cobre, 4 polvos de blaze y 1 carcasa de cobre de Create. Emite luz 7.
     Desde 0.3.0 tiene textura animada (núcleo que pulsa, brillo que recorre el borde) y suelta copos y chispas.
     Desde 0.4.0 además **muestra que trabaja**: una onda de polvo helado barre el suelo hasta el radio de
     protección (lenta en reposo, más rápida y con un campanilleo suave cuando está derritiendo algo); hacia cada
     máquina con escarcha dentro del radio viajan chispas cálidas desde el bloque, y la máquina suelta gotas de
     deshielo y un poco de vapor, más cuanta más escarcha le queda. Es solo visual y se apaga con `visual_overlay=false`.
   - **Capa de escarcha visible (0.3.0):** las máquinas con escarcha se cubren de una capa de hielo translúcida que
     sigue su forma, más gruesa y opaca a medida que se congelan. Se dibuja desde el evento de render del mundo, así
     que funciona igual con o sin Flywheel. Config: `visual_overlay` (true/false) y `overlay_range` (8–128 bloques).
     Solo las máquinas cinéticas tienen escarcha (no las carcasas ni el Blaze Burner).

## Compilar

Necesitas Java 21.

```
./gradlew build
```

El jar queda en `build/libs/hearthworks-0.4.0.jar`. Create y TAN se bajan del Maven de Modrinth como `compileOnly`
(solo se usan sus APIs). El workflow de `.github/workflows/build.yml` hace lo mismo si lo subes a GitHub.

Para probarlo, copia el jar a la carpeta `mods` de una instancia que ya tenga Create y TAN. Create 6.0.10 trae
Flywheel, Ponder y Registrate incluidos dentro de su jar, así que no hay que instalarlos aparte.
El mod va en cliente **y** servidor (hay un bloque nuevo y mixins).

## Configuración

`config/hearthworks-common.toml` (se crea al primer arranque). Valores por defecto:

| Clave | Por defecto | Qué hace |
| --- | --- | --- |
| `winter.enabled` | `true` | Activa el tope de temperatura al aire libre |
| `winter.mode` | `SNOWING` | `SNOWING` solo mientras nieva; `ALWAYS` siempre en el Overworld |
| `winter.outdoor_level` | `ICY` | Nivel más cálido que puede alcanzar quien está expuesto (`ICY` o `COLD`) |
| `create_heat.enabled` | `true` | Activa el calor de Create |
| `create_heat.lit_heat_threshold` | `1` | Calor mínimo para el bono normal |
| `create_heat.lit_heat_bonus` | `1` | Niveles que suma ese bono |
| `create_heat.strong_heat_threshold` | `2` | Calor mínimo para el bono fuerte |
| `create_heat.strong_heat_bonus` | `2` | Niveles que suma ese bono |
| `freeze.enabled` | `true` | Activa la escarcha en máquinas |
| `freeze.require_cold_biome` | `true` | Solo se congela en biomas donde puede nevar |
| `freeze.seconds_to_freeze` | `240` | Segundos de 0 % a 100 % al aire libre sin protección |
| `freeze.seconds_to_melt` | `20` | Segundos de 100 % a 0 % con calor o Guardahielo |
| `freeze.seconds_to_thaw_sheltered` | `150` | Segundos de 100 % a 0 % bajo techo sin calor |
| `freeze.drag_at_full_frost` | `3.0` | Multiplicador de estrés de un consumidor al 100 % |
| `freeze.warning_threshold` | `0.75` | Fracción desde la que los lentes avisan |
| `freeze.heat_radius` | `3` | Alcance (bloques) del calor de Create que protege |
| `freeze.heat_threshold` | `1` | Calor mínimo de Create que protege |
| `freeze.ward_radius` | `5` | Alcance (bloques) del Guardahielo |
| `freeze.particles` | `true` | Copos de nieve en máquinas casi congeladas |

Calor de Create: 0 = pasivo (quemador sin combustible), 1 = con combustible, 2 = superhelado.
En el modpack usa `winter.mode = "ALWAYS"`; hay un archivo listo en `modpack/config/`.

## Cómo está hecho el congelamiento

Dos mixins sobre Create 6.0.10, con los descriptores comprobados con `javap` contra el jar real:

- `KineticBlockEntity`: `tick()` (una vez por segundo, repartido por posición), `write`/`read` (guardado y
  sincronización con el cliente) y `addToGoggleTooltip` (el aviso).
- `KineticNetwork`: `getActualCapacityOf` y `getActualStressOf`, los dos únicos lugares donde Create suma la
  capacidad de las fuentes y el estrés de los consumidores. Ningún otro código de Create los llama.

Cuando la escarcha cambia un escalón (5 %), Hearthworks llama a `KineticNetwork.updateNetwork()` para que Create
recalcule la red y marque la sobrecarga como lo haría normalmente.

## Estado y qué falta probar

- Se escribió contra el código fuente real de TAN 10.1.0.13 (rama 1.21.1) y de Create (`mc1.21.1/dev`), y los
  puntos de enganche de los mixins se comprobaron contra el jar de Create 6.0.10.
- **No se pudo compilar contra NeoForge ni correr en el juego**: el entorno donde se escribió bloquea los
  repositorios de Maven. Solo se comprobó que el código compila contra stubs con las firmas reales. Hay que hacer
  `./gradlew build` de verdad y probarlo en el juego. Los mixins y el registro del bloque son lo más probable
  que dé algún error en el primer arranque.
- Everlasting Winter se inspeccionó con `javap` en tres jars: 1.1.0 y 1.2.0 para 1.21.1, y 1.1.0 para 26.3. Lo que
  importa para TAN es igual en los tres: un biome modifier que fija la temperatura climática de los biomas de su lista
  en -1.0 y un mixin que hace que `Level.isRaining()` devuelva siempre `true` (TAN usa justo ese método). Con eso el
  modo `SNOWING` de Hearthworks funciona, y `ALWAYS` lo cubre aunque se corte. La 1.2.0 quita el mixin de lluvia por
  posición y añade que los mobs no se quemen al sol y que los golems de nieve no se derritan mientras nieva, además de
  hojas escarchadas (`frostedLeaves`), nada de lo cual toca a TAN.
- Cosas a comprobar en el juego:
  1. En el log aparece `Hearthworks: registered winter and Create heat temperature modifiers` y el juego arranca
     sin errores de mixin.
  2. Al aire libre con nieve, la barra de TAN marca `ICY` aunque el bioma sea cálido.
  3. En una habitación techada con un Blaze Burner con combustible, la temperatura sube un nivel; con uno superhelado, dos.
  4. Un Blaze Burner vacío no calienta.
  5. Una rueda hidráulica o un molino sin techo llegan a `¡A punto de congelarse!` en unos 3 minutos y a `Congelada`
     en 4 (con la config por defecto), y la red muestra sobrecarga.
  6. Techarla detiene el avance; un Blaze Burner con combustible al lado, o un Guardahielo, la derrite en ~20 s.
  7. Una prensa sin techo hace que la red se sobrecargue al acumular escarcha aunque la fuente esté bien.
  8. La escarcha se conserva al salir y volver a entrar al mundo, y los lentes la muestran en un servidor dedicado.
  9. Rendimiento: el relleno de aire de TAN corre una vez más por cada chequeo de temperatura de cada jugador, y
     cada máquina expuesta escanea un cubo de hasta 11×11×11 bloques una vez por segundo.
