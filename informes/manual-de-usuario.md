# Manual de usuario: La fuga de la mazmorra

## 1. Qué es el programa

«La fuga de la mazmorra» es un juego de laberintos por turnos. Controlás a un héroe que empieza con 100 de energía y tiene que llegar a la **salida** de la mazmorra antes de quedarse sin energía. En el camino abre cofres que le dan puntos, objetos y efectos, esquiva o sufre ataques de monstruos, y sube o baja de piso por escaleras y pasillos. Al terminar, tu puntaje entra en un ranking con las diez mejores partidas.

## 2. Requisitos e instalación

1. Tener instalado **Java 25**.
2. Abrir una terminal en la carpeta del proyecto (la que contiene el archivo `gradlew`).
3. Escribir el comando que corresponde a tu sistema y apretar Enter:

```
./gradlew run
```

En Windows se escribe `gradlew.bat run`. La primera vez Gradle descarga lo que necesita y puede tardar unos minutos. Se abre una ventana titulada «La fuga de la mazmorra».

## 3. Las pantallas

El juego se maneja con el **teclado**. Las opciones de cada menú muestran en pantalla la tecla que las activa.

### 3.1 Retomar partida guardada

Si hay una partida guardada, al iniciar el juego pregunta si querés **retomarla**. Con la primera opción continuás donde dejaste; con cualquier otra empezás una partida nueva.

### 3.2 Menú principal

Ofrece cinco opciones:

| Opción | Qué hace |
|---|---|
| Jugar | Crea la mazmorra con la dificultad y la semilla elegidas y empieza la partida |
| Dificultades | Abre el menú para elegir Fácil, Medio o Difícil |
| Semilla | Abre el menú para elegir la semilla |
| Ranking | Muestra las diez mejores partidas |
| Salir | Cierra el programa |

### 3.3 Menú de dificultades

| Dificultad | Cómo es la mazmorra |
|---|---|
| **Fácil** | Un solo plano grande (25 × 40), con 12 cofres y 4 monstruos |
| **Medio** | Un tablero de 3 pisos unidos por escaleras (15 × 20 cada uno), con 6 cofres y 6 monstruos |
| **Difícil** | 3 tableros de 3 pisos, unidos por escaleras entre pisos y por pasillos entre tableros (9 planos), con 3 cofres y 10 monstruos |

La opción «Volver» regresa al menú principal sin cambiar nada. La dificultad actual se indica arriba del menú.

### 3.4 Menú de semilla

La **semilla** es un número que decide cómo se genera la mazmorra: con la misma semilla y la misma dificultad, el mundo es exactamente el mismo, así que sirve para jugar todos el mismo nivel o para repetir una partida.

- **Cambiar semilla**: te pide que escribas un número. Si lo que escribís no es un número, aparece «Semilla inválida.» y se conserva la anterior.
- **Conservar semilla**: deja la semilla actual.
- **Quitar semilla**: cada partida será distinta.

### 3.5 El tablero

Durante la partida se ve el plano actual con el héroe, las celdas de cada tipo, los monstruos y la barra de energía. Debajo aparecen los mensajes de lo que pasó en tu último paso (por ejemplo, un cofre que abriste o un monstruo que te atacó), los efectos activos y los controles disponibles.

| Elemento del tablero | Significado |
|---|---|
| Pared | No se puede pisar |
| Piso | Terreno común: cuesta 1 de energía |
| Agua | Cuesta 3 de energía |
| Lava | Cuesta 8 de energía |
| Cofre | Se abre al pisarlo |
| Escalera | Te lleva al piso de arriba o de abajo, a la misma posición |
| Pasillo | Te lleva a otro tablero (solo en Difícil) |
| Salida | Si la pisás, ganás |
| Monstruo | Se mueve después de cada paso que das |

### 3.6 Controles

| Tecla | Acción |
|---|---|
| Flechas | Mover al héroe una celda (arriba, abajo, izquierda, derecha) |
| **I** | Abrir el inventario |
| **1** a **9** | Usar el objeto de esa posición del inventario |
| **G** | Guardar la partida |
| **Q** | Salir de la partida |

Cada movimiento, cada uso de un objeto y cada acción válida cuenta como **un paso**. Después de cada paso se mueven los monstruos. Moverse contra una pared no es una acción válida y no cuenta como paso. Los movimientos no se deshacen.

### 3.7 Pantalla final y ranking

La partida termina de dos maneras:

- **Ganás** si pisás la salida: «¡Lograste escapar de la mazmorra!».
- **Perdés** si tu energía llega a 0: «¡Has perdido! Te quedaste sin energía.».

Al terminar el juego te pide tu **nombre** y guarda el resultado en el ranking.

**Puntaje** = cofres abiertos × 100 + energía restante × 2 − pasos.

El ranking muestra la posición, el jugador, el puntaje, la dificultad y la fecha de las diez mejores partidas.

## 4. Tareas frecuentes

### Empezar una partida nueva

1. Iniciá el programa. Si pregunta si querés retomar una partida guardada, elegí empezar una nueva.
2. En el menú principal elegí **Dificultades** y la que quieras.
3. Si querés, elegí **Semilla** para fijar el mundo.
4. Elegí **Jugar**.

### Guardar y retomar una partida

1. Durante la partida apretá **G**. Aparece el mensaje «Partida guardada.» y seguís jugando.
2. Para retomarla, cerrá el juego, volvé a iniciarlo y, cuando pregunte si querés retomar la partida guardada, elegí la primera opción.

Solo hay **una** partida guardada: guardar de nuevo reemplaza la anterior. Se guarda todo: los planos, dónde estás, tu energía, el inventario, los efectos activos, los monstruos y los eventos pendientes.

### Usar un objeto

1. Apretá **I** para ver el inventario, que lista cada objeto con su cantidad.
2. Apretá el número del objeto que querés usar. Si el número no corresponde a ningún objeto, aparece «Numero invalido.».

### Ver el ranking

En el menú principal elegí **Ranking**.

## 5. Qué hay en la mazmorra

### Cofres

Al pisar un cofre se abre, te da lo que contiene, suma **100 puntos** y desaparece. Hay diez tipos:

| Cofre | Qué pasa |
|---|---|
| Cofre de puntos | Está vacío: solo suma los 100 puntos |
| Zapatos de agua | Va al inventario. Al usarlos, el agua cuesta como piso durante 20 pasos |
| Zapatos de lava | Va al inventario. Al usarlos, la lava cuesta como piso durante 20 pasos |
| Alas | Van al inventario. Al usarlas, el agua y la lava cuestan como piso durante 10 pasos |
| Capa de intangibilidad | Va al inventario. Al usarla, atravesás paredes durante 10 pasos |
| Pluma de fénix | Va al inventario. Si tu energía llega a 0, te revive con 50 de energía |
| Poción de energía | Va al inventario. Al usarla, ganás 25 de energía |
| Enemigos ocultos | Actúa de inmediato: durante 20 pasos no se ven los monstruos |
| Dormir monstruos | Actúa de inmediato: durante 20 pasos los monstruos no se mueven |
| Trampa | Te hace perder energía |

### Monstruos

| Monstruo | Cómo se mueve | Qué hace si te alcanza |
|---|---|---|
| Errante | Al azar | Te quita 30 de energía y vuelve a su lugar |
| Cazador | Una celda por el camino más barato hacia vos | Te quita 30 de energía y vuelve a su lugar |
| Veloz | Al azar, hasta dos celdas | Te quita 15 de energía y queda dormido un turno |
| Ladrón | Al azar | Te roba un objeto del inventario (si tenés alguno) y vuelve a su lugar |
| Duende de botín | Huye de vos | Si lo alcanzás, te da una recompensa al azar y desaparece |

Los monstruos **nunca** cambian de piso ni de tablero.

## 6. Mensajes que podés ver

| Mensaje | Qué significa |
|---|---|
| «Opción inválida.» | La tecla que apretaste en un menú no corresponde a ninguna opción. Elegí otra |
| «Comando invalido.» | Apretaste una tecla que no hace nada durante la partida |
| «Semilla inválida.» | Escribiste algo que no es un número: se conserva la semilla anterior |
| «Numero invalido.» | El número que elegiste no corresponde a ningún objeto del inventario |
| «Partida guardada.» | Se guardó la partida |
| «Saliste de la partida.» | Apretaste Q: la partida terminó sin ganar ni perder |
| «Todavía no hay partidas registradas.» | El ranking está vacío |
| «Efecto activado: …» / «Terminó el efecto: …» | Un efecto temporal empezó o terminó |

## 7. Archivos que usa el programa

| Archivo | Para qué sirve | Si lo borrás |
|---|---|---|
| `partidas/partida.json` | La partida guardada con la tecla G | Ya no podés retomar esa partida |
| `ranking.json` | Las mejores partidas | El ranking empieza de cero |
| `configuracion.json` | La última dificultad y semilla elegidas | Se usan los valores por defecto |
| `salida/` | Una imagen `paso-0001.bmp`, `paso-0002.bmp`… por cada paso, como «película» de la partida | Solo se pierden las imágenes |
