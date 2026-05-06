import java.util.ArrayList;
import java.util.List;

/**
 * Representa un nodo dentro del Árbol B.
 * Cada nodo almacena una lista de claves (nombres) y
 * una lista de punteros hacia sus nodos hijos.
 */
public class Node {

    // Lista de claves (nombres) almacenadas en este nodo
    List<String> keys;

    // Lista de punteros a los nodos hijos
    // Un nodo con k claves tiene exactamente k+1 hijos (si no es hoja)
    List<Node> children;

    // Indica si el nodo es una hoja (no tiene hijos)
    boolean isLeaf;

    public Node(boolean isLeaf) {
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
        this.children = new ArrayList<>();
    }

    /**
     * Representación visual del nodo: [clave1 | clave2 | clave3]
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < keys.size(); i++) {
            sb.append(keys.get(i));
            if (i < keys.size() - 1) {
                sb.append(" | ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
