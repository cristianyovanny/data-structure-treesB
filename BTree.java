

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Implementación del Árbol B de orden m.
 *
 * Propiedades que se mantienen en todo momento:
 *   - Cada nodo tiene máximo (m-1) claves y m hijos.
 *   - Cada nodo no raíz tiene mínimo ⌈m/2⌉-1 claves.
 *   - Todas las hojas están al mismo nivel.
 *   - Las claves dentro de cada nodo están en orden ascendente (alfabético).
 *   - No se permiten claves duplicadas.
 *
 * Operaciones implementadas:
 *   - insert()      → Inserción con split y promoción.
 *   - search()      → Búsqueda recursiva top-down.
 *   - delete()      → Eliminación con los 4 casos del árbol B.
 *   - printByLevels() → Impresión BFS por niveles.
 */
public class BTree {

    private final int order;  // Orden m del árbol (máximo de hijos por nodo)
    private Node root;

    // Almacena el descripción del último caso de eliminación aplicado
    private String deletionCase;

    public BTree(int order) {
        this.order = order;
        this.root = null;
    }

    public boolean isEmpty() {
        return root == null;
    }

    // =========================================================
    // INSERCIÓN
    // Basada en el ejemplo original del repositorio (adaptada a String)
    // =========================================================

    /**
     * Inserta una nueva clave (nombre) en el árbol.
     * Las claves siempre se insertan en hojas.
     * Si hay overflow, se realiza un split y se promueve la clave media.
     */
    public InsertResult insert(String key) {

        // Caso especial: árbol vacío → crear la raíz con la primera clave
        if (root == null) {
            root = new Node(true);
            root.keys.add(key);
            return new InsertResult(true, false);
        }

        InsertState state = new InsertState();
        SplitResult split = insertRecursive(root, key, state);

        // Si la clave era duplicada, no se insertó
        if (!state.inserted) {
            return new InsertResult(false, false);
        }

        // Si la raíz fue dividida, crear una nueva raíz con la clave promovida
        if (split != null) {
            Node newRoot = new Node(false);
            newRoot.keys.add(split.promotedKey);
            newRoot.children.add(split.left);
            newRoot.children.add(split.right);
            root = newRoot;
            System.out.println("   [Split en raíz] Nueva raíz creada con clave: '"
                    + split.promotedKey + "'");
        }

        return new InsertResult(true, state.hadOverflow);
    }

    /**
     * Inserción recursiva. Desciende hasta la hoja correcta,
     * inserta la clave y propaga los splits hacia arriba si es necesario.
     */
    private SplitResult insertRecursive(Node node, String key, InsertState state) {

        // Encontrar la posición donde debería ir la clave
        int pos = findPosition(node, key);

        // Verificar si la clave ya existe en este nodo (sin duplicados)
        if (pos < node.keys.size() && node.keys.get(pos).equalsIgnoreCase(key)) {
            state.inserted = false;
            return null;
        }

        if (node.isLeaf) {
            // Insertar en la hoja manteniendo el orden alfabético
            insertSorted(node.keys, key);
            state.inserted = true;

            // Verificar si el nodo se llenó (overflow)
            if (node.keys.size() >= order) {
                state.hadOverflow = true;
                System.out.println("   [Overflow] El nodo " + node
                        + " superó la capacidad (max " + (order - 1)
                        + " claves). Realizando split...");
                return splitNode(node);
            }

            return null; // Inserción directa sin problemas
        }

        // Nodo interno: bajar recursivamente al hijo correcto
        SplitResult childSplit = insertRecursive(node.children.get(pos), key, state);

        if (!state.inserted) return null;

        // Si el hijo se dividió, incorporar la clave promovida en este nodo
        if (childSplit != null) {
            node.keys.add(pos, childSplit.promotedKey);
            node.children.set(pos, childSplit.left);
            node.children.add(pos + 1, childSplit.right);

            System.out.println("   [Promoción] Clave '" + childSplit.promotedKey
                    + "' sube al nodo padre.");

            // Verificar si este nodo también entró en overflow
            if (node.keys.size() >= order) {
                state.hadOverflow = true;
                System.out.println("   [Overflow] El nodo padre también se llenó. Realizando split...");
                return splitNode(node);
            }
        }

        return null;
    }

    /**
     * Encuentra la primera posición i donde key <= keys[i].
     * Esa posición indica tanto dónde insertar como qué hijo visitar.
     */
    private int findPosition(Node node, String key) {
        int i = 0;
        // Avanzar mientras la clave sea mayor que la clave actual del nodo
        while (i < node.keys.size() && key.compareToIgnoreCase(node.keys.get(i)) > 0) {
            i++;
        }
        return i;
    }

    /**
     * Inserta la clave en la lista manteniendo el orden alfabético ascendente.
     */
    private void insertSorted(List<String> keys, String key) {
        int i = 0;
        while (i < keys.size() && key.compareToIgnoreCase(keys.get(i)) > 0) {
            i++;
        }
        keys.add(i, key); // Insertar en la posición correcta
    }

    /**
     * Divide un nodo lleno en dos y retorna la clave del medio para promover.
     *
     * Ejemplo con orden 4 → nodo [Ana | Juan | Luis | Mia]:
     *   mid = 1 → promovido = "Juan"
     *   left = [Ana]   right = [Luis | Mia]
     */
    private SplitResult splitNode(Node node) {
        int total = node.keys.size();
        int mid = (total - 1) / 2; // Índice de la clave que sube

        String promoted = node.keys.get(mid);

        Node left = new Node(node.isLeaf);
        Node right = new Node(node.isLeaf);

        // Claves antes del medio → nodo izquierdo
        for (int i = 0; i < mid; i++) {
            left.keys.add(node.keys.get(i));
        }

        // Claves después del medio → nodo derecho
        for (int i = mid + 1; i < total; i++) {
            right.keys.add(node.keys.get(i));
        }

        // Si no es hoja, redistribuir también los hijos
        if (!node.isLeaf) {
            // Los primeros mid+1 hijos van a la izquierda
            for (int i = 0; i <= mid; i++) {
                left.children.add(node.children.get(i));
            }
            // Los hijos restantes van a la derecha
            for (int i = mid + 1; i < node.children.size(); i++) {
                right.children.add(node.children.get(i));
            }
        }

        System.out.println("   [Split resultado] " + left
                + " | Promovido: '" + promoted + "' | " + right);
        return new SplitResult(promoted, left, right);
    }

    // =========================================================
    // BÚSQUEDA
    // =========================================================

    /**
     * Busca una clave en el árbol. Retorna true si existe, false si no.
     */
    public boolean search(String key) {
        return searchRecursive(root, key);
    }

    /**
     * Búsqueda recursiva top-down.
     * En cada nodo, compara la clave y decide si bajó por el hijo correcto.
     */
    private boolean searchRecursive(Node node, String key) {
        if (node == null) return false;

        int pos = findPosition(node, key);

        // ¿Encontramos la clave exactamente en este nodo?
        if (pos < node.keys.size() && node.keys.get(pos).equalsIgnoreCase(key)) {
            return true;
        }

        // Si llegamos a una hoja sin encontrarla, no existe
        if (node.isLeaf) return false;

        // Continuar búsqueda en el hijo correspondiente
        return searchRecursive(node.children.get(pos), key);
    }

    // =========================================================
    // ELIMINACIÓN
    // Implementa los 4 casos de eliminación del Árbol B:
    //   Caso 1  → Eliminar de hoja sin causar underflow
    //   Caso 2a → Underflow: rotar/prestar de un hermano con claves de sobra
    //   Caso 2b → Underflow: fusionar con hermano (ninguno tiene claves de sobra)
    //   Caso 3  → La clave está en nodo interno: reemplazar con predecesor
    // =========================================================

    /** Mínimo de claves permitidas en un nodo no raíz: ⌈m/2⌉ - 1 */
    private int minKeys() {
        return (int) Math.ceil(order / 2.0) - 1;
    }

    /** Un nodo tiene underflow si tiene menos claves que el mínimo permitido */
    private boolean hasUnderflow(Node node) {
        return node.keys.size() < minKeys();
    }

    /**
     * Elimina una clave del árbol y reporta qué caso fue aplicado.
     */
    public DeleteResult delete(String key) {
        if (root == null) {
            return new DeleteResult(false, "El árbol está vacío.");
        }

        // Verificar si la clave existe antes de intentar eliminar
        if (!search(key)) {
            return new DeleteResult(false, "La clave '" + key + "' no existe en el árbol.");
        }

        // Por defecto asumimos Caso 1 (puede ser reemplazado por 2a, 2b o 3)
        deletionCase = "Caso 1: Eliminación simple de hoja (sin underflow)";

        deleteRecursive(root, key);

        // Ajuste post-eliminación: si la raíz quedó vacía pero tiene hijos,
        // el único hijo se convierte en la nueva raíz (ocurre tras fusiones encadenadas)
        if (root != null && root.keys.isEmpty() && !root.isLeaf) {
            System.out.println("   [Ajuste de raíz] La raíz quedó sin claves. "
                    + "El hijo único asciende a raíz.");
            root = root.children.get(0);
        }

        // Si la raíz es hoja y quedó vacía, el árbol ahora está vacío
        if (root != null && root.keys.isEmpty() && root.isLeaf) {
            root = null;
        }

        System.out.println("\n>> Caso resuelto: " + deletionCase);
        return new DeleteResult(true, deletionCase);
    }

    /**
     * Eliminación recursiva.
     * Desciende el árbol buscando la clave y aplica el caso correspondiente.
     */
    private void deleteRecursive(Node node, String key) {
        int pos = findPosition(node, key);
        boolean keyInThisNode = pos < node.keys.size()
                && node.keys.get(pos).equalsIgnoreCase(key);

        if (keyInThisNode) {
            if (node.isLeaf) {
                // ---------------------------------------------------
                // CASO 1 o 2: La clave está en una hoja → eliminar.
                // Si hay underflow, el padre lo detecta en fixUnderflow.
                // ---------------------------------------------------
                System.out.println("   Clave '" + key + "' encontrada en hoja. Eliminando...");
                node.keys.remove(pos);

            } else {
                // ---------------------------------------------------
                // CASO 3: La clave está en un nodo interno.
                // No se puede eliminar directamente sin romper el árbol.
                // Solución: reemplazar con el PREDECESOR (mayor clave
                // del subárbol izquierdo) y luego eliminar ese predecesor.
                // ---------------------------------------------------
                System.out.println(">> Caso 3 detectado: '" + key + "' está en un nodo interno.");
                deletionCase = "Caso 3: Clave en nodo interno (reemplazo por predecesor)";

                // El predecesor es el valor más a la derecha del subárbol izquierdo
                String pred = getRightmostKey(node.children.get(pos));
                System.out.println("   Predecesor encontrado: '" + pred
                        + "'. Reemplazando '" + key + "' con '" + pred + "'.");

                // Reemplazar la clave actual con el predecesor
                node.keys.set(pos, pred);

                // Ahora eliminar el predecesor de su posición original (hoja)
                deleteRecursive(node.children.get(pos), pred);

                // Verificar si el hijo izquierdo entró en underflow tras la eliminación
                fixUnderflow(node, pos);
            }

        } else {
            // La clave no está en este nodo → bajar al hijo correcto
            if (node.isLeaf) {
                // No debería ocurrir si search() ya confirmó que existe
                return;
            }

            System.out.println("   Descendiendo al hijo " + pos + " del nodo " + node + "...");
            deleteRecursive(node.children.get(pos), key);

            // Verificar si el hijo visitado entró en underflow
            fixUnderflow(node, pos);
        }
    }

    /**
     * Obtiene la clave más a la derecha de un subárbol (el mayor valor).
     * Se usa en Caso 3 para encontrar el predecesor de una clave interna.
     */
    private String getRightmostKey(Node node) {
        // Bajar siempre por el hijo más a la derecha hasta llegar a la hoja
        while (!node.isLeaf) {
            node = node.children.get(node.children.size() - 1);
        }
        return node.keys.get(node.keys.size() - 1);
    }

    /**
     * Verifica si el hijo childIdx del padre tiene underflow y lo corrige.
     * Determina cuál de los sub-casos (2a o 2b) aplica.
     */
    private void fixUnderflow(Node parent, int childIdx) {
        Node child = parent.children.get(childIdx);

        // Sin underflow → Caso 1, nada que hacer
        if (!hasUnderflow(child)) {
            return;
        }

        System.out.println("   [Underflow] El nodo " + child + " tiene " + child.keys.size()
                + " claves (mínimo requerido: " + minKeys() + ").");

        // --- Intentar préstamo del HERMANO IZQUIERDO (Caso 2a) ---
        if (childIdx > 0) {
            Node leftSibling = parent.children.get(childIdx - 1);
            if (leftSibling.keys.size() > minKeys()) {
                // El hermano izquierdo tiene claves de sobra → rotar
                System.out.println(">> Caso 2a: El hermano izquierdo tiene claves disponibles."
                        + " Realizando préstamo (rotación).");
                deletionCase = "Caso 2a: Préstamo del hermano izquierdo (rotación)";
                borrowFromLeft(parent, childIdx);
                return;
            }
        }

        // --- Intentar préstamo del HERMANO DERECHO (Caso 2a) ---
        if (childIdx < parent.children.size() - 1) {
            Node rightSibling = parent.children.get(childIdx + 1);
            if (rightSibling.keys.size() > minKeys()) {
                // El hermano derecho tiene claves de sobra → rotar
                System.out.println(">> Caso 2a: El hermano derecho tiene claves disponibles."
                        + " Realizando préstamo (rotación).");
                deletionCase = "Caso 2a: Préstamo del hermano derecho (rotación)";
                borrowFromRight(parent, childIdx);
                return;
            }
        }

        // --- Ningún hermano puede prestar → FUSIÓN (Caso 2b) ---
        System.out.println(">> Caso 2b: Ningún hermano tiene claves de sobra."
                + " Realizando fusión (merge).");
        deletionCase = "Caso 2b: Fusión de nodos (merge)";

        if (childIdx > 0) {
            // Fusionar con el hermano izquierdo
            mergeNodes(parent, childIdx - 1);
        } else {
            // Fusionar con el hermano derecho (cuando childIdx == 0)
            mergeNodes(parent, childIdx);
        }
    }

    /**
     * CASO 2a (préstamo del hermano izquierdo):
     * La clave separadora del padre baja al hijo (al frente).
     * La última clave del hermano izquierdo sube al padre.
     *
     * Antes:                          Después:
     *   Padre: [... | B | ...]          Padre: [... | A | ...]
     *   HermIzq: [... | A]   Hijo: []   HermIzq: [...]  Hijo: [B]
     */
    private void borrowFromLeft(Node parent, int childIdx) {
        Node child = parent.children.get(childIdx);
        Node leftSibling = parent.children.get(childIdx - 1);

        // La clave separadora del padre (entre hermano y hijo) baja al inicio del hijo
        child.keys.add(0, parent.keys.get(childIdx - 1));

        // La última clave del hermano izquierdo sube al padre (reemplaza la separadora)
        parent.keys.set(childIdx - 1, leftSibling.keys.remove(leftSibling.keys.size() - 1));

        // Si son nodos internos, el último hijo del hermano izquierdo pasa al hijo
        if (!child.isLeaf) {
            child.children.add(0, leftSibling.children.remove(leftSibling.children.size() - 1));
        }

        System.out.println("   [Rotación ← →] Nodo actualizado: " + child
                + " | Padre actualizado: " + parent);
    }

    /**
     * CASO 2a (préstamo del hermano derecho):
     * La clave separadora del padre baja al hijo (al final).
     * La primera clave del hermano derecho sube al padre.
     *
     * Antes:                           Después:
     *   Padre: [... | B | ...]           Padre: [... | C | ...]
     *   Hijo: []   HermDer: [C | ...]    Hijo: [B]   HermDer: [...]
     */
    private void borrowFromRight(Node parent, int childIdx) {
        Node child = parent.children.get(childIdx);
        Node rightSibling = parent.children.get(childIdx + 1);

        // La clave separadora del padre (entre hijo y hermano) baja al final del hijo
        child.keys.add(parent.keys.get(childIdx));

        // La primera clave del hermano derecho sube al padre (reemplaza la separadora)
        parent.keys.set(childIdx, rightSibling.keys.remove(0));

        // Si son nodos internos, el primer hijo del hermano derecho pasa al hijo
        if (!child.isLeaf) {
            child.children.add(rightSibling.children.remove(0));
        }

        System.out.println("   [Rotación → ←] Nodo actualizado: " + child
                + " | Padre actualizado: " + parent);
    }

    /**
     * CASO 2b (fusión/merge):
     * Fusiona el hijo en posición leftChildIdx con el hijo en posición leftChildIdx+1.
     * La clave separadora del padre baja al nodo fusionado.
     * El nodo derecho desaparece, reduciendo en 1 las claves del padre.
     *
     * Antes:                                     Después:
     *   Padre: [... | SEP | ...]                   Padre: [...]
     *   HijoIzq: [A]   HijoDer: [C]                HijoIzq: [A | SEP | C]
     */
    private void mergeNodes(Node parent, int leftChildIdx) {
        Node leftChild = parent.children.get(leftChildIdx);
        Node rightChild = parent.children.get(leftChildIdx + 1);

        // La clave separadora del padre baja al nodo izquierdo
        String separator = parent.keys.remove(leftChildIdx);
        leftChild.keys.add(separator);
        System.out.println("   Clave separadora '" + separator
                + "' del padre baja al nodo fusionado.");

        // Todas las claves del nodo derecho pasan al izquierdo
        leftChild.keys.addAll(rightChild.keys);

        // Si son nodos internos, los hijos del nodo derecho también pasan al izquierdo
        if (!leftChild.isLeaf) {
            leftChild.children.addAll(rightChild.children);
        }

        // El nodo derecho se elimina del padre (ya no es necesario)
        parent.children.remove(leftChildIdx + 1);

        System.out.println("   [Merge] Nodo fusionado resultante: " + leftChild);
    }

    // =========================================================
    // IMPRESIÓN POR NIVELES (BFS - Breadth First Search)
    // =========================================================

    /**
     * Imprime el árbol nivel por nivel usando una cola (BFS).
     * Permite visualizar la estructura jerárquica del árbol.
     *
     * Ejemplo de salida:
     *   Nivel 0: [Juan]
     *   Nivel 1: [Ana | Carlos]  [Luis | Mia]
     */
    public void printByLevels() {
        Queue<NodeLevel> queue = new LinkedList<>();
        queue.add(new NodeLevel(root, 0));

        int currentLevel = -1;

        while (!queue.isEmpty()) {
            NodeLevel current = queue.poll();

            // Cuando cambia el nivel, imprimir encabezado en nueva línea
            if (current.level != currentLevel) {
                if (currentLevel != -1) System.out.println(); // Salto de línea del nivel anterior
                currentLevel = current.level;
                System.out.print("  Nivel " + currentLevel + ":  ");
            }

            // Imprimir el nodo actual
            System.out.print(current.node + "  ");

            // Encolar los hijos si el nodo no es hoja
            if (!current.node.isLeaf) {
                for (Node child : current.node.children) {
                    queue.add(new NodeLevel(child, current.level + 1));
                }
            }
        }

        System.out.println(); // Salto de línea final
    }
}
