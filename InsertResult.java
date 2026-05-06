/**
 * Resultado final que retorna el método público insert().
 * Resume lo que ocurrió durante la operación de inserción.
 */
public class InsertResult {

    // true si la clave fue insertada; false si era duplicada
    boolean inserted;

    // true si hubo al menos un split durante la inserción
    boolean hadOverflow;

    InsertResult(boolean inserted, boolean hadOverflow) {
        this.inserted = inserted;
        this.hadOverflow = hadOverflow;
    }
}
