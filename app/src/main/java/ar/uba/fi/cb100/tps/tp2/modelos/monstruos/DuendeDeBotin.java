package ar.uba.fi.cb100.tps.tp2.modelos.monstruos;

import ar.uba.fi.cb100.tps.tp2.eventos.Agenda;
import ar.uba.fi.cb100.tps.tp2.lectura.Direccion;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.CatalogoDeCofres;
import ar.uba.fi.cb100.tps.tp2.modelos.cofres.Cofre;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Plano;
import ar.uba.fi.cb100.tps.tp2.modelos.mundo.Terreno;
import ar.uba.fi.cb100.tps.tp2.modelos.Heroe;
import ar.uba.fi.cb100.tps.tp2.modelos.Posicion;

import java.util.Random;

/**
 * Monstruo que intenta escapar del héroe manteniendo su dirección
 * hasta encontrar un obstáculo
 * Si el héroe lo alcanza, entrega una recompensa al azar
 * y desaparece del plano.
 */
public class DuendeDeBotin extends Monstruo {
    private static final String[] RECOMPENSAS = {
            "COFRE_DE_PUNTOS",
            "ZAPATOS_DE_AGUA",
            "POCION_DE_ENERGIA",
            "CAPA_DE_INTANGIBILIDAD"
    };

    private final Random azar;
    private final CatalogoDeCofres catalogo;
    private Direccion direccionActual;
    private String recompensa;

    /**
     * Crea un duende de botín en su posición inicial
     * 
     * @param posicionInicial posición inicial del monstruo
     * @param azar            generador de números aleatorios
     * @throws IllegalArgumentException si la posición o el
     *                                  generador son nulos
     */
    public DuendeDeBotin(Posicion posicionInicial, Random azar) {
        super(posicionInicial);
        if (azar == null) {
            throw new IllegalArgumentException("Azar nulo");
        }
        this.azar = azar;
        this.catalogo = new CatalogoDeCofres();
    }

    /**
     * Entrega una recompensa al azar al héroe
     * 
     * @param heroe  héroe que alcanza al monstruo
     * @param agenda agenda de eventos de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        String nombre = RECOMPENSAS[azar.nextInt(RECOMPENSAS.length)];
        Cofre cofre = catalogo.crear(nombre);
        cofre.interaccion(heroe, agenda);
        this.recompensa = cofre.mensajeDeInteraccion();
    }

    @Override
    protected String descripcionDelAtaque() {
        return "Atrapaste al " + getNombre() + ". " + this.recompensa;
    }

    /**
     * Entrega el botín y permite que el monstruo sea retirado
     * del plano
     * 
     * @param heroe  héroe que interactua con el mostruo
     * @param agenda agenda de eventos de la partida
     * @return true si entrega su recompensa; false si esta inactivo
     */
    @Override
    public boolean interaccion(Heroe heroe, Agenda agenda) {
        boolean estabaActivo = getEstado() == EstadoMonstruo.ACTIVO;
        super.interaccion(heroe, agenda); // si estaba activo, da la recompensa y arma el mensaje
        if (estabaActivo) {
            dormir();
        }
        return estabaActivo;
    }

    /**
     * Mantiene la dirección de movimiento mientras pueda avanzar
     * Si encuentra un obstáculo, elige otra dirección que lo aleje lo máximo
     * posible del héroe
     * si no puede avanzar en ninguna dirección, permanece en su posición actual
     * 
     * @param plano plano en el que se encuentra el monstruo
     * @param heroe posición del héroe
     * @return posición de destino
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        Posicion actual = getPosicionActual();

        if (actual.equals(heroe)) {
            return actual;
        }

        if (direccionActual == null || !puedeAvanzar(plano, actual, direccionActual)) {
            direccionActual = elegirDireccion(plano, actual, heroe);
        }

        if (direccionActual == null) {
            return actual;
        }

        return actual.desplazar(direccionActual);

    }

    /**
     * Elige la dirección que más aleja al monstruo del héroe.
     *
     * @param plano  plano en el que se encuentra el monstruo
     * @param actual posición actual del monstruo
     * @param heroe  posición del héroe
     * @return dirección elegida o null si no puede avanzar
     */
    private Direccion elegirDireccion(Plano plano, Posicion actual, Posicion heroe) {
        Direccion elegida = null;
        int distanciaMaxima = -1;

        for (Direccion direccion : Direccion.values()) {
            if (puedeAvanzar(plano, actual, direccion)) {
                Posicion destino = actual.desplazar(direccion);
                int distancia = distanciaEntre(destino, heroe);

                if (distancia > distanciaMaxima) {
                    distanciaMaxima = distancia;
                    elegida = direccion;
                }
            }
        }
        return elegida;
    }

    /**
     * Calcula la distancia Manhattan entre dos posiciones
     * 
     * @param origen  posición de origen
     * @param destino posición de destino
     * @return suma de las diferencias absolutas de filas y columnas
     */
    private int distanciaEntre(Posicion origen, Posicion destino) {
        return Math.abs(origen.fila() - destino.fila()) + Math.abs(origen.columna() - destino.columna());
    }

    /**
     * Verifica si el monstruo puede avanzar hacia una celda vecina
     * 
     * @param plano     plano en el que se encuentra el monstruo
     * @param origen    posición desde la que se desplaza
     * @param direccion dirección en la que intenta avanzar
     * @return true si la celda de destino es transitable y no es
     *         una escalera ni un pasillo, devuelve false en caso contrario.
     */
    private boolean puedeAvanzar(Plano plano, Posicion origen, Direccion direccion) {
        Posicion destino = origen.desplazar(direccion);

        return !destino.equals(origen) && plano.contiene(destino)
                && plano.esTransitable(destino)
                && plano.terreno(destino) != Terreno.ESCALERA
                && plano.terreno(destino) != Terreno.PASILLO;
    }

    public Direccion direccionActual() {
        return this.direccionActual;
    }

    public void restaurarDireccion(Direccion direccion) {
        this.direccionActual = direccion;
    }

    /**
    * Devuelve el nombre del monstruo.
    *
    * @return nombre del monstruo
    */
   @Override
   public String getNombre() {
        return "Duende de botín";
   }
}
