/**
 * Encapsula el resultado de dividir (split) un nodo lleno.
 *
 * Cuando un nodo supera su capacidad máxima (overflow),
 * se divide en dos nodos y la clave del medio (promotedKey)
 * sube al nodo padre.
 *
 * Ejemplo con orden 4 (max 3 claves):
 *   Nodo lleno: [Ana | Juan | Luis | Mia]
 *   → left: [Ana], promotedKey: "Juan", right: [Luis | Mia]
 */
public class SplitResult {

    // La clave que sube al nodo padre tras la división
    String promotedKey;

    // Nodo izquierdo resultante (claves menores al medio)
    Node left;

    // Nodo derecho resultante (claves mayores al medio)
    Node right;

    SplitResult(String promotedKey, Node left, Node right) {
        this.promotedKey = promotedKey;
        this.left = left;
        this.right = right;
    }
}
