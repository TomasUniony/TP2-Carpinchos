package ar.uba.fi.cb100.tps.tp2;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorCarpincho;
import ar.uba.fi.cb100.tps.tp2.juego_visual.JuegoVisual;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.lectura.entrada.EntradaTeclado;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Alas;
import ar.uba.fi.cb100.tps.tp2.modelos.items.CapaDeIntangibilidad;
import ar.uba.fi.cb100.tps.tp2.modelos.items.PlumaDeFenix;
import ar.uba.fi.cb100.tps.tp2.modelos.items.PocionDeEnergia;
import ar.uba.fi.cb100.tps.tp2.modelos.items.ZapatosDeAgua;
import ar.uba.fi.cb100.tps.tp2.modelos.items.ZapatosDeLava;
import ar.uba.fi.cb100.tps.tp2.partida.BucleDeJuego;
import ar.uba.fi.cb100.tps.tp2.partida.Partida;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;
import ar.uba.fi.cb100.tps.tp2.ventana.vista.VistaGrafica;

//Arranca una partida de prueba: semilla fija e inventario cargado con todos los items. 
public class EjecutarModoDePrueba {

    private static final long SEMILLA_FIJA = 1;
    private static final int UNIDADES_POR_ITEM = 3;

    public static void main(String[] args) {
        //Scanner scanner = new Scanner(System.in);
        // No pasa por el menu, asi no reescribe configuracion.json
        JuegoVisual juego = new JuegoVisual("La fuga de la mazmorra", 10, 10, 48);
        EntradaDeJuego entrada = new EntradaTeclado(juego);
        VistaDeJuego vista = new VistaGrafica(juego);
        Configuracion configuracion = new Configuracion(Dificultad.DIFICIL, SEMILLA_FIJA);
        Partida partida = new Partida(new GeneradorCarpincho(), configuracion);

        Heroe heroe = partida.heroe();
        heroe.getInventario().agregar(new ZapatosDeAgua(), UNIDADES_POR_ITEM);
        heroe.getInventario().agregar(new ZapatosDeLava(), UNIDADES_POR_ITEM);
        heroe.getInventario().agregar(new Alas(), UNIDADES_POR_ITEM);
        heroe.getInventario().agregar(new PlumaDeFenix(), UNIDADES_POR_ITEM);
        heroe.getInventario().agregar(new CapaDeIntangibilidad(), UNIDADES_POR_ITEM);
        heroe.getInventario().agregar(new PocionDeEnergia(), UNIDADES_POR_ITEM);

        new BucleDeJuego(partida, entrada, vista).jugar();
    }
}