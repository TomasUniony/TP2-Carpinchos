package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import java.util.List;
import java.util.Scanner;

import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;

public class VistaConsola {

    private static final char CHAR_ABRIR_INVENTARIO = 'u';
    private static final char CHAR_SALIR = 'q';
    
    public static void imprimirTablero(Plano plano, Posicion posHeroe, int energia) {
        System.out.println("\n=== ENERGÍA RESTANTE: " + energia + " ===");

        for (int f = 0; f < plano.cantidadFilas(); f++) {
            for (int c = 0; c < plano.cantidadColumna(); c++) {
                Posicion posActual = new Posicion(f, c);
                char caracter = plano.celda(posActual).simbolo();

                System.out.print(caracter);
            }
            System.out.println();//salto de línea al finalizar cada fila
        }
    }

    /**
     * Imprime el inventario del héroe en la consola.
     * @param inventario El inventario del héroe.
     * @param items La lista de items que se encuentran en el inventario.
     */
    public static void imprimirInventario(Inventario inventario) {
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

    /**
     * Muestra un menú para que el jugador seleccione un item del inventario y lo use.
     * @param scanner El scanner para leer la entrada del usuario.
     * @param partida La partida actual.
     */
    private static void menuInventario(Scanner scanner, Partida partida) {
        Inventario inventario = partida.heroe().getInventario();
        List<Item> items = inventario.getItemsOrdenados();

        VistaConsola.imprimirInventario(inventario);
        if (items.isEmpty()) {
            return;
        }

        System.out.print("Numero de item a usar: ");
        try {
            String entrada = scanner.nextLine().trim();
            if (entrada.length() != 1) {      // vacio o mas de un caracter
                System.out.println("Entrada invalida.");
                return;
            }

            if(Character.toLowerCase(entrada.charAt(0)) == CHAR_ABRIR_INVENTARIO){
                return;
            }
            int eleccion = Integer.parseInt(entrada);
        
            if (eleccion < 1 || eleccion > items.size()) {
                System.out.println("Numero invalido.");
                return;
            }

            partida.usarItem(items.get(eleccion - 1));
        } catch (NumberFormatException e) {
            System.out.println("Entrada invalida.");
        }
    }
}