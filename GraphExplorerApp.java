package proyectofinal_v2;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GraphExplorerApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        GraphExplorerController controller = new GraphExplorerController();
        Scene scene = controller.createScene();
        
        stage.setTitle("Graph Explorer - Optimizador Logístico de Centros de Servicio");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        
        stage.show();
        
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("  GRAPH EXPLORER - Sistema de Optimización Logística");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("Aplicación iniciada correctamente.");
        System.out.println("\nFuncionalidades disponibles:");
        System.out.println("  ✓ Algoritmo de Dijkstra (Iterativo y Recursivo)");
        System.out.println("  ✓ Algoritmo de Floyd-Warshall");
        System.out.println("  ✓ Algoritmo de Prim (MST)");
        System.out.println("  ✓ Árbol AVL para gestión de inventario");
        System.out.println("  ✓ Visualización de grafos");
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }

    @Override
    public void stop() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("  Aplicación cerrada. ¡Hasta pronto!");
        System.out.println("═══════════════════════════════════════════════════════════");
    }

    public static void main(String[] args) {
        launch(args);
    }
}