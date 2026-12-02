package ar.uba.fi.cb100.tps.tp2.lectura.entrada;

import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import ar.uba.fi.cb100.tps.tp2.juego_visual.JuegoVisual;
import ar.uba.fi.cb100.tps.tp2.lectura.Accion;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.lectura.Tecla;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;

/**
 * Entrada por teclado de la ventana del juego (JuegoVisual). Mismas teclas que EntradaConsola,
 * pero sin usar la consola. Las flechas y W, A, S, D son lo mismo.
 */
public class EntradaTeclado implements EntradaDeJuego {
    private static final Map<Tecla, Comando> TECLAS = Map.ofEntries(
        Map.entry(Tecla.ARRIBA, Comando.mover(Direccion.ARRIBA)),
        Map.entry(Tecla.ABAJO, Comando.mover(Direccion.ABAJO)),
        Map.entry(Tecla.IZQUIERDA, Comando.mover(Direccion.IZQUIERDA)),
        Map.entry(Tecla.DERECHA, Comando.mover(Direccion.DERECHA)),
        Map.entry(Tecla.E, Comando.accion(Accion.ESPERAR)),
        Map.entry(Tecla.I, Comando.accion(Accion.ABRIR_INVENTARIO)),
        Map.entry(Tecla.G, Comando.accion(Accion.GUARDAR)),
        Map.entry(Tecla.Q, Comando.accion(Accion.SALIR)),
        Map.entry(Tecla.NUMERO_1, Comando.accion(Accion.ITEM1)),
        Map.entry(Tecla.NUMERO_2, Comando.accion(Accion.ITEM2)),
        Map.entry(Tecla.NUMERO_3, Comando.accion(Accion.ITEM3)),
        Map.entry(Tecla.NUMERO_4, Comando.accion(Accion.ITEM4)),
        Map.entry(Tecla.NUMERO_5, Comando.accion(Accion.ITEM5)),
        Map.entry(Tecla.NUMERO_6, Comando.accion(Accion.ITEM6)),
        Map.entry(Tecla.NUMERO_7, Comando.accion(Accion.ITEM7)),
        Map.entry(Tecla.NUMERO_8, Comando.accion(Accion.ITEM8)),
        Map.entry(Tecla.NUMERO_9, Comando.accion(Accion.ITEM9))
        );

    private final JuegoVisual juego;

    public EntradaTeclado(JuegoVisual juego) {
        if (juego == null) {
            throw new IllegalArgumentException("La ventana no puede ser nula");
        }
        this.juego = juego;
    }

    //Se queda esperando una tecla de la ventana. Si el usuario cierra la ventana, devuelve SALIR.
    @Override
    public Comando leerComando() {
        Tecla tecla = this.juego.esperarTecla();
        if (tecla == Tecla.CERRAR) {
            return Comando.accion(Accion.SALIR);
        }
        return TECLAS.getOrDefault(tecla, Comando.accion(Accion.INVALIDA));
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
        for (Map.Entry<Tecla, Comando> entrada : TECLAS.entrySet()) {
            if (entrada.getValue().equals(comando)) {
                return entrada.getKey().texto();
            }
        }
        return null;
    }

    //Pide el nombre en un cuadro de dialogo hasta que no quede vacio.
    @Override
    public String leerNombre() {
        String nombre = "";
        while (nombre.isBlank()) {
            String ingresado = JOptionPane.showInputDialog(null, "Ingresá tu nombre para el ranking:");
            nombre = (ingresado == null) ? "" : ingresado.trim();
        }
        return nombre;
    }

    //Si se cancela el dialogo o no es un numero, lanza NumberFormatException (el menu ya la atrapa).
    @Override
    public long leerSemilla() {
        String ingresado = JOptionPane.showInputDialog(null, "Inserte la semilla:");
        if (ingresado == null) {
            throw new NumberFormatException("Semilla cancelada");
        }
        return Long.parseLong(ingresado.trim());
    }
}