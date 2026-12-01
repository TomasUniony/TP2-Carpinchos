package ar.uba.fi.cb100.tps.tp2.modelos.cofres;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import  ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;

public abstract class Cofre implements Entidad{

    public static final char SIMBOLO = 'C';
    private static final String NOMBRE_POR_DEFECTO = "Cofre";
    public static final int PRIORIDAD_DE_DIBUJADO = 2;

    //dejo un ppor defecto por sí en algún momento quiero agregar un cofre que de más o menos puntos
    public static final int PUNTOS_POR_DEFECTO = 100;

    private final int puntos;
    private final String nombre;

    //Cofre que suma los puntos y nombre por defecto
    protected Cofre() {
        this.puntos = PUNTOS_POR_DEFECTO;
        this.nombre = NOMBRE_POR_DEFECTO;
    }

    //Cofre que suma los puntos por defecto
    protected Cofre(String nombre) {
        this.puntos = PUNTOS_POR_DEFECTO;
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cofre no puede ser nulo ni vacio");
        }
        this.nombre = nombre;
    }

    /** 
     * Cofre que suma una cantidad propia de puntos.
     * @param puntos cantidad de puntos que suma el cofre
     * @throws IllegalArgumentException si los puntos son negativos
     */
    protected Cofre(String nombre, int puntos) {
        if (puntos < 0) {
            throw new IllegalArgumentException("Puntos invalidos: " + puntos);
        }
        this.puntos = puntos;
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cofre no puede ser nulo ni vacio");
        }
        this.nombre = nombre;
    }

    /**
     * Abre el cofre, sumando los puntos al heroe y aplicando el efecto del cofre.
     * @param heroe el heroe que abre el cofre
     * @param agenda la agenda del juego
     */
    public final void abrir(Heroe heroe, Agenda agenda) {
        heroe.sumarPuntos(this.puntos);
    }

    //Descripcion de lo que hace este tipo de cofre al abrirse. Por defecto no hace nada, 
    //pero los cofres que tengan un efecto especial deben sobreescribir este método.
    protected abstract String descripcionDelContenido();

    /**
     * Devuelve la descripción del contenido del cofre.
     * @return la descripción del contenido del cofre
     */
    @Override
    public final String mensajeDeInteraccion() {
        return "¡Abriste un cofre! +" + this.puntos + " puntos. " + this.descripcionDelContenido();
    }

    //El símbolo por defecto del cofre es 'C'
    @Override
    public char simbolo() { return SIMBOLO; }

    @Override
    public String getNombre(){
        return this.nombre;
    }

    @Override
    public int prioridadDeDibujado(){
        return PRIORIDAD_DE_DIBUJADO;
    }
}