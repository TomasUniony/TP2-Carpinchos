package ar.uba.fi.cb100.tps.tp2.entrada;

import ar.uba.fi.cb100.tps.tp2.modelos.Item;

import java.util.List;

//De donde vienen las ordenes del jugador. Implementaciones: teclado, joystick, etc.

public interface EntradaDeJuego {
    Comando leerComando();
    Item elegirItem(List<Item> items);
}