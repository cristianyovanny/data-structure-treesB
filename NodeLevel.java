/**
 * Estructura auxiliar usada durante la impresión del árbol por niveles (BFS).
 * Asocia un nodo con su nivel de profundidad dentro del árbol.
 *
 * Nivel 0 → raíz
 * Nivel 1 → hijos de la raíz
 * Nivel 2 → nietos de la raíz, etc.
 */
public class NodeLevel {

    Node node;  // El nodo en sí
    int level;  // Profundidad del nodo en el árbol

    NodeLevel(Node node, int level) {
        this.node = node;
        this.level = level;
    }
}
