package ar.uba.fi.cb100.tps.tp2.lectura;

import java.util.List;

import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;

//De donde vienen las ordenes del jugador. Implementaciones: teclado, joystick, etc.

public interface EntradaDeJuego {
    Comando leerComando();
    Item elegirItem(List<Item> items);
    String descripcionDe(Comando comando);
    String leerNombre();
    long leerSemilla();
}