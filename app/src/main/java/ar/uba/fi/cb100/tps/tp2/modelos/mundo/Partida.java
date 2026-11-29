package ar.uba.fi.cb100.tps.tp2.modelos.mundo;

import java.util.Scanner;

import ar.uba.fi.cb100.tps.tp2.generador.GeneradorDeLaberinto;
import ar.uba.fi.cb100.tps.tp2.modelos.Agenda;
import ar.uba.fi.cb100.tps.tp2.modelos.Configuracion;
import ar.uba.fi.cb100.tps.tp2.modelos.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;

public class Partida {
    private static final int ENERGIA_INICIAL_POR_DEFECTO = 100;

    private final Mazmorra mazmorra;
    private final Heroe heroe;
    private Plano planoActual;
    private boolean victoria;
    private final Agenda agenda;
    private long pasos;

    public Partida (GeneradorDeLaberinto generadorDeLaberinto, Configuracion configuracion) {
        this.agenda = new Agenda();
        this.pasos = 0;
        this.mazmorra = new Mazmorra(generadorDeLaberinto, configuracion); //genera la mazmorra
        this.planoActual = this.mazmorra.planoInicial(); //se trae el plano inicial
        this.heroe = new Heroe(this.planoActual.posicionEntrada(), ENERGIA_INICIAL_POR_DEFECTO);
        this.planoActual.celda(this.planoActual.posicionEntrada()).cargarContenido(this.heroe); //se carga la celda con el heroe
        this.victoria = false;
    }

    public boolean finalizada() {
        return this.victoria || !this.heroe.tieneEnergia();
    };
    
    /**
     * Avanza un paso en la partida.
     * @param pasos Cantidad de pasos a avanzar.
     */
    private void avanzarPaso() {
        this.pasos++;
        this.agenda.ejecutarHasta(this.pasos);
    }


    /**
     * Usa un item del inventario. Si el heroe no lo tiene, no pasa nada. Si lo tiene cuenta como paso
     * @param item item a usar
     */
    public void usarItem(Item item) {
        if (!this.heroe.getInventario().quitar(item)) {
            return;
        }
        this.avanzarPaso();
        item.usar(this.heroe, this.agenda);
    }

    private static void menuInventario(Scanner scanner, Partida partida) {
        Inventario inventario = partida.heroe().getInventario();
        List<Item> items = inventario.itemsOrdenados();

        VistaConsola.imprimirInventarioNumerado(items, inventario);
        if (items.isEmpty()) {
            return;
        }

        System.out.print("Numero de item a usar (0 para volver): ");
        try {
            int eleccion = Integer.parseInt(scanner.nextLine().trim());
            if (eleccion == 0) {
                return;
            }
            if (eleccion < 1 || eleccion > items.size()) {
                System.out.println("Numero invalido.");
                return;
            }
            partida.usarItem(items.get(eleccion - 1));
        } catch (NumberFormatException e) {
            System.out.println("Entrada invalida.");
        }
    }

    public void ejecutarTurno(String entrada) {
        if(entrada.length() != 1) { //solo se acepta un caracter de entrada
            return;
        }

        Direccion direccion = Direccion.teclaIngresada(entrada.charAt(0));

        if (direccion == null) { //si el caracter ingresado es distinto al solicitado,
            return;              //direccion devuelve null y no se realiza el movimiento
        }

        Posicion posicionActual = this.heroe.posicion();
        Posicion posicionDestino = this.heroe.posicion().desplazar(direccion);  //se obtiene la posicion destino (no se mueve el heroe)

        if (posicionDestino.fila() >= planoActual.cantidadFilas() || posicionDestino.columna() >= planoActual.cantidadColumna()) {
            return;
        }

        Celda celdaActual = this.planoActual.celda(posicionActual); //se obtiene la celda actual
        Celda celdaDestino = this.planoActual.celda(posicionDestino); //se obtiene la celda destino
        Terreno terreno = celdaDestino.terreno();


//        boolean puedePisar = terreno.esTransitable() || (this.heroe.efectos().permitePisar(terreno)
//                && !this.planoActual.esBorde(posicionDestino));

        if (/*puedePisar*/ terreno == Terreno.PARED || posicionDestino.fila() >= planoActual.cantidadFilas()
                || posicionDestino.columna() >= planoActual.cantidadColumna()) { //si no es transitable volver
            return;
        } else if (!celdaDestino.estaVacia()) { //CAMBIAR, LO QUE PASARIA SI CONTIENE UNA ENTIDAD
            celdaDestino.vaciarContenido();
        }

        this.avanzarPaso(); //se verifica el movimiento -> avanza el paso
        celdaActual.vaciarContenido(); //se saca al heroe de la celda

        heroe.movimiento(direccion); //se mueve al heroe
        celdaDestino.cargarContenido(this.heroe);

//        int costo = this.heroe.efectos().costoDe(terreno);
        this.heroe.quitarEnergia(terreno.costoEnergia()/*costo*/); //se quita la energia

        if (terreno == Terreno.ESCALERA || terreno == Terreno.PASILLO) {
//            Conexion conexion = this.mazmorra.buscarConexion(this.planoActual, posicionDestino);
            Plano planoDestino = mazmorra.obtenerPlanoDestino(this.planoActual, posicionDestino);
            if (planoDestino != null) {
                Posicion posicionPlanoDestino = mazmorra.obtenerPosicionDestino(this.planoActual, posicionDestino);

                if (terreno == Terreno.PASILLO) {
                    if (posicionDestino.columna() == planoActual.cantidadColumna() - 1) {
                        posicionPlanoDestino = posicionPlanoDestino.desplazar(Direccion.DERECHA);
                    } else {
                        posicionPlanoDestino = posicionPlanoDestino.desplazar(Direccion.IZQUIERDA);
                    }
                }

                this.planoActual.celda(posicionDestino).vaciarContenido(); //se saca al heroe de la celda de pasillo y escalera, porque se transporta al otro plano
                this.planoActual = planoDestino;
                this.heroe.cambiarDePlano(posicionPlanoDestino);
                this.planoActual.celda(posicionPlanoDestino).cargarContenido(this.heroe); //Se carga el heroe en la celda, asi se puede visualizar en la consola.
            }
        }

        if (terreno == Terreno.SALIDA) {
            this.victoria = true;
        }
    }

    public Plano planoActual() {
        return this.planoActual;
    }

    public Heroe heroe() {
        return this.heroe;
    }

    public boolean victoria() {
        return this.victoria;
    }

}
