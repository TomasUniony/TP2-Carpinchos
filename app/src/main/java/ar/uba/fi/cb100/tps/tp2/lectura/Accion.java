package ar.uba.fi.cb100.tps.tp2.lectura;

public enum Accion {
    MOVER(-1), ABRIR_INVENTARIO(-1), ESPERAR(-1), GUARDAR(-1), SALIR(-1), INVALIDA(-1),
    ITEM1(0), ITEM2(1), ITEM3(2), ITEM4(3), ITEM5(4),
    ITEM6(5), ITEM7(6), ITEM8(7), ITEM9(8);

    private final int indiceDeItem;

    Accion(int indiceDeItem) {
        this.indiceDeItem = indiceDeItem;
    }

    //Indice (desde 0) del item que representa, o -1 si no es una accion de item.
    public int indiceDeItem() {
        return this.indiceDeItem;
    }
}