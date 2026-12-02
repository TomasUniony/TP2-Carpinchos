package ar.uba.fi.cb100.tps.tp2.ventana.vista;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import ar.uba.fi.cb100.librerias.imagen.JuegoVisual;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.Efecto;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EfectosActivos;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;

/**
 * Vista grafica: dibuja el plano actual en una ventana (JuegoVisual) con PNGs.
 * Todo lo que no es el tablero lo delega en la vista de consola.
 */
public class VistaGrafica implements VistaDeJuego {

    private static final Path CARPETA_POR_DEFECTO = Path.of("src/main/java/ar/uba/fi/cb100/librerias/imagen/imagenes");
    private static final int MARGEN_ANCHO = 40;   // bordes de la ventana
    private static final int MARGEN_ALTO = 160;   // barra de titulo, barra de abajo y barra de tareas
    private static final int TAMANIO_CELDA_MINIMO = 16;
    private static final String TITULO = "La fuga de la mazmorra";
    private static final String NOMBRE_HEROE = "heroe";

    private final VistaDeJuego consola;
    private final Map<Terreno, Path> imagenesDeTerreno = new EnumMap<>(Terreno.class);
    private final Path imagenHeroe;
    private final Path imagenMonstruo;
    private final Path imagenCofre;
    private String estado = "";
    private String inventario = "";
    private String efectos = "";
    private final List<String> mensajes = new ArrayList<>(); // mensajes del paso actual
    private static final String SEPARADOR = "  |  ";

    private final Set<String> dibujados = new HashSet<>(); // nombres de los personajes que hay en la ventana
    private JuegoVisual juego;     // se crea con el primer tablero: ahi recien se sabe el tamanio del plano
    private Plano planoMostrado;

    //Un personaje que debe estar en la ventana: con que imagen y en que celda.
    private record Sprite(Path imagen, Posicion posicion) { }

    public VistaGrafica() {
        this(new VistaPorConsola());
    }

    /** @param consola vista que se encarga de todo lo que no es el tablero */
    public VistaGrafica(VistaDeJuego consola) {
        this(consola, CARPETA_POR_DEFECTO);
    }

    public VistaGrafica(VistaDeJuego consola, Path carpeta) {
        if (consola == null || carpeta == null) {
            throw new IllegalArgumentException("La consola y la carpeta no pueden ser nulas");
        }
        this.consola = consola;
        // Se comprueba todo al construir: si falta un PNG, falla ahora y no a mitad de la partida.
        this.imagenHeroe = rutaDe(carpeta, "heroe.png");
        this.imagenMonstruo = rutaDe(carpeta, "monstruo.png");
        this.imagenCofre = rutaDe(carpeta, "cofre.png");
        for (Terreno terreno : Terreno.values()) {
            this.imagenesDeTerreno.put(terreno, rutaDe(carpeta, archivoDe(terreno)));
        }
    }

    private static Path rutaDe(Path carpeta, String archivo) {
        Path ruta = carpeta.resolve(archivo);
        if (!Files.isRegularFile(ruta)) {
            throw new IllegalArgumentException("No se encontro la imagen: " + ruta.toAbsolutePath());
        }
        return ruta;
    }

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
        if (this.juego == null) {
            abrirVentana(plano);
        }
        if (plano != this.planoMostrado) { // cambio de plano (escalera o pasillo): se redibuja todo
            quitarPersonajes();
            this.juego.cargar(terrenoDe(plano));
            this.planoMostrado = plano;
        }
        sincronizarPersonajes(plano, heroe);
        this.estado = "Energía: " + heroe.energia() + " | Puntos: " + heroe.getPuntos();
        this.inventario = textoDeInventario(heroe.getInventario());
        this.mensajes.clear();
        actualizarBarra();
    }

    //Arma la barra de abajo juntando las partes que no estan vacias.
    private void actualizarBarra() {
        if (this.juego == null) { // todavia no se dibujo el primer tablero
            return;
        }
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

    //Crea y muestra la ventana con el tamanio del plano y las imagenes del terreno.
    private void abrirVentana(Plano plano) {
        this.juego = new JuegoVisual(TITULO, plano.cantidadFilas(), plano.cantidadColumna(), tamanioDeCelda(plano));
        for (Map.Entry<Terreno, Path> imagen : this.imagenesDeTerreno.entrySet()) {
            this.juego.definirCelda(imagen.getKey().simbolo(), imagen.getValue());
        }
        this.juego.mostrar();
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
        for (String nombre : this.dibujados) {
            this.juego.quitarPersonaje(nombre);
        }
        this.dibujados.clear();
    }

    /**
     * Deja la ventana igual al plano: quita lo que ya no esta (cofres abiertos, monstruos
     * ocultos), agrega lo nuevo y mueve lo que cambio de lugar. Los PNG solo se leen
     * del disco al agregar, no en cada paso.
     */
    private void sincronizarPersonajes(Plano plano, Heroe heroe) {
        Map<String, Sprite> esperados = new LinkedHashMap<>();

        for (int f = 0; f < plano.cantidadFilas(); f++) {
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                Posicion posicion = new Posicion(f, c);
                for (Entidad entidad : plano.celda(posicion).contenido()) {
                    if (entidad.simbolo() == Cofre.SIMBOLO) {
                        esperados.put("cofre-" + f + "-" + c, new Sprite(this.imagenCofre, posicion));
                    }
                }
            }
        }

        if (!heroe.efectos().ocultaEnemigos()) {
            List<Monstruo> monstruos = plano.monstruos();
            for (int i = 0; i < monstruos.size(); i++) {
                esperados.put("monstruo-" + i, new Sprite(this.imagenMonstruo, monstruos.get(i).getPosicionActual()));
            }
        }

        for (String nombre : new ArrayList<>(this.dibujados)) {
            if (!esperados.containsKey(nombre) && !NOMBRE_HEROE.equals(nombre)) {
                this.juego.quitarPersonaje(nombre);
                this.dibujados.remove(nombre);
            }
        }

        boolean agregoAlguno = false;
        for (Map.Entry<String, Sprite> esperado : esperados.entrySet()) {
            agregoAlguno |= colocar(esperado.getKey(), esperado.getValue().imagen(), esperado.getValue().posicion());
        }

        // JuegoVisual dibuja en orden de alta: el heroe se vuelve a agregar para que quede encima de todo.
        if (agregoAlguno && this.dibujados.contains(NOMBRE_HEROE)) {
            this.juego.quitarPersonaje(NOMBRE_HEROE);
            this.dibujados.remove(NOMBRE_HEROE);
        }
        colocar(NOMBRE_HEROE, this.imagenHeroe, heroe.posicion());
    }

    //Agrega el personaje si no estaba, o lo mueve. Devuelve true si lo agrego.
    private boolean colocar(String nombre, Path imagen, Posicion posicion) {
        int fila = posicion.fila() + 1; // JuegoVisual cuenta filas y columnas desde 1
        int columna = posicion.columna() + 1;
        if (this.dibujados.contains(nombre)) {
            this.juego.moverPersonaje(nombre, fila, columna);
            return false;
        }
        this.juego.agregarPersonaje(nombre, imagen, fila, columna);
        this.dibujados.add(nombre);
        return true;
    }

    //Cierra la ventana (si se llego a abrir).
    public void cerrar() {
        if (this.juego != null) {
            this.juego.cerrar();
        }
    }

    @Override
    public void imprimirResultado(boolean victoria) {
        this.consola.imprimirResultado(victoria);
        if (this.juego != null) {
            this.juego.mostrarMensaje(victoria
                    ? "¡Lograste escapar de la mazmorra!"
                    : "¡Has perdido! Te quedaste sin energía.");
        }
    }

    //Todo lo demas se muestra por consola

    @Override
    public void imprimirRanking(List<EntradaDeRanking> entradas) {
        this.consola.imprimirRanking(entradas);
    }

    @Override
    public void imprimirMenuPrincipal(EntradaDeJuego entrada) {
        this.consola.imprimirMenuPrincipal(entrada);
    }

    @Override
    public void imprimirMenuDificultades(Dificultad actual, EntradaDeJuego entrada) {
        this.consola.imprimirMenuDificultades(actual, entrada);
    }

    @Override
    public void imprimirMenuSemilla(Long actual, EntradaDeJuego entrada) {
        this.consola.imprimirMenuSemilla(actual, entrada);
    }

    @Override
    public void imprimirPedidoDeSemilla() {
        this.consola.imprimirPedidoDeSemilla();
    }

    //No muestro los controles
    @Override
    public void imprimirControles(EntradaDeJuego entradaDeJuego){
        return;
    }
}