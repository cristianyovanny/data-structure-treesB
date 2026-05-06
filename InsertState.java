/**
 * Estado mutable compartido durante la inserción recursiva.
 *
 * Se pasa por referencia entre llamadas recursivas para saber:
 * - Si la clave fue efectivamente insertada (no era duplicada).
 * - Si ocurrió al menos un overflow/split durante el proceso.
 */
public class InsertState {

    // Indica si la clave fue insertada exitosamente
    boolean inserted = false;

    // Indica si hubo overflow en algún nodo durante la inserción
    boolean hadOverflow = false;
}
