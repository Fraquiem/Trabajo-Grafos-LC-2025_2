import java.util.*;

public class main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== SOLUCIÓN FINAL: DIJKSTRA vs BELLMAN-FORD ===");
        System.out.println("Por: Emanuel - Algoritmos de Grafos");
        System.out.println("================================================");

        // Leer entrada del usuario
        System.out.println("\nIngrese los datos del grafo:");
        System.out.print("Número total de nodos (n): ");
        int n = scanner.nextInt();

        System.out.print("Número total de caminos (m): ");
        int m = scanner.nextInt();

        System.out.println("\nIngrese " + m + " líneas con formato: u v d c");
        System.out.println("Donde u=origen, v=destino, d=distancia, c=víctimas en destino");

        // Inicializar estructuras
        Dubi_El_Asesino_Dijkstra grafoDijkstra = new Dubi_El_Asesino_Dijkstra(n);
        Dubi_El_Asesino_BF grafoBF = new Dubi_El_Asesino_BF(n);
        List<Aldea> listAldeas = new ArrayList<>();
        int[] victimasNodos = new int[n];

        // Leer aristas
        System.out.println();
        for (int i = 0; i < m; i++) {
            System.out.print("Arista " + (i + 1) + " (u v d c): ");
            int u = scanner.nextInt();
            int v = scanner.nextInt();
            int d = scanner.nextInt();
            int c = scanner.nextInt();

            // Crear aldea y añadir a ambos grafos
            Aldea aldea = new Aldea(v, d, u, c);
            grafoDijkstra.añadirVecino(aldea, u);
            grafoBF.añadirVecino(aldea);
            listAldeas.add(aldea);

            // Guardar víctimas del nodo destino
            victimasNodos[v] = c;
        }

        // Preguntar origen y destino
        System.out.print("\nNodo de origen: ");
        int origen = scanner.nextInt();

        System.out.print("Nodo de destino: ");
        int destino = scanner.nextInt();

        System.out.println("\n=== EJECUTANDO ALGORITMOS ===");

        // Ejecutar Dijkstra
        System.out.println("Ejecutando Dijkstra...");
        Dubi_El_Asesino_Dijkstra.ResultadoDijkstra resultDijkstra =
            grafoDijkstra.distanciaMasCortaPenestraConResultado(origen, destino);

        // Ejecutar Bellman-Ford
        System.out.println("Ejecutando Bellman-Ford...");
        Dubi_El_Asesino_BF.ResultadoBF resultBF =
            grafoBF.masVictimasCampanamanConResultado(origen, destino, listAldeas);

        // Mostrar resultados en formato de tabla
        System.out.println("\n=== RESULTADOS ===");
        System.out.printf("%-15s %-25s %-10s %-10s%n", "Algoritmo", "Camino", "Distancia", "Víctimas");
        System.out.println("---------------------------------------------------------------");

        System.out.printf("%-15s %-25s %-10d %-10d%n",
            "Dijkstra", resultDijkstra.camino.toString(),
            resultDijkstra.distancia, resultDijkstra.victimas);

        System.out.printf("%-15s %-25s %-10d %-10d%n",
            "Bellman-Ford", resultBF.camino.toString(),
            calcularDistanciaTotal(resultBF.camino, listAldeas), resultBF.victimas);

        // Generar visualizaciones
        System.out.println("\n=== GENERANDO VISUALIZACIONES ===");

        // Visualización del grafo completo
        generarVisualizacionCompleta(listAldeas, n, "grafo_entrada");

        // Visualización de Dijkstra
        generarVisualizacionCamino(listAldeas, n, resultDijkstra.camino,
            "dijkstra_resultado", "DIJKSTRA - Camino Más Corto",
            resultDijkstra.distancia, resultDijkstra.victimas);

        // Visualización de Bellman-Ford
        generarVisualizacionCamino(listAldeas, n, resultBF.camino,
            "bellman_ford_resultado", "BELLMAN-FORD - Más Víctimas",
            calcularDistanciaTotal(resultBF.camino, listAldeas), resultBF.victimas);

        System.out.println("\n=== ARCHIVOS GENERADOS ===");
        System.out.println("📊 grafo_entrada.png - Grafo completo de entrada");
        System.out.println("🔵 dijkstra_resultado.png - Camino más corto (Dijkstra)");
        System.out.println("🔴 bellman_ford_resultado.png - Camino con más víctimas (Bellman-Ford)");
        System.out.println("\n¡Proceso completado exitosamente!");

        scanner.close();
    }

    // Método auxiliar para calcular distancia total de un camino
    private static int calcularDistanciaTotal(List<Integer> camino, List<Aldea> aristas) {
        int distanciaTotal = 0;
        for (int i = 0; i < camino.size() - 1; i++) {
            int from = camino.get(i);
            int to = camino.get(i + 1);
            for (Aldea arista : aristas) {
                if (arista.origen == from && arista.destino == to) {
                    distanciaTotal += arista.distancia;
                    break;
                }
            }
        }
        return distanciaTotal;
    }

    // Método para generar visualización del grafo completo
    private static void generarVisualizacionCompleta(List<Aldea> aristas, int n, String nombreArchivo) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(nombreArchivo + ".dot"))) {
            writer.println("digraph Grafo {");
            writer.println("    rankdir=LR;");
            writer.println("    node [shape=circle, style=filled, fillcolor=lightblue, fontsize=12];");
            writer.println("    edge [fontsize=10];");
            writer.println("    label=\"GRAFO DE ENTRADA\\nComparación: Dijkstra vs Bellman-Ford\";");
            writer.println("    labelloc=t;");
            writer.println("    fontsize=16;");
            writer.println("    fontname=\"Arial Bold\";");
            writer.println("");

            // Crear nodos
            for (int i = 0; i < n; i++) {
                writer.println("    " + i + " [label=\"" + i + "\"];");
            }
            writer.println("");

            // Crear aristas
            for (Aldea arista : aristas) {
                writer.printf("    %d -> %d [label=\"d:%d\\nv:%d\"];%n",
                    arista.origen, arista.destino, arista.distancia, arista.victimas);
            }

            writer.println("}");
            ejecutarGraphviz(nombreArchivo);
        } catch (java.io.IOException e) {
            System.err.println("Error generando visualización: " + e.getMessage());
        }
    }

    // Método para generar visualización con camino resaltado
    private static void generarVisualizacionCamino(List<Aldea> aristas, int n, List<Integer> camino,
                                                   String nombreArchivo, String titulo, int distancia, int victimas) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(nombreArchivo + ".dot"))) {
            writer.println("digraph Grafo {");
            writer.println("    rankdir=LR;");
            writer.println("    node [shape=circle, style=filled, fontsize=12];");
            writer.println("    edge [fontsize=10];");
            writer.println("    label=\"" + titulo + "\\nCamino: " + camino + "\\nDistancia Total: " + distancia + " | Víctimas Totales: " + victimas + "\";");
            writer.println("    labelloc=t;");
            writer.println("    fontsize=14;");
            writer.println("    fontname=\"Arial Bold\";");
            writer.println("");

            // Crear nodos con colores especiales para el camino
            for (int i = 0; i < n; i++) {
                if (camino.contains(i)) {
                    if (i == camino.get(0)) {
                        writer.println("    " + i + " [label=\"" + i + "\\n(INICIO)\", fillcolor=green];");
                    } else if (i == camino.get(camino.size() - 1)) {
                        writer.println("    " + i + " [label=\"" + i + "\\n(FIN)\", fillcolor=red];");
                    } else {
                        writer.println("    " + i + " [label=\"" + i + "\", fillcolor=yellow];");
                    }
                } else {
                    writer.println("    " + i + " [label=\"" + i + "\", fillcolor=lightgray];");
                }
            }
            writer.println("");

            // Crear aristas con colores especiales para el camino
            Set<String> aristasDelCamino = new HashSet<>();
            for (int i = 0; i < camino.size() - 1; i++) {
                aristasDelCamino.add(camino.get(i) + "->" + camino.get(i + 1));
            }

            for (Aldea arista : aristas) {
                String aristaStr = arista.origen + "->" + arista.destino;
                if (aristasDelCamino.contains(aristaStr)) {
                    writer.printf("    %d -> %d [label=\"d:%d\\nv:%d\", color=red, penwidth=3, fontcolor=red];%n",
                        arista.origen, arista.destino, arista.distancia, arista.victimas);
                } else {
                    writer.printf("    %d -> %d [label=\"d:%d\\nv:%d\", color=gray];%n",
                        arista.origen, arista.destino, arista.distancia, arista.victimas);
                }
            }

            writer.println("}");
            ejecutarGraphviz(nombreArchivo);
        } catch (java.io.IOException e) {
            System.err.println("Error generando visualización: " + e.getMessage());
        }
    }

    // Método para ejecutar Graphviz
    private static void ejecutarGraphviz(String nombreArchivo) {
        try {
            ProcessBuilder pb = new ProcessBuilder("dot", "-Tpng", nombreArchivo + ".dot", "-o", nombreArchivo + ".png");
            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                System.out.println("✓ Generado: " + nombreArchivo + ".png");
            } else {
                System.err.println("✗ Error generando: " + nombreArchivo + ".png");
            }
        } catch (java.io.IOException | InterruptedException e) {
            System.err.println("Error ejecutando Graphviz: " + e.getMessage());
        }
    }
}