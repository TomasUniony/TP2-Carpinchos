package ar.uba.fi.cb100.tps.tp2.ventana.vista;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.Accion;
import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.Efecto;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EfectosActivos;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.Ranking;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;


public class VistaPorConsola implements VistaDeJuego{

    public VistaPorConsola(){
    }

    /**
     * Imprime el tablero del juego en la consola, mostrando la energía restante y los puntos del héroe.
     * @param plano El plano del juego que contiene las celdas.
     * @param heroe El héroe que se encuentra en el plano.
     * @throws IllegalArgumentException si el plano o el héroe son nulos
     */
    @Override
    public void imprimirTablero(Plano plano, Heroe heroe) {
        System.out.println("\n=== ENERGÍA RESTANTE: " + heroe.energia() + " | PUNTOS: " + heroe.getPuntos() + " ===");

        boolean ocultar = heroe.efectos().ocultaEnemigos();

        for (int i = 0; i < plano.cantidadFilas(); i++) {
            for (int j = 0; j < plano.cantidadColumna(); j++) {
                System.out.print(plano.celda(new Posicion(i, j)).simbolo(ocultar));
            }
            System.out.println();
        }
    }

    /**
     * Imprime un mensaje en la consola.
     * @param mensaje El mensaje a imprimir.
     */
    @Override
    public void imprimirMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    /**
     * Imprime el resultado del juego en la consola.
     * @param victoria true si el jugador ganó, false si perdió.
     */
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
    @Override
    public void imprimirInventario(Inventario inventario) {
        List<Item> items = inventario.getItemsOrdenados();

        System.out.println("--- INVENTARIO ---");
        if (items.isEmpty()) {
            System.out.println("(vacio)");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ") " + item.getNombre() + " x" + inventario.cantidad(item));
        }
    }

    /**
     * Imprime los efectos activos del heroe y cuantos pasos le quedan a cada uno.
     * @param heroe heroe cuyos efectos se muestran
     * @param agenda agenda que permite calcular cuantos pasos le quedan a cada efecto
     * @throws IllegalArgumentException si el heroe o la agenda son nulos
     */
    @Override
    public void imprimirEfectosActivos(EfectosActivos efectos, Agenda agenda) {
        System.out.println("--- EFECTOS ACTIVOS ---");
        if (efectos.estaVacio()) {
            System.out.println("(ninguno)");
            return;
        }
        efectos.comoMapa().entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Efecto::id)))
                .forEach(entrada -> {
                    long restantes = entrada.getValue() - agenda.getPasoActual();
                    System.out.println(entrada.getKey().getNombre() + ": " + restantes
                            + (restantes == 1 ? " paso" : " pasos"));
                });
    }

    /**
     * Imprime los controles del juego en la consola.
     * @param entrada EntradaDeJuego que contiene los comandos y sus descripciones.
     * @throws IllegalArgumentException si la entrada es nula
     */
    @Override
    public void imprimirControles(EntradaDeJuego entrada) {
        System.out.print("Controles:");
        System.out.print("  ");
        System.out.print("Arriba: " + entrada.descripcionDe(Comando.mover(Direccion.ARRIBA)));
        System.out.print("  ");
        System.out.print("Abajo: " + entrada.descripcionDe(Comando.mover(Direccion.ABAJO)));
        System.out.print("  ");
        System.out.print("Izquierda: " + entrada.descripcionDe(Comando.mover(Direccion.IZQUIERDA)));
        System.out.print("  ");
        System.out.print("Derecha: " + entrada.descripcionDe(Comando.mover(Direccion.DERECHA)));
        System.out.print("  ");
        System.out.println("Esperar: " + entrada.descripcionDe(Comando.accion(Accion.ESPERAR)));
        System.out.print("  ");
        System.out.print("Inventario: " + entrada.descripcionDe(Comando.accion(Accion.ABRIR_INVENTARIO)));
        System.out.print("  ");
        System.out.print("Guardar: " + entrada.descripcionDe(Comando.accion(Accion.GUARDAR)));
        System.out.print("  ");
        System.out.println("Salir:     " + entrada.descripcionDe(Comando.accion(Accion.SALIR)));
    }

    /**
     * Imprime el ranking en consola como una tabla.
     * @param entradas entradas del ranking, ya ordenadas de mayor a menor puntaje
     */
    @Override
    public void imprimirRanking(List<EntradaDeRanking> entradas) { //"=".repeat(54) -> actua como separador
        System.out.println("\n" + "=".repeat(54));           //"%-5s %-15s %8s   %-10s %s%n" -> formato
        System.out.println("                  RANKING - TOP " + Ranking.CANTIDAD_A_MOSTRAR);
        System.out.println("=".repeat(54));

        if (entradas.isEmpty()) {
            System.out.println("Todavía no hay partidas registradas.");
        } else {
            System.out.printf("%-5s %-15s %8s   %-10s %s%n", "Pos.", "Jugador", "Puntaje", "Dificultad", "Fecha");
            System.out.println("-".repeat(54));
            for (int i = 0; i < entradas.size(); i++) {
                EntradaDeRanking e = entradas.get(i);
                System.out.printf("%-5s %-15s %8s   %-10s %s%n", (i + 1) + ".", e.nombre(), e.puntaje(),
                        e.dificultad().nombreDificultad(), e.fecha());
            }
        }
        System.out.println("=".repeat(54));
    }

    @Override
    public void imprimirMenuPrincipal(EntradaDeJuego entrada) {
        System.out.println("\n=============================");
        System.out.println("       La fuga de la mazmorra        ");
        System.out.println("=============================");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM1)) + ") Jugar");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM2)) + ") Dificultades");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM3)) + ") Semilla");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM4)) + ") Ranking");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.SALIR)) + ") Salir");
        System.out.print("Seleccioná una opción: ");
    }

    @Override
    public void imprimirMenuDificultades(Dificultad actual, EntradaDeJuego entrada) {
        System.out.println("\n--- SELECCIÓN DE DIFICULTAD ---");
        System.out.println("Dificultad actual: " + actual);
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM1)) + ") Fácil");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM2)) + ") Medio");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM3)) + ") Difícil");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.SALIR)) + ") Volver al Menú Principal");
        System.out.print("Seleccioná una dificultad: ");
    }

    @Override
    public void imprimirMenuSemilla(Long actual, EntradaDeJuego entrada) {
        System.out.println("\n--- SELECCIÓN DE SEMILLA ---");
        System.out.println("Semilla actual: " + actual);
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM1)) + ") Cambiar semilla");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM2)) + ") Conservar semilla");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.ITEM3)) + ") Quitar semilla");
        System.out.println(entrada.descripcionDe(Comando.accion(Accion.SALIR)) + ") Volver al Menu Principal");
    }

    @Override
    public void imprimirPedidoDeSemilla() {
        System.out.println("\nInserte la semilla: ");
    }

    @Override 
    public void imprimirRetomarPartida(EntradaDeJuego entrada){
        imprimirMensaje("Hay una partida guardada. "
                + entrada.descripcionDe(Comando.accion(Accion.ITEM1)) + ") Retomarla  "
                + entrada.descripcionDe(Comando.accion(Accion.ITEM2)) + ") Empezar una nueva");
    }
}