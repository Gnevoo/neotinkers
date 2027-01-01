# Pruebas dentro del juego

Lo que se ve o se oye no lo comprueban los tests automáticos. Esta lista se repasa a mano antes de publicar una versión.

**Preparación:** `./gradlew runClient`, un mundo creativo nuevo con trucos y, para las partes de herramientas,
cambiar a supervivencia con `/gamemode survival`. Apunta la fecha y el resultado en la tabla del final.

**Atajo:** `./gradlew runVisualTour` abre el juego, coloca todos los bloques, dibuja todos los objetos, abre cada pantalla y
libro, y se cierra solo. Deja las capturas en `build/run/visualTour/screenshots`. Los modelos que faltan salen en el
registro como `VISUAL TOUR: missing…`. Con `-Precipe_viewer=jei` o `-Precipe_viewer=emi` también abre nuestras categorías de
recetas. Mira las capturas antes de empezar: lo que ya se vea bien ahí no hace falta repetirlo.

Cada prueba dice qué hacer y qué debe pasar. Si pasa otra cosa, copia `run/logs/latest.log` y abre una incidencia.

## 1. Arranque

| Pasos | Resultado esperado |
|---|---|
| Abre el juego y entra en un mundo | Sin pantallas de error. En el registro no aparece `Missing model`, `Missing texture` ni `Mixin apply failed` |
| Abre el inventario creativo y recorre las pestañas de Tinkers | Todas tienen icono y nombre traducido. Ningún objeto se ve como un cubo negro y morado |
| Escribe `/reload` | Vuelve en unos segundos y el registro no añade errores de `tconstruct` ni de `mantle` |

## 2. Libros

| Pasos | Resultado esperado |
|---|---|
| Abre *Materiales y tú* y pasa todas las secciones | Textos, dibujos y recetas completos; los enlaces llevan a su página |
| Busca un material y abre su página | Se ven sus estadísticas, los rasgos y las herramientas hechas con él |

## 3. Mesas de trabajo

| Pasos | Resultado esperado |
|---|---|
| Coloca juntas la estación de fabricación, el constructor de piezas, la estación de herramientas y un cofre de piezas | Al abrir una salen pestañas para las demás, y cambiar de pestaña no cierra la pantalla ni mueve el ratón |
| Pon objetos en la estación de fabricación y sal | Los objetos se quedan dentro y se ven encima de la mesa |
| Abre la estación junto a un cofre | El inventario del cofre aparece al lado y se puede usar |
| En el constructor de piezas, pon un patrón y madera, y elige una pieza | El texto de la derecha cabe en su panel; el coste baja al sacar la pieza |
| En la estación de herramientas, monta un pico | Los huecos cambian de sitio según la herramienta elegida. El pico tiene los colores de sus materiales |
| Renombra la herramienta y añádele redstone | El nombre se guarda y aparece el modificador Prisa |

## 4. Herramientas

| Pasos | Resultado esperado |
|---|---|
| Pica piedra con el pico montado | La grieta avanza, la herramienta no se «reequipa» en la mano con cada bloque y baja la durabilidad |
| Pica con un mazo | Se marcan y se rompen los nueve bloques, y la grieta se ve en todos |
| Usa la herramienta hasta que se rompa | Suena, se queda en la mano con el dibujo roto y deja de minar |
| Repárala en la estación | Vuelve el dibujo normal |
| Clic derecho a un tronco con el hacha de mano | Se descorteza, con sonido |
| Clic derecho al cobre oxidado y al encerado | Se raspa, con sonido y partículas |
| Clic derecho a tierra con el azadón | Se ara |
| Ataca con la espada, el sable y la guadaña | Animación de barrido propia y daño en área donde toca |
| Bloquea con un escudo de viajero o de placas | El escudo sube, para el golpe y suena |
| Tensa y dispara un arco largo y una ballesta | El arco se tensa por fases. La ballesta cargada se ve cargada, también con cohetes |
| Lanza la caña y un shuriken | El sedal sale de la punta. El shuriken gira y se clava |
| Mira la herramienta en primera persona, tercera persona, en el suelo y en un marco | Tamaño y posición correctos en todos |

## 5. Armaduras

| Pasos | Resultado esperado |
|---|---|
| Ponte las armaduras de viajero, de placas y de slime | Se ven en el cuerpo con sus colores y en el inventario |
| Tiñe la armadura de viajero | Cambia el color en el icono y en el cuerpo |
| Ponle un adorno de herrería a la de placas | Se ve el adorno |
| Ponte un cráneo de slime de cada material | Se ve la cabeza dentro del slime |
| Ponte las alas de slime, salta y planea | Se vuela como con unos élitros |
| Ponte las botas de slime y cae desde alto | Rebotas y no hay daño |
| Añade doble salto y púlsalo en el aire | Un salto más con partículas |

## 6. Fundición

| Pasos | Resultado esperado |
|---|---|
| Monta una caldera con su calentador y carbón | Al abrirla se ve el fuego y sube la barra de cada objeto |
| Construye una fundición de 3x3x3 con controlador, desagüe y tanque de lava | El controlador se enciende. Si falta un bloque, dice cuál es y dónde |
| Echa hierro | Se ven los lingotes dentro y después el fluido, con su altura |
| Echa metales que formen aleación | Se mezclan, y los fluidos se ven por capas |
| En la pantalla, haz clic en un fluido | Ese fluido pasa al fondo |
| Pon un grifo sobre una mesa con molde y sobre una pila | El chorro llega al bloque, se enfría y sale el objeto |
| Pon un canal entre el grifo y la mesa | El fluido corre por el canal en la dirección correcta |
| Llena un tanque y rómpelo | El objeto conserva el fluido y se ve dentro, también en la mano |
| Entra en la fundición encendida | Recibes daño |
| Repite lo básico con la de piedra chamuscada (foundry) | Separa subproductos en vez de alear |
| Coloca un cubo de cada fluido en el suelo | Textura animada, color y niebla propia al meter la cabeza. El icor flota hacia arriba |

## 7. Mundo

| Pasos | Resultado esperado |
|---|---|
| `/locate structure tconstruct:earth_slime_island` y las demás islas | Existen y se ven completas |
| Mira hierba, hojas, lianas y árboles de slime | Colores correctos según el sitio |
| Planta un retoño de cada tipo y usa harina de hueso | Crece el árbol |
| Empuja con un pistón slime celeste, del End e icor junto a otros bloques | El celeste arrastra cualquier bloque, el del End solo otros iguales y el icor cualquiera menos otro icor |
| Pon cristal tintado claro sobre un faro | El haz toma el color del cristal |
| Salta en cada bloque de slime | Rebote en los de slime |
| Haz aparecer los slimes propios y ataca | Aspecto, sonido y botín propios |

## 8. Otros

| Pasos | Resultado esperado |
|---|---|
| Cuelga marcos elegantes y pon soportes de armadura | Se ven, giran y con clic central das el tuyo |
| Lleva a un animal con la mochila (piggyback) | Va encima de ti y baja al agacharte |
| Abre JEI y EMI en una receta de fundido, colada, aleación y modificadores | Cada categoría se ve entera y sin recetas vacías |
| Cambia una opción en `config/tconstruct` y reinicia | Se respeta |

## 9. Servidor dedicado

| Pasos | Resultado esperado |
|---|---|
| Entra en un servidor con el mod desde un cliente con el mod | Entra sin errores y todo lo anterior funciona |
| Muere y vuelve a entrar con herramientas montadas | Nada se pierde ni cambia |

## Resultados

| Fecha | Versión | Secciones pasadas | Fallos |
|---|---|---|---|
| 2027-01-01 | 0.2.1, Minecraft 1.21.1 | Todas, con dos jugadores a la vez en un servidor dedicado y junto a otros mods populares | La caña no lanzaba el anzuelo; las hachas no dejaban en espera los escudos; la kama hacía saltar los cables trampa; las espadas no cortaban el bambú de un golpe; Sedoso no hacía nada; no se veían el minimapa, el marco, las mangas ni la correa de escudo; el fragmento de prismarina no servía para Hidráulico; la mesa de modificadores daba otro encantamiento; el cristal claro no servía en las recetas que piden cristal; JEI mostraba los controladores como combustible. Arreglados y repetidos |
