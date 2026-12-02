package ar.uba.fi.cb100.tps.tp2.ventana;

import java.util.List;

import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EfectosActivos;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;

//Como se muestra el juego. Implementaciones: consola, BMP, grafica.
public interface VistaDeJuego {
    void imprimirTablero(Plano plano, Heroe heroe);
    void imprimirInventario(Inventario inventario);
    void imprimirEfectosActivos(EfectosActivos efectos, Agenda agenda);
    void imprimirControles(EntradaDeJuego entrada);
    void imprimirMensaje(String mensaje);
    void imprimirResultado(boolean victoria);
    void imprimirRanking(List<EntradaDeRanking> entradas);
    void imprimirMenuPrincipal(EntradaDeJuego entrada);
    void imprimirRetomarPartida(EntradaDeJuego entrada);
    void imprimirMenuDificultades(Dificultad actual, EntradaDeJuego entrada);
    void imprimirMenuSemilla(Long actual, EntradaDeJuego entrada);
    void imprimirPedidoDeSemilla();
}