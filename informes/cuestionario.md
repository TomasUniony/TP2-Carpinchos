# Respuestas al cuestionario

Las respuestas están numeradas igual que en el enunciado. Los números de 25 × 40 salen de un plano generado por nuestro generador y de los archivos que produce el programa.

## 1. ¿Por qué la agenda es una cola de prioridad y no una lista ordenada?

La agenda siempre necesita una sola cosa: **el próximo evento que vence**. No hace falta tener todos los eventos ordenados, solo poder sacar el de menor paso.

| Estructura | Insertar un evento | Sacar el próximo |
|---|---|---|
| Lista ordenada por paso | O(n): hay que recorrer hasta encontrar el lugar | O(1): es el primero |
| Lista desordenada | O(1) | O(n): hay que buscar el mínimo |
| **Heap (cola de prioridad)** | **O(log n)**: entra al final y flota | **O(log n)**: la última hoja sube a la raíz y se hunde |

El apunte lo resume así: con prioridades que son valores arbitrarios (acá, un paso futuro), la lista ordenada cae a O(n) por cada inserción, y el heap da O(log n) para las dos operaciones. Además es un árbol completo guardado en un arreglo, con menos estructura y menos memoria que un árbol balanceado, que mantendría un orden total que no necesitamos.

En el juego se insertan eventos todo el tiempo (cada efecto temporal programa su vencimiento, cada trampa programa su rearmado) y se sacan al empezar cada paso. Con `PriorityQueue` ambas operaciones cuestan O(log n) sin importar cuántos eventos haya pendientes.

Para que los eventos del mismo paso se ejecuten en orden de inserción, `EventoProgramado` compara por `(paso, orden de inserción)`. El heap por sí solo no garantiza ese desempate, así que lo agregamos nosotros con un contador.

## 2. ¿Qué diferencia de costo hay entre buscar en el inventario si es lista y si es tabla hash? ¿Cuántas veces por paso se consulta?

- **Lista**: buscar un ítem recorre la lista comparando con `equals`, O(n) en el peor caso (n = tipos de ítem distintos).
- **Tabla hash** (`HashMap<Item, Integer>`, ítem → cantidad): O(1) en promedio. Calcula el `hashCode` del ítem, va a la celda y compara ahí. Solo degenera a O(n) con una función de hash pésima o con mala suerte extrema, porque entonces las claves colisionan todas en la misma celda.

Por paso, el inventario se consulta pocas veces: al pisar un cofre de ítem se agrega uno (un `merge`), y si el jugador abre el inventario o usa un ítem hay una búsqueda y un descuento de cantidad. En la práctica son 1 o 2 operaciones por paso. Además, `EfectosActivos` es otro `HashMap` (efecto → paso de vencimiento) y se consulta en cada movimiento: costo del terreno, si se puede pisar una pared, si se ocultan enemigos y si los monstruos duermen.

Con tan pocos tipos de ítem (menos de diez) la diferencia medida entre lista y hash sería ínfima. La elección se justifica por el contrato más que por la velocidad: con hash, `Item` y `Efecto` tienen que implementar bien `equals` y `hashCode` (dos efectos del mismo tipo son el mismo efecto), y eso lo cubre `EfectoTest`. También usamos tablas hash para los catálogos de tipos de cofre y de monstruo (nombre → fábrica), donde la búsqueda por clave es justo lo que se necesita.

## 3. ¿Por qué el ranking es un ABB y no un arreglo ordenado? ¿Qué pasa si los puntajes llegan en orden creciente, y cómo lo resuelve el AVL?

Un arreglo ordenado permite buscar rápido (O(log n)) pero **insertar cuesta O(n)**, porque hay que correr todos los elementos posteriores. Un ABB mantiene el orden mientras se inserta y el recorrido en orden entrega el top 10 sin volver a ordenar.

Si los puntajes llegan **en orden creciente**, cada nuevo valor es mayor que todos los anteriores y se cuelga a la derecha del último. El apunte lo ilustra con 10, 20, 30, 40, 50: el ABB queda como una lista disfrazada de altura n − 1, y cada operación vuelve a costar O(n), como el arreglo, pero con más memoria.

El **AVL** repara esto: después de cada inserción verifica el factor de equilibrio de cada nodo, que debe estar en {−1, 0, +1}. Si un nodo queda con ±2, aplica una rotación (simple, o doble si el peso está en el hijo del medio) y el árbol vuelve a estar balanceado. Así la altura se mantiene en O(log n) aunque los datos lleguen ordenados. Nuestro `Ranking` usa `ArbolAVL<EntradaDeRanking>`, que es la clase propia de la materia (la API de Java no tiene AVL).

## 4. Dijkstra en un plano de 25 × 40: ¿cuántos vértices y aristas tiene el grafo? ¿Cuál es el costo de un camino mínimo?

El plano tiene 25 × 40 = **1000 celdas**. El grafo (`GrafoDelPlano`) tiene como vértices solo las celdas **transitables** (las paredes no son vértices) y como aristas los movimientos entre vecinas ortogonales transitables, sin repetir.

- **Vértices**: entre el 30 % y el 60 % de las celdas, por la regla R7 del validador, o sea entre 300 y 600. En un plano real generado con semilla 1 en dificultad Fácil: **542 vértices**.
- **Aristas**: en ese mismo plano, **642**. El máximo teórico, si las 1000 celdas fueran transitables, sería 25 × 39 + 24 × 40 = 1935, pero un laberinto tiene pocas conexiones por celda, así que en la práctica son 1,2 aristas por vértice.
- **Peso de una arista**: el mayor de los costos de los dos terrenos extremos (piso 1, agua 3, lava 8), siguiendo la Figura 5 del enunciado. Una arista que entra o sale del agua cuesta 3, aunque el otro extremo sea piso.
- **Costo de un camino mínimo**: la **suma** de los pesos de sus aristas. En ese plano, de la entrada a la salida, el camino mínimo cuesta **40**. Si el camino fuera solo de piso, el costo sería igual al número de pasos; cada celda de agua o lava lo encarece, y Dijkstra rodea el agua y la lava cuando conviene (lo cubre `GrafoDelPlanoTest`).

Dijkstra con cola de prioridad cuesta O((V + E) log V). Para estos tamaños son unas pocas miles de operaciones por consulta.

## 5. El generador usa su pila y no la recursión de Java. ¿Qué profundidad alcanza la recursión en un plano de 25 × 40, y qué pasaría con la pila de la JVM? ¿Por qué el laberinto resultante es conexo, y por qué hay que abrir paredes después para que tenga bifurcaciones?

**Profundidad.** El backtracking avanza de a dos celdas (abre la celda intermedia y la de destino), así que solo visita las celdas de fila y columna impares: en 25 × 40 son 12 × 19 = **228 celdas**, y la profundidad máxima del camino es de ese orden (el enunciado cita hasta unos 500 niveles como cota). Si se escribiera recursivo, cada celda sería un marco más en la pila de llamadas.

**Qué pasaría con la JVM.** La pila de cada hilo tiene un tamaño **fijo** (del orden de uno o pocos MB, configurable solo desde afuera con `-Xss`). Con 228 a 500 niveles todavía alcanzaría, pero la profundidad crece con la cantidad de celdas: en un plano de 200 × 200 serían unos 10 000 niveles, y la JVM terminaría con `StackOverflowError`. En cambio, una pila propia (`ArrayDeque`) vive en el **heap**, crece hasta donde llegue la memoria disponible y no depende del tamaño de la pila de llamadas. Por eso el enunciado exige que la pila sea del grupo.

**Por qué es conexo.** Cada celda nueva se abre unida, por una celda intermedia, a una celda que ya estaba visitada, y el algoritmo termina recién cuando la pila se vacía, o sea cuando no queda ninguna celda alcanzable sin visitar. Entonces todas quedaron enganchadas a la primera: el resultado es un árbol que cubre todas las celdas, y por eso es conexo por construcción.

**Por qué hay que abrir paredes después.** Un árbol tiene exactamente un camino entre dos celdas cualesquiera: no hay ciclos ni caminos alternativos, y casi no hay cruces (R6 exige al menos un 10 % de celdas con tres o más vecinas). Además, con un solo camino posible el cazador y el héroe no tendrían elección. Al abrir después algunas paredes entre dos celdas de piso, cada una crea un ciclo y un camino alternativo, y las celdas que quedan junto a la apertura pasan a tener tres o más vecinas. Nuestro `GeneradorCarpincho` abre entre el 15 % y el 30 % de las paredes candidatas (límite que ajustamos para que el plano no supere el 60 % de celdas transitables de R7).

## 6. Un BMP de un plano de 25 × 40 con celdas de 16 píxeles: ¿cuántos bytes ocupa? ¿Y la película de una partida de 300 pasos? Compárenlo con PNG y expliquen la diferencia con lo visto entre WAV y MP3.

**Un cuadro.** Cada celda es de 16 × 16 píxeles, así que la imagen del plano mide 640 × 400 píxeles. El BMP es de 24 bits (3 bytes por píxel) y no está comprimido:

- Solo el plano: 640 × 400 × 3 = 768 000 bytes, más 54 de encabezado = **768 054 bytes** (unos 750 KiB).
- Nuestra `VistaBmp` agrega abajo una franja de dos celdas (32 píxeles) para la barra de energía, así que la imagen real es de 640 × 432 y pesa 640 × 432 × 3 + 54 = **829 494 bytes** (unos 810 KiB). Lo verificamos con el archivo `salida/paso-0001.bmp`.

**La película de 300 pasos.** 300 × 829 494 = **248 848 200 bytes**, unos 237 MiB (con solo el plano, 230 416 200 bytes, unos 220 MiB).

**Comparación con PNG.** PNG comprime **sin pérdida**. Como el cuadro tiene pocos colores planos (cada celda es un cuadrado de un solo color), se comprime muchísimo: calculamos con compresión zlib sobre el mismo cuadro real unos **5 KB** (alrededor de 4,7 KB), unas 175 veces menos. La película de 300 pasos serían unos 1,4 MB en vez de 237 MiB, y la imagen que se ve sería idéntica píxel por píxel.

**WAV, MP3 y la analogía.** BMP y WAV son formatos **sin comprimir**: guardan cada muestra (cada píxel, cada muestra de sonido) tal cual, por eso pesan tanto. El paralelo con PNG es la compresión **sin pérdida** (en audio, FLAC): reduce el tamaño aprovechando la redundancia y recupera exactamente los mismos datos. MP3 es otra cosa: comprime **con pérdida**, descarta lo que el oído casi no percibe y no se puede recuperar el original. En imágenes, el equivalente de MP3 es JPEG. Para un tablero de colores planos y bordes nítidos, JPEG sería mala idea, porque la pérdida mancha los bordes; por eso para esta película conviene PNG, y BMP sirve porque es trivial de escribir y no requiere ninguna librería.

## 7. El generador de otro grupo corrió en su juego. ¿Pasó el validador a la primera? Si no, ¿qué condición falló y por qué la interfaz no la pudo impedir?

Validamos con `ValidadorDePlano` los tres JSON de ejemplo de JAVALOVERS (Fácil, Medio, Difícil, semilla 1) y además corrimos su generador sobre 20 semillas por dificultad, con y sin salida: **todos los planos pasaron las once reglas**, y con una sola línea cambiada (`new GeneradorJAVALOVERS()` en `EjecutarJuego`) el juego corre con su generador. Además cumple los cuatro tests del Anexo B.7: determinismo, semillas distintas dan planos distintos y las cuatro entradas inválidas lanzan `IllegalArgumentException`.

La parte contraria es la autocrítica: **nuestro** generador (Carpinchos) no pasaba nuestro propio validador en Fácil. Con 25 × 40, 5 de cada 20 semillas daban entre 61 % y 62 % de celdas transitables, y la regla R7 permite hasta 60 %. La interfaz `String generar(String)` no lo podía impedir, porque el contrato solo fija el formato del texto: un generador puede devolver un JSON perfectamente bien formado que viole una regla de contenido (proporciones, conexidad, posición de la salida). Esas reglas se verifican con el validador y no con el tipo. Lo corregimos bajando el tope de bifurcaciones y lo cubre `GeneradorCarpinchoTest`. La falla estaba en el **generador**, y no en el validador ni en el contrato.

## 8. Si hicieron la ventana gráfica: ¿qué tuvieron que cambiar en el modelo? Si la respuesta no es *nada*, ¿qué estaba mal acoplado?

**Nada.** Hicimos `VistaGrafica` (sobre `JuegoVisual`) y `EntradaTeclado`, que implementan las mismas interfaces `VistaDeJuego` y `EntradaDeJuego` que `VistaPorConsola`, `VistaBmp` y `EntradaConsola`. `EjecutarJuego` es el único lugar donde se eligen: cambiar de vista es reemplazar dos líneas. Comprobamos que ninguna clase de `modelos`, `partida`, `estructuras`, `eventos` ni `ranking` importa `juego_visual`, `java.awt`, `javax.swing`, `ImageIO` ni Gson. El modelo no sabe cómo se dibuja ni cómo se guarda.
