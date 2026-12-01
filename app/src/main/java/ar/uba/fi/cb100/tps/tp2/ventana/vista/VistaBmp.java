package ar.uba.fi.cb100.tps.tp2.ventana.vista;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EfectosActivos;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;

public class VistaBmp implements VistaDeJuego {

    private static final int TAMANIO_CELDA_POR_DEFECTO = 16;
    private static final int ENERGIA_MAXIMA_INICIAL = 100;
    private static final char SIMBOLO_MONSTRUO = 'M'; // reemplazar por Monstruo.SIMBOLO cuando exista
    private static final Path CARPETA_POR_DEFECTO = Path.of("/home/jose/Escritorio/Algoritmos_II_2026/tps/tp2/TP2-Carpinchos/app/src/main/java/ar/uba/fi/cb100/tps/tp2/salida");

    private static final Color COLOR_PARED     = new Color(45, 45, 55);
    private static final Color COLOR_PISO      = new Color(215, 205, 180);
    private static final Color COLOR_AGUA      = new Color(70, 130, 220);
    private static final Color COLOR_LAVA      = new Color(230, 90, 20);
    private static final Color COLOR_ENTRADA   = new Color(120, 200, 120);
    private static final Color COLOR_SALIDA    = new Color(240, 200, 40);
    private static final Color COLOR_ESCALERA  = new Color(140, 95, 55);
    private static final Color COLOR_PASILLO   = new Color(160, 120, 200);

    private static final Color COLOR_HEROE     = new Color(20, 40, 200);
    private static final Color COLOR_MONSTRUO  = new Color(200, 20, 30);
    private static final Color COLOR_COFRE     = new Color(255, 215, 0);
    private static final Color COLOR_BORDE     = new Color(60, 40, 0);

    private static final Color COLOR_FONDO_HUD = new Color(30, 30, 30);
    private static final Color COLOR_BARRA_VACIA = new Color(80, 80, 80);

    private final Path carpeta;
    private final int tamanioCelda;
    private final VistaDeJuego consola;
    private int paso = 0;
    private int energiaMaxima = ENERGIA_MAXIMA_INICIAL;

    /**
     * @param carpeta  carpeta donde se escriben los BMP (se crea si no existe)
     * @param consola  vista que se encarga de todo lo que no es el tablero
     */
    public VistaBmp() {
        this.carpeta = CARPETA_POR_DEFECTO;
        this.consola = new VistaPorConsola();
        this.tamanioCelda = TAMANIO_CELDA_POR_DEFECTO;
    }

    public VistaBmp(Path carpeta, int tamanioCelda, VistaDeJuego consola) {
        if (carpeta == null || consola == null) {
            throw new IllegalArgumentException("La carpeta y la vista de consola no pueden ser nulas");
        }
        if (tamanioCelda <= 0) {
            throw new IllegalArgumentException("Tamanio de celda invalido: " + tamanioCelda);
        }
        this.carpeta = carpeta;
        this.tamanioCelda = tamanioCelda;
        this.consola = consola;
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta " + carpeta, e);
        }
    }


    @Override
    public void imprimirTablero(Plano plano, Heroe heroe) {
        this.energiaMaxima = Math.max(this.energiaMaxima, heroe.energia());

        // Importante: ImageIO "bmp" no soporta canal alfa, por eso TYPE_INT_RGB y no ARGB.
        BufferedImage imagen = new BufferedImage(
                anchoEnPixeles(plano), altoEnPixeles(plano), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarTerrenoYEntidades(g, plano, heroe);
        dibujarHeroe(g, heroe);
        dibujarBarraDeEnergia(g, plano, heroe.energia());
        g.dispose();

        escribir(imagen);
        this.paso++;
    }

    private void dibujarTerrenoYEntidades(Graphics2D g, Plano plano, Heroe heroe) {
        boolean ocultar = heroe.efectos().ocultaEnemigos();

        for (int f = 0; f < plano.cantidadFilas(); f++) {
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                Posicion posicion = new Posicion(f, c);
                int x = c * this.tamanioCelda;
                int y = f * this.tamanioCelda;

                g.setColor(colorDe(plano.terreno(posicion)));
                g.fillRect(x, y, this.tamanioCelda, this.tamanioCelda);

                for (Entidad entidad : plano.celda(posicion).contenido()) {
                    dibujarEntidad(g, entidad, x, y, ocultar);
                }
            }
        }
    }

    private void dibujarEntidad(Graphics2D g, Entidad entidad, int x, int y, boolean ocultarEnemigos) {
        char simbolo = entidad.simbolo();
        int margen = Math.max(1, this.tamanioCelda / 4);
        int lado = this.tamanioCelda - 2 * margen;

        if (simbolo == Cofre.SIMBOLO) {
            g.setColor(COLOR_COFRE);
            g.fillRect(x + margen, y + margen, lado, lado);
            g.setColor(COLOR_BORDE);
            g.drawRect(x + margen, y + margen, lado, lado);
        } else if (simbolo == SIMBOLO_MONSTRUO && !ocultarEnemigos) {
            g.setColor(COLOR_MONSTRUO);
            g.fillOval(x + margen, y + margen, lado, lado);
        }
        // el heroe se dibuja aparte, siempre al final, para quedar encima de todo
    }

    private void dibujarHeroe(Graphics2D g, Heroe heroe) {
        int margen = Math.max(1, this.tamanioCelda / 6);
        int lado = this.tamanioCelda - 2 * margen;
        int x = heroe.posicion().columna() * this.tamanioCelda + margen;
        int y = heroe.posicion().fila() * this.tamanioCelda + margen;

        g.setColor(COLOR_HEROE);
        g.fillOval(x, y, lado, lado);
    }

    /** Barra proporcional a la energia actual respecto de la maxima vista hasta ahora. */
    private void dibujarBarraDeEnergia(Graphics2D g, Plano plano, int energia) {
        int yHud = plano.cantidadFilas() * this.tamanioCelda;
        int anchoTotal = anchoEnPixeles(plano);

        g.setColor(COLOR_FONDO_HUD);
        g.fillRect(0, yHud, anchoTotal, altoDelHud());

        int margen = this.tamanioCelda / 2;
        int anchoBarra = Math.max(1, anchoTotal - 2 * margen);
        int altoBarra = this.tamanioCelda;
        int yBarra = yHud + (altoDelHud() - altoBarra) / 2;

        double proporcion = Math.min(1.0, (double) energia / this.energiaMaxima);

        g.setColor(COLOR_BARRA_VACIA);
        g.fillRect(margen, yBarra, anchoBarra, altoBarra);

        // verde cuando esta llena, pasando por amarillo hasta rojo cuando casi no queda
        g.setColor(Color.getHSBColor((float) (proporcion / 3.0), 0.85f, 0.9f));
        g.fillRect(margen, yBarra, (int) Math.round(anchoBarra * proporcion), altoBarra);

        g.setColor(Color.WHITE);
        g.drawRect(margen, yBarra, anchoBarra, altoBarra);
    }

    private static Color colorDe(Terreno terreno) {
        return switch (terreno) {
            case PARED    -> COLOR_PARED;
            case PISO     -> COLOR_PISO;
            case AGUA     -> COLOR_AGUA;
            case LAVA     -> COLOR_LAVA;
            case ENTRADA  -> COLOR_ENTRADA;
            case SALIDA   -> COLOR_SALIDA;
            case ESCALERA -> COLOR_ESCALERA;
            case PASILLO  -> COLOR_PASILLO;
        };
    }

    private void escribir(BufferedImage imagen) {
        Path archivo = rutaDelPaso(this.paso);
        try {
            Files.createDirectories(archivo.getParent());
            try (OutputStream salida = Files.newOutputStream(archivo)) {
                if (!ImageIO.write(imagen, "bmp", salida)) {
                    throw new IllegalStateException("No hay escritor BMP disponible");
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + archivo, e);
        }
    }

    // ------------------------------------------- utilidades (sirven para los tests)

    public Path rutaDelPaso(int numeroDePaso) {
        return this.carpeta.resolve(String.format("paso-%04d.bmp", numeroDePaso));
    }

    public int anchoEnPixeles(Plano plano) {
        return plano.cantidadColumna() * this.tamanioCelda;
    }

    /** Alto del plano mas la franja de la barra de energia. */
    public int altoEnPixeles(Plano plano) {
        return plano.cantidadFilas() * this.tamanioCelda + altoDelHud();
    }

    private int altoDelHud() {
        return this.tamanioCelda * 2;
    }

    // ------------------------------------- todo lo demas lo muestra la consola

    @Override
    public void imprimirInventario(Inventario inventario) {
        this.consola.imprimirInventario(inventario);
    }

    @Override
    public void imprimirEfectosActivos(EfectosActivos efectos, Agenda agenda) {
        this.consola.imprimirEfectosActivos(efectos, agenda);
    }

    @Override
    public void imprimirControles(EntradaDeJuego entrada) {
        this.consola.imprimirControles(entrada);
    }

    @Override
    public void imprimirMensaje(String mensaje) {
        this.consola.imprimirMensaje(mensaje);
    }

    @Override
    public void imprimirResultado(boolean victoria) {
        this.consola.imprimirResultado(victoria);
    }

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
}