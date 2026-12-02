package ar.uba.fi.cb100.tps.tp2.partida;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.cb100.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.tps.tp2.configuracion.Dificultad;
import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.generador.GeneradorDeLaberinto;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Inventario;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;
import ar.uba.fi.cb100.tps.tp2.modelos.items.Item;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.EstadoMonstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.monstruos.Monstruo;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Celda;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Mazmorra;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.tps.tp2.ranking.Puntaje;

public class Partida {
    private static final int ENERGIA_INICIAL_POR_DEFECTO = 100;

    private final Mazmorra mazmorra;
    private final Heroe heroe;
    private Plano planoActual;
    private boolean victoria;
    private final Agenda agenda;
    private long pasos;
    private final Dificultad dificultad;
    private final List<String> mensajes = new ArrayList<>();

    /**
     * Crea una partida con los parámetros especificados.
     * @param generadorDeLaberinto generador de laberinto
     * @param configuracion configuración de la mazmorra
     * @throws IllegalArgumentException si el generador de laberinto o la configuración son nulos
     * @throws IllegalStateException si la mazmorra generada no tiene plano
     */
    public Partida (GeneradorDeLaberinto generadorDeLaberinto, Configuracion configuracion) {
        this.agenda = new Agenda();
        this.pasos = 0;
        this.mazmorra = new Mazmorra(generadorDeLaberinto, configuracion); //genera la mazmorra
        this.planoActual = this.mazmorra.planoInicial(); //se trae el plano inicial
        this.heroe = new Heroe(this.planoActual.posicionEntrada(), ENERGIA_INICIAL_POR_DEFECTO);
        this.heroe.efectos().avisar(this.mensajes::add); //se le pasa la lista de mensajes para que los efectos puedan agregar mensajes
        this.planoActual.celda(this.planoActual.posicionEntrada()).agregar(this.heroe); //se carga la celda con el heroe
        this.victoria = false;
        this.dificultad = configuracion.dificultad();
    }

    /**
     * Retoma una partida guardada con piezas que ya existen.
     * @throws IllegalArgumentException si alguna pieza es nula o los pasos son negativos
     * SOBRECARGA
     */
    public Partida(Mazmorra mazmorra, Plano planoActual, Heroe heroe, Agenda agenda, long pasos, Dificultad dificultad) {
        if (mazmorra == null || planoActual == null || heroe == null || agenda == null || dificultad == null || pasos < 0) {
            throw new IllegalArgumentException("Datos de partida invalidos.");
        }
        this.mazmorra = mazmorra;
        this.planoActual = planoActual;
        this.heroe = heroe;
        this.agenda = agenda;
        this.pasos = pasos;
        this.victoria = false;
        this.dificultad = dificultad;
        this.heroe.efectos().avisar(this.mensajes::add);
        this.planoActual.celda(this.heroe.posicion()).agregar(this.heroe);
    }

    public Mazmorra mazmorra() {
        return this.mazmorra;
    }

    public Dificultad dificultad() {
        return this.dificultad;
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
     * Usa un item del inventario. Si el heroe no lo tiene, no pasa nada. Si lo tiene cuenta como paso.
     * Si el item es pasivo (ejm: plumaDeFenix) no pasa nada.
     * @param item item a usar
     */
    public void usarItem(Item item) {
        if (item.esPasivo() || !this.heroe.getInventario().quitar(item)) {
            return;
        }
        this.avanzarPaso();
        item.usar(this.heroe, this.agenda);
        this.mensajes.add("Usaste " + item.getNombre());
        moverMonstruos();
    }

    /**
     * El heroe espera un turno: no se mueve ni gasta energia, pero pasa el tiempo
     * (corre la agenda) y los monstruos se mueven. Cuenta como un paso.
     */
    public void esperar() {
        if (this.finalizada()) {
            return;
        }
        this.avanzarPaso();
        moverMonstruos();
    }

    /**
     * Mueve al heroe una celda. Si el movimiento no es valido (pared, borde)
     * no cuenta como paso.
     * @param direccion direccion del movimiento (null se ignora)
     * @return true si el heroe se movio
     */
    public boolean mover(Direccion direccion) {
        if (direccion == null) {
            return false;
        }

        Posicion destino = this.heroe.posicion().desplazar(direccion);
        //verifica que la posición a la que me quiero mover está contenida en el plano
        //y que no sea la misma en la que se encuentra el héroe, sino gastaría energia.
        if (!this.planoActual.contiene(destino) || destino.equals(this.heroe.posicion())) {
            return false;
        }

        Celda celdaDestino = this.planoActual.celda(destino);
        Terreno terreno = celdaDestino.terreno();

        //La celda destino es transitable por defecto? hay algún efecto que modifique eso? Es el borde del mapa?
        boolean puedePisar = terreno.esTransitable()
                || (this.heroe.efectos().permitePisar(terreno) && !this.planoActual.esBorde(destino));
        if (!puedePisar) {
            return false;
        }

        this.avanzarPaso();

        this.planoActual.celda(this.heroe.posicion()).quitar(heroe);
        this.heroe.movimiento(direccion);
        celdaDestino.agregar(this.heroe);

        this.resolverInteracciones(celdaDestino);
        this.planoActual.actualizarCelda(destino);
        this.heroe.quitarEnergia(this.heroe.efectos().costoDe(terreno));

        if (!this.heroe.tieneEnergia() && !this.intentarRevivir()) {
            return true; // murio pero si se movio
        }

        if (terreno == Terreno.ESCALERA || terreno == Terreno.PASILLO) {
            this.cruzarConexion(destino, terreno);
        }
        if (terreno == Terreno.SALIDA) {
            this.victoria = true;
        }

        moverMonstruos();

        return true;
    }

    /**
     * Mueve a todos los monstruos activos del plano actual. Si la partida ya finalizó o el heroe tiene un efecto que duerme a los monstruos, no hace nada.
     * @param azar generador de numeros aleatorios (con semilla, para que sea reproducible)
     */
    private void moverMonstruos() {
        if (this.finalizada() || this.heroe.efectos().monstruosDuermen()) {
            return;
        }
        for (Monstruo monstruo : this.planoActual.monstruos()) {
            if (monstruo.getEstado() == EstadoMonstruo.ACTIVO) {
                Posicion antes = monstruo.getPosicionActual();
                monstruo.mover(this.planoActual, this.heroe.posicion());
                this.planoActual.reubicar(monstruo, antes, monstruo.getPosicionActual());

                if (monstruo.getPosicionActual().equals(this.heroe.posicion())) {
                    this.resolverInteracciones(this.planoActual.celda(this.heroe.posicion()));
                    this.planoActual.actualizarCelda(this.heroe.posicion());
                }
            }
        }
    }

    /** Lleva al heroe al otro plano de la conexion que acaba de pisar. */
    private void cruzarConexion(Posicion posicionConexion, Terreno tipo) {
        Plano planoDestino = this.mazmorra.obtenerPlanoDestino(this.planoActual, posicionConexion);
        if (planoDestino == null) {
            return;
        }
        Posicion llegada = this.mazmorra.obtenerPosicionDestino(this.planoActual, posicionConexion);

        if (tipo == Terreno.PASILLO) {
            boolean salePorLaDerecha = posicionConexion.columna() == this.planoActual.cantidadColumna() - 1;
            llegada = llegada.desplazar(salePorLaDerecha ? Direccion.DERECHA : Direccion.IZQUIERDA);
        }

        this.planoActual.celda(posicionConexion).quitar(this.heroe);
        this.planoActual = planoDestino;
        this.heroe.cambiarDePlano(llegada);
        this.planoActual.celda(llegada).agregar(this.heroe);
    }

    
    //Hace interactuar al heroe con las demas entidades de la celda en la que entro.
    private void resolverInteracciones(Celda celda) {
        // contenido() devuelve una copia, asi que se puede quitar mientras se recorre
        for (Entidad entidad : celda.contenido()) {
            if (entidad == this.heroe) {
                continue;
            }

            boolean seConsume = entidad.interaccion(this.heroe, this.agenda); //el mensaje se pide despues de interactuar, si no es el del turno anterior
            String mensaje = entidad.mensajeDeInteraccion(); //partida no sabe como se imprime

            if (mensaje != null) {
                this.mensajes.add(mensaje);
            }
            if (seConsume) {
                celda.quitar(entidad);
            }

        }
    }

    /**
     * Si el heroe no tiene energia, busca en su inventario un item que tenga efecto al morir y lo usa.
     * Si el item funciona, se quita del inventario y el heroe revive con energia.
     * La energia se la agrega resurreccion
     * Si no hay item que funcione, el heroe sigue muerto.
     * @return true si el heroe revive, false si sigue muerto
     */
    private boolean intentarRevivir() {
        Inventario inventario = this.heroe.getInventario();
        for (Item item : inventario.getItemsOrdenados()) {
            if (item.resurreccion(this.heroe, this.agenda)) {
                inventario.quitar(item);
                return true;
            }
        }
        return false;
    }

    /**
     * Arma la entrada de ranking de esta partida.
     * @param nombre nombre del jugador
     * @param fecha fecha en que termino la partida
     * @throws IllegalStateException si la partida todavia no termino
     */
    public EntradaDeRanking entradaDeRanking(String nombre, LocalDate fecha) {
        if (!finalizada()) {
            throw new IllegalStateException("La partida todavia no termino.");
        }
        return new EntradaDeRanking(nombre, puntaje().valor(), this.dificultad, fecha);
    }

    //Getters

    /**
     * @return el puntaje actual: puntos de cofres + energia restante * 2 - pasos
     */
    public Puntaje puntaje() {
        return new Puntaje(this.heroe.getPuntos(), this.heroe.energia(), Math.toIntExact(this.pasos));
    }

    /**
     * Devuelve los mensajes pendientes de mostrar al jugador. Una vez que se llama a este método, los mensajes pendientes se borran.
     * @return lista de mensajes pendientes
     */
    public List<String> getMensajes(){
        List<String> pendientes = new ArrayList<>(this.mensajes);
        //Si no hago esto quedan mensajes viejos.. :c
        this.mensajes.clear();
        return pendientes;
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

    public Agenda agenda() {
        return this.agenda;
    }

    public long pasos() {
        return this.pasos;
    }

}
