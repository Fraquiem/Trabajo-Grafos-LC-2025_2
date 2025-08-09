import java.io.*;
import java.util.*;

public class GraphvizGenerator {
    
    /**
     * Genera un archivo DOT para visualizar el grafo completo
     */
    public static void generarGrafoDOT(List<Aldea> aristas, int cantNodos, String nombreArchivo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo + ".dot"))) {
            writer.println("digraph Grafo {");
            writer.println("    rankdir=LR;");  // Layout de izquierda a derecha
            writer.println("    node [shape=circle, style=filled, fillcolor=lightblue];");
            writer.println("    edge [fontsize=10];");
            writer.println("");
            
            // Crear nodos
            for (int i = 0; i < cantNodos; i++) {
                writer.println("    " + i + " [label=\"Aldea " + i + "\"];");
            }
            writer.println("");
            
            // Crear aristas
            for (Aldea arista : aristas) {
                writer.printf("    %d -> %d [label=\"d:%d v:%d\", weight=%d];%n", 
                    arista.origen, 
                    arista.destino, 
                    arista.distancia, 
                    arista.victimas,
                    arista.distancia);
            }
            
            writer.println("}");
            System.out.println("Archivo DOT generado: " + nombreArchivo + ".dot");
        } catch (IOException e) {
            System.err.println("Error al generar archivo DOT: " + e.getMessage());
        }
    }
    
    /**
     * Genera un archivo DOT resaltando el camino encontrado
     */
    public static void generarGrafoConCamino(List<Aldea> aristas, int cantNodos, 
                                           List<Integer> camino, String nombreArchivo, 
                                           String algoritmo, int victimas) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo + ".dot"))) {
            writer.println("digraph Grafo {");
            writer.println("    rankdir=LR;");
            writer.println("    node [shape=circle, style=filled];");
            writer.println("    edge [fontsize=10];");
            writer.println("    label=\"" + algoritmo + " - Víctimas: " + victimas + "\\nCamino: " + camino + "\";");
            writer.println("    labelloc=t;");
            writer.println("    fontsize=14;");
            writer.println("");
            
            // Crear nodos con colores especiales para el camino
            for (int i = 0; i < cantNodos; i++) {
                if (camino.contains(i)) {
                    if (i == camino.get(0)) {
                        writer.println("    " + i + " [label=\"Aldea " + i + "\\n(INICIO)\", fillcolor=green];");
                    } else if (i == camino.get(camino.size() - 1)) {
                        writer.println("    " + i + " [label=\"Aldea " + i + "\\n(FIN)\", fillcolor=red];");
                    } else {
                        writer.println("    " + i + " [label=\"Aldea " + i + "\", fillcolor=yellow];");
                    }
                } else {
                    writer.println("    " + i + " [label=\"Aldea " + i + "\", fillcolor=lightgray];");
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
                    writer.printf("    %d -> %d [label=\"d:%d v:%d\", color=red, penwidth=3, fontcolor=red];%n", 
                        arista.origen, arista.destino, arista.distancia, arista.victimas);
                } else {
                    writer.printf("    %d -> %d [label=\"d:%d v:%d\", color=gray];%n", 
                        arista.origen, arista.destino, arista.distancia, arista.victimas);
                }
            }
            
            writer.println("}");
            System.out.println("Archivo DOT con camino generado: " + nombreArchivo + ".dot");
        } catch (IOException e) {
            System.err.println("Error al generar archivo DOT: " + e.getMessage());
        }
    }
    
    /**
     * Genera la imagen PNG a partir del archivo DOT
     */
    public static void generarImagen(String nombreArchivo) {
        try {
            ProcessBuilder pb = new ProcessBuilder("dot", "-Tpng", nombreArchivo + ".dot", "-o", nombreArchivo + ".png");
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                System.out.println("Imagen generada: " + nombreArchivo + ".png");
            } else {
                System.err.println("Error al generar imagen. Código de salida: " + exitCode);
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Error al ejecutar Graphviz: " + e.getMessage());
        }
    }
    
    /**
     * Método conveniente para generar DOT e imagen en un solo paso
     */
    public static void visualizarGrafo(List<Aldea> aristas, int cantNodos, String nombreArchivo) {
        generarGrafoDOT(aristas, cantNodos, nombreArchivo);
        generarImagen(nombreArchivo);
    }
    
    /**
     * Método conveniente para visualizar grafo con camino resaltado
     */
    public static void visualizarGrafoConCamino(List<Aldea> aristas, int cantNodos, 
                                              List<Integer> camino, String nombreArchivo, 
                                              String algoritmo, int victimas) {
        generarGrafoConCamino(aristas, cantNodos, camino, nombreArchivo, algoritmo, victimas);
        generarImagen(nombreArchivo);
    }
}