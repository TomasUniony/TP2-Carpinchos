package ar.uba.fi.cb100.tps.tp2.modelos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.efectos.EfectosActivos;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Entidad;

public class Heroe implements Entidad {

    private static final int PRIORIDAD_DE_DIBUJADO = 0;
    private static final String NOMBRE_POR_DEFECTO = "Heroe";

    private int energia;
    private final String nombre;
    private Posicion posicionActual;
    private final Inventario inventario = new Inventario();
    private int puntos = 0;
    private final EfectosActivos efectosActivos = new EfectosActivos();
    public static char SIMBOLO = 'E';

    public Heroe(Posicion pos, int energiaInicial) {
        if (energiaInicial <= 0) {
            throw new IllegalArgumentException("Energia inicial invalida: " + energiaInicial);
        }
        this.posicionActual = pos;
        this.energia = energiaInicial;
        this.nombre = NOMBRE_POR_DEFECTO;
    }

    public Heroe(Posicion pos, int energiaInicial, String nombre) {
        if (energiaInicial <= 0) {
            throw new IllegalArgumentException("Energia inicial invalida: " + energiaInicial);
        }
        this.posicionActual = pos;
        this.energia = energiaInicial;
        this.nombre = nombre;
    }

    public int energia() {
        return this.energia;
    }

    public Posicion posicion() {
        return this.posicionActual;
    }

    public Inventario getInventario() {
        return this.inventario;
    }

    
    public void sumarPuntos(int puntos){
        this.puntos += puntos;
    }

    public int getPuntos(){
        return this.puntos;
    }

    public void agregarEnergia(int energia){
        if (energia <= 0) {
            throw new IllegalArgumentException("Energia a agregar invalida: " + energia);
        }
        this.energia += energia;
    }

    public void quitarEnergia(int energia) {
        if (energia <= 0) {
            throw new IllegalArgumentException("Energia a quitar invalida: " + energia);
        }
        this.energia = Math.max(0, this.energia - energia);
    }

    public boolean tieneEnergia() {
        return this.energia != 0;
    }

    public void movimiento(Direccion dir) {
        this.posicionActual = this.posicionActual.desplazar(dir);
    }

    public EfectosActivos efectos() {
        return this.efectosActivos;
    }
    
    public void cambiarDePlano(Posicion posicion){
        this.posicionActual = posicion;
    }

    //El símbolo por defecto 
    @Override
    public char simbolo() { 
        return SIMBOLO; 
    }

    @Override
    public String getNombre(){
        return this.nombre;
    }

    @Override
    public boolean interaccion(Heroe heroe, Agenda agenda){
        return false;
    }

    @Override
    public int prioridadDeDibujado(){
        return PRIORIDAD_DE_DIBUJADO;
    }
}
