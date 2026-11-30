package ar.uba.fi.cb100.tps.tp2;

import java.util.Scanner;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorCarpincho;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.lectura.entrada.EntradaTeclado;
import ar.uba.fi.cb100.tps.tp2.partida.BucleDeJuego;
import ar.uba.fi.cb100.tps.tp2.partida.Partida;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorJson;
import ar.uba.fi.cb100.tps.tp2.salida.VistaDeJuego;
import ar.uba.fi.cb100.tps.tp2.salida.vista.VistaPorConsola;

public class EjecutarJuego {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Configuracion configuracionInicial = GestorJson.obtenerConfiguracionInicial();
        Configuracion configuracionPartida = MenuDeInicio.mostrarMenu(scanner, configuracionInicial);

        if (configuracionPartida == null) { // se eligio salir desde el menu
            System.out.println("Partida cancelada.");
            return;
        }

        Partida partida = new Partida(new GeneradorCarpincho(), configuracionPartida);
        VistaDeJuego vista = new VistaPorConsola();
        EntradaDeJuego entrada = new EntradaTeclado(vista, scanner);

        new BucleDeJuego(partida, entrada, vista).jugar();
    }
}