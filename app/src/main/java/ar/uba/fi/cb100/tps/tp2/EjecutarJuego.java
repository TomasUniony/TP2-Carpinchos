package ar.uba.fi.cb100.tps.tp2;

import java.time.LocalDate;
import java.util.Scanner;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorCarpincho;
import ar.uba.fi.cb100.tps.tp2.lectura.Accion;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.lectura.entrada.EntradaTeclado;
import ar.uba.fi.cb100.tps.tp2.partida.BucleDeJuego;
import ar.uba.fi.cb100.tps.tp2.partida.Partida;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorJson;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorPartida;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.Ranking;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;
import ar.uba.fi.cb100.tps.tp2.ventana.vista.VistaPorConsola;

public class EjecutarJuego {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Ranking ranking = GestorRanking.cargar(); //carga los ranking
        VistaDeJuego vista = new VistaPorConsola();
        EntradaDeJuego entrada = new EntradaTeclado(vista, scanner);

        Configuracion configuracionInicial = GestorJson.obtenerConfiguracionInicial();
        Partida partida = retomarPartidaGuardada(entrada, vista);

        if (partida == null) { // no hay partida guardada o se eligio empezar una nueva
            Configuracion configuracionPartida = MenuDeInicio.mostrarMenu(configuracionInicial, ranking, entrada, vista);
            if (configuracionPartida == null) { // se eligio salir desde el menu
                vista.imprimirMensaje("Partida cancelada.");
                return;
            }
            partida = new Partida(new GeneradorCarpincho(), configuracionPartida);
        }

        new BucleDeJuego(partida, entrada, vista).jugar();

        if (partida.finalizada()) {
            registrarEnRanking(ranking, partida.entradaDeRanking(entrada.leerNombre(), LocalDate.now()), vista);
        }
    }

    //Si hay una partida guardada, pregunta si se quiere retomar. Devuelve null para empezar una nueva.
    private static Partida retomarPartidaGuardada(EntradaDeJuego entrada, VistaDeJuego vista) {
        if (!GestorPartida.existe()) {
            return null;
        }
        vista.imprimirMensaje("Hay una partida guardada. "
                + entrada.descripcionDe(Comando.accion(Accion.ITEM1)) + ") Retomarla  "
                + entrada.descripcionDe(Comando.accion(Accion.ITEM2)) + ") Empezar una nueva");
        if (entrada.leerComando().accion() != Accion.ITEM1) {
            return null;
        }
        try {
            return GestorPartida.cargar();
        } catch (IllegalArgumentException e) { //archivo corrupto o incompleto: se sigue con una partida nueva
            vista.imprimirMensaje("No se pudo cargar la partida: " + e.getMessage());
            return null;
        }
    }

    private static void registrarEnRanking(Ranking ranking, EntradaDeRanking entrada, VistaDeJuego vista) {
        ranking.agregar(entrada);
        GestorRanking.guardar(ranking);
        vista.imprimirRanking(ranking.mejores(Ranking.CANTIDAD_A_MOSTRAR));
    }
}