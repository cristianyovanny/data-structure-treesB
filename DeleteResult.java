

/**
 * Resultado de la operación de eliminación.
 * Indica si la clave fue eliminada y cuál caso se resolvió.
 *
 * Casos posibles según la teoría de Árboles B:
 *   Caso 1  → Eliminación simple de hoja (sin underflow)
 *   Caso 2a → Underflow resuelto por préstamo (rotación con hermano)
 *   Caso 2b → Underflow resuelto por fusión (merge con hermano)
 *   Caso 3  → Clave en nodo interno (reemplazo por predecesor/sucesor)
 */
public class DeleteResult {

    // true si la clave existía y fue eliminada correctamente
    boolean deleted;

    // Descripción del caso que fue aplicado
    String caseApplied;

    DeleteResult(boolean deleted, String caseApplied) {
        this.deleted = deleted;
        this.caseApplied = caseApplied;
    }
}
