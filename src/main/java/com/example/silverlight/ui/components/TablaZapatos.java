package com.example.silverlight.ui.components;

import java.util.List;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Componente para mostrar la tabla de zapatos de un cliente en una ventana modal
 */
public class TablaZapatos {
    
    private Stage ventanaResultados;
    private TableView<Map<String, Object>> tablaZapatos;
    private Label labelRut;
    private Label labelNombre;
    private Label labelMetodo;
    private Label labelTotal;
    private Label labelCantidadTotal;
    private String rutCliente;
    
    public TablaZapatos() {
        inicializarComponentes();
    }
    
    /**
     * Inicializa todos los componentes de la ventana
     */
    private void inicializarComponentes() {
        // Crear ventana modal
        ventanaResultados = new Stage();
        ventanaResultados.setTitle("👟 Zapatos del Cliente");
        ventanaResultados.initModality(Modality.APPLICATION_MODAL);
        
        // Layout principal
        VBox layoutPrincipal = new VBox(15);
        layoutPrincipal.setPadding(new Insets(20));
        layoutPrincipal.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        // Título
        Label titulo = new Label("👟 Zapatos del Cliente");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Información del cliente
        VBox infoCliente = crearPanelInfoCliente();
        
        // Crear tabla
        tablaZapatos = new TableView<>();
        tablaZapatos.setPrefHeight(200);
        tablaZapatos.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        configurarColumnas();
        
        // Envolver en ScrollPane
        ScrollPane scrollZapatos = new ScrollPane(tablaZapatos);
        scrollZapatos.setFitToWidth(true);
        scrollZapatos.setFitToHeight(true);
        scrollZapatos.setPrefViewportHeight(200);
        scrollZapatos.setStyle("-fx-background-color: transparent;");
        
        // Estadísticas
        VBox estadisticas = crearPanelEstadisticas();
        
        // Botones
        HBox botonesPanel = crearPanelBotones();
        
        // Ensamblar todo
        layoutPrincipal.getChildren().addAll(titulo, infoCliente, scrollZapatos, estadisticas, botonesPanel);
        
        // Escena
        Scene escena = new Scene(layoutPrincipal, 500, 600);
        ventanaResultados.setScene(escena);
        ventanaResultados.setResizable(false);
    }
    
    /**
     * Crea el panel de información del cliente
     */
    private VBox crearPanelInfoCliente() {
        VBox infoCliente = new VBox(5);
        infoCliente.setPadding(new Insets(10));
        infoCliente.setStyle("-fx-background-color: #e3f2fd; -fx-background-radius: 8; " +
                           "-fx-border-color: #2196f3; -fx-border-width: 0 0 0 4;");
        
        labelRut = new Label("🆔 RUT: ");
        labelRut.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1976d2;");
        
        labelNombre = new Label("👤 Nombre: ");
        labelNombre.setStyle("-fx-font-size: 16px; -fx-text-fill: #34495e;");
        
        labelMetodo = new Label("🔧 Método: ");
        labelMetodo.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        infoCliente.getChildren().addAll(labelRut, labelNombre, labelMetodo);
        return infoCliente;
    }
    
    /**
     * Configura las columnas de la tabla
     */
    private void configurarColumnas() {
        // Columna Modelo
        TableColumn<Map<String, Object>, String> colModelo = new TableColumn<>("👟 Modelo de Zapato");
        colModelo.setCellValueFactory(data -> {
            Object valor = data.getValue().get("modelo");
            return new javafx.beans.property.SimpleStringProperty(valor != null ? valor.toString() : "");
        });
        colModelo.setPrefWidth(300);
        
        // Columna Cantidad
        TableColumn<Map<String, Object>, String> colCantidad = new TableColumn<>("📊 Cantidad");
        colCantidad.setCellValueFactory(data -> {
            Object valor = data.getValue().get("cantidad");
            return new javafx.beans.property.SimpleStringProperty(valor != null ? valor.toString() : "0");
        });
        colCantidad.setPrefWidth(120);
        colCantidad.setStyle("-fx-alignment: CENTER;");
        
        tablaZapatos.getColumns().addAll(colModelo, colCantidad);
    }
    
    /**
     * Crea el panel de estadísticas
     */
    private VBox crearPanelEstadisticas() {
        VBox estadisticas = new VBox(8);
        estadisticas.setPadding(new Insets(15));
        estadisticas.setStyle("-fx-background-color: #f1f8e9; -fx-background-radius: 8; " +
                            "-fx-border-color: #4caf50; -fx-border-width: 0 0 0 4;");
        
        labelTotal = new Label("📊 Total de modelos: ");
        labelTotal.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");
        
        labelCantidadTotal = new Label("🔢 Cantidad total: ");
        labelCantidadTotal.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");
        
        estadisticas.getChildren().addAll(labelTotal, labelCantidadTotal);
        return estadisticas;
    }
    
    /**
     * Crea el panel de botones
     */
    private HBox crearPanelBotones() {
        HBox botonesPanel = new HBox(15);
        botonesPanel.setAlignment(Pos.CENTER);
        
        Button btnActualizar = new Button("🔄 Actualizar");
        btnActualizar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; " +
                             "-fx-padding: 10 20; -fx-background-radius: 5;");
        btnActualizar.setOnAction(e -> {
            if (onActualizar != null) {
                onActualizar.run();
            }
        });
        
        Button btnCerrar = new Button("❌ Cerrar");
        btnCerrar.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; " +
                         "-fx-padding: 10 20; -fx-background-radius: 5;");
        btnCerrar.setOnAction(e -> ventanaResultados.close());
        
        botonesPanel.getChildren().addAll(btnActualizar, btnCerrar);
        return botonesPanel;
    }
    
    // Callback para el botón actualizar
    private Runnable onActualizar;
    
    /**
     * Establece la acción del botón actualizar
     */
    public void setOnActualizar(Runnable callback) {
        this.onActualizar = callback;
    }
    
    /**
     * Muestra la ventana con los resultados del package
     */
    public void mostrarResultados(Map<String, Object> resultado) {
        this.rutCliente = (String) resultado.get("rut");
        
        // Actualizar información del cliente
        labelRut.setText("🆔 RUT: " + (rutCliente != null ? rutCliente : "No encontrado"));
        
        String nombreCliente = (String) resultado.get("nombre");
        labelNombre.setText("👤 Nombre: " + (nombreCliente != null ? nombreCliente : "No encontrado"));
        
        String metodo = (String) resultado.get("metodo");
        labelMetodo.setText("🔧 Método: " + (metodo != null ? metodo : "No especificado"));
        
        // Procesar datos para la tabla
        ObservableList<Map<String, Object>> datosTabla = procesarDatosTabla(resultado);
        tablaZapatos.setItems(datosTabla);
        
        // Actualizar estadísticas
        actualizarEstadisticas(datosTabla);
        
        // Mostrar ventana
        ventanaResultados.showAndWait();
    }
    
    /**
     * Procesa los datos del resultado para la tabla
     */
    private ObservableList<Map<String, Object>> procesarDatosTabla(Map<String, Object> resultado) {
        ObservableList<Map<String, Object>> datosTabla = FXCollections.observableArrayList();
        
        try {
            Object modelosObj = resultado.get("modelos");
            Object cantidadesObj = resultado.get("cantidades");
            
            if (modelosObj instanceof List && cantidadesObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> modelos = (List<Object>) modelosObj;
                @SuppressWarnings("unchecked")
                List<Object> cantidades = (List<Object>) cantidadesObj;
                
                int maxSize = Math.min(modelos.size(), cantidades.size());
                
                for (int i = 0; i < maxSize; i++) {
                    Map<String, Object> fila = new java.util.HashMap<>();
                    fila.put("modelo", modelos.get(i));
                    fila.put("cantidad", cantidades.get(i));
                    datosTabla.add(fila);
                }
            }
        } catch (Exception e) {
            System.err.println("Error procesando datos de zapatos: " + e.getMessage());
        }
        
        return datosTabla;
    }
    
    /**
     * Actualiza las estadísticas mostradas
     */
    private void actualizarEstadisticas(ObservableList<Map<String, Object>> datos) {
        int totalModelos = datos.size();
        int cantidadTotal = 0;
        
        for (Map<String, Object> fila : datos) {
            try {
                Object cantObj = fila.get("cantidad");
                if (cantObj != null) {
                    cantidadTotal += Integer.parseInt(cantObj.toString());
                }
            } catch (NumberFormatException e) {
                // Ignorar errores de conversión
            }
        }
        
        labelTotal.setText("📊 Total de modelos: " + totalModelos);
        labelCantidadTotal.setText("🔢 Cantidad total: " + cantidadTotal + " pares");
    }
    
    /**
     * Establece el RUT del cliente para la funcionalidad de actualizar
     */
    public void setRutCliente(String rutCliente) {
        this.rutCliente = rutCliente;
    }
    
    /**
     * Obtiene el RUT del cliente actual
     */
    public String getRutCliente() {
        return rutCliente;
    }
    
    /**
     * Obtiene la tabla interna para configuraciones adicionales
     */
    public TableView<Map<String, Object>> getTabla() {
        return tablaZapatos;
    }
}