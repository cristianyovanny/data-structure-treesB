import java.util.Scanner;

/**
 * Clase principal del programa.
 * Presenta el menú interactivo y gestiona las operaciones del Árbol B:
 *   1. Visualizar árbol
 *   2. Insertar nombre
 *   3. Buscar nombre
 *   4. Eliminar nombre
 *   5. Salir
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("============================================");
        System.out.println("     LABORATORIO 3 - ÁRBOL B   ");
        System.out.println("     Estructura de Datos - 5to Semestre");
        System.out.println("============================================\n");

        // Solicitar y validar el orden del árbol antes de comenzar
        int order = askOrder(sc);
        BTree tree = new BTree(order);

        // Mostrar resumen de las restricciones del árbol creado
        int maxKeys = order - 1;
        int minKeysNonRoot = (int) Math.ceil(order / 2.0) - 1;
        System.out.println("\nÁrbol B de orden " + order + " inicializado correctamente.");
        System.out.println("  -> Máximo de claves por nodo:              " + maxKeys);
        System.out.println("  -> Mínimo de claves por nodo (no raíz):    " + minKeysNonRoot);
        System.out.println("  -> El árbol inicia vacío. Todas las inserciones son manuales.\n");

        int option;
        do {
            showMenu();
            option = readInt(sc, "Seleccione una opción: ");
            System.out.println();

            switch (option) {

                case 1:
                    // --- VISUALIZAR ÁRBOL ---
                    System.out.println("=== VISUALIZACIÓN DEL ÁRBOL B ===");
                    if (tree.isEmpty()) {
                        System.out.println("El árbol está vacío. Inserte nombres para empezar.");
                    } else {
                        tree.printByLevels();
                    }
                    break;

                case 2:
                    // --- INSERTAR NOMBRE ---
                    String toInsert = readString(sc, "Ingrese el nombre a insertar: ");
                    System.out.println("\n=== INSERTANDO '" + toInsert + "' ===");

                    InsertResult insResult = tree.insert(toInsert);

                    if (!insResult.inserted) {
                        System.out.println("AVISO: La clave '" + toInsert
                                + "' ya existe en el árbol. No se permiten duplicados.");
                    } else if (insResult.hadOverflow) {
                        System.out.println("Inserción completada CON split (overflow resuelto).");
                    } else {
                        System.out.println("Inserción directa completada (sin split).");
                    }
                    break;

                case 3:
                    // --- BUSCAR NOMBRE ---
                    String toSearch = readString(sc, "Ingrese el nombre a buscar: ");
                    System.out.println("\n=== BUSCANDO '" + toSearch + "' ===");

                    boolean found = tree.search(toSearch);

                    if (found) {
                        System.out.println("RESULTADO: La clave '" + toSearch
                                + "' SI existe dentro del árbol.");
                    } else {
                        System.out.println("RESULTADO: La clave '" + toSearch
                                + "' NO existe dentro del árbol.");
                    }
                    break;

                case 4:
                    // --- ELIMINAR NOMBRE ---
                    String toDelete = readString(sc, "Ingrese el nombre a eliminar: ");
                    System.out.println("\n=== ELIMINANDO '" + toDelete + "' ===");

                    DeleteResult delResult = tree.delete(toDelete);

                    if (!delResult.deleted) {
                        System.out.println("Error: " + delResult.caseApplied);
                    } else {
                        System.out.println("Eliminación exitosa.");
                        System.out.println("Caso aplicado: " + delResult.caseApplied);
                    }
                    break;

                case 5:
                    // --- SALIR ---
                    System.out.println("Saliendo del programa. Hasta luego!");
                    break;

                default:
                    System.out.println("Opción inválida. Por favor seleccione entre 1 y 5.");
            }

            System.out.println();

        } while (option != 5);

        sc.close();
    }

    /**
     * Solicita el orden del árbol y valida que esté entre 4 y 9 (inclusive).
     * El laboratorio exige este rango específico.
     */
    private static int askOrder(Scanner sc) {
        int order;
        do {
            order = readInt(sc, "Ingrese el orden del Árbol B (entre 4 y 9 inclusive): ");
            if (order < 4 || order > 9) {
                System.out.println("  El orden debe ser mayor que 3 y menor que 10. Intente de nuevo.");
            }
        } while (order < 4 || order > 9);
        return order;
    }

    /**
     * Imprime el menú principal de opciones.
     */
    private static void showMenu() {
        System.out.println("=====================================");
        System.out.println("          MENU - ARBOL B             ");
        System.out.println("=====================================");
        System.out.println("  1. Visualizar arbol");
        System.out.println("  2. Insertar nombre");
        System.out.println("  3. Buscar nombre");
        System.out.println("  4. Eliminar nombre");
        System.out.println("  5. Salir");
        System.out.println("=====================================");
    }

    /**
     * Lee un número entero desde consola.
     * Si la entrada no es un número, pide que se vuelva a ingresar.
     */
    private static int readInt(Scanner sc, String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Entrada invalida. Por favor ingrese un numero entero.");
            }
        }
    }

    /**
     * Lee una cadena de texto no vacía desde consola.
     * Si la entrada está vacía, pide que se vuelva a ingresar.
     */
    private static String readString(Scanner sc, String message) {
        String input;
        do {
            System.out.print(message);
            input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("  El nombre no puede estar vacio. Intentelo de nuevo.");
            }
        } while (input.isEmpty());
        return input;
    }
}
