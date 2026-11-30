package ar.uba.fi.cb100.tps.tp2.salida.vista;

import java.util.List;

import ar.uba.fi.cb100.tps.tp2.lectura.Accion;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.salida.VistaDeJuego;

public class VistaPorConsola implements VistaDeJuego{

    public VistaPorConsola(){
    }

    @Override
    public void imprimirTablero(Plano plano, Heroe heroe) {
        System.out.println("\n=== ENERGÍA RESTANTE: " + heroe.energia() + " | PUNTOS: " + heroe.getPuntos() + " ===");

        for (int f = 0; f < plano.cantidadFilas(); f++) {
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                System.out.print(plano.celda(new Posicion(f, c)).simbolo());
            }
            System.out.println(); // salto de línea al finalizar cada fila
        }
    }

    @Override
    public void imprimirMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void imprimirResultado(boolean victoria) {
        System.out.println(victoria
                ? "\n¡Lograste escapar de la mazmorra!"
                : "\n¡Has perdido! Te quedaste sin energía.");
    }

    /**
     * Imprime el inventario del héroe en la consola.
     * @param inventario El inventario del héroe.
     * @param items La lista de items que se encuentran en el inventario.
     */
    public void imprimirInventario(Inventario inventario) {
        List<Item> items = inventario.getItemsOrdenados();

        System.out.println("--- INVENTARIO ---");
        if (items.isEmpty()) {
            System.out.println("(vacio)");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ") " + item.getId() + " x" + inventario.cantidad(item));
        }
    }

    public void imprimirControles(EntradaDeJuego entrada) {
        System.out.println("Controles:");
        System.out.println("  Arriba:    " + entrada.descripcionDe(Comando.mover(Direccion.ARRIBA)));
        System.out.println("  Abajo:     " + entrada.descripcionDe(Comando.mover(Direccion.ABAJO)));
        System.out.println("  Izquierda: " + entrada.descripcionDe(Comando.mover(Direccion.IZQUIERDA)));
        System.out.println("  Derecha:   " + entrada.descripcionDe(Comando.mover(Direccion.DERECHA)));
        System.out.println("  Inventario: " + entrada.descripcionDe(Comando.accion(Accion.ABRIR_INVENTARIO)));
        System.out.println("  Salir:     " + entrada.descripcionDe(Comando.accion(Accion.SALIR)));
    }
}