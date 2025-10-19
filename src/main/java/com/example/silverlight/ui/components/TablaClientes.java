package com.example.silverlight.ui.components;

import java.util.List;

import com.example.silverlight.model.Cliente;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Componente reutilizable para mostrar la tabla de clientes con funcionalidades
 * de búsqueda, filtrado y scroll integrado.
 */
public class TablaClientes extends VBox {
    
    private TableView<Cliente> tableView;
    private ObservableList<Cliente> datos;
    private ObservableList<Cliente> todosDatos; // Lista completa para búsquedas
    private Label lblContador;
    private TextField txtBuscar;
    private Button btnBuscar;
    private Button btnLimpiar;
    
    public TablaClientes() {
        super(15);
        this.setPadding(new Insets(20));
        this.getStyleClass().add("tabla-container");
        
        inicializarComponentes();
        configurarEventos();
    }
    
    /**
     * Inicializa todos los componentes de la tabla
     */
    private void inicializarComponentes() {
        // Crear etiqueta contador
        lblContador = new Label();
        lblContador.getStyleClass().add("contador-clientes");
        
        // Crear panel de búsqueda
        HBox panelBusqueda = crearPanelBusqueda();
        
        // Crear tabla con scroll
        tableView = new TableView<>();
        tableView.getStyleClass().add("table-view");
        configurarColumnas();
        
        // Envolver en ScrollPane
        ScrollPane scrollPane = new ScrollPane(tableView);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPrefViewportHeight(500);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        // Añadir componentes al layout
        this.getChildren().addAll(lblContador, panelBusqueda, scrollPane);
    }
    
    /**
     * Configura las columnas de la tabla
     */
    private void configurarColumnas() {
        // Columna RUT
        TableColumn<Cliente, String> colRut = new TableColumn<>("🆔 RUT Cliente");
        colRut.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRutCliente()));
        colRut.setPrefWidth(150);
        colRut.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        // Columna Nombre
        TableColumn<Cliente, String> colNombre = new TableColumn<>("👤 Nombre");
        colNombre.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));
        colNombre.setPrefWidth(200);
        colNombre.setStyle("-fx-alignment: CENTER-LEFT;");

        // Columna Dirección
        TableColumn<Cliente, String> colDireccion = new TableColumn<>("🏠 Dirección");
        colDireccion.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDireccion()));
        colDireccion.setPrefWidth(250);
        colDireccion.setStyle("-fx-alignment: CENTER-LEFT;");

        // Columna Comuna
        TableColumn<Cliente, String> colComuna = new TableColumn<>("🏘️ Comuna");
        colComuna.setCellValueFactory(data -> {
            Cliente cliente = data.getValue();
            if (cliente.getComuna() != null && cliente.getComuna().getDescripcion() != null) {
                return new javafx.beans.property.SimpleStringProperty(cliente.getComuna().getDescripcion());
            } else {
                return new javafx.beans.property.SimpleStringProperty("Sin Comuna");
            }
        });
        colComuna.setPrefWidth(150);
        colComuna.setStyle("-fx-alignment: CENTER;");

        // Columna Teléfono
        TableColumn<Cliente, String> colTelefono = new TableColumn<>("📞 Teléfono");
        colTelefono.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getTelefono() != null ? data.getValue().getTelefono().toString() : "N/A"));
        colTelefono.setPrefWidth(120);
        colTelefono.setStyle("-fx-alignment: CENTER;");

        // Columna Estado
        TableColumn<Cliente, String> colEstado = new TableColumn<>("📋 Estado");
        colEstado.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getEstado()));
        colEstado.setPrefWidth(100);
        colEstado.setStyle("-fx-alignment: CENTER;");

        // Columna Email
        TableColumn<Cliente, String> colEmail = new TableColumn<>("📧 Mail");
        colEmail.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getMail()));
        colEmail.setPrefWidth(200);

        // Columna Crédito
        TableColumn<Cliente, String> colCredito = new TableColumn<>("💳 Crédito");
        colCredito.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getCredito() != null ? data.getValue().getCredito().toString() : "Sin Crédito"));
        colCredito.setPrefWidth(120);

        // Columna Saldo
        TableColumn<Cliente, String> colSaldo = new TableColumn<>("💰 Saldo");
        colSaldo.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getSaldo() != null ? data.getValue().getSaldo().toString() : "Sin Saldo"));
        colSaldo.setPrefWidth(120);

        tableView.getColumns().addAll(colRut, colNombre, colDireccion, colComuna, colTelefono, 
                                     colEstado, colEmail, colCredito, colSaldo);
    }
    
    /**
     * Crea el panel de búsqueda
     */
    private HBox crearPanelBusqueda() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(10));
        panel.getStyleClass().add("panel-busqueda");

        // Campo de búsqueda
        txtBuscar = new TextField();
        txtBuscar.setPromptText("🔍 Buscar por RUT, nombre o dirección...");
        txtBuscar.setPrefWidth(300);
        txtBuscar.getStyleClass().add("campo-busqueda");

        // Botón buscar
        btnBuscar = new Button("🔍 Buscar");
        btnBuscar.getStyleClass().add("boton-buscar");

        // Botón limpiar
        btnLimpiar = new Button("🗑️ Limpiar");
        btnLimpiar.getStyleClass().add("boton-limpiar");

        panel.getChildren().addAll(
            new Label("Búsqueda:"), txtBuscar, btnBuscar, btnLimpiar
        );

        return panel;
    }
    
    /**
     * Configura los eventos de los botones
     */
    private void configurarEventos() {
        btnBuscar.setOnAction(e -> realizarBusqueda());
        btnLimpiar.setOnAction(e -> limpiarBusqueda());
        
        // Búsqueda en tiempo real al escribir
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.length() > 2) {
                realizarBusqueda();
            } else if (newVal == null || newVal.isEmpty()) {
                limpiarBusqueda();
            }
        });
    }
    
    /**
     * Realiza la búsqueda en la tabla
     */
    private void realizarBusqueda() {
        String termino = txtBuscar.getText().toLowerCase().trim();
        
        if (termino.isEmpty() || todosDatos == null) {
            return;
        }

        ObservableList<Cliente> resultados = FXCollections.observableArrayList();
        
        for (Cliente cliente : todosDatos) {
            if (coincideBusqueda(cliente, termino)) {
                resultados.add(cliente);
            }
        }
        
        datos.clear();
        datos.addAll(resultados);
        actualizarContador();
    }
    
    /**
     * Verifica si un cliente coincide con el término de búsqueda
     */
    private boolean coincideBusqueda(Cliente cliente, String termino) {
        return (cliente.getRutCliente() != null && cliente.getRutCliente().toLowerCase().contains(termino)) ||
               (cliente.getNombre() != null && cliente.getNombre().toLowerCase().contains(termino)) ||
               (cliente.getDireccion() != null && cliente.getDireccion().toLowerCase().contains(termino));
    }
    
    /**
     * Limpia la búsqueda y muestra todos los datos
     */
    private void limpiarBusqueda() {
        txtBuscar.clear();
        if (todosDatos != null) {
            datos.clear();
            datos.addAll(todosDatos);
        }
        actualizarContador();
    }
    
    /**
     * Actualiza el contador de clientes
     */
    private void actualizarContador() {
        int total = datos != null ? datos.size() : 0;
        int totalCompleto = todosDatos != null ? todosDatos.size() : 0;
        
        if (total == totalCompleto) {
            lblContador.setText("📊 Total de clientes: " + total);
        } else {
            lblContador.setText("📊 Mostrando: " + total + " de " + totalCompleto + " clientes");
        }
    }
    
    /**
     * Establece los datos de la tabla
     */
    public void setDatos(List<Cliente> clientes) {
        this.todosDatos = FXCollections.observableArrayList(clientes);
        this.datos = FXCollections.observableArrayList(clientes);
        this.tableView.setItems(datos);
        actualizarContador();
    }
    
    /**
     * Obtiene el cliente seleccionado en la tabla
     */
    public Cliente getClienteSeleccionado() {
        return tableView.getSelectionModel().getSelectedItem();
    }
    
    /**
     * Obtiene la tabla interna para configuraciones adicionales
     */
    public TableView<Cliente> getTableView() {
        return tableView;
    }
    
    /**
     * Obtiene todos los datos cargados
     */
    public ObservableList<Cliente> getTodosDatos() {
        return todosDatos;
    }
    
    /**
     * Obtiene los datos filtrados actualmente mostrados
     */
    public ObservableList<Cliente> getDatos() {
        return datos;
    }
}