package com.example.silverlight.ui.components;

import java.util.List;

import com.example.silverlight.model.Cliente;

import javafx.collections.FXCollections;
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
 * Componente para mostrar un diálogo modal de selección de clientes
 */
public class SelectorClientes {
    
    private Stage ventana;
    private TableView<Cliente> tablaClientes;
    private Cliente clienteSeleccionado;
    private boolean seleccionRealizada;
    
    public SelectorClientes() {
        inicializarComponentes();
    }
    
    /**
     * Inicializa todos los componentes del selector
     */
    private void inicializarComponentes() {
        // Crear ventana modal
        ventana = new Stage();
        ventana.setTitle("👥 Seleccionar Cliente");
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setResizable(false);
        
        // Crear tabla de clientes
        tablaClientes = new TableView<>();
        configurarColumnas();
        
        // Envolver en ScrollPane
        ScrollPane scrollClientes = new ScrollPane(tablaClientes);
        scrollClientes.setFitToWidth(true);
        scrollClientes.setFitToHeight(true);
        scrollClientes.setPrefViewportHeight(250);
        scrollClientes.setStyle("-fx-background-color: transparent;");
        
        // Crear botones
        HBox botonesPanel = crearPanelBotones();
        
        // Layout principal
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(
            new Label("👥 Seleccione un cliente:"),
            scrollClientes,
            botonesPanel
        );
        
        Scene scene = new Scene(layout, 400, 400);
        ventana.setScene(scene);
    }
    
    /**
     * Configura las columnas de la tabla
     */
    private void configurarColumnas() {
        TableColumn<Cliente, String> colRut = new TableColumn<>("RUT");
        colRut.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getRutCliente()));
        colRut.setPrefWidth(120);
        
        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));
        colNombre.setPrefWidth(200);
        
        tablaClientes.getColumns().addAll(colRut, colNombre);
    }
    
    /**
     * Crea el panel de botones
     */
    private HBox crearPanelBotones() {
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);
        
        Button btnSeleccionar = new Button("✅ Seleccionar");
        btnSeleccionar.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSeleccionar.setOnAction(e -> {
            clienteSeleccionado = tablaClientes.getSelectionModel().getSelectedItem();
            if (clienteSeleccionado != null) {
                seleccionRealizada = true;
                ventana.close();
            } else {
                // Aquí podrías mostrar un mensaje de error
                System.out.println("Por favor seleccione un cliente");
            }
        });
        
        Button btnCancelar = new Button("❌ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelar.setOnAction(e -> {
            seleccionRealizada = false;
            clienteSeleccionado = null;
            ventana.close();
        });
        
        botones.getChildren().addAll(btnSeleccionar, btnCancelar);
        return botones;
    }
    
    /**
     * Muestra el diálogo con la lista de clientes
     */
    public Cliente mostrarDialogo(List<Cliente> clientes) {
        // Reiniciar estado
        clienteSeleccionado = null;
        seleccionRealizada = false;
        
        // Cargar datos
        tablaClientes.setItems(FXCollections.observableArrayList(clientes));
        
        // Mostrar y esperar
        ventana.showAndWait();
        
        return seleccionRealizada ? clienteSeleccionado : null;
    }
    
    /**
     * Establece el título del diálogo
     */
    public void setTitulo(String titulo) {
        ventana.setTitle(titulo);
    }
    
    /**
     * Establece el texto del botón de selección
     */
    public void setTextoBotonSeleccionar(String texto) {
        // Se podría implementar guardando referencia al botón
        // Por simplicidad, se deja así por ahora
    }
    
    /**
     * Obtiene la tabla interna para configuraciones adicionales
     */
    public TableView<Cliente> getTabla() {
        return tablaClientes;
    }
}