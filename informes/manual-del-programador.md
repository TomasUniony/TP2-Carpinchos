# Manual del programador: La fuga de la mazmorra

## 1. Cómo armar el entorno

- **JDK 25**. El `build.gradle` fija el toolchain en Java 25.
- **IDE**: cualquiera que importe un proyecto Gradle (IntelliJ).
- Clonar el repositorio y trabajar desde la carpeta que contiene `gradlew`.

| Qué | Comando |
|---|---|
| Compilar y correr los tests | `./gradlew test` |
| Correr un solo test | `./gradlew test --tests "*GeneradorCarpinchoTest"` |
| Correr el juego | `./gradlew run` (clase principal `EjecutarJuego`) |

**Dependencias** (en `build.gradle`): Gson (JSON), JGraphT (grafos), JUnit 5 (tests).

**Trampas habituales:**
- Las rutas de archivos son **relativas al directorio de trabajo** (`partidas/partida.json`, `ranking.json`, `salida/`). Se crean donde se ejecute el programa; con `gradlew run` es la carpeta `app`.
- `GestorJson` busca `configuracion.json` primero en el directorio de trabajo y, si no está, en `src/main/java/.../configuracion/`.
- El código fuente está en UTF-8 (hay tildes en los textos).

## 2. Estructura del proyecto

Raíz de los fuentes: `app/src/main/java/ar/uba/fi/cb100/tps/tp2/`

| Paquete | Qué hay |
|---|---|
| `modelos` | `Heroe`, `Inventario`, `Posicion` |
| `modelos.mundo` | `Mazmorra`, `Plano`, `Celda`, `Terreno`, `Entidad` |
| `modelos.monstruos` | `Monstruo` (abstracta), cinco tipos, `CatalogoDeMonstruos` |
| `modelos.cofres` | `Cofre` (abstracta), cuatro clases de cofre, `CatalogoDeCofres` |
| `modelos.items` | `Item` (abstracta) y seis ítems |
| `modelos.efectos` | `Efecto` (abstracta), cinco efectos, `EfectosActivos` |
| `partida` | `Partida` (reglas), `BucleDeJuego` (ciclo de juego) |
| `eventos` | `Agenda` (cola de prioridad), `EventoProgramado` |
| `estructuras` | `ArbolAVL`, `GrafoDelPlano`, `Conexion` |
| `ranking` | `Ranking`, `Puntaje`, `EntradaDeRanking` |
| `generador` | `GeneradorDeLaberinto` (interfaz), `GeneradorCarpincho` |
| `javalovers` | `GeneradorJAVALOVERS`: el generador de otro grupo |
| raíz | `ValidadorDePlano`, `ValidarPlano`, `MenuDeInicio`, `EjecutarJuego`, `EjecutarModoDePrueba`, `GenerarSalida` |
| `lectura` | `Comando`, `Accion`, `Direccion`, `EntradaDeJuego` y sus implementaciones (`entrada`) |
| `ventana` | `VistaDeJuego` (interfaz) y sus implementaciones (`vista`): consola, BMP y gráfica |
| `persistencia` | `GestorJson`, `GestorPartida`, `GestorRanking` y los `records` guardables |

**Regla de oro:** el modelo no sabe cómo se dibuja ni cómo se guarda. Ninguna clase de `modelos`, `partida`, `estructuras`, `eventos` o `ranking` importa `juego_visual`, Swing, AWT, `ImageIO` ni Gson (se verifica con una búsqueda de imports).

## 3. Arquitectura

### Recorrido de una acción de punta a punta

El usuario aprieta una flecha:

1. `EntradaTeclado.leerComando()` convierte la tecla en un `Comando(MOVER, ARRIBA)`.
2. `BucleDeJuego.jugar()` ve la acción `MOVER` y llama a `Partida.mover(direccion)`.
3. `Partida` calcula la celda destino y consulta si se puede pisar (`Terreno`, más `EfectosActivos.permitePisar`). Si no se puede, no cuenta como paso.
4. Se descuenta la energía según `EfectosActivos.costoDe(terreno)`.
5. Se resuelve lo que hay en la celda: un cofre se abre (`Cofre.abrir`), una escalera o pasillo cambia de plano (`Mazmorra.obtenerPlanoDestino`), la salida gana la partida.
6. Se avanza el paso y se ejecutan los eventos vencidos (`Agenda.ejecutarHasta`).
7. Se mueven los monstruos del plano (`Monstruo.mover`); los que alcanzan al héroe aplican `alAlcanzarAlHeroe`.
8. `BucleDeJuego` redibuja con `VistaDeJuego.imprimirTablero` y muestra los mensajes de `Partida.getMensajes()`.

### Las dos jerarquías con polimorfismo

- **`Monstruo`** (abstracta): cada tipo redefine `decidirMovimiento(Plano, Posicion)` y `alAlcanzarAlHeroe(Heroe, Agenda)`.
- **`Cofre`** (abstracta): cada tipo redefine `abrir(Heroe, Agenda)`.

## 4. Las interfaces y sus contratos

| Interfaz | Qué tiene que cumplir quien la implemente |
|---|---|
| `GeneradorDeLaberinto` | `String generar(String json)`: recibe el JSON de entrada del Anexo B.2 y devuelve el de B.3. **Determinista** (misma entrada, mismo plano). Lanza `IllegalArgumentException` si falta un campo, si filas o columnas son menores a 5, si cofres o monstruos son negativos o no caben. No depende de ninguna otra clase del proyecto |
| `VistaDeJuego` | Solo dibuja o imprime. No modifica el modelo ni lee de la entrada |
| `EntradaDeJuego` | Convierte lo que haga el usuario en `Comando` y lee nombre y semilla |
| `Monstruo`, `Cofre`, `Item`, `Efecto` | Ver las recetas |

El contrato de contenido del generador no lo hace cumplir la interfaz, sino `ValidadorDePlano` (once reglas, R1 a R11). El juego valida todo plano antes de usarlo, propio o ajeno.

## 5. Recetas

### Agregar un tipo de monstruo

1. Crear la clase en `modelos.monstruos` extendiendo `Monstruo`, con constructor `(Posicion, Random)` o `(Posicion)`. Redefinir `decidirMovimiento` y `alAlcanzarAlHeroe`, y `getNombre()`.
2. Registrarla en el constructor de `CatalogoDeMonstruos` con `this.catalogo.put("ID", (pos, azar) -> new MiMonstruo(pos, azar))`.
3. Agregar un test del comportamiento (ver `ErranteTest` y `CazadorTest`).

El catálogo ordena los ids antes de sortear, así que agregar un tipo **cambia** qué monstruo sale con cada semilla.

### Agregar un cofre

1. Si da un objeto: crear la clase `Item` en `modelos.items` con `usar(Heroe, Agenda)`, y registrarla en `CatalogoDeCofres` como `new CofreDeItem(new MiItem())`.
2. Si da un efecto temporal: crear el `Efecto` y registrarlo como `new CofreDeEfecto(new MiEfecto(), duracion)`.
3. Si es un cofre nuevo de otro tipo: extender `Cofre` y redefinir `abrir` y `getNombre`.
4. Agregar el test (dos efectos del mismo tipo deben ser iguales y con el mismo `hashCode`: ver `EfectoTest`).

### Agregar un efecto

Extender `Efecto` con un id único. Redefinir solo lo que modifica: `costoDe(Terreno, int)`, `permitePisar(Terreno)`, `ocultaEnemigos()` o `monstruosDuermen()`, además de `getNombre()` y `descripcion()`. `EfectosActivos` combina todos los activos sin que haya que tocarlo.

### Cambiar el costo del agua o la lava

Cambiar el tercer argumento de `Terreno.AGUA` o `Terreno.LAVA`. El grafo del plano y las reglas de energía lo toman de ahí.

### Agregar una dificultad

1. Agregar un valor al enum `Dificultad` (tableros, pisos, filas, columnas, cofres, monstruos).
2. Agregar la opción al menú en `MenuDeInicio` y a `VistaPorConsola`/`VistaGrafica`.
3. Probar con `GeneradorCarpinchoTest` que el plano es válido con esos tamaños.

### Cambiar de generador de laberintos

En `EjecutarJuego`, reemplazar `new GeneradorJAVALOVERS()` por el generador que corresponda. No hay que tocar nada más.

### Cambiar de vista

En `EjecutarJuego`, reemplazar `VistaGrafica` y `EntradaTeclado` por `VistaPorConsola` y `EntradaConsola` (ya están como comentario). El modelo no cambia.

## 6. Formatos de archivo

### `configuracion.json`

```json
{ "version": 1, "dificultad": "DIFICIL", "filas": 15, "columnas": 20,
  "semilla": 1, "cofres": 2, "monstruos": 2, "conSalida": false }
```

Es el formato de entrada del generador (Anexo B.2). El menú reescribe `dificultad` y `semilla` cuando se cambian.

### Salida del generador (Anexo B.3)

Un objeto con `version`, `generador` (nombre del grupo), `parametros` (copia de la entrada), `entrada` y `salida` (`{fila, columna}` de 1 a n, o `null` si no hay salida) y `plano` (una cadena por fila). Símbolos: `#` pared, `.` piso, `~` agua, `^` lava, `C` cofre, `M` monstruo, `E` entrada, `S` salida.

### `partidas/partida.json`

Lo escribe `GestorPartida` a partir de los `records` de `persistencia.records` (`PartidaGuardada`, `PlanoGuardado`, `HeroeGuardado`, `ConexionGuardada`): planos, plano actual, héroe, inventario, efectos activos, monstruos y agenda.

### `ranking.json`

Lista de entradas con nombre, puntaje, dificultad y fecha. Se carga al iniciar en el `ArbolAVL`.

## 7. Decisiones y trampas

- **Posiciones**: en el modelo las filas y columnas van de 0 a n − 1. En el JSON del generador (`entrada`, `salida`) van de **1 a n**. El validador y el generador convierten.
- **`java.util` en el modelo**: el enunciado V2 manda usar primero la API de Java: usamos `PriorityQueue` en la agenda, `HashMap` en inventario, efectos y catálogos, y `ArrayDeque` como pila y cola. La única estructura propia es `ArbolAVL`, porque la API no la tiene.
- **Pila propia en el generador**: es un `ArrayDeque` y no recursión, para no depender del tamaño de la pila de la JVM.
- **Reproducibilidad**: `Mazmorra` reparte semillas con un único `Random` inicializado con la semilla de la configuración. Los catálogos ordenan los ids antes de sortear, porque el orden de iteración de un `HashMap` no está garantizado.
- **Conexiones**: las escaleras y pasillos los coloca `Mazmorra` después de generar, no el generador. El pasillo va de borde a borde entre tableros distintos; la escalera usa la misma posición en los dos pisos.
- **R7 y las bifurcaciones**: `GeneradorCarpincho` abre entre el 15 % y el 30 % de las paredes candidatas. Con un tope mayor (50 %) algunos planos de 25 × 40 superaban el 60 % de celdas transitables y el validador los rechazaba.
- **Peso de las aristas del grafo**: el mayor de los costos de los dos terrenos (Figura 5 del enunciado), no el del destino.

## 8. Cómo probar

- Tests en `app/src/test/java/...`, con JUnit 5. Un test por comportamiento, con un nombre que lo describe (`rechazaPosicionInicialNula`).
- Los tests del modelo no usan la vista ni la entrada.
- `ValidadorDePlanoTest`: un plano hecho a mano por cada regla (R1 a R11), que viola esa regla y solo esa.
- `GeneradorCarpinchoTest`: determinismo, semillas distintas, válido en las tres dificultades con 20 semillas, entradas inválidas.
- Un test nuevo debería fallar antes del cambio que prueba, pasar después y no depender del orden de ejecución.
- Los tests que usan `Mazmorra(generador, configuracion)` escriben archivos en `salida/` por efecto del `GestorJson`.

## 9. Pendientes y bugs conocidos

- `VistaBmp` tiene una carpeta por defecto escrita con una ruta absoluta de la computadora de un integrante (`CARPETA_POR_DEFECTO`), que no existe en otras máquinas. Hay que cambiarla por una ruta relativa (`salida`).
- `ValidarPlano.java` tiene un error de tipeo: `CARPINCHO_SALIDA_DIFICIL` termina en `.Sjson` y el archivo es `.json`. Siempre informa «NO SE PUDO LEER» para ese caso.
- Los tres JSON de ejemplo de la carpeta `carpincho/` no coinciden con lo que genera hoy el generador (y el de Fácil es de 15 × 20, no de 25 × 40). Hay que regenerarlos con semilla 1 antes del intercambio.
- `CatalogoDeMonstruos.crearPorNombre` crea un monstruo de cada tipo hasta encontrar el nombre, y le pasa el mismo `Random` a todos, lo que consume números del azar y puede alterar la reproducibilidad de las partidas.
- Faltan tests de las clases `Heroe`, `Partida`, `BucleDeJuego`, los cofres, los ítems, `GestorPartida`, `GestorJson` y `VistaBmp`.
- Solo existe una partida guardada: guardar reemplaza la anterior.
