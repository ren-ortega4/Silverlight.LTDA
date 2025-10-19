package com.example.silverlight.ui.components;

import java.util.List;

import com.example.silverlight.model.AuditoriaCliente;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Componente para mostrar la tabla de auditorías de clientes en una ventana modal
 */
public class TablaAuditorias {
    
    private Stage ventanaAuditorias;
    private TableView<AuditoriaCliente> tablaAuditorias;
    
    public TablaAuditorias() {
        inicializarComponentes();
    }
    
    /**
     * Inicializa todos los componentes de la tabla de auditorías
     */
    private void inicializarComponentes() {
        // Crear ventana modal
        ventanaAuditorias = new Stage();
        ventanaAuditorias.setTitle("📋 Auditorías de Clientes");
        ventanaAuditorias.initModality(Modality.APPLICATION_MODAL);
        
        // Crear tabla
        tablaAuditorias = new TableView<>();
        configurarColumnas();
        
        // Envolver en ScrollPane
        ScrollPane scrollAuditorias = new ScrollPane(tablaAuditorias);
        scrollAuditorias.setFitToWidth(true);
        scrollAuditorias.setFitToHeight(true);
        scrollAuditorias.setPrefViewportHeight(350);
        scrollAuditorias.setStyle("-fx-background-color: transparent;");
        
        // Botón cerrar
        Button btnCerrar = new Button("✅ Cerrar");
        btnCerrar.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; " +
                          "-fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;");
        btnCerrar.setOnAction(e -> ventanaAuditorias.close());
        
        // Layout principal
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.setAlignment(Pos.TOP_CENTER);
        
        Label titulo = new Label("📋 Últimas Auditorías de Clientes");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #495057;");
        
        layout.getChildren().addAll(titulo, scrollAuditorias, btnCerrar);
        
        Scene scene = new Scene(layout, 800, 500);
        ventanaAuditorias.setScene(scene);
    }
    
    /**
     * Configura las columnas de la tabla de auditorías
     */
    private void configurarColumnas() {
        // Columna RUT Cliente
        TableColumn<AuditoriaCliente, String> colRut = new TableColumn<>("RUT Cliente");
        colRut.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getRutCliente()));
        colRut.setPrefWidth(120);
        colRut.setStyle("-fx-alignment: CENTER;");
        
        // Columna Acción
        TableColumn<AuditoriaCliente, String> colAccion = new TableColumn<>("Acción");
        colAccion.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getAccion()));
        colAccion.setPrefWidth(100);
        colAccion.setStyle("-fx-alignment: CENTER;");
        
        // Columna Descripción
        TableColumn<AuditoriaCliente, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDescripcion()));
        colDescripcion.setPrefWidth(300);
        colDescripcion.setStyle("-fx-alignment: CENTER-LEFT;");
        
        // Columna Fecha
        TableColumn<AuditoriaCliente, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getFecha() != null ? data.getValue().getFecha().toString() : ""));
        colFecha.setPrefWidth(150);
        colFecha.setStyle("-fx-alignment: CENTER;");
        
        // Columna Usuario
        TableColumn<AuditoriaCliente, String> colUsuario = new TableColumn<>("Usuario");
        colUsuario.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getUsuario()));
        colUsuario.setPrefWidth(120);
        colUsuario.setStyle("-fx-alignment: CENTER;");
        
        tablaAuditorias.getColumns().addAll(colRut, colAccion, colDescripcion, colFecha, colUsuario);
    }
    
    /**
     * Muestra la ventana con las auditorías
     */
    public void mostrarAuditorias(List<AuditoriaCliente> auditorias) {
        tablaAuditorias.setItems(FXCollections.observableArrayList(auditorias));
        ventanaAuditorias.showAndWait();
    }
    
    /**
     * Establece el título de la ventana
     */
    public void setTitulo(String titulo) {
        ventanaAuditorias.setTitle(titulo);
    }
    
    /**
     * Obtiene la tabla interna para configuraciones adicionales
     */
    public TableView<AuditoriaCliente> getTabla() {
        return tablaAuditorias;
    }
}