package ar.uba.fi.cb100.tps.tp2.lectura.entrada;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

import ar.uba.fi.cb100.tps.tp2.lectura.Accion;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;

public class EntradaConsola implements EntradaDeJuego {
    private static final Map<Character, Comando> TECLAS = Map.ofEntries(
        Map.entry('w', Comando.mover(Direccion.ARRIBA)),
        Map.entry('s', Comando.mover(Direccion.ABAJO)),
        Map.entry('a', Comando.mover(Direccion.IZQUIERDA)),
        Map.entry('d', Comando.mover(Direccion.DERECHA)),
        Map.entry('e', Comando.accion(Accion.ESPERAR)),
        Map.entry('i', Comando.accion(Accion.ABRIR_INVENTARIO)),
        Map.entry('g', Comando.accion(Accion.GUARDAR)),
        Map.entry('q', Comando.accion(Accion.SALIR)),
        Map.entry('1', Comando.accion(Accion.ITEM1)),
        Map.entry('2', Comando.accion(Accion.ITEM2)),
        Map.entry('3', Comando.accion(Accion.ITEM3)),
        Map.entry('4', Comando.accion(Accion.ITEM4)),
        Map.entry('5', Comando.accion(Accion.ITEM5)),
        Map.entry('6', Comando.accion(Accion.ITEM6)),
        Map.entry('7', Comando.accion(Accion.ITEM7)),
        Map.entry('8', Comando.accion(Accion.ITEM8)),
        Map.entry('9', Comando.accion(Accion.ITEM9))
    );

    private final VistaDeJuego vista;
    private final Scanner scanner;

    public EntradaConsola(VistaDeJuego vista, Scanner scanner) {
        this.vista = vista;
        this.scanner = scanner;
    }

    @Override
    public Comando leerComando() {
        String entrada = this.scanner.nextLine().trim().toLowerCase();
        if (entrada.length() != 1) {
            return Comando.accion(Accion.INVALIDA);
        }
        return TECLAS.getOrDefault(entrada.charAt(0), Comando.accion(Accion.INVALIDA));
    }

    @Override
    public Item elegirItem(List<Item> items) {
        if (items.isEmpty()) {
            return null;
        }
        
        int indice = this.leerComando().accion().indiceDeItem();
            return (indice >= 0 && indice < items.size()) ? items.get(indice) : null;
    }

    @Override
    public String descripcionDe(Comando comando) {
        for (Map.Entry<Character, Comando> entrada : TECLAS.entrySet()) {
            if (entrada.getValue().equals(comando)) {
                return String.valueOf(entrada.getKey());
            }
        }
        return null;
    }

    @Override
    public String leerNombre() {
        String nombre = "";
        while (nombre.isBlank()) {
            this.vista.imprimirMensaje("Ingresá tu nombre para el ranking: ");
            nombre = this.scanner.nextLine().trim();
        }
        return nombre;
    }

    @Override
    public long leerSemilla() {
        return Long.parseLong(this.scanner.nextLine().trim());
    }
}