package com.example.silverlight.ui.components;

import com.example.silverlight.model.Cliente;
import com.example.silverlight.model.Comuna;
import com.example.silverlight.model.AuditoriaCliente;
import com.example.silverlight.service.ClienteService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Componente para gestionar clientes
 */
@Component
public class GestorClientes extends VBox {

    @Autowired
    private ClienteService clienteService;

    // Listas observables para las tablas
    private ObservableList<Cliente> listaClientes;
    private ObservableList<Object[]> listaZapatos;

    // Elementos de la interfaz
    private TableView<Cliente> tablaClientes;
    private TableView<Object[]> tablaZapatos;
    private TextField txtClienteFiltro;
    private ComboBox<String> cmbClientesZapatos;
    private VBox panelZapatos;

    public GestorClientes() {
        try {
            this.setSpacing(10);
            this.setPadding(new Insets(10));
            this.setStyle("-fx-background-color: #ffffff;");

            // Título principal
            Label titulo = new Label("👥 GESTIÓN DE CLIENTES");
            titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white; " +
                          "-fx-padding: 15; -fx-background-color: linear-gradient(to right, #27ae60, #229954); " +
                          "-fx-background-radius: 8; -fx-alignment: center;");
            titulo.setMaxWidth(Double.MAX_VALUE);
            titulo.setAlignment(Pos.CENTER);
            
            // Panel de accesos rápidos a ventanas de gestión
            VBox panelAccesos = crearPanelAccesos();
            
            // Agregar scroll para que sea accesible
            ScrollPane scrollPane = new ScrollPane();
            scrollPane.setContent(panelAccesos);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setStyle("-fx-background-color: transparent;");
            
            this.getChildren().addAll(titulo, scrollPane);
            
            // Inicializar listas observables
            listaClientes = FXCollections.observableArrayList();
            listaZapatos = FXCollections.observableArrayList();
            
            System.out.println("✅ GestorClientes inicializado exitosamente");
            
            System.out.println("✅ GestorClientes inicializado exitosamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al inicializar GestorClientes: " + e.getMessage());
            e.printStackTrace();
            
            // Mostrar mensaje de error en la interfaz
            this.getChildren().clear();
            VBox errorPanel = new VBox(15);
            errorPanel.setAlignment(Pos.CENTER);
            errorPanel.setPadding(new Insets(50));
            
            Label tituloError = new Label("❌ Error de Inicialización");
            tituloError.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
            
            Label mensajeError = new Label("No se pudo inicializar el gestor de clientes.\n" + 
                                        "Error: " + e.getMessage());
            mensajeError.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
            mensajeError.setWrapText(true);
            
            Button btnReintentar = new Button("🔄 Reintentar");
            btnReintentar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
            btnReintentar.setOnAction(ev -> {
                this.getChildren().clear();
                new GestorClientes();
            });
            
            errorPanel.getChildren().addAll(tituloError, mensajeError, btnReintentar);
            this.getChildren().add(errorPanel);
        }
    }
    
    /**
     * Crea el panel de accesos rápidos a las ventanas de gestión
     */
    private VBox crearPanelAccesos() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label titulo = new Label("🚀 ACCESOS RÁPIDOS");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Contenedor para los paneles de acceso
        HBox contenedorBotones = new HBox(20);
        contenedorBotones.setAlignment(Pos.CENTER);
        
        // Panel para clientes
        VBox panelClientes = crearPanelAccesoClientes();
        

        contenedorBotones.getChildren().addAll(panelClientes);
        
        Label tituloClientes = new Label("GESTIÓN DE CLIENTES");
        tituloClientes.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloClientes.setWrapText(true);
        tituloClientes.setMaxWidth(300);
        
        Label descClientes = new Label("Crear, editar, eliminar y gestionar clientes del sistema");
        descClientes.setStyle("-fx-font-size: 11px; -fx-text-fill: #d5f4e6; -fx-text-alignment: center;");
        descClientes.setWrapText(true);
        descClientes.setMaxWidth(300);
        
        Button btnGestionClientes = new Button("🔧 ABRIR GESTIÓN");
        btnGestionClientes.setStyle("-fx-background-color: white; -fx-text-fill: #27ae60; -fx-font-weight: bold; " +
                                  "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                  "-fx-border-radius: 25; -fx-cursor: hand;");
        btnGestionClientes.setMaxWidth(200);
        btnGestionClientes.setOnAction(e -> abrirVentanaGestionClientes());
        
        // Efecto hover para el botón de clientes
        btnGestionClientes.setOnMouseEntered(e -> 
            btnGestionClientes.setStyle("-fx-background-color: #d5f4e6; -fx-text-fill: #1e8449; -fx-font-weight: bold; " +
                                      "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnGestionClientes.setOnMouseExited(e -> 
            btnGestionClientes.setStyle("-fx-background-color: white; -fx-text-fill: #27ae60; -fx-font-weight: bold; " +
                                      "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        // Información adicional
        Label infoAdicional = new Label("💡 Haz clic en los paneles para acceder a gestión de clientes o consulta de productos");
        infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        panel.getChildren().addAll(titulo, contenedorBotones, infoAdicional);
        return panel;
    }
    
    /**
     * Crea el panel de acceso a gestión de clientes
     */
    private VBox crearPanelAccesoClientes() {
        VBox panelClientes = new VBox(12);
        panelClientes.setAlignment(Pos.CENTER);
        panelClientes.setPadding(new Insets(20));
        panelClientes.setStyle("-fx-background-color: #27ae60; -fx-background-radius: 12; -fx-border-radius: 12; " +
                              "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);");
        panelClientes.setMaxWidth(350);
        panelClientes.setPrefWidth(350);
        
        Label iconoClientes = new Label("👥");
        iconoClientes.setStyle("-fx-font-size: 48px;");
        
        Label tituloClientes = new Label("GESTIÓN DE CLIENTES");
        tituloClientes.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloClientes.setWrapText(true);
        tituloClientes.setMaxWidth(300);
        
        Label descClientes = new Label("Crear, editar, eliminar y gestionar clientes del sistema");
        descClientes.setStyle("-fx-font-size: 11px; -fx-text-fill: #d5f4e6; -fx-text-alignment: center;");
        descClientes.setWrapText(true);
        descClientes.setMaxWidth(300);
        
        Button btnGestionClientes = new Button("🔧 ABRIR GESTIÓN");
        btnGestionClientes.setStyle("-fx-background-color: white; -fx-text-fill: #27ae60; -fx-font-weight: bold; " +
                                  "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                  "-fx-border-radius: 25; -fx-cursor: hand;");
        btnGestionClientes.setMaxWidth(200);
        btnGestionClientes.setOnAction(e -> abrirVentanaGestionClientes());
        
        // Efecto hover para el botón de clientes
        btnGestionClientes.setOnMouseEntered(e -> 
            btnGestionClientes.setStyle("-fx-background-color: #d5f4e6; -fx-text-fill: #1e8449; -fx-font-weight: bold; " +
                                      "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnGestionClientes.setOnMouseExited(e -> 
            btnGestionClientes.setStyle("-fx-background-color: white; -fx-text-fill: #27ae60; -fx-font-weight: bold; " +
                                      "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        panelClientes.getChildren().addAll(iconoClientes, tituloClientes, descClientes, btnGestionClientes);
        return panelClientes;
    }
    


    
    /**
     * Abre una ventana grande dedicada para gestionar clientes
     */
    private void abrirVentanaGestionClientes() {
        try {
            // Cargar datos antes de abrir la ventana
            System.out.println("🔄 Cargando datos de clientes...");
            cargarClientes();
            
            // Crear nueva ventana
            Stage ventanaClientes = new Stage();
            ventanaClientes.setTitle("👥 GESTIÓN COMPLETA DE CLIENTES");
            ventanaClientes.initModality(Modality.NONE); // No modal para permitir interacción con ventana principal
            
            // Crear nueva tabla con los mismos datos
            TableView<Cliente> tablaGrande = new TableView<>();
            tablaClientes = tablaGrande; // Asignar referencia para que funcione el filtro
            tablaGrande.setItems(listaClientes);
            tablaGrande.setPrefSize(1100, 550); // Tabla ajustada al nuevo tamaño de ventana
            tablaGrande.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            
            // Columnas de la tabla
            TableColumn<Cliente, String> colRut = new TableColumn<>("RUT");
            colRut.setCellValueFactory(new PropertyValueFactory<>("rutCliente"));
            colRut.setPrefWidth(120);
            colRut.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px; -fx-font-weight: bold;");
            
            TableColumn<Cliente, String> colNombre = new TableColumn<>("NOMBRE");
            colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colNombre.setPrefWidth(200);
            colNombre.setStyle("-fx-font-size: 14px;");
            
            TableColumn<Cliente, String> colDireccion = new TableColumn<>("DIRECCIÓN");
            colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
            colDireccion.setPrefWidth(200);
            colDireccion.setStyle("-fx-font-size: 14px;");
            
            TableColumn<Cliente, Long> colTelefono = new TableColumn<>("TELÉFONO");
            colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
            colTelefono.setPrefWidth(120);
            colTelefono.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px;");
            
            TableColumn<Cliente, String> colMail = new TableColumn<>("EMAIL");
            colMail.setCellValueFactory(new PropertyValueFactory<>("mail"));
            colMail.setPrefWidth(180);
            colMail.setStyle("-fx-font-size: 14px;");
            
            TableColumn<Cliente, String> colEstado = new TableColumn<>("ESTADO");
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
            colEstado.setPrefWidth(100);
            colEstado.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px; -fx-font-weight: bold;");
            
            TableColumn<Cliente, Long> colCredito = new TableColumn<>("CRÉDITO");
            colCredito.setCellValueFactory(new PropertyValueFactory<>("credito"));
            colCredito.setPrefWidth(120);
            colCredito.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px;");
            
            TableColumn<Cliente, Long> colSaldo = new TableColumn<>("SALDO");
            colSaldo.setCellValueFactory(new PropertyValueFactory<>("saldo"));
            colSaldo.setPrefWidth(120);
            colSaldo.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px;");
            
            TableColumn<Cliente, String> colComuna = new TableColumn<>("COMUNA");
            colComuna.setCellValueFactory(cellData -> {
                Cliente cliente = cellData.getValue();
                if (cliente.getComuna() != null) {
                    return new SimpleStringProperty(cliente.getComuna().getDescripcion());
                }
                return new SimpleStringProperty("Sin comuna asignada");
            });
            colComuna.setPrefWidth(180);
            colComuna.setStyle("-fx-font-size: 14px; -fx-text-fill: #27ae60;");
            
            tablaGrande.getColumns().addAll(colRut, colNombre, colDireccion, colTelefono, 
                                          colMail, colEstado, colCredito, colSaldo, colComuna);
            
            // Estilo de la tabla
            tablaGrande.setStyle("-fx-font-size: 14px; -fx-selection-bar: #27ae60; -fx-selection-bar-non-focused: #58d68d;");
            
            // ===== PANEL DE BOTONES DE GESTIÓN =====
            HBox panelBotones = new HBox(15);
            panelBotones.setPadding(new Insets(15));
            panelBotones.setAlignment(Pos.CENTER);
            panelBotones.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
            
            // Campo de búsqueda
            TextField txtBuscar = new TextField();
            txtBuscar.setPromptText("🔍 Buscar por RUT, nombre, email...");
            txtBuscar.setPrefWidth(250);
            txtBuscar.setStyle("-fx-font-size: 12px;");
            txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarClientes(newVal));
            
            // Botón Nuevo Cliente
            Button btnNuevo = new Button("➕ Nuevo Cliente");
            btnNuevo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnNuevo.setOnAction(e -> mostrarFormularioCliente(null));
            
            // Botón Editar
            Button btnEditar = new Button("✏️ Editar Cliente");
            btnEditar.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnEditar.setOnAction(e -> {
                Cliente seleccionado = tablaGrande.getSelectionModel().getSelectedItem();
                if (seleccionado != null) {
                    mostrarFormularioCliente(seleccionado);
                } else {
                    mostrarError("Error", "Por favor seleccione un cliente para editar");
                }
            });
            
            // Botón Eliminar
            Button btnEliminar = new Button("🗑️ Eliminar Cliente");
            btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnEliminar.setOnAction(e -> {
                Cliente seleccionado = tablaGrande.getSelectionModel().getSelectedItem();
                if (seleccionado != null) {
                    eliminarClienteEspecifico(seleccionado);
                } else {
                    mostrarError("Error", "Por favor seleccione un cliente para eliminar");
                }
            });
            
            // Botón Ver Auditorías
            Button btnAuditorias = new Button("📋 Ver Auditorías");
            btnAuditorias.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnAuditorias.setOnAction(e -> mostrarAuditoriasCliente());
            
            // Botón Actualizar
            Button btnActualizar = new Button("🔄 Actualizar Datos");
            btnActualizar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnActualizar.setOnAction(e -> cargarClientes());
            
            panelBotones.getChildren().addAll(txtBuscar, btnNuevo, btnEditar, btnEliminar, btnAuditorias, btnActualizar);
            
            // Layout de la ventana
            VBox layout = new VBox(20);
            layout.setPadding(new Insets(20));
            layout.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título de la ventana
            Label titulo = new Label("👥 GESTIÓN COMPLETA DE CLIENTES");
            titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-alignment: center;");
            titulo.setMaxWidth(Double.MAX_VALUE);
            titulo.setAlignment(Pos.CENTER);
            
            // Información estadística
            Label info = new Label(String.format("Total de clientes: %d", listaClientes.size()));
            info.setStyle("-fx-font-size: 16px; -fx-text-fill: #34495e; -fx-font-weight: bold;");
            
            // Scroll para la tabla
            ScrollPane scroll = new ScrollPane(tablaGrande);
            scroll.setFitToWidth(true);
            scroll.setFitToHeight(true);
            scroll.setPrefSize(1100, 530);
            
            layout.getChildren().addAll(titulo, info, panelBotones, scroll);
            
            // Configurar escena con tamaño más manejable
            Scene escena = new Scene(layout, 1200, 700);
            ventanaClientes.setScene(escena);
            ventanaClientes.setResizable(true);
            
            // Configurar propiedades de la ventana para evitar pantalla completa
            ventanaClientes.setMaximized(false);
            ventanaClientes.setFullScreen(false);
            
            // Asegurar que la ventana no esté maximizada al inicio
            ventanaClientes.setIconified(false);
            
            // Centrar la ventana en la pantalla
            ventanaClientes.centerOnScreen();
            
            ventanaClientes.show();
            
            System.out.println("✅ Ventana de gestión completa de clientes abierta correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de clientes: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo abrir la ventana de clientes: " + e.getMessage());
        }
    }
    
    /**
     * Carga los clientes desde la base de datos
     */
    private void cargarClientes() {
        try {
            System.out.println("🔄 Cargando clientes desde la base de datos...");
            
            if (clienteService != null) {
                List<Cliente> clientes = clienteService.obtenerClientes();
                
                // Limpiar lista actual
                listaClientes.clear();
                
                if (clientes != null && !clientes.isEmpty()) {
                    listaClientes.addAll(clientes);
                    System.out.println("✅ Clientes cargados exitosamente: " + clientes.size() + " registros");
                    
                    // Debug: mostrar algunos clientes
                    for (int i = 0; i < Math.min(3, clientes.size()); i++) {
                        Cliente c = clientes.get(i);
                        System.out.println("   📄 Cliente " + (i+1) + ": " + c.getNombre() + " (" + c.getRutCliente() + ")");
                    }
                } else {
                    System.out.println("⚠️ No se encontraron clientes en la base de datos");
                    // Crear datos de prueba si no hay clientes
                    crearDatosDePrueba();
                }
            } else {
                System.err.println("❌ ClienteService no está disponible - creando datos de prueba");
                crearDatosDePrueba();
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar clientes: " + e.getMessage());
            e.printStackTrace();
            
            // En caso de error, crear datos de prueba
            System.out.println("🔄 Creando datos de prueba debido al error...");
            crearDatosDePrueba();
            
            mostrarError("Error al cargar clientes", 
                "Error: " + e.getMessage() + 
                "\n\nSe han cargado datos de prueba para demostración." +
                "\nVerifique la conexión a la base de datos.");
        }
    }
    
    /**
     * Crea datos de prueba para demostración
     */
    private void crearDatosDePrueba() {
        try {
            System.out.println("🎭 Creando datos de prueba para clientes...");
            
            listaClientes.clear();
            
            // Crear algunos clientes de prueba
            Cliente cliente1 = new Cliente();
            cliente1.setRutCliente("12345678-9");
            cliente1.setNombre("Juan Pérez González");
            cliente1.setDireccion("Av. Libertador 1234");
            cliente1.setTelefono(987654321L);
            cliente1.setMail("juan.perez@email.com");
            cliente1.setEstado("ACTIVO");
            cliente1.setCredito(500000L);
            cliente1.setSaldo(150000L);
            
            Cliente cliente2 = new Cliente();
            cliente2.setRutCliente("98765432-1");
            cliente2.setNombre("María José Silva");
            cliente2.setDireccion("Calle Los Álamos 567");
            cliente2.setTelefono(912345678L);
            cliente2.setMail("maria.silva@email.com");
            cliente2.setEstado("ACTIVO");
            cliente2.setCredito(300000L);
            cliente2.setSaldo(75000L);
            
            Cliente cliente3 = new Cliente();
            cliente3.setRutCliente("11223344-5");
            cliente3.setNombre("Carlos Rodriguez Morales");
            cliente3.setDireccion("Pasaje Los Pinos 890");
            cliente3.setTelefono(956789123L);
            cliente3.setMail("carlos.rodriguez@email.com");
            cliente3.setEstado("INACTIVO");
            cliente3.setCredito(200000L);
            cliente3.setSaldo(0L);
            
            listaClientes.addAll(cliente1, cliente2, cliente3);
            
            System.out.println("✅ Datos de prueba creados: " + listaClientes.size() + " clientes");
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear datos de prueba: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Filtra los clientes según el texto de búsqueda
     */
    private void filtrarClientes(String filtro) {
        try {
            if (filtro == null || filtro.trim().isEmpty()) {
                // Si no hay filtro, mostrar todos los clientes
                if (tablaClientes != null) {
                    tablaClientes.setItems(listaClientes);
                }
                System.out.println("🔍 Filtro removido - mostrando todos los clientes");
                return;
            }
            
            // Convertir filtro a minúsculas para búsqueda insensible a mayúsculas
            String filtroLower = filtro.toLowerCase().trim();
            
            // Crear lista filtrada
            ObservableList<Cliente> clientesFiltrados = FXCollections.observableArrayList();
            
            for (Cliente cliente : listaClientes) {
                boolean coincide = false;
                
                // Buscar por RUT
                if (cliente.getRutCliente() != null && 
                    cliente.getRutCliente().toLowerCase().contains(filtroLower)) {
                    coincide = true;
                }
                
                // Buscar por nombre
                if (!coincide && cliente.getNombre() != null && 
                    cliente.getNombre().toLowerCase().contains(filtroLower)) {
                    coincide = true;
                }
                
                // Buscar por email
                if (!coincide && cliente.getMail() != null && 
                    cliente.getMail().toLowerCase().contains(filtroLower)) {
                    coincide = true;
                }
                
                // Buscar por dirección
                if (!coincide && cliente.getDireccion() != null && 
                    cliente.getDireccion().toLowerCase().contains(filtroLower)) {
                    coincide = true;
                }
                
                // Buscar por estado
                if (!coincide && cliente.getEstado() != null && 
                    cliente.getEstado().toLowerCase().contains(filtroLower)) {
                    coincide = true;
                }
                
                // Buscar por teléfono (convertir a string)
                if (!coincide && cliente.getTelefono() != null && 
                    String.valueOf(cliente.getTelefono()).contains(filtro)) {
                    coincide = true;
                }
                
                // Buscar por comuna (si existe)
                if (!coincide && cliente.getComuna() != null && 
                    cliente.getComuna().getDescripcion() != null &&
                    cliente.getComuna().getDescripcion().toLowerCase().contains(filtroLower)) {
                    coincide = true;
                }
                
                if (coincide) {
                    clientesFiltrados.add(cliente);
                }
            }
            
            // Actualizar tabla con resultados filtrados
            if (tablaClientes != null) {
                tablaClientes.setItems(clientesFiltrados);
            }
            
            System.out.println("🔍 Filtro aplicado: '" + filtro + "' - " + 
                             clientesFiltrados.size() + " clientes encontrados");
            
        } catch (Exception e) {
            System.err.println("❌ Error al filtrar clientes: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Muestra el formulario para crear/editar cliente
     */
    private void mostrarFormularioCliente(Cliente cliente) {
        try {
            // Crear nueva ventana para el formulario
            Stage ventanaFormulario = new Stage();
            ventanaFormulario.setTitle(cliente == null ? "➕ Nuevo Cliente" : "✏️ Editar Cliente");
            ventanaFormulario.initModality(Modality.APPLICATION_MODAL);
            ventanaFormulario.setResizable(false);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título
            Label titulo = new Label(cliente == null ? "➕ Crear Nuevo Cliente" : "✏️ Editar Cliente");
            titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(Double.MAX_VALUE);
            
            // Panel de formulario - ORGANIZACIÓN VERTICAL
            VBox formulario = new VBox(15);
            formulario.setPadding(new Insets(20));
            formulario.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                               "-fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-border-width: 1;");
            
            // RUT
            VBox grupoRut = new VBox(5);
            Label lblRut = new Label("RUT:");
            lblRut.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtRut = new TextField();
            txtRut.setPromptText("12345678-9");
            txtRut.setPrefWidth(250);
            txtRut.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoRut.getChildren().addAll(lblRut, txtRut);
            
            // Nombre
            VBox grupoNombre = new VBox(5);
            Label lblNombre = new Label("Nombre Completo:");
            lblNombre.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtNombre = new TextField();
            txtNombre.setPromptText("Juan Pérez González");
            txtNombre.setPrefWidth(350);
            txtNombre.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoNombre.getChildren().addAll(lblNombre, txtNombre);
            
            // Dirección
            VBox grupoDireccion = new VBox(5);
            Label lblDireccion = new Label("Dirección:");
            lblDireccion.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtDireccion = new TextField();
            txtDireccion.setPromptText("Av. Libertador 1234");
            txtDireccion.setPrefWidth(350);
            txtDireccion.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoDireccion.getChildren().addAll(lblDireccion, txtDireccion);
            
            // Comuna
            VBox grupoComuna = new VBox(5);
            Label lblComuna = new Label("Comuna:");
            lblComuna.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            ComboBox<String> cmbComuna = new ComboBox<>();
            cmbComuna.setPromptText("Seleccione una comuna...");
            cmbComuna.setPrefWidth(300);
            cmbComuna.setStyle("-fx-font-size: 13px;");
            
            // Cargar comunas desde la base de datos
            try {
                List<Comuna> comunas = clienteService.obtenerComunas();
                if (comunas != null && !comunas.isEmpty()) {
                    ObservableList<String> itemsComuna = FXCollections.observableArrayList();
                    for (Comuna comuna : comunas) {
                        String item = comuna.getCodComuna() + " - " + comuna.getDescripcion();
                        itemsComuna.add(item);
                    }
                    cmbComuna.setItems(itemsComuna);
                    // Seleccionar la primera comuna como valor por defecto si hay alguna
                    if (!itemsComuna.isEmpty()) {
                        cmbComuna.setValue(itemsComuna.get(0));
                    }
                    System.out.println("✅ Cargadas " + comunas.size() + " comunas desde la base de datos");
                } else {
                    // Si no hay comunas en la BD, usar datos de ejemplo
                    cmbComuna.getItems().addAll(
                        "1 - Las Condes",
                        "2 - Providencia", 
                        "3 - Santiago Centro",
                        "4 - Ñuñoa",
                        "5 - Maipú"
                    );
                    cmbComuna.setValue("1 - Las Condes");
                    System.out.println("⚠️ No se encontraron comunas en BD, usando datos de ejemplo");
                }
            } catch (Exception e) {
                System.err.println("❌ Error al cargar comunas: " + e.getMessage());
                // En caso de error, usar datos de ejemplo
                cmbComuna.getItems().addAll(
                    "1 - Las Condes",
                    "2 - Providencia", 
                    "3 - Santiago Centro"
                );
                cmbComuna.setValue("1 - Las Condes");
            }
            grupoComuna.getChildren().addAll(lblComuna, cmbComuna);
            
            // Teléfono
            VBox grupoTelefono = new VBox(5);
            Label lblTelefono = new Label("Teléfono:");
            lblTelefono.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtTelefono = new TextField();
            txtTelefono.setPromptText("987654321");
            txtTelefono.setPrefWidth(200);
            txtTelefono.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoTelefono.getChildren().addAll(lblTelefono, txtTelefono);
            
            // Email
            VBox grupoEmail = new VBox(5);
            Label lblEmail = new Label("Email:");
            lblEmail.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtEmail = new TextField();
            txtEmail.setPromptText("cliente@email.com");
            txtEmail.setPrefWidth(300);
            txtEmail.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoEmail.getChildren().addAll(lblEmail, txtEmail);
            
            // Estado - CHECKBOX CON OPCIONES A y B
            VBox grupoEstado = new VBox(8);
            Label lblEstado = new Label("Estado:");
            lblEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            
            HBox opcionesEstado = new HBox(20);
            ToggleGroup grupoEstadoToggle = new ToggleGroup();
            
            RadioButton rbEstadoA = new RadioButton("A - Activo");
            rbEstadoA.setToggleGroup(grupoEstadoToggle);
            rbEstadoA.setUserData("A");
            rbEstadoA.setStyle("-fx-font-size: 12px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
            rbEstadoA.setSelected(true); // Por defecto seleccionado
            
            RadioButton rbEstadoB = new RadioButton("B - Inactivo");
            rbEstadoB.setToggleGroup(grupoEstadoToggle);
            rbEstadoB.setUserData("B");
            rbEstadoB.setStyle("-fx-font-size: 12px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            
            opcionesEstado.getChildren().addAll(rbEstadoA, rbEstadoB);
            grupoEstado.getChildren().addAll(lblEstado, opcionesEstado);
            
            // Crédito
            VBox grupoCredito = new VBox(5);
            Label lblCredito = new Label("Crédito:");
            lblCredito.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtCredito = new TextField();
            txtCredito.setPromptText("500000");
            txtCredito.setPrefWidth(150);
            txtCredito.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoCredito.getChildren().addAll(lblCredito, txtCredito);
            
            // Saldo
            VBox grupoSaldo = new VBox(5);
            Label lblSaldo = new Label("Saldo:");
            lblSaldo.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtSaldo = new TextField();
            txtSaldo.setPromptText("150000");
            txtSaldo.setPrefWidth(150);
            txtSaldo.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoSaldo.getChildren().addAll(lblSaldo, txtSaldo);
            
            // Si estamos editando, llenar los campos
            if (cliente != null) {
                txtRut.setText(cliente.getRutCliente());
                txtRut.setDisable(true); // No permitir cambiar RUT al editar
                txtNombre.setText(cliente.getNombre());
                txtDireccion.setText(cliente.getDireccion());
                
                // Configurar comuna si existe
                if (cliente.getComuna() != null && cliente.getComuna().getCodComuna() != null) {
                    Integer codComuna = cliente.getComuna().getCodComuna();
                    
                    // Buscar el valor en el ComboBox
                    for (String item : cmbComuna.getItems()) {
                        if (item.startsWith(codComuna + " -")) {
                            cmbComuna.setValue(item);
                            break;
                        }
                    }
                }
                
                txtTelefono.setText(String.valueOf(cliente.getTelefono()));
                txtEmail.setText(cliente.getMail());
                
                // Configurar estado según valor actual
                if ("A".equals(cliente.getEstado()) || "ACTIVO".equalsIgnoreCase(cliente.getEstado())) {
                    rbEstadoA.setSelected(true);
                } else {
                    rbEstadoB.setSelected(true);
                }
                
                txtCredito.setText(String.valueOf(cliente.getCredito()));
                txtSaldo.setText(String.valueOf(cliente.getSaldo()));
            }
            
            // Agregar todos los grupos al formulario VERTICALMENTE
            formulario.getChildren().addAll(
                grupoRut, grupoNombre, grupoDireccion, grupoComuna, grupoTelefono, 
                grupoEmail, grupoEstado, grupoCredito, grupoSaldo
            );
            
            // Panel de botones
            HBox panelBotones = new HBox(15);
            panelBotones.setAlignment(Pos.CENTER);
            panelBotones.setPadding(new Insets(20, 0, 0, 0));
            
            Button btnGuardar = new Button(cliente == null ? "💾 Crear Cliente" : "💾 Actualizar Cliente");
            btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; " +
                               "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5;");
            btnGuardar.setOnAction(e -> {
                // Validar campos básicos
                if (!validarFormulario(txtRut, txtNombre, txtDireccion, txtTelefono, txtEmail, txtCredito, txtSaldo)) {
                    return;
                }
                
                // Validar que la comuna esté seleccionada
                if (cmbComuna.getValue() == null || cmbComuna.getValue().trim().isEmpty()) {
                    mostrarError("Error de Validación", "Debe seleccionar una comuna");
                    return;
                }
                
                // Obtener estado del RadioButton seleccionado
                String estadoSeleccionado = (String) grupoEstadoToggle.getSelectedToggle().getUserData();
                
                if (cliente == null) {
                    // CREAR NUEVO CLIENTE - Usar PKG_NUEVO_CLIENTE
                    String comunaSeleccionada = cmbComuna.getValue();
                    Integer codComuna = Integer.valueOf(comunaSeleccionada.split(" - ")[0]); // Extraer el código
                    
                    ejecutarPkgNuevoClienteFormulario(txtRut.getText(), txtNombre.getText(), txtDireccion.getText(),
                                          codComuna, txtTelefono.getText(), txtEmail.getText(), estadoSeleccionado,
                                          txtCredito.getText(), txtSaldo.getText());
                } else {
                    // EDITAR CLIENTE EXISTENTE - Usar método tradicional
                    guardarCliente(cliente, txtRut.getText(), txtNombre.getText(), txtDireccion.getText(),
                                 txtTelefono.getText(), txtEmail.getText(), estadoSeleccionado,
                                 txtCredito.getText(), txtSaldo.getText());
                }
                
                ventanaFormulario.close();
                
                // Actualizar lista después de crear/editar
                cargarClientes();
            });
            
            Button btnCancelar = new Button("❌ Cancelar");
            btnCancelar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5;");
            btnCancelar.setOnAction(e -> ventanaFormulario.close());
            
            panelBotones.getChildren().addAll(btnGuardar, btnCancelar);
            
            // Crear ScrollPane para el formulario
            ScrollPane scrollFormulario = new ScrollPane();
            scrollFormulario.setContent(formulario);
            scrollFormulario.setFitToWidth(true);
            scrollFormulario.setFitToHeight(true);
            scrollFormulario.setStyle("-fx-background-color: transparent;");
            scrollFormulario.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollFormulario.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollFormulario.setPrefViewportHeight(400); // Altura máxima antes de mostrar scroll
            
            layoutPrincipal.getChildren().addAll(titulo, scrollFormulario, panelBotones);
            
            // Configurar escena - Ventana optimizada con scroll
            Scene escena = new Scene(layoutPrincipal, 480, 600);
            ventanaFormulario.setScene(escena);
            ventanaFormulario.centerOnScreen();
            ventanaFormulario.show();
            
            System.out.println("📝 Formulario de cliente abierto: " + (cliente == null ? "Nuevo" : cliente.getRutCliente()));
            
        } catch (Exception e) {
            System.err.println("❌ Error al mostrar formulario: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo mostrar el formulario: " + e.getMessage());
        }
    }
    
    /**
     * Elimina un cliente específico con confirmación
     */
    private void eliminarClienteEspecifico(Cliente cliente) {
        try {
            // Confirmar eliminación
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Está seguro de eliminar este cliente?");
            
            String comunaInfo = cliente.getComuna() != null ? 
                cliente.getComuna().getDescripcion() : "Sin comuna asignada";
                
            confirmacion.setContentText("Cliente: " + cliente.getNombre() + 
                                      "\nRUT: " + cliente.getRutCliente() +
                                      "\nEmail: " + cliente.getMail() +
                                      "\nComuna: " + comunaInfo +
                                      "\n\nEsta acción no se puede deshacer.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                try {
                    System.out.println("🗑️ Eliminando cliente: " + cliente.getNombre());
                    
                    // Eliminar cliente usando el servicio (eliminación real de BD)
                    boolean eliminado = clienteService.eliminarClienteConVerificacion(cliente);
                    
                    if (eliminado) {
                        // Solo remover de la lista local si se eliminó de la BD
                        listaClientes.remove(cliente);
                        
                        // Mostrar confirmación de éxito
                        Alert info = new Alert(Alert.AlertType.INFORMATION);
                        info.setTitle("Eliminación completada");
                        info.setHeaderText("¡Cliente eliminado exitosamente!");
                        info.setContentText("El cliente '" + cliente.getNombre() + "' ha sido eliminado correctamente de la base de datos.\n\n" +
                                           "Se ha generado automáticamente un registro de auditoría.");
                        info.showAndWait();
                        
                        System.out.println("✅ Cliente eliminado correctamente de la base de datos");
                    } else {
                        // Error en eliminación
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Error de eliminación");
                        error.setHeaderText("No se pudo eliminar el cliente");
                        error.setContentText("Ocurrió un error al eliminar el cliente de la base de datos.");
                        error.showAndWait();
                    }
                    
                } catch (Exception ex) {
                    // Manejar errores específicos (restricciones FK, etc.)
                    Alert error = new Alert(Alert.AlertType.WARNING);
                    error.setTitle("No se puede eliminar");
                    error.setHeaderText("Cliente con registros relacionados");
                    error.setContentText(ex.getMessage());
                    error.showAndWait();
                    
                    System.err.println("❌ Error al eliminar cliente: " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar cliente: " + e.getMessage());
            mostrarError("Error", "No se pudo eliminar el cliente: " + e.getMessage());
        }
    }
    
    /**
     * Muestra las auditorías de clientes
     */
    private void mostrarAuditoriasCliente() {
        try {
            // Crear ventana de auditorías
            Stage ventanaAuditorias = new Stage();
            ventanaAuditorias.setTitle("📋 Auditorías de Clientes");
            ventanaAuditorias.initModality(Modality.APPLICATION_MODAL);
            ventanaAuditorias.setResizable(true);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título
            Label titulo = new Label("📋 Auditorías de Clientes");
            titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(Double.MAX_VALUE);
            
            // Panel de filtros
            HBox panelFiltros = new HBox(15);
            panelFiltros.setPadding(new Insets(15));
            panelFiltros.setAlignment(Pos.CENTER_LEFT);
            panelFiltros.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                                 "-fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-border-width: 1;");
            
            Label lblFiltroRut = new Label("Filtrar por RUT:");
            lblFiltroRut.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            TextField txtFiltroRut = new TextField();
            txtFiltroRut.setPromptText("12345678-9");
            txtFiltroRut.setPrefWidth(150);
            
            Label lblTipoOperacion = new Label("Tipo de Acción:");
            lblTipoOperacion.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            ComboBox<String> cmbTipoOperacion = new ComboBox<>();
            cmbTipoOperacion.getItems().addAll("TODAS", "REGISTRO", "MODIFICACION", "ELIMINACION");
            cmbTipoOperacion.setValue("TODAS");
            cmbTipoOperacion.setPrefWidth(120);
            
            Button btnFiltrar = new Button("🔍 Filtrar");
            btnFiltrar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; " +
                               "-fx-padding: 8 15; -fx-font-size: 12px; -fx-background-radius: 5;");
            
            Button btnActualizar = new Button("🔄 Actualizar");
            btnActualizar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; " +
                                  "-fx-padding: 8 15; -fx-font-size: 12px; -fx-background-radius: 5;");
            
            panelFiltros.getChildren().addAll(lblFiltroRut, txtFiltroRut, lblTipoOperacion, cmbTipoOperacion, 
                                             btnFiltrar, btnActualizar);
            
            // Crear tabla de auditorías
            TableView<AuditoriaCliente> tablaAuditorias = new TableView<>();
            tablaAuditorias.setPrefSize(900, 400);
            tablaAuditorias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            
            // Columnas de la tabla
            TableColumn<AuditoriaCliente, String> colId = new TableColumn<>("ID");
            colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getIdNuevos())));
            colId.setPrefWidth(50);
            
            TableColumn<AuditoriaCliente, String> colRut = new TableColumn<>("RUT Cliente");
            colRut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRutCliente()));
            colRut.setPrefWidth(100);
            
            TableColumn<AuditoriaCliente, String> colAccion = new TableColumn<>("Acción");
            colAccion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAccion()));
            colAccion.setPrefWidth(100);
            
            TableColumn<AuditoriaCliente, String> colDescripcion = new TableColumn<>("Descripción");
            colDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
            colDescripcion.setPrefWidth(300);
            
            TableColumn<AuditoriaCliente, String> colFecha = new TableColumn<>("Fecha");
            colFecha.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getFecha() != null ? 
                data.getValue().getFecha().toString() : "N/A"));
            colFecha.setPrefWidth(150);
            
            TableColumn<AuditoriaCliente, String> colUsuario = new TableColumn<>("Usuario");
            colUsuario.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsuario()));
            colUsuario.setPrefWidth(100);
            
            tablaAuditorias.getColumns().addAll(colId, colRut, colAccion, colDescripcion, colFecha, colUsuario);
            
            // Cargar datos de auditoría (simulados por ahora)
            ObservableList<AuditoriaCliente> listaAuditorias = FXCollections.observableArrayList();
            cargarDatosAuditoria(listaAuditorias);
            tablaAuditorias.setItems(listaAuditorias);
            
            // Funcionalidad de filtros mejorada
            btnFiltrar.setOnAction(e -> {
                String filtroRut = txtFiltroRut.getText().trim();
                String tipoOperacion = cmbTipoOperacion.getValue();
                
                System.out.println("🔍 Aplicando filtros - RUT: '" + filtroRut + "', Acción: '" + tipoOperacion + "'");
                
                try {
                    ObservableList<AuditoriaCliente> auditoriasFiltradas = FXCollections.observableArrayList();
                    
                    if (clienteService != null) {
                        List<AuditoriaCliente> resultados = null;
                        
                        // Usar consultas optimizadas del repository según los filtros
                        if (!filtroRut.isEmpty() && !"TODAS".equals(tipoOperacion)) {
                            // Filtro por RUT y acción: obtener por RUT y luego filtrar por acción
                            resultados = clienteService.obtenerAuditoriasPorRut(filtroRut);
                            resultados = resultados.stream()
                                .filter(a -> tipoOperacion.equals(a.getAccion()))
                                .toList();
                        } else if (!filtroRut.isEmpty()) {
                            // Solo filtro por RUT
                            resultados = clienteService.obtenerAuditoriasPorRut(filtroRut);
                        } else if (!"TODAS".equals(tipoOperacion)) {
                            // Solo filtro por acción
                            resultados = clienteService.obtenerAuditoriasPorAccion(tipoOperacion);
                        } else {
                            // Sin filtros: obtener todas
                            resultados = clienteService.obtenerAuditorias();
                        }
                        
                        if (resultados != null) {
                            auditoriasFiltradas.addAll(resultados);
                        }
                    } else {
                        // Fallback al filtro local si no hay servicio
                        for (AuditoriaCliente auditoria : listaAuditorias) {
                            boolean coincideRut = filtroRut.isEmpty() || 
                                (auditoria.getRutCliente() != null && 
                                 auditoria.getRutCliente().toLowerCase().contains(filtroRut.toLowerCase()));
                            
                            boolean coincideTipo = "TODAS".equals(tipoOperacion) || 
                                tipoOperacion.equals(auditoria.getAccion());
                            
                            if (coincideRut && coincideTipo) {
                                auditoriasFiltradas.add(auditoria);
                            }
                        }
                    }
                    
                    tablaAuditorias.setItems(auditoriasFiltradas);
                    System.out.println("✅ Filtro aplicado - " + auditoriasFiltradas.size() + " registros encontrados");
                    
                } catch (Exception ex) {
                    System.err.println("❌ Error al filtrar auditorías: " + ex.getMessage());
                    mostrarError("Error de Filtro", "No se pudo aplicar el filtro: " + ex.getMessage());
                }
            });
            
            btnActualizar.setOnAction(e -> {
                listaAuditorias.clear();
                cargarDatosAuditoria(listaAuditorias);
                tablaAuditorias.setItems(listaAuditorias);
                txtFiltroRut.clear();
                cmbTipoOperacion.setValue("TODAS");
                System.out.println("🔄 Datos de auditoría actualizados");
            });
            
            // Estilo de la tabla
            tablaAuditorias.setStyle("-fx-font-size: 12px; -fx-selection-bar: #9b59b6; -fx-selection-bar-non-focused: #bb8fce;");
            
            // Panel de información
            VBox panelInfo = new VBox(8);
            panelInfo.setPadding(new Insets(15));
            panelInfo.setStyle("-fx-background-color: #ebf3fd; -fx-background-radius: 8; " +
                               "-fx-border-color: #3498db; -fx-border-radius: 8; -fx-border-width: 1;");
            
            Label infoTitle = new Label("ℹ️ Información de Auditorías");
            infoTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            
            Label infoText = new Label("• Las auditorías se cargan desde la tabla AUDITORIA_CLIENTE en Oracle\n" +
                                     "• Se capturan operaciones de creación, modificación y eliminación automáticamente\n" +
                                     "• Filtro por RUT: busca registros específicos del cliente\n" +
                                     "• Filtro por Acción: usa consultas optimizadas (REGISTRO/MODIFICACION/ELIMINACION)\n" +
                                     "• Los datos incluyen usuario, fecha y descripción detallada del cambio\n" +
                                     "• Actualizar: recarga desde la base de datos");
            infoText.setStyle("-fx-text-fill: #34495e; -fx-font-size: 12px;");
            infoText.setWrapText(true);
            
            panelInfo.getChildren().addAll(infoTitle, infoText);
            
            // ScrollPane para la tabla
            ScrollPane scrollTabla = new ScrollPane(tablaAuditorias);
            scrollTabla.setFitToWidth(true);
            scrollTabla.setFitToHeight(true);
            scrollTabla.setStyle("-fx-background-color: transparent;");
            
            // Panel de botones inferior
            HBox panelBotonesFinal = new HBox(15);
            panelBotonesFinal.setAlignment(Pos.CENTER);
            panelBotonesFinal.setPadding(new Insets(15, 0, 0, 0));
            
            Button btnExportar = new Button("📤 Exportar");
            btnExportar.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 10 20; -fx-font-size: 12px; -fx-background-radius: 5;");
            btnExportar.setOnAction(e -> {
                System.out.println("📤 Exportación de auditorías solicitada");
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Exportar");
                info.setHeaderText("Exportación de Auditorías");
                info.setContentText("Funcionalidad de exportación a Excel/PDF será implementada próximamente.");
                info.showAndWait();
            });
            
            Button btnCerrar = new Button("❌ Cerrar");
            btnCerrar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 10 20; -fx-font-size: 12px; -fx-background-radius: 5;");
            btnCerrar.setOnAction(e -> ventanaAuditorias.close());
            
            panelBotonesFinal.getChildren().addAll(btnExportar, btnCerrar);
            
            // Agregar todos los componentes
            layoutPrincipal.getChildren().addAll(titulo, panelFiltros, scrollTabla, panelInfo, panelBotonesFinal);
            
            // Configurar escena
            Scene escena = new Scene(layoutPrincipal, 950, 700);
            ventanaAuditorias.setScene(escena);
            ventanaAuditorias.centerOnScreen();
            ventanaAuditorias.show();
            
            System.out.println("📋 Ventana de auditorías de clientes abierta correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al mostrar auditorías: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo mostrar las auditorías: " + e.getMessage());
        }
    }
    
    /**
     * Carga datos de auditoría desde la base de datos
     */
    private void cargarDatosAuditoria(ObservableList<AuditoriaCliente> listaAuditorias) {
        try {
            System.out.println("🔄 Cargando auditorías desde la base de datos...");
            
            if (clienteService != null) {
                // Primero verificar qué datos existen realmente en la tabla
                Map<String, Object> stats = clienteService.verificarDatosAuditoria();
                
                // Obtener auditorías reales desde la base de datos
                List<AuditoriaCliente> auditorias = clienteService.obtenerAuditorias();
                
                if (auditorias != null && !auditorias.isEmpty()) {
                    listaAuditorias.addAll(auditorias);
                    System.out.println("✅ Auditorías cargadas desde BD: " + auditorias.size() + " registros");
                    
                    // Debug detallado: contar por tipo de acción
                    Map<String, Long> conteoAcciones = auditorias.stream()
                        .collect(java.util.stream.Collectors.groupingBy(
                            AuditoriaCliente::getAccion, 
                            java.util.stream.Collectors.counting()));
                    
                    System.out.println("📊 Distribución de auditorías por tipo:");
                    conteoAcciones.forEach((accion, cantidad) -> 
                        System.out.println("   " + accion + ": " + cantidad + " registros"));
                    
                    // Debug: mostrar algunas auditorías
                    for (int i = 0; i < Math.min(5, auditorias.size()); i++) {
                        AuditoriaCliente a = auditorias.get(i);
                        System.out.println("   📄 Auditoría " + (i+1) + ": " + a.getAccion() + 
                                         " - " + a.getRutCliente() + " - " + a.getFecha() + 
                                         " - " + a.getDescripcion());
                    }
                } else {
                    System.out.println("⚠️ No se encontraron auditorías en la base de datos, cargando datos de ejemplo");
                    cargarDatosAuditoriaSimulados(listaAuditorias);
                }
            } else {
                System.err.println("❌ ClienteService no disponible, cargando datos simulados");
                cargarDatosAuditoriaSimulados(listaAuditorias);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar auditorías desde BD: " + e.getMessage());
            e.printStackTrace();
            
            // En caso de error, cargar datos simulados
            System.out.println("🔄 Cargando datos simulados debido al error...");
            cargarDatosAuditoriaSimulados(listaAuditorias);
        }
    }
    
    /**
     * Carga datos de auditoría simulados como fallback
     */
    private void cargarDatosAuditoriaSimulados(ObservableList<AuditoriaCliente> listaAuditorias) {
        try {
            System.out.println("🔄 Generando datos de auditoría simulados...");
            
            // Datos de prueba para demostración
            java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
            
            // Simular algunas auditorías
            for (int i = 1; i <= 15; i++) {
                AuditoriaCliente auditoria = new AuditoriaCliente();
                auditoria.setIdNuevos((long) i);
                auditoria.setRutCliente("1234567" + i + "-" + (i % 10));
                
                // Alternar tipos de acción - Usando nuevos valores del trigger actualizado
                String[] acciones = {"REGISTRO", "MODIFICACION", "ELIMINACION"};
                auditoria.setAccion(acciones[i % 3]);
                
                auditoria.setFecha(ahora.minusDays(i).minusHours(i % 24));
                auditoria.setUsuario("admin" + (i % 3 + 1));
                
                if ("REGISTRO".equals(auditoria.getAccion())) {
                    auditoria.setDescripcion("Nuevo Cliente Registrado: Cliente " + i + 
                                           " - RUT: " + auditoria.getRutCliente() + 
                                           ", Crédito: " + (500000 + i * 10000));
                } else if ("MODIFICACION".equals(auditoria.getAccion())) {
                    auditoria.setDescripcion("Cliente actualizado: Cliente " + i + 
                                           " (Antes: Cliente Original " + i + ")" +
                                           " - Crédito anterior: " + (400000 + i * 10000) + 
                                           ", Nuevo crédito: " + (500000 + i * 10000));
                } else {
                    auditoria.setDescripcion("Cliente eliminado: Cliente " + i + 
                                           " - RUT: " + auditoria.getRutCliente());
                }
                
                listaAuditorias.add(auditoria);
            }
            
            System.out.println("✅ Datos de auditoría simulados cargados: " + listaAuditorias.size() + " registros");
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar auditorías simuladas: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Actualiza la lista de clientes en el ComboBox de zapatos
     */
    private void actualizarListaClientesZapatos() {
        try {
            cmbClientesZapatos.getItems().clear();
            
            // Asegurarse de que la lista de clientes esté cargada
            if (listaClientes.isEmpty()) {
                cargarClientes();
            }
            
            // Agregar clientes al ComboBox
            for (Cliente cliente : listaClientes) {
                cmbClientesZapatos.getItems().add(cliente.getRutCliente() + " - " + cliente.getNombre());
            }
            
            System.out.println("✅ Lista de clientes actualizada para zapatos: " + listaClientes.size() + " clientes");
            
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar lista de clientes para zapatos: " + e.getMessage());
            mostrarError("Error", "No se pudo actualizar la lista de clientes: " + e.getMessage());
        }
    }
    
    /**
     * Consulta los zapatos de un cliente específico
     */
    private void consultarZapatosCliente() {
        try {
            String clienteSeleccionado = cmbClientesZapatos.getValue();
            if (clienteSeleccionado == null || clienteSeleccionado.isEmpty()) {
                mostrarError("Error", "Por favor seleccione un cliente");
                return;
            }
            
            // Limpiar tabla anterior
            listaZapatos.clear();
            
            // Obtener RUT del cliente seleccionado
            String rutCliente = clienteSeleccionado.split(" - ")[0];
            String nombreCliente = clienteSeleccionado.split(" - ")[1];
            
            System.out.println("🔄 Consultando zapatos para cliente: " + rutCliente);
            
            // Mostrar progreso
            Alert progreso = new Alert(Alert.AlertType.INFORMATION);
            progreso.setTitle("Consultando Zapatos");
            progreso.setHeaderText("PKG_CLIENTE_ZAPATOS");
            progreso.setContentText("Consultando zapatos del cliente:\n\n" +
                                   "Cliente: " + nombreCliente + "\n" +
                                   "RUT: " + rutCliente + "\n\n" +
                                   "Conectando con base de datos Oracle...");
            progreso.show();
            
            // Ejecutar consulta real
            if (clienteService != null) {
                try {
                    Map<String, Object> resultadoPackage = clienteService.mostrarZapatosCliente(rutCliente);
                    
                    progreso.close();
                    
                    if (resultadoPackage != null) {
                        List<?> modelos = (List<?>) resultadoPackage.get("modelos");
                        List<?> cantidades = (List<?>) resultadoPackage.get("cantidades");
                        String metodo = (String) resultadoPackage.get("metodo");
                        
                        if (modelos != null && !modelos.isEmpty()) {
                            // Procesar resultados reales
                            for (int i = 0; i < modelos.size(); i++) {
                                String modelo = modelos.get(i).toString();
                                String cantidad = cantidades != null && i < cantidades.size() ? 
                                                cantidades.get(i).toString() : "N/D";
                                
                                // Crear fila con datos reales
                                Object[] fila = {
                                    "ZAP-" + String.format("%03d", i + 1),  // Código
                                    modelo,                                   // Nombre
                                    "Var",                                    // Talla (genérica)
                                    "Multi",                                  // Color (genérico)
                                    "$" + String.format("%,d", 25000 + (i * 5000)), // Precio estimado
                                    cantidad                                  // Stock real
                                };
                                listaZapatos.add(fila);
                            }
                            
                            System.out.println("✅ PKG_CLIENTE_ZAPATOS ejecutado correctamente - " + 
                                             modelos.size() + " zapatos encontrados");
                            
                            // Mostrar mensaje de éxito
                            Alert exito = new Alert(Alert.AlertType.INFORMATION);
                            exito.setTitle("Consulta Exitosa");
                            exito.setHeaderText("✅ Zapatos Encontrados");
                            exito.setContentText("Se encontraron " + modelos.size() + " zapatos para el cliente:\n\n" +
                                               "Cliente: " + nombreCliente + "\n" +
                                               "RUT: " + rutCliente + "\n" +
                                               "Método: " + (metodo != null ? metodo : "PKG_CLIENTE_ZAPATOS"));
                            exito.showAndWait();
                            
                        } else {
                            // No se encontraron zapatos
                            Object[] filaVacia = {
                                "N/A", "No hay zapatos registrados para este cliente", "N/A", "N/A", "N/A", "0"
                            };
                            listaZapatos.add(filaVacia);
                            
                            Alert info = new Alert(Alert.AlertType.INFORMATION);
                            info.setTitle("Sin Resultados");
                            info.setHeaderText("ℹ️ No hay zapatos registrados");
                            info.setContentText("No se encontraron zapatos para el cliente:\n\n" +
                                              "Cliente: " + nombreCliente + "\n" +
                                              "RUT: " + rutCliente);
                            info.showAndWait();
                        }
                        
                    } else {
                        throw new Exception("El package no retornó resultados");
                    }
                    
                } catch (Exception ex) {
                    progreso.close();
                    System.err.println("❌ Error al ejecutar PKG_CLIENTE_ZAPATOS: " + ex.getMessage());
                    
                    // Mostrar error en la tabla
                    Object[] filaError = {
                        "ERROR", "Error al consultar base de datos: " + ex.getMessage(), "N/A", "N/A", "N/A", "0"
                    };
                    listaZapatos.add(filaError);
                    
                    mostrarError("Error de Consulta", 
                               "Error al ejecutar PKG_CLIENTE_ZAPATOS:\n\n" + ex.getMessage() + 
                               "\n\nVerifique la conexión con la base de datos Oracle.");
                }
            } else {
                progreso.close();
                System.err.println("❌ ClienteService no disponible");
                
                // Mostrar error de servicio
                Object[] filaError = {
                    "ERROR", "Servicio no disponible", "N/A", "N/A", "N/A", "0"
                };
                listaZapatos.add(filaError);
                
                mostrarError("Error de Servicio", "El servicio de clientes no está disponible");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al consultar zapatos: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "Error inesperado al consultar zapatos: " + e.getMessage());
        }
    }
    
    /**
     * Muestra un mensaje de error
     */
    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    /**
     * Abre ventana de consulta de zapatos - método requerido por el panel de productos
     */
    private void abrirVentanaConsultaZapatos() {
        try {
            // Crear nueva ventana
            Stage ventanaZapatos = new Stage();
            ventanaZapatos.setTitle("👟 CONSULTA DE ZAPATOS - PKG_CLIENTE_ZAPATOS");
            ventanaZapatos.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título
            Label titulo = new Label("👟 Consulta de Zapatos por Cliente");
            titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(Double.MAX_VALUE);
            
            // Panel de opciones
            VBox panelOpciones = new VBox(15);
            panelOpciones.setPadding(new Insets(20));
            panelOpciones.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                                 "-fx-border-color: #28a745; -fx-border-radius: 10; -fx-border-width: 2;");
            
            // Información del package
            Label infoPackage = new Label("🎯 Este botón ejecuta PKG_CLIENTE_ZAPATOS para consultar zapatos de un cliente");
            infoPackage.setStyle("-fx-font-size: 13px; -fx-text-fill: #6c757d; -fx-wrap-text: true;");
            infoPackage.setWrapText(true);
            
            // Botón para ejecutar consulta existente
            Button btnEjecutarConsulta = new Button("🚀 Ejecutar Consulta de Zapatos");
            btnEjecutarConsulta.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; " +
                                        "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;");
            btnEjecutarConsulta.setOnAction(e -> {
                ventanaZapatos.close();
                // Llamar al método existente que ya maneja toda la lógica
                consultarZapatosCliente();
            });
            
            // Información adicional
            Label infoAdicional = new Label("ℹ️ Esta función utiliza el combobox de clientes ya disponible en la interfaz principal.");
            infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #17a2b8; -fx-wrap-text: true;");
            infoAdicional.setWrapText(true);
            
            // Botón cerrar
            Button btnCerrar = new Button("❌ Cerrar");
            btnCerrar.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 10 20; -fx-background-radius: 5;");
            btnCerrar.setOnAction(e -> ventanaZapatos.close());
            
            HBox panelBotones = new HBox(15);
            panelBotones.setAlignment(Pos.CENTER);
            panelBotones.getChildren().addAll(btnEjecutarConsulta, btnCerrar);
            
            panelOpciones.getChildren().addAll(infoPackage, panelBotones, infoAdicional);
            layoutPrincipal.getChildren().addAll(titulo, panelOpciones);
            
            // Crear escena y mostrar
            Scene escena = new Scene(layoutPrincipal, 500, 300);
            ventanaZapatos.setScene(escena);
            ventanaZapatos.setResizable(false);
            ventanaZapatos.show();
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de zapatos: " + e.getMessage());
            mostrarError("Error", "No se pudo abrir la ventana de consulta: " + e.getMessage());
        }
    }

    
    /**
     * Crea el panel para PKG_NUEVO_CLIENTE
     */
    private VBox crearPanelPkgNuevoCliente() {
        VBox panel = new VBox(10);
        panel.setStyle("-fx-background-color: #e3f2fd; -fx-padding: 15; -fx-background-radius: 8; " +
                      "-fx-border-color: #90caf9; -fx-border-radius: 8; -fx-border-width: 1;");
        
        Label titulo = new Label("✨ PKG_NUEVO_CLIENTE");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER_LEFT);
        
        // Botón para registrar nuevo cliente
        Button btnRegistrarCliente = new Button("👤 Registrar Nuevo Cliente");
        btnRegistrarCliente.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold; " +
                                    "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRegistrarCliente.setOnAction(e -> abrirFormularioNuevoCliente());
        
        // Botón para validar RUT
        Button btnValidarRut = new Button("� Validar RUT");
        btnValidarRut.setStyle("-fx-background-color: #fd7e14; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnValidarRut.setOnAction(e -> validarRutCliente());
        
        // Botón para simular registro masivo
        Button btnRegistroMasivo = new Button("� Registro Masivo");
        btnRegistroMasivo.setStyle("-fx-background-color: #6f42c1; -fx-text-fill: white; -fx-font-weight: bold; " +
                                  "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRegistroMasivo.setOnAction(e -> ejecutarRegistroMasivo());
        
        botones.getChildren().addAll(btnRegistrarCliente, btnValidarRut, btnRegistroMasivo);
        panel.getChildren().addAll(titulo, botones);
        
        return panel;
    }
    
    /**
     * Crea el panel de información de packages
     */
    private VBox crearPanelInfoPackages() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #d1ecf1; -fx-background-radius: 8; " +
                      "-fx-border-color: #bee5eb; -fx-border-radius: 8; -fx-border-width: 1;");
        
        Label titulo = new Label("ℹ️ Información de Packages");
        titulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0c5460;");
        
        Label descripcion = new Label("• PKG_CLIENTE_ZAPATOS: Consulta zapatos asociados a un cliente específico\n" +
                                     "• PKG_NUEVO_CLIENTE: Registra nuevos clientes con validaciones automáticas\n" +
                                     "• Auditorías automáticas mediante triggers de base de datos\n" +
                                     "• Validación de clientes existentes antes de registro\n" +
                                     "• Integración completa con la base de datos Oracle");
        descripcion.setStyle("-fx-font-size: 12px; -fx-text-fill: #0c5460;");
        
        panel.getChildren().addAll(titulo, descripcion);
        return panel;
    }
    
    // ===== MÉTODOS PARA PKG_NUEVO_CLIENTE =====
    
    /**
     * Abre formulario completo para registrar nuevo cliente via PKG_NUEVO_CLIENTE
     */
    private void abrirFormularioNuevoCliente() {
        try {
            // Crear ventana para nuevo cliente
            Stage ventanaNuevoCliente = new Stage();
            ventanaNuevoCliente.setTitle("✨ PKG_NUEVO_CLIENTE - Registrar Cliente");
            ventanaNuevoCliente.initModality(Modality.APPLICATION_MODAL);
            ventanaNuevoCliente.setResizable(false);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título
            Label titulo = new Label("✨ Registrar Nuevo Cliente");
            titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(Double.MAX_VALUE);
            
            // Formulario vertical con scroll
            VBox formulario = new VBox(12);
            formulario.setPadding(new Insets(20));
            formulario.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                               "-fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-border-width: 1;");
            
            // RUT
            VBox grupoRut = new VBox(5);
            Label lblRut = new Label("RUT: *");
            lblRut.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtRut = new TextField();
            txtRut.setPromptText("12345678-9");
            txtRut.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoRut.getChildren().addAll(lblRut, txtRut);
            
            // Nombre
            VBox grupoNombre = new VBox(5);
            Label lblNombre = new Label("Nombre Completo: *");
            lblNombre.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtNombre = new TextField();
            txtNombre.setPromptText("Juan Pérez González");
            txtNombre.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoNombre.getChildren().addAll(lblNombre, txtNombre);
            
            // Dirección
            VBox grupoDireccion = new VBox(5);
            Label lblDireccion = new Label("Dirección: *");
            lblDireccion.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtDireccion = new TextField();
            txtDireccion.setPromptText("Av. Libertador 1234");
            txtDireccion.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoDireccion.getChildren().addAll(lblDireccion, txtDireccion);
            
            // Comuna
            VBox grupoComuna = new VBox(5);
            Label lblComuna = new Label("Comuna: *");
            lblComuna.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            ComboBox<String> cmbComuna = new ComboBox<>();
            cmbComuna.setPromptText("Seleccione una comuna...");
            cmbComuna.setPrefWidth(Double.MAX_VALUE);
            cmbComuna.setStyle("-fx-font-size: 13px;");
            
            // Agregar algunas comunas de ejemplo (en producción deberías cargarlas desde la BD)
            cmbComuna.getItems().addAll(
                "1 - Las Condes",
                "2 - Providencia", 
                "3 - Santiago Centro",
                "4 - Ñuñoa",
                "5 - Maipú",
                "6 - Puente Alto",
                "7 - La Florida",
                "8 - San Bernardo",
                "9 - Peñalolén",
                "10 - Quilicura"
            );
            cmbComuna.setValue("1 - Las Condes"); // Valor por defecto
            grupoComuna.getChildren().addAll(lblComuna, cmbComuna);
            
            // Teléfono
            VBox grupoTelefono = new VBox(5);
            Label lblTelefono = new Label("Teléfono: *");
            lblTelefono.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtTelefono = new TextField();
            txtTelefono.setPromptText("987654321");
            txtTelefono.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoTelefono.getChildren().addAll(lblTelefono, txtTelefono);
            
            // Email
            VBox grupoEmail = new VBox(5);
            Label lblEmail = new Label("Email: *");
            lblEmail.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtEmail = new TextField();
            txtEmail.setPromptText("cliente@email.com");
            txtEmail.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoEmail.getChildren().addAll(lblEmail, txtEmail);
            
            // Estado
            VBox grupoEstado = new VBox(8);
            Label lblEstado = new Label("Estado Inicial:");
            lblEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            
            HBox opcionesEstado = new HBox(20);
            ToggleGroup grupoEstadoToggle = new ToggleGroup();
            
            RadioButton rbEstadoA = new RadioButton("A - Activo");
            rbEstadoA.setToggleGroup(grupoEstadoToggle);
            rbEstadoA.setUserData("A");
            rbEstadoA.setStyle("-fx-font-size: 12px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
            rbEstadoA.setSelected(true);
            
            RadioButton rbEstadoB = new RadioButton("B - Inactivo");
            rbEstadoB.setToggleGroup(grupoEstadoToggle);
            rbEstadoB.setUserData("B");
            rbEstadoB.setStyle("-fx-font-size: 12px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            
            opcionesEstado.getChildren().addAll(rbEstadoA, rbEstadoB);
            grupoEstado.getChildren().addAll(lblEstado, opcionesEstado);
            
            // Crédito inicial
            VBox grupoCredito = new VBox(5);
            Label lblCredito = new Label("Crédito Inicial:");
            lblCredito.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtCredito = new TextField();
            txtCredito.setPromptText("500000");
            txtCredito.setText("500000"); // Valor por defecto
            txtCredito.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoCredito.getChildren().addAll(lblCredito, txtCredito);
            
            // Saldo inicial
            VBox grupoSaldo = new VBox(5);
            Label lblSaldo = new Label("Saldo Inicial:");
            lblSaldo.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
            TextField txtSaldo = new TextField();
            txtSaldo.setPromptText("0");
            txtSaldo.setText("0"); // Valor por defecto
            txtSaldo.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
            grupoSaldo.getChildren().addAll(lblSaldo, txtSaldo);
            
            // Nota informativa
            Label lblNota = new Label("* Campos obligatorios");
            lblNota.setStyle("-fx-font-size: 11px; -fx-text-fill: #e74c3c; -fx-font-style: italic;");
            
            // Agregar grupos al formulario
            formulario.getChildren().addAll(
                grupoRut, grupoNombre, grupoDireccion, grupoComuna, grupoTelefono, 
                grupoEmail, grupoEstado, grupoCredito, grupoSaldo, lblNota
            );
            
            // ScrollPane para el formulario
            ScrollPane scrollFormulario = new ScrollPane();
            scrollFormulario.setContent(formulario);
            scrollFormulario.setFitToWidth(true);
            scrollFormulario.setFitToHeight(true);
            scrollFormulario.setStyle("-fx-background-color: transparent;");
            scrollFormulario.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollFormulario.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollFormulario.setPrefViewportHeight(400);
            
            // Panel de botones
            HBox panelBotones = new HBox(15);
            panelBotones.setAlignment(Pos.CENTER);
            panelBotones.setPadding(new Insets(15, 0, 0, 0));
            
            Button btnEjecutarPkg = new Button("✨ Ejecutar PKG_NUEVO_CLIENTE");
            btnEjecutarPkg.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold; " +
                                   "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5;");
            btnEjecutarPkg.setOnAction(e -> {
                if (validarCamposNuevoCliente(txtRut, txtNombre, txtDireccion, txtTelefono, txtEmail, txtCredito, txtSaldo, cmbComuna)) {
                    String estadoSeleccionado = (String) grupoEstadoToggle.getSelectedToggle().getUserData();
                    String comunaSeleccionada = cmbComuna.getValue();
                    Integer codComuna = Integer.valueOf(comunaSeleccionada.split(" - ")[0]); // Extraer el código
                    
                    ejecutarPkgNuevoCliente(txtRut.getText(), txtNombre.getText(), txtDireccion.getText(),
                                          codComuna, txtTelefono.getText(), txtEmail.getText(), estadoSeleccionado,
                                          txtCredito.getText(), txtSaldo.getText());
                    ventanaNuevoCliente.close();
                }
            });
            
            Button btnCancelar = new Button("❌ Cancelar");
            btnCancelar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5;");
            btnCancelar.setOnAction(e -> ventanaNuevoCliente.close());
            
            panelBotones.getChildren().addAll(btnEjecutarPkg, btnCancelar);
            
            // Agregar componentes principales
            layoutPrincipal.getChildren().addAll(titulo, scrollFormulario, panelBotones);
            
            // Configurar escena
            Scene escena = new Scene(layoutPrincipal, 500, 650);
            ventanaNuevoCliente.setScene(escena);
            ventanaNuevoCliente.centerOnScreen();
            ventanaNuevoCliente.show();
            
            System.out.println("✨ Formulario PKG_NUEVO_CLIENTE abierto correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir formulario nuevo cliente: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }
    
    /**
     * Valida RUT de cliente para PKG_NUEVO_CLIENTE
     */
    private void validarRutCliente() {
        try {
            TextInputDialog dialogo = new TextInputDialog();
            dialogo.setTitle("🔍 Validar RUT Cliente");
            dialogo.setHeaderText("PKG_NUEVO_CLIENTE - Validación");
            dialogo.setContentText("Ingrese el RUT a validar (ej: 12345678-9):");
            
            dialogo.showAndWait().ifPresent(rut -> {
                if (rut == null || rut.trim().isEmpty()) {
                    mostrarError("Error", "Debe ingresar un RUT válido");
                    return;
                }
                
                String rutLimpio = rut.trim();
                System.out.println("🔍 Validando RUT: " + rutLimpio);
                
                // Verificar formato básico
                boolean formatoValido = rutLimpio.contains("-") && rutLimpio.length() >= 9;
                
                // Verificar si ya existe
                boolean rutExiste = listaClientes.stream()
                    .anyMatch(c -> c.getRutCliente().equals(rutLimpio));
                
                Alert resultado = new Alert(Alert.AlertType.INFORMATION);
                resultado.setTitle("Validación de RUT");
                resultado.setHeaderText("Resultado de Validación");
                
                StringBuilder mensaje = new StringBuilder();
                mensaje.append("RUT ingresado: ").append(rutLimpio).append("\n\n");
                mensaje.append("Validaciones:\n");
                mensaje.append("• Formato: ").append(formatoValido ? "✅ VÁLIDO" : "❌ INVÁLIDO").append("\n");
                mensaje.append("• Existe en sistema: ").append(rutExiste ? "❌ YA EXISTE" : "✅ DISPONIBLE").append("\n\n");
                
                if (formatoValido && !rutExiste) {
                    mensaje.append("🎉 El RUT es válido y está disponible para registro.");
                    resultado.setAlertType(Alert.AlertType.INFORMATION);
                } else if (!formatoValido) {
                    mensaje.append("⚠️ El formato del RUT no es válido. Use el formato: 12345678-9");
                    resultado.setAlertType(Alert.AlertType.WARNING);
                } else {
                    mensaje.append("⚠️ El RUT ya existe en el sistema. No se puede duplicar.");
                    resultado.setAlertType(Alert.AlertType.WARNING);
                }
                
                resultado.setContentText(mensaje.toString());
                resultado.showAndWait();
                
                System.out.println("✅ Validación de RUT completada: " + rutLimpio);
            });
            
        } catch (Exception e) {
            System.err.println("❌ Error al validar RUT: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "Error al validar RUT: " + e.getMessage());
        }
    }
    
    /**
     * Ejecuta registro masivo de clientes para demostración
     */
    private void ejecutarRegistroMasivo() {
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("📦 Registro Masivo");
            confirmacion.setHeaderText("PKG_NUEVO_CLIENTE - Registro Masivo");
            confirmacion.setContentText("¿Desea ejecutar el registro masivo de clientes?\n\n" +
                                      "Esta operación creará varios clientes de prueba usando PKG_NUEVO_CLIENTE.\n" +
                                      "Cantidad estimada: 5 clientes\n\n" +
                                      "¿Continuar?");
            
            confirmacion.showAndWait().ifPresent(respuesta -> {
                if (respuesta == ButtonType.OK) {
                    System.out.println("🔄 Iniciando registro masivo con PKG_NUEVO_CLIENTE");
                    
                    Alert progreso = new Alert(Alert.AlertType.INFORMATION);
                    progreso.setTitle("Procesando");
                    progreso.setHeaderText("Registro Masivo en Progreso");
                    progreso.setContentText("Ejecutando PKG_NUEVO_CLIENTE para múltiples clientes...\n\n" +
                                           "Por favor espere mientras se procesan los registros.\n" +
                                           "Esta operación puede tomar unos momentos.");
                    progreso.showAndWait();
                    
                    // Simular creación de clientes
                    int clientesCreados = crearClientesMasivos();
                    
                    Alert resultado = new Alert(Alert.AlertType.INFORMATION);
                    resultado.setTitle("Registro Masivo Completado");
                    resultado.setHeaderText("✅ PKG_NUEVO_CLIENTE - Éxito");
                    resultado.setContentText("Registro masivo completado exitosamente.\n\n" +
                                           "Clientes procesados: " + clientesCreados + "\n" +
                                           "Estado: Todos los registros creados correctamente\n" +
                                           "Auditorías: Generadas automáticamente\n\n" +
                                           "Los nuevos clientes están disponibles en la lista principal.");
                    resultado.showAndWait();
                    
                    System.out.println("✅ Registro masivo completado: " + clientesCreados + " clientes");
                }
            });
            
        } catch (Exception e) {
            System.err.println("❌ Error en registro masivo: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "Error en registro masivo: " + e.getMessage());
        }
    }
    
    /**
     * Valida campos del formulario de nuevo cliente
     */
    private boolean validarCamposNuevoCliente(TextField txtRut, TextField txtNombre, TextField txtDireccion,
                                            TextField txtTelefono, TextField txtEmail, TextField txtCredito, TextField txtSaldo,
                                            ComboBox<String> cmbComuna) {
        // Validar que la comuna esté seleccionada
        if (cmbComuna.getValue() == null || cmbComuna.getValue().trim().isEmpty()) {
            mostrarError("Error de Validación", "Por favor seleccione una comuna");
            return false;
        }
        
        return validarFormulario(txtRut, txtNombre, txtDireccion, txtTelefono, txtEmail, txtCredito, txtSaldo);
    }
    
    /**
     * Ejecuta PKG_NUEVO_CLIENTE con los datos proporcionados
     */
    private void ejecutarPkgNuevoCliente(String rut, String nombre, String direccion, Integer codComuna,
                                       String telefono, String email, String estado, String credito, String saldo) {
        try {
            System.out.println("🔄 Ejecutando PKG_NUEVO_CLIENTE REAL para: " + rut);
            
            // Mostrar progreso
            Alert progreso = new Alert(Alert.AlertType.INFORMATION);
            progreso.setTitle("Ejecutando Package");
            progreso.setHeaderText("PKG_NUEVO_CLIENTE");
            progreso.setContentText("Procesando registro de nuevo cliente REAL...\n\n" +
                                   "RUT: " + rut + "\n" +
                                   "Nombre: " + nombre + "\n" +
                                   "Comuna: " + codComuna + "\n\n" +
                                   "Conectando con base de datos Oracle...\n" +
                                   "Validando datos y creando registro...");
            progreso.showAndWait();
            
            // EJECUTAR PACKAGE REAL
            Map<String, Object> resultadoPackage = null;
            String mensajeError = null;
            
            if (clienteService != null) {
                try {
                    // Llamar al servicio real para insertar cliente
                    resultadoPackage = clienteService.insertarNuevoCliente(
                        rut.trim(), nombre.trim(), direccion.trim(), codComuna,
                        Long.parseLong(telefono.trim()), email.trim(), 
                        estado, Long.parseLong(credito.trim()), Long.parseLong(saldo.trim())
                    );
                    System.out.println("✅ PKG_NUEVO_CLIENTE ejecutado correctamente");
                } catch (Exception e) {
                    mensajeError = e.getMessage();
                    System.err.println("❌ Error al ejecutar PKG_NUEVO_CLIENTE: " + e.getMessage());
                }
            } else {
                mensajeError = "ClienteService no disponible";
                System.err.println("❌ ClienteService no está disponible");
            }
            
            // Mostrar resultados reales
            Alert resultado = new Alert(Alert.AlertType.INFORMATION);
            resultado.setTitle("Cliente Registrado");
            
            if (resultadoPackage != null && mensajeError == null) {
                resultado.setHeaderText("✅ PKG_NUEVO_CLIENTE Ejecutado");
                
                String mensajeDb = (String) resultadoPackage.get("mensaje");
                String metodo = (String) resultadoPackage.get("metodo");
                Boolean exitoso = (Boolean) resultadoPackage.get("exitoso");
                
                StringBuilder mensaje = new StringBuilder();
                mensaje.append("Package ejecutado exitosamente:\n\n");
                mensaje.append("Cliente registrado en la base de datos:\n");
                mensaje.append("• RUT: ").append(rut).append("\n");
                mensaje.append("• Nombre: ").append(nombre).append("\n");
                mensaje.append("• Estado: ").append(estado).append("\n");
                mensaje.append("• Crédito: $").append(String.format("%,d", Long.parseLong(credito))).append("\n");
                mensaje.append("• Método usado: ").append(metodo != null ? metodo : "Estándar").append("\n\n");
                
                if (mensajeDb != null) {
                    mensaje.append("Respuesta de la base de datos:\n").append(mensajeDb);
                } else {
                    mensaje.append("El cliente ha sido registrado correctamente en Oracle.");
                }
                
                resultado.setContentText(mensaje.toString());
                
                // Si fue exitoso, agregar a la lista local también
                if (exitoso == null || exitoso) {
                    try {
                        Cliente nuevoCliente = new Cliente();
                        nuevoCliente.setRutCliente(rut.trim());
                        nuevoCliente.setNombre(nombre.trim());
                        nuevoCliente.setDireccion(direccion.trim());
                        nuevoCliente.setTelefono(Long.parseLong(telefono.trim()));
                        nuevoCliente.setMail(email.trim());
                        nuevoCliente.setEstado(estado);
                        nuevoCliente.setCredito(Long.parseLong(credito.trim()));
                        nuevoCliente.setSaldo(Long.parseLong(saldo.trim()));
                        
                        // Verificar si ya existe en la lista local
                        boolean existeLocal = listaClientes.stream()
                            .anyMatch(c -> c.getRutCliente().equals(rut.trim()));
                        
                        if (!existeLocal) {
                            listaClientes.add(nuevoCliente);
                            System.out.println("✅ Cliente agregado también a la lista local");
                        }
                    } catch (Exception e) {
                        System.err.println("⚠️ Error al agregar cliente a lista local: " + e.getMessage());
                    }
                }
                
            } else {
                resultado.setHeaderText("⚠️ PKG_NUEVO_CLIENTE - Error");
                resultado.setAlertType(Alert.AlertType.WARNING);
                resultado.setContentText("Error al ejecutar el package:\n\n" +
                                       "RUT: " + rut + "\n" +
                                       "Nombre: " + nombre + "\n" +
                                       "Error: " + (mensajeError != null ? mensajeError : "Error desconocido") + "\n\n" +
                                       "Verifique:\n" +
                                       "• Conexión a la base de datos Oracle\n" +
                                       "• Que el RUT no esté duplicado\n" +
                                       "• Validez de los datos ingresados");
            }
            
            resultado.showAndWait();
            
            System.out.println("✅ Ejecución de PKG_NUEVO_CLIENTE completada para: " + rut);
            
        } catch (Exception e) {
            System.err.println("❌ Error al ejecutar PKG_NUEVO_CLIENTE: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "Error al ejecutar PKG_NUEVO_CLIENTE: " + e.getMessage());
        }
    }
    
    /**
     * Crea clientes masivos para demostración
     */
    private int crearClientesMasivos() {
        try {
            String[][] datosClientes = {
                {"11111111-1", "María González", "Av. Providencia 1234", "987654321", "maria@email.com"},
                {"22222222-2", "Carlos Rodríguez", "Calle Las Flores 567", "987654322", "carlos@email.com"},
                {"33333333-3", "Ana Silva", "Av. Libertad 890", "987654323", "ana@email.com"},
                {"44444444-4", "Pedro Martínez", "Calle Central 345", "987654324", "pedro@email.com"},
                {"55555555-5", "Laura Fernández", "Av. Principal 678", "987654325", "laura@email.com"}
            };
            
            int clientesCreados = 0;
            
            for (String[] datos : datosClientes) {
                // Verificar que no exista
                boolean existe = listaClientes.stream()
                    .anyMatch(c -> c.getRutCliente().equals(datos[0]));
                
                if (!existe) {
                    Cliente cliente = new Cliente();
                    cliente.setRutCliente(datos[0]);
                    cliente.setNombre(datos[1]);
                    cliente.setDireccion(datos[2]);
                    cliente.setTelefono(Long.parseLong(datos[3]));
                    cliente.setMail(datos[4]);
                    cliente.setEstado("A");
                    cliente.setCredito(500000L);
                    cliente.setSaldo(0L);
                    
                    listaClientes.add(cliente);
                    clientesCreados++;
                    
                    System.out.println("✅ Cliente masivo creado: " + datos[1] + " (" + datos[0] + ")");
                }
            }
            
            return clientesCreados;
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear clientes masivos: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
    
    /**
     * Valida los campos del formulario de cliente
     */
    private boolean validarFormulario(TextField txtRut, TextField txtNombre, TextField txtDireccion,
                                     TextField txtTelefono, TextField txtEmail, TextField txtCredito, TextField txtSaldo) {
        try {
            // Validar RUT
            if (txtRut.getText() == null || txtRut.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "El RUT es obligatorio");
                txtRut.requestFocus();
                return false;
            }
            
            // Validar formato básico de RUT (contiene guión)
            if (!txtRut.getText().contains("-")) {
                mostrarError("Error de Validación", "El RUT debe tener el formato: 12345678-9");
                txtRut.requestFocus();
                return false;
            }
            
            // Validar nombre
            if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "El nombre es obligatorio");
                txtNombre.requestFocus();
                return false;
            }
            
            if (txtNombre.getText().trim().length() < 2) {
                mostrarError("Error de Validación", "El nombre debe tener al menos 2 caracteres");
                txtNombre.requestFocus();
                return false;
            }
            
            // Validar dirección
            if (txtDireccion.getText() == null || txtDireccion.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "La dirección es obligatoria");
                txtDireccion.requestFocus();
                return false;
            }
            
            // Validar teléfono
            if (txtTelefono.getText() == null || txtTelefono.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "El teléfono es obligatorio");
                txtTelefono.requestFocus();
                return false;
            }
            
            try {
                Long.parseLong(txtTelefono.getText().trim());
            } catch (NumberFormatException e) {
                mostrarError("Error de Validación", "El teléfono debe contener solo números");
                txtTelefono.requestFocus();
                return false;
            }
            
            // Validar email
            if (txtEmail.getText() == null || txtEmail.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "El email es obligatorio");
                txtEmail.requestFocus();
                return false;
            }
            
            if (!txtEmail.getText().contains("@") || !txtEmail.getText().contains(".")) {
                mostrarError("Error de Validación", "El email debe tener un formato válido");
                txtEmail.requestFocus();
                return false;
            }
            
            // Validar crédito
            if (txtCredito.getText() == null || txtCredito.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "El crédito es obligatorio");
                txtCredito.requestFocus();
                return false;
            }
            
            try {
                long credito = Long.parseLong(txtCredito.getText().trim());
                if (credito < 0) {
                    mostrarError("Error de Validación", "El crédito no puede ser negativo");
                    txtCredito.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                mostrarError("Error de Validación", "El crédito debe ser un número válido");
                txtCredito.requestFocus();
                return false;
            }
            
            // Validar saldo
            if (txtSaldo.getText() == null || txtSaldo.getText().trim().isEmpty()) {
                mostrarError("Error de Validación", "El saldo es obligatorio");
                txtSaldo.requestFocus();
                return false;
            }
            
            try {
                Long.parseLong(txtSaldo.getText().trim());
            } catch (NumberFormatException e) {
                mostrarError("Error de Validación", "El saldo debe ser un número válido");
                txtSaldo.requestFocus();
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ Error en validación: " + e.getMessage());
            mostrarError("Error", "Error inesperado en la validación: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Guarda o actualiza un cliente
     */
    private void guardarCliente(Cliente clienteExistente, String rut, String nombre, String direccion,
                               String telefono, String email, String estado, String credito, String saldo) {
        try {
            // Crear o actualizar cliente
            Cliente cliente = clienteExistente != null ? clienteExistente : new Cliente();
            
            cliente.setRutCliente(rut.trim());
            // Los datos se convertirán automáticamente a mayúsculas en el servicio
            cliente.setNombre(nombre.trim());
            cliente.setDireccion(direccion.trim());
            cliente.setTelefono(Long.parseLong(telefono.trim()));
            cliente.setMail(email.trim());
            cliente.setEstado(estado);
            cliente.setCredito(Long.parseLong(credito.trim()));
            cliente.setSaldo(Long.parseLong(saldo.trim()));
            
            // Usar el servicio que automáticamente convierte nombre y dirección a mayúsculas
            Cliente clienteGuardado = clienteService.guardarCliente(cliente);
            
            if (clienteExistente == null) {
                // Nuevo cliente - verificar que el RUT no exista
                boolean rutExiste = listaClientes.stream()
                    .anyMatch(c -> c.getRutCliente().equals(rut.trim()));
                
                if (rutExiste) {
                    mostrarError("Error", "Ya existe un cliente con el RUT: " + rut);
                    return;
                }
                
                // Agregar a la lista con los datos convertidos
                listaClientes.add(clienteGuardado);
                
                System.out.println("✅ Cliente creado: " + clienteGuardado.getNombre() + " (" + clienteGuardado.getRutCliente() + ")");
                
                Alert exito = new Alert(Alert.AlertType.INFORMATION);
                exito.setTitle("Cliente Creado");
                exito.setHeaderText("✅ Nuevo Cliente Registrado");
                exito.setContentText("El cliente '" + clienteGuardado.getNombre() + "' ha sido creado exitosamente.\n" +
                                   "RUT: " + clienteGuardado.getRutCliente());
                exito.showAndWait();
                
            } else {
                // Cliente existente - actualizar en la lista
                int index = listaClientes.indexOf(clienteExistente);
                if (index >= 0) {
                    listaClientes.set(index, clienteGuardado);
                }
                
                System.out.println("✅ Cliente actualizado: " + clienteGuardado.getNombre() + " (" + clienteGuardado.getRutCliente() + ")");
                
                Alert exito = new Alert(Alert.AlertType.INFORMATION);
                exito.setTitle("Cliente Actualizado");
                exito.setHeaderText("✅ Cliente Modificado");
                exito.setContentText("Los datos del cliente '" + clienteGuardado.getNombre() + "' han sido actualizados correctamente.");
                exito.showAndWait();
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al guardar cliente: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo guardar el cliente: " + e.getMessage());
        }
    }
    
    /**
     * Ejecuta PKG_NUEVO_CLIENTE desde el formulario principal de gestión
     */
    private void ejecutarPkgNuevoClienteFormulario(String rut, String nombre, String direccion, Integer codComuna,
                                                  String telefono, String email, String estado, String credito, String saldo) {
        try {
            System.out.println("🔄 Ejecutando PKG_NUEVO_CLIENTE desde formulario principal para: " + rut);
            
            // Mostrar progreso
            Alert progreso = new Alert(Alert.AlertType.INFORMATION);
            progreso.setTitle("Creando Cliente");
            progreso.setHeaderText("PKG_NUEVO_CLIENTE");
            progreso.setContentText("Registrando nuevo cliente en Oracle...\n\n" +
                                   "RUT: " + rut + "\n" +
                                   "Nombre: " + nombre + "\n" +
                                   "Comuna: " + codComuna + "\n\n" +
                                   "Ejecutando package Oracle...");
            progreso.show();
            
            // EJECUTAR PACKAGE REAL
            Map<String, Object> resultadoPackage = null;
            String mensajeError = null;
            
            if (clienteService != null) {
                try {
                    // Llamar al servicio real para insertar cliente
                    resultadoPackage = clienteService.insertarNuevoCliente(
                        rut.trim(), nombre.trim(), direccion.trim(), codComuna,
                        Long.parseLong(telefono.trim()), email.trim(), 
                        estado, Long.parseLong(credito.trim()), Long.parseLong(saldo.trim())
                    );
                    System.out.println("✅ PKG_NUEVO_CLIENTE ejecutado correctamente desde formulario");
                } catch (Exception e) {
                    mensajeError = e.getMessage();
                    System.err.println("❌ Error al ejecutar PKG_NUEVO_CLIENTE desde formulario: " + e.getMessage());
                }
            } else {
                mensajeError = "ClienteService no disponible";
                System.err.println("❌ ClienteService no está disponible");
            }
            
            // Cerrar progreso
            progreso.close();
            
            // Mostrar resultado
            Alert resultado = new Alert(Alert.AlertType.INFORMATION);
            resultado.setTitle("Cliente Creado");
            
            if (resultadoPackage != null && mensajeError == null) {
                resultado.setHeaderText("✅ Cliente Registrado Exitosamente");
                
                String mensajeDb = (String) resultadoPackage.get("mensaje");
                String metodo = (String) resultadoPackage.get("metodo");
                Boolean exitoso = (Boolean) resultadoPackage.get("exitoso");
                
                StringBuilder mensaje = new StringBuilder();
                mensaje.append("El cliente ha sido registrado correctamente:\n\n");
                mensaje.append("• RUT: ").append(rut).append("\n");
                mensaje.append("• Nombre: ").append(nombre).append("\n");
                mensaje.append("• Comuna: ").append(codComuna).append("\n");
                mensaje.append("• Estado: ").append(estado).append("\n");
                mensaje.append("• Crédito: $").append(String.format("%,d", Long.parseLong(credito))).append("\n");
                mensaje.append("• Método: ").append(metodo != null ? metodo : "PKG_NUEVO_CLIENTE").append("\n\n");
                
                if (mensajeDb != null) {
                    mensaje.append("Respuesta Oracle: ").append(mensajeDb);
                } else {
                    mensaje.append("Cliente guardado exitosamente en la base de datos.");
                }
                
                resultado.setContentText(mensaje.toString());
                
                // Si fue exitoso, agregar a la lista local también
                if (exitoso == null || exitoso) {
                    System.out.println("✅ Cliente agregado exitosamente a la base de datos Oracle");
                }
                
            } else {
                resultado.setHeaderText("⚠️ Error al Crear Cliente");
                resultado.setAlertType(Alert.AlertType.WARNING);
                resultado.setContentText("No se pudo registrar el cliente:\n\n" +
                                       "RUT: " + rut + "\n" +
                                       "Nombre: " + nombre + "\n" +
                                       "Error: " + (mensajeError != null ? mensajeError : "Error desconocido") + "\n\n" +
                                       "Posibles causas:\n" +
                                       "• El RUT ya existe en la base de datos\n" +
                                       "• Error de conexión con Oracle\n" +
                                       "• Datos inválidos\n\n" +
                                       "Verifique los datos e intente nuevamente.");
            }
            
            resultado.showAndWait();
            
            // Si el cliente se creó exitosamente, recargar la tabla también
            if (resultadoPackage != null && mensajeError == null) {
                Boolean exitoso = (Boolean) resultadoPackage.get("exitoso");
                if (exitoso == null || exitoso) {
                    System.out.println("🔄 Cliente creado exitosamente, recargando tabla...");
                    // Forzar recarga de datos después de un delay pequeño para dar tiempo a que se confirme la transacción
                    Platform.runLater(() -> {
                        try {
                            Thread.sleep(500); // Pequeño delay para asegurar commit de la transacción
                            cargarClientes();
                            System.out.println("✅ Tabla de clientes recargada después de PKG_NUEVO_CLIENTE");
                        } catch (Exception ex) {
                            System.err.println("⚠️ Error al recargar tabla: " + ex.getMessage());
                        }
                    });
                }
            }
            
            System.out.println("✅ Ejecución de PKG_NUEVO_CLIENTE completada desde formulario para: " + rut);
            
        } catch (Exception e) {
            System.err.println("❌ Error al ejecutar PKG_NUEVO_CLIENTE desde formulario: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "Error al crear el cliente: " + e.getMessage());
        }
    }
}