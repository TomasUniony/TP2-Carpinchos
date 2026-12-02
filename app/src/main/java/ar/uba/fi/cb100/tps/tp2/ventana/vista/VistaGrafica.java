package ar.uba.fi.cb100.tps.tp2.ventana.vista;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.juego_visual.JuegoVisual;
import ar.uba.fi.cb100.tps.tp2.lectura.Accion;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.Efecto;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EfectosActivos;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.Ranking;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;

public class VistaGrafica implements VistaDeJuego {

    private static final Path CARPETA_POR_DEFECTO = Path.of("src/recursos/imagenes");
    private static final int MARGEN_ANCHO = 40;   // bordes de la ventana
    private static final int MARGEN_ALTO = 160;   // barra de titulo, barra de abajo y barra de tareas
    private static final int TAMANIO_CELDA_MINIMO = 16;
    private static final String TITULO = "La fuga de la mazmorra";
    

    private final VistaDeJuego consola;
    private final Map<Terreno, Path> imagenesDeTerreno = new EnumMap<>(Terreno.class);
    private final Path imagenHeroe;
    private final Path imagenMonstruo;
    private final Path imagenCofre;
    private String estado = "";
    private String inventario = "";
    private String efectos = "";
    
    private final List<String> mensajes = new ArrayList<>();
    private static final String SEPARADOR = "  |  ";
    private final Map<Posicion, Character> dibujados = new HashMap<>();
    private final JuegoVisual juego;
    private Plano planoMostrado;

    /**
     * Crea una vista grafica del juego, con la ventana y la consola.
     * @param juego ventana del juego
     * @throws IllegalArgumentException si la ventana es nula
     */
    public VistaGrafica(JuegoVisual juego) {
        this(juego, new VistaPorConsola(), CARPETA_POR_DEFECTO);
    }

    /**
     * Crea una vista grafica del juego, con la ventana y la consola.
     * @param juego ventana del juego
     * @param consola consola del juego
     * @throws IllegalArgumentException si la ventana o la consola son nulas
     */
    public VistaGrafica(JuegoVisual juego, VistaDeJuego consola) {
        this(juego, consola, CARPETA_POR_DEFECTO);
    }

    /**
     * Crea una vista grafica del juego, con la ventana y la consola.
     * @param juego ventana del juego
     * @param consola consola del juego
     * @param carpeta carpeta donde buscar las imagenes
     * @throws IllegalArgumentException si la ventana, la consola o la carpeta son nulas
     */
    public VistaGrafica(JuegoVisual juego, VistaDeJuego consola, Path carpeta) {
        if (juego == null || consola == null || carpeta == null) {
            throw new IllegalArgumentException("La ventana, la consola y la carpeta no pueden ser nulas");
        }
        this.juego = juego;
        this.consola = consola;
        // Se comprueba todo al construir: si falta un PNG, falla ahora y no a mitad de la partida.
        this.imagenHeroe = rutaDe(carpeta, "heroe.png");
        this.imagenMonstruo = rutaDe(carpeta, "monstruo.png");
        this.imagenCofre = rutaDe(carpeta, "cofre.png");
        // Se cargan las imagenes de los terrenos
        for (Terreno terreno : Terreno.values()) {
            this.imagenesDeTerreno.put(terreno, rutaDe(carpeta, archivoDe(terreno)));
        }
        // Se definen las celdas de la ventana. Si falta alguna, lanza IllegalArgumentException.
        for (Map.Entry<Terreno, Path> imagen : this.imagenesDeTerreno.entrySet()) {
            this.juego.definirCelda(imagen.getKey().simbolo(), imagen.getValue());
        }
        this.juego.definirFondoDeTexto(rutaDe(carpeta, "fondoMenu.png"));
        this.juego.mostrar();
    }

    /**
     * Busca archivo en la carpeta y devuelve la ruta. Lanza IllegalArgumentException si no existe.
     * @param carpeta carpeta donde buscar
     * @param archivo nombre del archivo a buscar
     * @return ruta del archivo
     * @throws IllegalArgumentException si no existe el archivo
     */
    private static Path rutaDe(Path carpeta, String archivo) {
        Path ruta = carpeta.resolve(archivo);
        if (!Files.isRegularFile(ruta)) {
            throw new IllegalArgumentException("No se encontro la imagen: " + ruta.toAbsolutePath());
        }
        return ruta;
    }

    /**
     * Devuelve el nombre del archivo PNG que representa el terreno.
     * @param terreno terreno del que se quiere el archivo
     * @return nombre del archivo PNG que representa el terreno
     * @throws IllegalArgumentException si el terreno no tiene un PNG asociado
     */
    private static String archivoDe(Terreno terreno) {
        return switch (terreno) {
            case PARED    -> "pared.png";
            case PISO     -> "piso.png";
            case ENTRADA  -> "piso.png"; // el plano no deja ENTRADA en la grilla, pero el switch tiene que cubrirla
            case AGUA     -> "agua.png";
            case LAVA     -> "lava.png";
            case SALIDA   -> "salida.png";
            case ESCALERA -> "portal.png";
            case PASILLO  -> "piso.png";
        };
    }

    //Celda lo mas grande posible para que el plano entre en la pantalla.
    private static int tamanioDeCelda(Plano plano) {
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int porAncho = (pantalla.width - MARGEN_ANCHO) / plano.cantidadColumna();
        int porAlto = (pantalla.height - MARGEN_ALTO) / plano.cantidadFilas();
        return Math.max(TAMANIO_CELDA_MINIMO, Math.min(porAncho, porAlto));
    }

    
    @Override
    public void imprimirTablero(Plano plano, Heroe heroe) {
        if (plano != this.planoMostrado) { // cambio de plano (escalera o pasillo): se redibuja todo
            quitarPersonajes();
            this.juego.redimensionar(plano.cantidadFilas(), plano.cantidadColumna(), tamanioDeCelda(plano));  // ← esta línea
            this.juego.cargar(terrenoDe(plano));
            this.planoMostrado = plano;
        }
        printEntidades(plano, heroe);
        this.estado = "Energía: " + heroe.energia() + " | Puntos: " + heroe.getPuntos();
        this.inventario = textoDeInventario(heroe.getInventario());
        this.mensajes.clear();
        actualizarBarra();
    }
    

    //Arma la barra de abajo juntando las partes que no estan vacias.
    private void actualizarBarra() {
        List<String> partes = new ArrayList<>();
        for (String parte : List.of(this.estado, this.inventario, this.efectos)) {
            if (!parte.isEmpty()) {
                partes.add(parte);
            }
        }
        partes.addAll(this.mensajes);
        this.juego.mostrarMensaje(String.join(SEPARADOR, partes));
    }

    //El numero de cada item es el que se tipea para usarlo.
    private static String textoDeInventario(Inventario inventario) {
        List<Item> items = inventario.getItemsOrdenados();
        if (items.isEmpty()) {
            return "Inventario: vacío";
        }
        StringBuilder texto = new StringBuilder("Inventario:");
        for (int i = 0; i < items.size(); i++) {
            texto.append("  [").append(i + 1).append("] ").append(items.get(i).getNombre())
                    .append(" x").append(inventario.cantidad(items.get(i)));
        }
        return texto.toString();
    }

    private static String textoDeEfectos(EfectosActivos efectos, Agenda agenda) {
        if (efectos.estaVacio()) {
            return "";
        }
        return efectos.comoMapa().entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Efecto::id)))
                .map(entrada -> entrada.getKey().getNombre() + " (" + (entrada.getValue() - agenda.getPasoActual()) + ")")
                .collect(Collectors.joining(", ", "Efectos: ", ""));
    }

    @Override
    public void imprimirInventario(Inventario inventario) {
        this.inventario = textoDeInventario(inventario);
        actualizarBarra();
    }

    @Override
    public void imprimirEfectosActivos(EfectosActivos efectos, Agenda agenda) {
        this.efectos = textoDeEfectos(efectos, agenda);
        actualizarBarra();
    }

    @Override
    public void imprimirMensaje(String mensaje) {
        this.consola.imprimirMensaje(mensaje);
        this.mensajes.add(mensaje);
        actualizarBarra();
    }

    //El terreno del plano como filas de texto, que es lo que entiende JuegoVisual.cargar.
    private static String[] terrenoDe(Plano plano) {
        String[] filas = new String[plano.cantidadFilas()];
        for (int f = 0; f < plano.cantidadFilas(); f++) {
            StringBuilder fila = new StringBuilder();
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                fila.append(plano.terreno(new Posicion(f, c)).simbolo());
            }
            filas[f] = fila.toString();
        }
        return filas;
    }

    private void quitarPersonajes() {
        for (Posicion posicion : this.dibujados.keySet()) {
            this.juego.quitarPersonaje(nombreDe(posicion));
        }
        this.dibujados.clear();
    }


    private void printEntidades(Plano plano, Heroe heroe) {
        boolean ocultar = heroe.efectos().ocultaEnemigos();

        for (int f = 0; f < plano.cantidadFilas(); f++) {
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                Posicion posicion = new Posicion(f, c);
                char simbolo = plano.celda(posicion).simbolo(ocultar);

                Character anterior = this.dibujados.get(posicion);
                Character actual = (imagenDe(simbolo) == null) ? null : simbolo; // null: es terreno, ya lo dibuja juego.cargar(terrenoDe(plano)).
                
                //Si el simbolo actual es el mismo que el anterior, no hace nada. 
                if (Objects.equals(anterior, actual)) {
                    continue;
                }
                //Si es distinto, quita el anterior (si habia)
                if (anterior != null) {
                    this.juego.quitarPersonaje(nombreDe(posicion));
                    this.dibujados.remove(posicion);
                }
                //Si hay uno nuevo, lo agrega. Si no, ya quedo quitado.
                if (actual != null) {
                    this.juego.agregarPersonaje(nombreDe(posicion), imagenDe(actual), f + 1, c + 1); // JuegoVisual cuenta desde 1
                    this.dibujados.put(posicion, actual);
                }
            }
        }
    }

    //Imagen del personaje que representa el simbolo, o null si es terreno.
    private Path imagenDe(char simbolo) {
        if (simbolo == Heroe.SIMBOLO) {
            return this.imagenHeroe;
        }
        if (simbolo == Monstruo.SIMBOLO) {
            return this.imagenMonstruo;
        }
        if (simbolo == Cofre.SIMBOLO) {
            return this.imagenCofre;
        }
        return null;
    }

    //A lo sumo hay un personaje por celda, asi que el nombre sale de la celda.
    private static String nombreDe(Posicion posicion) {
        return "celda-" + posicion.fila() + "-" + posicion.columna();
    }

    @Override
    public void imprimirResultado(boolean victoria) {
        this.consola.imprimirResultado(victoria);
    }

    //No muestro los controles
    @Override
    public void imprimirControles(EntradaDeJuego entradaDeJuego){
        return;
    }

    private static String tecla(EntradaDeJuego entrada, Accion accion) {
        return entrada.descripcionDe(Comando.accion(accion));
    }

    @Override
    public void imprimirMenuPrincipal(EntradaDeJuego entrada) {
        this.juego.mostrarTexto(
            "MENÚ PRINCIPAL",
            "",
            tecla(entrada, Accion.ITEM1) + ") Jugar",
            tecla(entrada, Accion.ITEM2) + ") Dificultades",
            tecla(entrada, Accion.ITEM3) + ") Semilla",
            tecla(entrada, Accion.ITEM4) + ") Ranking",
            tecla(entrada, Accion.SALIR) + ") Salir");
    }

    @Override
    public void imprimirMenuDificultades(Dificultad actual, EntradaDeJuego entrada) {
        this.juego.mostrarTexto(
            "SELECCIÓN DE DIFICULTAD",
            "",
            "Dificultad actual: " + actual,
            "",
            tecla(entrada, Accion.ITEM1) + ") Fácil",
            tecla(entrada, Accion.ITEM2) + ") Medio",
            tecla(entrada, Accion.ITEM3) + ") Difícil",
            tecla(entrada, Accion.SALIR) + ") Volver al Menú Principal");
    }

    @Override
    public void imprimirMenuSemilla(Long actual, EntradaDeJuego entrada) {
        this.juego.mostrarTexto(
            "SELECCIÓN DE SEMILLA",
            "",
            "Semilla actual: " + actual,
            "",
            tecla(entrada, Accion.ITEM1) + ") Cambiar semilla",
            tecla(entrada, Accion.ITEM2) + ") Conservar semilla",
            tecla(entrada, Accion.ITEM3) + ") Quitar semilla",
            tecla(entrada, Accion.SALIR) + ") Volver al Menú Principal");
    }

    @Override
    public void imprimirPedidoDeSemilla() {
        this.juego.mostrarTexto("SEMILLA", "", "Escribí la semilla en el cuadro que aparece.");
    }

    @Override
    public void imprimirRanking(List<EntradaDeRanking> entradas) {
        List<String> lineas = new ArrayList<>();
        lineas.add("RANKING - TOP " + Ranking.CANTIDAD_A_MOSTRAR);
        lineas.add("");
        if (entradas.isEmpty()) {
            lineas.add("Todavía no hay partidas registradas.");
        } else {
            lineas.add(String.format(
                "%-5s %-20s %10s %-15s %-20s",
                "Pos.", "Jugador", "Puntaje", "Dificultad", "Fecha"
            ));

            for (int i = 0; i < entradas.size(); i++) {
                EntradaDeRanking e = entradas.get(i);

                lineas.add(String.format(
                    "%-5s %-20s %10d %-15s %-20s",
                    (i + 1) + ".",
                    e.nombre(),
                    e.puntaje(),
                    e.dificultad().nombreDificultad(),
                    e.fecha()
                ));
            }
        }
        lineas.add("");
        lineas.add("Apretá cualquier tecla para continuar");
        this.juego.mostrarTexto(lineas.toArray(new String[0]));
    }

    @Override 
    public void imprimirRetomarPartida(EntradaDeJuego entrada){
        this.juego.mostrarTexto(
            "Hay una partida guardada",
            "",
            "¿Quieres retomarla? ",
            "",
            tecla(entrada, Accion.ITEM1) + ") Cargar Partida",
            tecla(entrada, Accion.ITEM2) + ") Empezar nueva partida");
    }
}