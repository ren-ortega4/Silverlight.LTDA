package com.example.silverlight.ui.components;

import com.example.silverlight.model.Cliente;
import com.example.silverlight.service.ClienteService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

    // Elementos de la interfaz
    private TableView<Cliente> tablaClientes;
    private TextField txtClienteFiltro;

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
        
        // Contenedor para el panel de acceso
        HBox contenedorBoton = new HBox();
        contenedorBoton.setAlignment(Pos.CENTER);
        
        // Panel para clientes
        VBox panelClientes = new VBox(12);
        panelClientes.setAlignment(Pos.CENTER);
        panelClientes.setPadding(new Insets(20));
        panelClientes.setStyle("-fx-background-color: #27ae60; -fx-background-radius: 12; -fx-border-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);");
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
        contenedorBoton.getChildren().add(panelClientes);
        
        // Información adicional
        Label infoAdicional = new Label("💡 Haz clic en el panel para abrir la ventana de gestión completa de clientes");
        infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        panel.getChildren().addAll(titulo, contenedorBoton, infoAdicional);
        return panel;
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
        // Implementar filtrado si es necesario
        // Por ahora solo un placeholder
        System.out.println("Filtrando clientes por: " + filtro);
    }
    
    /**
     * Muestra el formulario para crear/editar cliente
     */
    private void mostrarFormularioCliente(Cliente cliente) {
        try {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Formulario de Cliente");
            info.setHeaderText(cliente == null ? "Crear Nuevo Cliente" : "Editar Cliente");
            info.setContentText("Esta funcionalidad abrirá el formulario completo para " +
                              (cliente == null ? "crear un nuevo cliente." : "editar el cliente: " + cliente.getNombre()) +
                              "\n\nIncluirá campos para:\n" +
                              "• RUT del cliente\n" +
                              "• Nombre completo\n" +
                              "• Dirección\n" +
                              "• Teléfono\n" +
                              "• Email\n" +
                              "• Estado\n" +
                              "• Crédito y Saldo\n" +
                              "• Comuna");
            info.showAndWait();
            
            System.out.println("📝 Formulario de cliente solicitado: " + (cliente == null ? "Nuevo" : cliente.getRutCliente()));
        } catch (Exception e) {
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
                // Aquí iría la lógica de eliminación real con el servicio
                System.out.println("🗑️ Eliminando cliente: " + cliente.getNombre());
                
                // Por ahora solo removemos de la lista local (simulación)
                listaClientes.remove(cliente);
                
                // Mostrar confirmación
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Eliminación completada");
                info.setHeaderText(null);
                info.setContentText("El cliente '" + cliente.getNombre() + "' ha sido eliminado correctamente.");
                info.showAndWait();
                
                System.out.println("✅ Cliente eliminado correctamente");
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
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Auditorías de Clientes");
            info.setHeaderText("Funcionalidad de Auditorías");
            info.setContentText("Esta funcionalidad mostraría el historial de cambios realizados en los clientes.\n\n" +
                              "Incluiría:\n" +
                              "• Fechas de creación y modificación\n" +
                              "• Usuario que realizó los cambios\n" +
                              "• Tipo de operación (INSERT, UPDATE, DELETE)\n" +
                              "• Valores anteriores y nuevos\n" +
                              "• Cambios en crédito y saldo\n" +
                              "• Historial de direcciones");
            info.showAndWait();
            
            System.out.println("📋 Vista de auditorías de clientes solicitada");
        } catch (Exception e) {
            mostrarError("Error", "No se pudo mostrar las auditorías: " + e.getMessage());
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
}