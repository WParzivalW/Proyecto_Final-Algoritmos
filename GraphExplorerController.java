package proyectofinal_v2;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GraphExplorerController {

    private Label statusLabel;
    private Label footerStatusLabel;

    private ComboBox<String> dijkstraOriginCombo;
    private ToggleGroup dijkstraMethodGroup;
    private RadioButton rbIterative;
    private RadioButton rbRecursive;
    private TextArea dijkstraResultArea;

    private TextArea floydWarshallResultArea;

    private Label primCostLabel;
    private TextArea primResultArea;

    private StackPane avlVisualizationPane;
    private TextField avlSearchField;
    private ComboBox<String> avlTraversalCombo;
    private TableView<Producto> avlTable;
    private TextArea avlTraversalArea;

    private Label graphNodesLabel;
    private Label graphEdgesLabel;
    private TextArea graphNodesArea;
    private TextArea graphMatrixArea;

    private Graph graph;
    private AvlTree avlTree;
    private AvlView avlView;
    private List<Producto> productosOriginales;
    private ObservableList<Producto> productosObservable;

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f4f4;");

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #2c3e50;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Graph Explorer");
        titleLabel.setTextFill(javafx.scene.paint.Color.WHITE);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Button btnLoadRoutes = new Button("📂 Cargar Rutas (Grafo)");
        btnLoadRoutes.setOnAction(e -> onLoadRoutes());
        
        Button btnLoadInventory = new Button("📦 Cargar Inventario (AVL)");
        btnLoadInventory.setOnAction(e -> onLoadInventory());

        String btnStyle = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;";
        btnLoadRoutes.setStyle(btnStyle);
        btnLoadInventory.setStyle(btnStyle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusLabel = new Label("Esperando archivos...");
        statusLabel.setTextFill(javafx.scene.paint.Color.LIGHTGRAY);

        topBar.getChildren().addAll(titleLabel, spacer, btnLoadRoutes, btnLoadInventory, statusLabel);
        root.setTop(topBar);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabDijkstra = new Tab("Rutas (Dijkstra)", createDijkstraContent());
        
        Tab tabFloyd = new Tab("Conectividad (Floyd-Warshall)", createFloydContent());
        
        Tab tabPrim = new Tab("Optimización (Prim)", createPrimContent());
        
        Tab tabAvl = new Tab("Inventario (Árbol AVL)", createAvlContent());
        
        Tab tabInfo = new Tab("Info del Grafo", createInfoContent());

        tabPane.getTabs().addAll(tabDijkstra, tabFloyd, tabPrim, tabAvl, tabInfo);
        root.setCenter(tabPane);

        HBox footer = new HBox();
        footer.setPadding(new Insets(5));
        footer.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 1 0 0 0;");
        footerStatusLabel = new Label("Listo");
        footer.getChildren().add(footerStatusLabel);
        root.setBottom(footer);

        initializeData();

        return new Scene(root);
    }


    private VBox createDijkstraContent() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox controls = new HBox(15);
        controls.setAlignment(Pos.CENTER_LEFT);

        dijkstraOriginCombo = new ComboBox<>();
        dijkstraOriginCombo.setPromptText("Seleccionar Origen");
        dijkstraOriginCombo.setPrefWidth(200);

        dijkstraMethodGroup = new ToggleGroup();
        rbIterative = new RadioButton("Iterativo");
        rbIterative.setToggleGroup(dijkstraMethodGroup);
        rbIterative.setSelected(true);
        
        rbRecursive = new RadioButton("Recursivo");
        rbRecursive.setToggleGroup(dijkstraMethodGroup);

        Button btnExecute = new Button("Ejecutar Dijkstra");
        btnExecute.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnExecute.setOnAction(e -> onExecuteDijkstra());

        controls.getChildren().addAll(new Label("Origen:"), dijkstraOriginCombo, rbIterative, rbRecursive, btnExecute);

        dijkstraResultArea = new TextArea();
        dijkstraResultArea.setEditable(false);
        dijkstraResultArea.setFont(Font.font("Monospaced", 14));
        VBox.setVgrow(dijkstraResultArea, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Cálculo de Rutas Más Cortas"), controls, dijkstraResultArea);
        return vbox;
    }

    private VBox createFloydContent() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        Button btnExecute = new Button("Calcular Matriz de Distancias (Floyd-Warshall)");
        btnExecute.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white;");
        btnExecute.setOnAction(e -> onExecuteFloydWarshall());

        floydWarshallResultArea = new TextArea();
        floydWarshallResultArea.setEditable(false);
        floydWarshallResultArea.setFont(Font.font("Monospaced", 14));
        VBox.setVgrow(floydWarshallResultArea, Priority.ALWAYS);

        vbox.getChildren().addAll(btnExecute, floydWarshallResultArea);
        return vbox;
    }

    private VBox createPrimContent() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Button btnExecute = new Button("Calcular Árbol de Expansión Mínima (Prim)");
        btnExecute.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        btnExecute.setOnAction(e -> onExecutePrim());

        primCostLabel = new Label("Costo Total: -");
        primCostLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        top.getChildren().addAll(btnExecute, primCostLabel);

        primResultArea = new TextArea();
        primResultArea.setEditable(false);
        primResultArea.setFont(Font.font("Monospaced", 14));
        VBox.setVgrow(primResultArea, Priority.ALWAYS);

        vbox.getChildren().addAll(top, primResultArea);
        return vbox;
    }

    private BorderPane createAvlContent() {
        BorderPane border = new BorderPane();
        border.setPadding(new Insets(10));

        avlVisualizationPane = new StackPane();
        avlVisualizationPane.setStyle("-fx-border-color: #ccc; -fx-background-color: white;");
        avlVisualizationPane.setPrefWidth(500);

        VBox rightPane = new VBox(10);
        rightPane.setPadding(new Insets(0, 0, 0, 10));
        rightPane.setPrefWidth(450);

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        avlSearchField = new TextField();
        avlSearchField.setPromptText("Buscar ID...");
        Button btnSearch = new Button("Buscar");
        btnSearch.setOnAction(e -> onAvlSearch());
        searchBox.getChildren().addAll(avlSearchField, btnSearch);

        HBox tableControls = new HBox(10);
        Button btnSort = new Button("Ordenar ID");
        btnSort.setOnAction(e -> onAvlSortById());
        Button btnReset = new Button("Reset Tabla");
        btnReset.setOnAction(e -> onAvlResetTable());
        tableControls.getChildren().addAll(new Label("Tabla:"), btnSort, btnReset);

        avlTable = new TableView<>();
        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        
        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        
        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        
        TableColumn<Producto, String> colUbi = new TableColumn<>("Ubicación");
        colUbi.setCellValueFactory(new PropertyValueFactory<>("ubicacion"));

        avlTable.getColumns().addAll(colId, colNombre, colStock, colUbi);
        avlTable.setPrefHeight(200);

        HBox traversalBox = new HBox(10);
        traversalBox.setAlignment(Pos.CENTER_LEFT);
        avlTraversalCombo = new ComboBox<>();
        avlTraversalCombo.getItems().addAll("In-order", "Pre-order", "Post-order");
        avlTraversalCombo.getSelectionModel().selectFirst();
        avlTraversalCombo.setOnAction(e -> onAvlTraversalChanged());
        traversalBox.getChildren().addAll(new Label("Recorrido:"), avlTraversalCombo);

        avlTraversalArea = new TextArea();
        avlTraversalArea.setEditable(false);
        avlTraversalArea.setFont(Font.font("Monospaced", 12));
        VBox.setVgrow(avlTraversalArea, Priority.ALWAYS);

        rightPane.getChildren().addAll(
            new Label("Gestión de Inventario"), 
            searchBox, 
            tableControls, 
            avlTable, 
            new Separator(),
            traversalBox, 
            avlTraversalArea
        );

        SplitPane split = new SplitPane();
        split.getItems().addAll(avlVisualizationPane, rightPane);
        split.setDividerPositions(0.5);
        
        border.setCenter(split);
        return border;
    }

    private VBox createInfoContent() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox stats = new HBox(20);
        graphNodesLabel = new Label("0");
        graphNodesLabel.setStyle("-fx-font-weight: bold;");
        graphEdgesLabel = new Label("0");
        graphEdgesLabel.setStyle("-fx-font-weight: bold;");
        stats.getChildren().addAll(
            new Label("Total Nodos:"), graphNodesLabel,
            new Label("Total Aristas:"), graphEdgesLabel
        );

        graphNodesArea = new TextArea();
        graphNodesArea.setEditable(false);
        graphNodesArea.setPromptText("Lista de Nodos...");
        
        graphMatrixArea = new TextArea();
        graphMatrixArea.setEditable(false);
        graphMatrixArea.setPromptText("Matriz de Adyacencia...");
        graphMatrixArea.setFont(Font.font("Monospaced", 12));
        VBox.setVgrow(graphMatrixArea, Priority.ALWAYS);

        vbox.getChildren().addAll(stats, new Label("Detalle de Nodos:"), graphNodesArea, new Label("Matriz de Costos:"), graphMatrixArea);
        return vbox;
    }

    private void initializeData() {
        productosObservable = FXCollections.observableArrayList();
        avlTable.setItems(productosObservable);

        avlTree = new AvlTree();
        avlView = new AvlView();
        avlVisualizationPane.getChildren().add(avlView);

        updateStatus("Sistema iniciado. Cargue los archivos CSV.", false);
    }

    private void onLoadRoutes() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo de rutas CSV");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = fileChooser.showOpenDialog(statusLabel.getScene().getWindow());
        if (file != null) {
            try {
                graph = GraphLoader.parse(file.getAbsolutePath());
                updateStatus("✓ Rutas cargadas: " + graph.getNodes().size() + " nodos", true);
                
                updateGraphInfo();
                populateDijkstraOriginCombo();
                
            } catch (IOException e) {
                showError("Error al cargar rutas", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void onLoadInventory() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo de inventario CSV");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = fileChooser.showOpenDialog(statusLabel.getScene().getWindow());
        if (file != null) {
            try {
                InventarioCsvLoader loader = new InventarioCsvLoader();
                productosOriginales = loader.cargar(file);

                avlTree.clear();
                productosObservable.clear();

                for (Producto p : productosOriginales) {
                    avlTree.insert(p);
                }

                productosObservable.setAll(productosOriginales);
                avlView.setTree(avlTree);
                updateAvlTraversalText();

                updateStatus("✓ Inventario cargado: " + productosOriginales.size() + " productos", true);

            } catch (IOException e) {
                showError("Error al cargar inventario", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void onExecuteDijkstra() {
        if (graph == null) {
            showWarning("Grafo no cargado", "Por favor, cargue primero el archivo de rutas.");
            return;
        }

        String selectedOrigin = dijkstraOriginCombo.getValue();
        if (selectedOrigin == null) {
            showWarning("Seleccione un origen", "Debe seleccionar un nodo de origen.");
            return;
        }

        try {
            int originIndex = graph.getNodes().indexOf(selectedOrigin);
            double[][] graphMatrix = graph.getGraph();

            boolean isIterative = rbIterative.isSelected();

            double[] distances;
            ArrayList<String> routes;

            if (isIterative) {
                DijkstraIterative dijkstra = new DijkstraIterative();
                distances = dijkstra.dijkstra(graphMatrix, originIndex);
                routes = dijkstra.getMinDistancesRoutes();
            } else {
                DijkstraRecursive dijkstra = new DijkstraRecursive();
                distances = dijkstra.dijkstra(graphMatrix, originIndex);
                routes = dijkstra.getMinDistancesRoutes();
            }

            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════════════\n");
            sb.append("  ALGORITMO DE DIJKSTRA - RUTA DE DESPACHO\n");
            sb.append("═══════════════════════════════════════════════════════════\n\n");
            sb.append("Método: ").append(isIterative ? "ITERATIVO" : "RECURSIVO").append("\n");
            sb.append("Nodo Origen: ").append(selectedOrigin).append(" (índice ").append(originIndex).append(")\n\n");
            sb.append("DISTANCIAS MÍNIMAS Y RUTAS:\n");
            sb.append("───────────────────────────────────────────────────────────\n\n");

            List<String> nodes = graph.getNodes();
            for (int i = 0; i < routes.size(); i++) {
                String nodeName = nodes.get(i);
                sb.append("Destino [").append(nodeName).append("] ").append(routes.get(i)).append("\n");
            }

            dijkstraResultArea.setText(sb.toString());
            updateStatus("✓ Dijkstra ejecutado desde nodo: " + selectedOrigin, true);

        } catch (Exception e) {
            showError("Error al ejecutar Dijkstra", e.getMessage());
            e.printStackTrace();
        }
    }

    private void onExecuteFloydWarshall() {
        if (graph == null) {
            showWarning("Grafo no cargado", "Por favor, cargue primero el archivo de rutas.");
            return;
        }

        try {
            double[][] graphMatrix = copyMatrix(graph.getGraph());
            FloydWarshall fw = new FloydWarshall();
            double[][] distances = fw.floydWarshall(graphMatrix);

            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════════════\n");
            sb.append("  ALGORITMO DE FLOYD-WARSHALL - CONECTIVIDAD TOTAL\n");
            sb.append("═══════════════════════════════════════════════════════════\n\n");
            sb.append("Matriz de Distancias Mínimas entre TODOS los pares de nodos:\n\n");

            List<String> nodes = graph.getNodes();
            
            sb.append(String.format("%-10s", ""));
            for (String node : nodes) {
                sb.append(String.format("%-12s", node));
            }
            sb.append("\n");
            sb.append("─".repeat(10 + nodes.size() * 12)).append("\n");

            for (int i = 0; i < distances.length; i++) {
                sb.append(String.format("%-10s", nodes.get(i)));
                for (int j = 0; j < distances[i].length; j++) {
                    if (distances[i][j] == Double.POSITIVE_INFINITY) {
                        sb.append(String.format("%-12s", "∞"));
                    } else {
                        sb.append(String.format("%-12.2f", distances[i][j]));
                    }
                }
                sb.append("\n");
            }

            floydWarshallResultArea.setText(sb.toString());
            updateStatus("✓ Floyd-Warshall ejecutado correctamente", true);

        } catch (Exception e) {
            showError("Error al ejecutar Floyd-Warshall", e.getMessage());
            e.printStackTrace();
        }
    }

    private void onExecutePrim() {
        if (graph == null) {
            showWarning("Grafo no cargado", "Por favor, cargue primero el archivo de rutas.");
            return;
        }

        try {
            double[][] graphMatrix = copyMatrix(graph.getGraph());
            Prim prim = new Prim();

            double[][] undirectedGraph = prim.convertMatrix(graphMatrix);

            double totalCost = prim.primMST(undirectedGraph);
            ArrayList<String> routes = prim.getMinRoutes();

            primCostLabel.setText(String.format("Costo Total: %.2f unidades", totalCost));

            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════════════\n");
            sb.append("  ALGORITMO DE PRIM - ÁRBOL DE EXPANSIÓN MÍNIMO (MST)\n");
            sb.append("═══════════════════════════════════════════════════════════\n\n");
            sb.append("ARISTAS SELECCIONADAS PARA EL MST:\n");
            sb.append("───────────────────────────────────────────────────────────\n\n");

            List<String> nodes = graph.getNodes();
            for (String route : routes) {
                String[] parts = route.split(" - ");
                if (parts.length >= 2) {
                    String[] costPart = parts[1].split(" : ");
                    if (costPart.length >= 2) {
                        int node1 = Integer.parseInt(parts[0].trim());
                        int node2 = Integer.parseInt(costPart[0].trim());
                        double cost = Double.parseDouble(costPart[1].trim());
                        
                        sb.append(String.format("  [%s] ↔ [%s]  |  Costo: %.2f\n",
                                nodes.get(node1), nodes.get(node2), cost));
                    }
                }
            }
            sb.append("\n───────────────────────────────────────────────────────────\n");
            sb.append(String.format("COSTO TOTAL DEL MST: %.2f unidades\n", totalCost));

            primResultArea.setText(sb.toString());
            updateStatus("✓ Prim ejecutado - Costo total: " + String.format("%.2f", totalCost), true);

        } catch (Exception e) {
            showError("Error al ejecutar Prim", e.getMessage());
            e.printStackTrace();
        }
    }

    private void onAvlSearch() {
        if (avlTree == null || avlSearchField.getText().trim().isEmpty()) {
            showWarning("Búsqueda", "Ingrese un ID de producto válido.");
            return;
        }

        try {
            int idBuscado = Integer.parseInt(avlSearchField.getText().trim());

            List<Producto> camino = avlTree.pathToId(idBuscado);
            avlView.highlightPath(camino);

            Producto p = avlTree.findById(idBuscado);

            if (p != null) {
                avlTable.getSelectionModel().select(p);
                avlTable.scrollTo(p);
                updateStatus("✓ Producto encontrado: ID " + idBuscado, true);
            } else {
                showInfo("No encontrado", "No se encontró producto con ID " + idBuscado);
                updateStatus("Producto no encontrado: ID " + idBuscado, false);
            }

        } catch (NumberFormatException e) {
            showWarning("ID inválido", "El ID debe ser un número entero.");
        }
    }

    private void onAvlTraversalChanged() {
        updateAvlTraversalText();
    }

    private void onAvlSortById() {
        if (avlTable.getItems() != null) {
            avlTable.getItems().sort(Comparator.comparingInt(Producto::getIdProducto));
            updateStatus("Tabla ordenada por ID", true);
        }
    }

    private void onAvlResetTable() {
        if (productosOriginales != null && !productosOriginales.isEmpty()) {
            productosObservable.setAll(productosOriginales);
            avlTable.sort();
            avlTable.getSortOrder().clear();
            avlView.clearHighlight();
            updateStatus("Tabla restaurada al orden original", true);
        }
    }

    private void updateAvlTraversalText() {
        if (avlTraversalArea == null || avlTraversalCombo == null || avlTree == null) return;

        String tipo = avlTraversalCombo.getValue();
        if (tipo == null) tipo = "In-order";

        List<Producto> lista;
        switch (tipo) {
            case "Pre-order":
                lista = avlTree.preOrder();
                break;
            case "Post-order":
                lista = avlTree.postOrder();
                break;
            case "In-order":
            default:
                lista = avlTree.inOrder();
                break;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("RECORRIDO: ").append(tipo.toUpperCase()).append("\n\n");

        for (int i = 0; i < lista.size(); i++) {
            Producto p = lista.get(i);
            sb.append(String.format("[%d] ID: %-5d | %s\n", (i + 1), p.getIdProducto(), p.getNombre()));
        }
        avlTraversalArea.setText(sb.toString());
    }

    private void updateGraphInfo() {
        if (graph == null) return;

        List<String> nodes = graph.getNodes();
        double[][] matrix = graph.getGraph();

        graphNodesLabel.setText(String.valueOf(nodes.size()));

        int edgeCount = 0;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] > 0) edgeCount++;
            }
        }
        graphEdgesLabel.setText(String.valueOf(edgeCount));

        StringBuilder nodesSb = new StringBuilder();
        for (int i = 0; i < nodes.size(); i++) {
            nodesSb.append(String.format("[%d] %s\n", i, nodes.get(i)));
        }
        graphNodesArea.setText(nodesSb.toString());

        StringBuilder matrixSb = new StringBuilder();
        matrixSb.append(String.format("%-10s", ""));
        for (String node : nodes) {
            matrixSb.append(String.format("%-10s", node.substring(0, Math.min(8, node.length()))));
        }
        matrixSb.append("\n");

        for (int i = 0; i < matrix.length; i++) {
            matrixSb.append(String.format("%-10s", nodes.get(i).substring(0, Math.min(8, nodes.get(i).length()))));
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] == 0) matrixSb.append(String.format("%-10s", "-"));
                else matrixSb.append(String.format("%-10.1f", matrix[i][j]));
            }
            matrixSb.append("\n");
        }
        graphMatrixArea.setText(matrixSb.toString());
    }

    private void populateDijkstraOriginCombo() {
        if (graph != null && dijkstraOriginCombo != null) {
            dijkstraOriginCombo.getItems().clear();
            dijkstraOriginCombo.getItems().addAll(graph.getNodes());
            if (!graph.getNodes().isEmpty()) {
                dijkstraOriginCombo.getSelectionModel().selectFirst();
            }
        }
    }

    private void updateStatus(String message, boolean success) {
        if (statusLabel != null) statusLabel.setText(message);
        if (footerStatusLabel != null) {
            footerStatusLabel.setText(success ? "✓ " + message : message);
            footerStatusLabel.setStyle(success ? 
                    "-fx-text-fill: #27ae60; -fx-font-weight: bold;" : 
                    "-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        }
    }

    private double[][] copyMatrix(double[][] original) {
        double[][] copy = new double[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }
        return copy;
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showWarning(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}