package ar.uba.fi.cb100.tps.tp2.partida;

import java.util.List;

import ar.uba.fi.cb100.tps.tp2.lectura.Comando;
import ar.uba.fi.cb100.tps.tp2.lectura.EntradaDeJuego;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.persistencia.GestorPartida;
import ar.uba.fi.cb100.tps.tp2.ventana.VistaDeJuego;

public class BucleDeJuego{
    private final Partida partida;
    private final EntradaDeJuego entrada;
    private final VistaDeJuego vista;

    public BucleDeJuego(Partida partida, EntradaDeJuego entrada, VistaDeJuego vista){
        this.partida = partida;
        this.entrada = entrada;
        this.vista = vista;
    }

    public void jugar() {
        long pasoMostrado = -1;

        while (!this.partida.finalizada()) {
            if (this.partida.pasos() != pasoMostrado) {
                this.vista.imprimirTablero(this.partida.planoActual(), this.partida.heroe());
                for(String mensaje : this.partida.getMensajes()){
                    this.vista.imprimirMensaje(">> " + mensaje);
                }
                this.vista.imprimirEfectosActivos(this.partida.heroe().efectos(), this.partida.agenda());
                this.vista.imprimirControles(entrada);
                pasoMostrado = this.partida.pasos();
            }


            Comando comando = this.entrada.leerComando();
            switch (comando.accion()) {
                case MOVER -> this.partida.mover(comando.direccion());
                case ESPERAR -> this.partida.esperar();
                case ABRIR_INVENTARIO -> usarItem();
                case GUARDAR -> guardar();
                case SALIR -> {
                    this.vista.imprimirMensaje("Saliste de la partida.");
                    return;
                }
                default -> this.vista.imprimirMensaje("Comando invalido.");
            }
        }

        if (this.partida.pasos() != pasoMostrado) {
            this.vista.imprimirTablero(this.partida.planoActual(), this.partida.heroe());
        }
        
        this.vista.imprimirResultado(this.partida.victoria());
    }

    //Guarda la partida y sigue jugando. Si falla el disco, avisa sin cortar el juego.
    private void guardar() {
        GestorPartida.guardar(this.partida);
        this.vista.imprimirMensaje("Partida guardada.");
    }

    //Muestra el inventario y usa el item que elija el jugador.
    private void usarItem() {
        Inventario inventario = this.partida.heroe().getInventario();
        List<Item> items = inventario.getItemsOrdenados();

        this.vista.imprimirInventario(inventario);
        if (items.isEmpty()) {
            return;
        }

        Item elegido = this.entrada.elegirItem(items);
        if (elegido == null) {
            this.vista.imprimirMensaje("Numero invalido.");
            return;
        }
        this.partida.usarItem(elegido);
    }
}