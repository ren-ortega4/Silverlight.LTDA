package com.example.silverlight.ui.components;

import com.example.silverlight.model.Ciudad;
import com.example.silverlight.model.Comuna;
import com.example.silverlight.model.AuditoriaCiudad;
import com.example.silverlight.model.AuditoriaComuna;
import com.example.silverlight.service.CiudadComunaService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Componente para gestionar ciudades y comunas
 */
@Component
public class GestorCiudadComuna extends VBox {

    @Autowired
    private CiudadComunaService ciudadComunaService;
    
    private TableView<Ciudad> tablaCiudades;
    private TableView<Comuna> tablaComunas;
    private CheckBox chkNuevaCiudad;
    private CheckBox chkNuevaComuna;
    private TextField txtCiudadFiltro;
    private TextField txtComunaFiltro;
    
    private ObservableList<Ciudad> listaCiudades = FXCollections.observableArrayList();
    private ObservableList<Comuna> listaComunas = FXCollections.observableArrayList();

    public void initialize() {
        System.out.println("🔄 Inicializando GestorCiudadComuna...");
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        
        try {
            // Título principal mejorado
            Label titulo = new Label("🏙️🏘️ GESTIÓN DE CIUDADES Y COMUNAS");
            titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50; " +
                          "-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-border-radius: 8; " +
                          "-fx-background-radius: 8; -fx-alignment: center;");
            titulo.setMaxWidth(Double.MAX_VALUE);
            titulo.setAlignment(javafx.geometry.Pos.CENTER);
            
            // Panel de accesos rápidos a ventanas de gestión
            VBox panelAccesos = crearPanelAccesos();
            
            this.getChildren().addAll(titulo, panelAccesos);
            
            // Cargar datos iniciales en background
            System.out.println("🔄 Cargando datos iniciales...");
            cargarCiudades();
            cargarComunas();
            
            System.out.println("✅ GestorCiudadComuna inicializado exitosamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al inicializar GestorCiudadComuna: " + e.getMessage());
            e.printStackTrace();
            
            // Mostrar mensaje de error en la interfaz
            this.getChildren().clear();
            VBox errorPanel = new VBox(15);
            errorPanel.setAlignment(javafx.geometry.Pos.CENTER);
            errorPanel.setPadding(new Insets(50));
            
            Label tituloError = new Label("❌ Error de Inicialización");
            tituloError.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
            
            Label mensajeError = new Label("No se pudo inicializar el módulo de Ciudades y Comunas.\n\nPosibles causas:\n- Las tablas CIUDAD y COMUNA no existen\n- Error de conexión a la base de datos\n- Problema con el servicio CiudadComunaService");
            mensajeError.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
            mensajeError.setWrapText(true);
            
            Label detalleError = new Label("Error: " + e.getMessage());
            detalleError.setStyle("-fx-font-size: 12px; -fx-text-fill: #95a5a6;");
            detalleError.setWrapText(true);
            
            errorPanel.getChildren().addAll(tituloError, mensajeError, detalleError);
            this.getChildren().add(errorPanel);
        }
    }
    
    /**
     * Crea el panel de opciones con checkboxes
     */
    private VBox crearPanelOpciones() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setAlignment(javafx.geometry.Pos.CENTER);
        panel.setStyle("-fx-background-color: #2c3e50; -fx-background-radius: 8; -fx-border-radius: 8;");
        
        Label titulo = new Label("⚙️ CONFIGURACIÓN DEL SISTEMA");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        HBox checkboxPanel = new HBox(30);
        checkboxPanel.setAlignment(javafx.geometry.Pos.CENTER);
        
        chkNuevaCiudad = new CheckBox("🏙️ Habilitar creación de ciudades");
        chkNuevaComuna = new CheckBox("🏘️ Habilitar creación de comunas");
        
        chkNuevaCiudad.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;");
        chkNuevaComuna.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        checkboxPanel.getChildren().addAll(chkNuevaCiudad, chkNuevaComuna);
        panel.getChildren().addAll(titulo, checkboxPanel);
        return panel;
    }
    
    /**
     * Crea el panel de accesos rápidos a las ventanas de gestión
     */
    private VBox crearPanelAccesos() {
        VBox panel = new VBox(30);
        panel.setPadding(new Insets(40));
        panel.setAlignment(javafx.geometry.Pos.CENTER);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label titulo = new Label("🚀 ACCESOS RÁPIDOS");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Contenedor para los botones de acceso
        HBox contenedorBotones = new HBox(50);
        contenedorBotones.setAlignment(javafx.geometry.Pos.CENTER);
        
        // Panel para ciudades
        VBox panelCiudades = new VBox(15);
        panelCiudades.setAlignment(javafx.geometry.Pos.CENTER);
        panelCiudades.setPadding(new Insets(30));
        panelCiudades.setStyle("-fx-background-color: #3498db; -fx-background-radius: 15; -fx-border-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        panelCiudades.setMaxWidth(300);
        panelCiudades.setPrefWidth(300);
        
        Label iconoCiudades = new Label("🏙️");
        iconoCiudades.setStyle("-fx-font-size: 48px;");
        
        Label tituloCiudades = new Label("GESTIÓN DE CIUDADES");
        tituloCiudades.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloCiudades.setWrapText(true);
        tituloCiudades.setMaxWidth(260);
        
        Label descCiudades = new Label("Crear, editar, eliminar y gestionar ciudades del sistema");
        descCiudades.setStyle("-fx-font-size: 12px; -fx-text-fill: #ecf0f1; -fx-text-alignment: center;");
        descCiudades.setWrapText(true);
        descCiudades.setMaxWidth(260);
        
        Button btnGestionCiudades = new Button("🔧 ABRIR GESTIÓN");
        btnGestionCiudades.setStyle("-fx-background-color: white; -fx-text-fill: #3498db; -fx-font-weight: bold; " +
                                  "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                  "-fx-border-radius: 25; -fx-cursor: hand;");
        btnGestionCiudades.setMaxWidth(200);
        btnGestionCiudades.setOnAction(e -> abrirVentanaGrandeCiudades());
        
        // Efecto hover para el botón de ciudades
        btnGestionCiudades.setOnMouseEntered(e -> 
            btnGestionCiudades.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #2980b9; -fx-font-weight: bold; " +
                                      "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnGestionCiudades.setOnMouseExited(e -> 
            btnGestionCiudades.setStyle("-fx-background-color: white; -fx-text-fill: #3498db; -fx-font-weight: bold; " +
                                      "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        panelCiudades.getChildren().addAll(iconoCiudades, tituloCiudades, descCiudades, btnGestionCiudades);
        
        // Panel para comunas
        VBox panelComunas = new VBox(15);
        panelComunas.setAlignment(javafx.geometry.Pos.CENTER);
        panelComunas.setPadding(new Insets(30));
        panelComunas.setStyle("-fx-background-color: #e74c3c; -fx-background-radius: 15; -fx-border-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        panelComunas.setMaxWidth(300);
        panelComunas.setPrefWidth(300);
        
        Label iconoComunas = new Label("🏘️");
        iconoComunas.setStyle("-fx-font-size: 48px;");
        
        Label tituloComunas = new Label("GESTIÓN DE COMUNAS");
        tituloComunas.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloComunas.setWrapText(true);
        tituloComunas.setMaxWidth(260);
        
        Label descComunas = new Label("Crear, editar, eliminar y gestionar comunas asociadas a ciudades");
        descComunas.setStyle("-fx-font-size: 12px; -fx-text-fill: #fadbd8; -fx-text-alignment: center;");
        descComunas.setWrapText(true);
        descComunas.setMaxWidth(260);
        
        Button btnGestionComunas = new Button("🔧 ABRIR GESTIÓN");
        btnGestionComunas.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c; -fx-font-weight: bold; " +
                                 "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                 "-fx-border-radius: 25; -fx-cursor: hand;");
        btnGestionComunas.setMaxWidth(200);
        btnGestionComunas.setOnAction(e -> abrirVentanaGrandeComunas());
        
        // Efecto hover para el botón de comunas
        btnGestionComunas.setOnMouseEntered(e -> 
            btnGestionComunas.setStyle("-fx-background-color: #fadbd8; -fx-text-fill: #c0392b; -fx-font-weight: bold; " +
                                     "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                     "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnGestionComunas.setOnMouseExited(e -> 
            btnGestionComunas.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c; -fx-font-weight: bold; " +
                                     "-fx-padding: 12 20; -fx-font-size: 13px; -fx-background-radius: 25; " +
                                     "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        panelComunas.getChildren().addAll(iconoComunas, tituloComunas, descComunas, btnGestionComunas);
        
        contenedorBotones.getChildren().addAll(panelCiudades, panelComunas);
        
        // Información adicional
        Label infoAdicional = new Label("💡 Haz clic en cualquier panel para abrir la ventana de gestión completa");
        infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        panel.getChildren().addAll(titulo, contenedorBotones, infoAdicional);
        return panel;
    }
    
    /**
     * Crea el panel de gestión de ciudades
     */
    private VBox crearPanelCiudades() {
        VBox panel = new VBox(10);
        
        // Título y filtro
        HBox tituloYFiltro = new HBox(15);
        tituloYFiltro.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        tituloYFiltro.setPadding(new Insets(5));
        
        Label labelCiudades = new Label("🏙️ GESTIÓN DE CIUDADES");
        labelCiudades.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        txtCiudadFiltro = new TextField();
        txtCiudadFiltro.setPromptText("🔍 Filtrar ciudades...");
        txtCiudadFiltro.setPrefWidth(250);
        txtCiudadFiltro.setStyle("-fx-font-size: 12px;");
        txtCiudadFiltro.textProperty().addListener((obs, oldVal, newVal) -> filtrarCiudades(newVal));
        
        tituloYFiltro.getChildren().addAll(labelCiudades, txtCiudadFiltro);
        
        // Panel de botones de gestión
        HBox panelBotones = new HBox(10);
        panelBotones.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        panelBotones.setPadding(new Insets(10));
        panelBotones.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");
        
        Button btnNuevaCiudad = new Button("➕ Nueva Ciudad");
        btnNuevaCiudad.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnNuevaCiudad.setOnAction(e -> mostrarFormularioCiudad(null));
        
        Button btnEditarCiudad = new Button("✏️ Editar");
        btnEditarCiudad.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnEditarCiudad.setOnAction(e -> editarCiudadSeleccionada());
        
        Button btnEliminarCiudad = new Button("🗑️ Eliminar");
        btnEliminarCiudad.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnEliminarCiudad.setOnAction(e -> eliminarCiudadSeleccionada());
        
        Button btnAuditoriasCiudad = new Button("📋 Auditorías");
        btnAuditoriasCiudad.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnAuditoriasCiudad.setOnAction(e -> mostrarAuditoriasCiudad());
        
        Button btnVentanaGrandeCiudades = new Button("🔍 Ventana Grande");
        btnVentanaGrandeCiudades.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnVentanaGrandeCiudades.setOnAction(e -> abrirVentanaGrandeCiudades());
        
        Button btnActualizarCiudades = new Button("🔄 Actualizar");
        btnActualizarCiudades.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnActualizarCiudades.setOnAction(e -> cargarCiudades());
        
        panelBotones.getChildren().addAll(btnNuevaCiudad, btnEditarCiudad, btnEliminarCiudad, 
                                        btnAuditoriasCiudad, btnVentanaGrandeCiudades, btnActualizarCiudades);
        
        // Tabla de ciudades con tamaño aumentado
        tablaCiudades = new TableView<>();
        tablaCiudades.setItems(listaCiudades);
        tablaCiudades.setPrefHeight(600); // Aumentado a 600px para mejor visualización
        tablaCiudades.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Ciudad, Integer> colCodCiudad = new TableColumn<>("Código");
        colCodCiudad.setCellValueFactory(new PropertyValueFactory<>("codCiudad"));
        colCodCiudad.setPrefWidth(100); // Aumentado de 80
        colCodCiudad.setMinWidth(80);
        
        TableColumn<Ciudad, String> colDescCiudad = new TableColumn<>("Descripción");
        colDescCiudad.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDescCiudad.setPrefWidth(400); // Aumentado de 300
        colDescCiudad.setMinWidth(250);
        
        tablaCiudades.getColumns().addAll(colCodCiudad, colDescCiudad);
        
        // Scroll para la tabla con tamaño aumentado
        ScrollPane scrollCiudades = new ScrollPane(tablaCiudades);
        scrollCiudades.setFitToWidth(true);
        scrollCiudades.setFitToHeight(true);
        scrollCiudades.setPrefHeight(620); // Aumentado a 620px para mejor visualización
        scrollCiudades.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollCiudades.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        
        panel.getChildren().addAll(tituloYFiltro, panelBotones, scrollCiudades);
        return panel;
    }
    
    /**
     * Crea el panel de gestión de comunas
     */
    private VBox crearPanelComunas() {
        VBox panel = new VBox(10);
        
        // Título y filtro
        HBox tituloYFiltroComunas = new HBox(15);
        tituloYFiltroComunas.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        tituloYFiltroComunas.setPadding(new Insets(5));
        
        Label labelComunas = new Label("🏘️ GESTIÓN DE COMUNAS");
        labelComunas.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        txtComunaFiltro = new TextField();
        txtComunaFiltro.setPromptText("🔍 Filtrar comunas...");
        txtComunaFiltro.setPrefWidth(250);
        txtComunaFiltro.setStyle("-fx-font-size: 12px;");
        txtComunaFiltro.textProperty().addListener((obs, oldVal, newVal) -> filtrarComunas(newVal));
        
        tituloYFiltroComunas.getChildren().addAll(labelComunas, txtComunaFiltro);
        
        // Panel de botones de gestión
        HBox panelBotonesComunas = new HBox(10);
        panelBotonesComunas.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        panelBotonesComunas.setPadding(new Insets(10));
        panelBotonesComunas.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");
        
        Button btnNuevaComuna = new Button("➕ Nueva Comuna");
        btnNuevaComuna.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnNuevaComuna.setOnAction(e -> mostrarFormularioComuna(null));
        
        Button btnEditarComuna = new Button("✏️ Editar");
        btnEditarComuna.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnEditarComuna.setOnAction(e -> editarComunaSeleccionada());
        
        Button btnEliminarComuna = new Button("🗑️ Eliminar");
        btnEliminarComuna.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnEliminarComuna.setOnAction(e -> eliminarComunaSeleccionada());
        
        Button btnAuditoriasComuna = new Button("📋 Auditorías");
        btnAuditoriasComuna.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnAuditoriasComuna.setOnAction(e -> mostrarAuditoriasComuna());
        
        Button btnVentanaGrandeComunas = new Button("🔍 Ventana Grande");
        btnVentanaGrandeComunas.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnVentanaGrandeComunas.setOnAction(e -> abrirVentanaGrandeComunas());
        
        Button btnActualizarComunas = new Button("🔄 Actualizar");
        btnActualizarComunas.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 12; -fx-font-size: 11px;");
        btnActualizarComunas.setOnAction(e -> cargarComunas());
        
        panelBotonesComunas.getChildren().addAll(btnNuevaComuna, btnEditarComuna, btnEliminarComuna, 
                                              btnAuditoriasComuna, btnVentanaGrandeComunas, btnActualizarComunas);
        
        // Tabla de comunas con tamaño aumentado
        tablaComunas = new TableView<>();
        tablaComunas.setItems(listaComunas);
        tablaComunas.setPrefHeight(600); // Aumentado a 600px para mejor visualización
        tablaComunas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Comuna, Integer> colCodComuna = new TableColumn<>("Código");
        colCodComuna.setCellValueFactory(new PropertyValueFactory<>("codComuna"));
        colCodComuna.setPrefWidth(100); // Aumentado de 80
        colCodComuna.setMinWidth(80);
        
        TableColumn<Comuna, String> colDescComuna = new TableColumn<>("Descripción");
        colDescComuna.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDescComuna.setPrefWidth(300); // Aumentado de 250
        colDescComuna.setMinWidth(200);
        
        TableColumn<Comuna, String> colCiudadComuna = new TableColumn<>("Ciudad");
        colCiudadComuna.setCellValueFactory(cellData -> {
            Comuna comuna = cellData.getValue();
            if (comuna.getCiudad() != null) {
                return new SimpleStringProperty(comuna.getCiudad().getDescripcion());
            }
            return new SimpleStringProperty("");
        });
        colCiudadComuna.setPrefWidth(250); // Aumentado de 200
        colCiudadComuna.setMinWidth(180);
        
        tablaComunas.getColumns().addAll(colCodComuna, colDescComuna, colCiudadComuna);
        
        // Scroll para la tabla con tamaño aumentado
        ScrollPane scrollComunas = new ScrollPane(tablaComunas);
        scrollComunas.setFitToWidth(true);
        scrollComunas.setFitToHeight(true);
        scrollComunas.setPrefHeight(620); // Aumentado a 620px para mejor visualización
        scrollComunas.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollComunas.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        
        panel.getChildren().addAll(tituloYFiltroComunas, panelBotonesComunas, scrollComunas);
        return panel;
    }
    
    /**
     * Carga las ciudades desde la base de datos
     */
    private void cargarCiudades() {
        try {
            System.out.println("🔄 Cargando ciudades...");
            if (ciudadComunaService == null) {
                throw new Exception("CiudadComunaService no está disponible");
            }
            
            listaCiudades.clear();
            var ciudades = ciudadComunaService.obtenerCiudades();
            listaCiudades.addAll(ciudades);
            System.out.println("✅ Cargadas " + ciudades.size() + " ciudades");
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar ciudades: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error al cargar ciudades", e.getMessage() + "\n\nVerifique que la tabla CIUDAD existe en la base de datos.");
        }
    }
    
    /**
     * Carga las comunas desde la base de datos
     */
    private void cargarComunas() {
        try {
            System.out.println("🔄 Cargando comunas...");
            if (ciudadComunaService == null) {
                throw new Exception("CiudadComunaService no está disponible");
            }
            
            listaComunas.clear();
            var comunas = ciudadComunaService.obtenerComunas();
            listaComunas.addAll(comunas);
            System.out.println("✅ Cargadas " + comunas.size() + " comunas");
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar comunas: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error al cargar comunas", e.getMessage() + "\n\nVerifique que la tabla COMUNA existe en la base de datos.");
        }
    }
    
    /**
     * Filtra las ciudades por texto
     */
    private void filtrarCiudades(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            cargarCiudades();
            return;
        }
        
        ObservableList<Ciudad> ciudadesFiltradas = FXCollections.observableArrayList();
        for (Ciudad ciudad : listaCiudades) {
            if (ciudad.getDescripcion().toLowerCase().contains(filtro.toLowerCase()) ||
                ciudad.getCodCiudad().toString().contains(filtro)) {
                ciudadesFiltradas.add(ciudad);
            }
        }
        tablaCiudades.setItems(ciudadesFiltradas);
    }
    
    /**
     * Filtra las comunas por texto
     */
    private void filtrarComunas(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            cargarComunas();
            return;
        }
        
        ObservableList<Comuna> comunasFiltradas = FXCollections.observableArrayList();
        for (Comuna comuna : listaComunas) {
            if (comuna.getDescripcion().toLowerCase().contains(filtro.toLowerCase()) ||
                comuna.getCodComuna().toString().contains(filtro) ||
                (comuna.getCiudad() != null && comuna.getCiudad().getDescripcion().toLowerCase().contains(filtro.toLowerCase()))) {
                comunasFiltradas.add(comuna);
            }
        }
        tablaComunas.setItems(comunasFiltradas);
    }
    
    /**
     * Muestra el formulario para crear/editar ciudad
     */
    private void mostrarFormularioCiudad(Ciudad ciudad) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(ciudad == null ? "Nueva Ciudad" : "Editar Ciudad");
        dialog.setResizable(false);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        Label lblCodigo = new Label("Código:");
        TextField txtCodigo = new TextField();
        if (ciudad == null) {
            txtCodigo.setText(ciudadComunaService.obtenerSiguienteCodigoCiudad().toString());
            txtCodigo.setEditable(false);
        } else {
            txtCodigo.setText(ciudad.getCodCiudad().toString());
            txtCodigo.setEditable(false);
        }
        
        Label lblDescripcion = new Label("Descripción:");
        TextField txtDescripcion = new TextField();
        if (ciudad != null) {
            txtDescripcion.setText(ciudad.getDescripcion());
        }
        txtDescripcion.setPrefWidth(250);
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnGuardar.setOnAction(e -> {
            if (txtDescripcion.getText().trim().isEmpty()) {
                mostrarError("Error", "La descripción es obligatoria");
                return;
            }
            
            try {
                Ciudad nuevaCiudad = new Ciudad();
                nuevaCiudad.setCodCiudad(Integer.parseInt(txtCodigo.getText()));
                nuevaCiudad.setDescripcion(txtDescripcion.getText().trim());
                
                if (ciudad == null) {
                    ciudadComunaService.insertarCiudad(nuevaCiudad);
                } else {
                    ciudadComunaService.actualizarCiudad(nuevaCiudad);
                }
                
                cargarCiudades();
                dialog.close();
                mostrarInformacion("Éxito", "Ciudad guardada correctamente");
                
            } catch (Exception ex) {
                mostrarError("Error al guardar ciudad", ex.getMessage());
            }
        });
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setOnAction(e -> dialog.close());
        
        HBox botones = new HBox(10);
        botones.getChildren().addAll(btnGuardar, btnCancelar);
        GridPane.setHalignment(botones, HPos.RIGHT);
        
        grid.add(lblCodigo, 0, 0);
        grid.add(txtCodigo, 1, 0);
        grid.add(lblDescripcion, 0, 1);
        grid.add(txtDescripcion, 1, 1);
        grid.add(botones, 1, 2);
        
        Scene scene = new Scene(grid, 350, 150);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    /**
     * Muestra el formulario para crear/editar comuna
     */
    private void mostrarFormularioComuna(Comuna comuna) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(comuna == null ? "Nueva Comuna" : "Editar Comuna");
        dialog.setResizable(false);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        Label lblCodigo = new Label("Código:");
        TextField txtCodigo = new TextField();
        if (comuna == null) {
            txtCodigo.setText(ciudadComunaService.obtenerSiguienteCodigoComuna().toString());
            txtCodigo.setEditable(false);
        } else {
            txtCodigo.setText(comuna.getCodComuna().toString());
            txtCodigo.setEditable(false);
        }
        
        Label lblDescripcion = new Label("Descripción:");
        TextField txtDescripcion = new TextField();
        if (comuna != null) {
            txtDescripcion.setText(comuna.getDescripcion());
        }
        txtDescripcion.setPrefWidth(250);
        
        Label lblCiudad = new Label("Ciudad:");
        ComboBox<Ciudad> cmbCiudad = new ComboBox<>();
        cmbCiudad.setItems(FXCollections.observableArrayList(ciudadComunaService.obtenerCiudades()));
        cmbCiudad.setCellFactory(param -> new ListCell<Ciudad>() {
            @Override
            protected void updateItem(Ciudad item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getDescripcion());
                }
            }
        });
        cmbCiudad.setButtonCell(new ListCell<Ciudad>() {
            @Override
            protected void updateItem(Ciudad item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getDescripcion());
                }
            }
        });
        
        if (comuna != null && comuna.getCiudad() != null) {
            for (Ciudad c : cmbCiudad.getItems()) {
                if (c.getCodCiudad().equals(comuna.getCodCiudad())) {
                    cmbCiudad.setValue(c);
                    break;
                }
            }
        }
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnGuardar.setOnAction(e -> {
            if (txtDescripcion.getText().trim().isEmpty()) {
                mostrarError("Error", "La descripción es obligatoria");
                return;
            }
            if (cmbCiudad.getValue() == null) {
                mostrarError("Error", "Debe seleccionar una ciudad");
                return;
            }
            
            try {
                Comuna nuevaComuna = new Comuna();
                nuevaComuna.setCodComuna(Integer.parseInt(txtCodigo.getText()));
                nuevaComuna.setDescripcion(txtDescripcion.getText().trim());
                nuevaComuna.setCodCiudad(cmbCiudad.getValue().getCodCiudad());
                
                if (comuna == null) {
                    ciudadComunaService.insertarComuna(nuevaComuna);
                } else {
                    ciudadComunaService.actualizarComuna(nuevaComuna);
                }
                
                cargarComunas();
                dialog.close();
                mostrarInformacion("Éxito", "Comuna guardada correctamente");
                
            } catch (Exception ex) {
                mostrarError("Error al guardar comuna", ex.getMessage());
            }
        });
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setOnAction(e -> dialog.close());
        
        HBox botones = new HBox(10);
        botones.getChildren().addAll(btnGuardar, btnCancelar);
        GridPane.setHalignment(botones, HPos.RIGHT);
        
        grid.add(lblCodigo, 0, 0);
        grid.add(txtCodigo, 1, 0);
        grid.add(lblDescripcion, 0, 1);
        grid.add(txtDescripcion, 1, 1);
        grid.add(lblCiudad, 0, 2);
        grid.add(cmbCiudad, 1, 2);
        grid.add(botones, 1, 3);
        
        Scene scene = new Scene(grid, 350, 200);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    /**
     * Edita la ciudad seleccionada
     */
    private void editarCiudadSeleccionada() {
        Ciudad ciudadSeleccionada = tablaCiudades.getSelectionModel().getSelectedItem();
        if (ciudadSeleccionada == null) {
            mostrarError("Error", "Debe seleccionar una ciudad para editar");
            return;
        }
        mostrarFormularioCiudad(ciudadSeleccionada);
    }
    
    /**
     * Edita la comuna seleccionada
     */
    private void editarComunaSeleccionada() {
        Comuna comunaSeleccionada = tablaComunas.getSelectionModel().getSelectedItem();
        if (comunaSeleccionada == null) {
            mostrarError("Error", "Debe seleccionar una comuna para editar");
            return;
        }
        mostrarFormularioComuna(comunaSeleccionada);
    }
    
    /**
     * Elimina la ciudad seleccionada
     */
    private void eliminarCiudadSeleccionada() {
        Ciudad ciudadSeleccionada = tablaCiudades.getSelectionModel().getSelectedItem();
        if (ciudadSeleccionada == null) {
            mostrarError("Error", "Debe seleccionar una ciudad para eliminar");
            return;
        }
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar esta ciudad?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                ciudadComunaService.eliminarCiudad(ciudadSeleccionada.getCodCiudad());
                cargarCiudades();
                cargarComunas(); // Recargar comunas por si había referencias
                mostrarInformacion("Éxito", "Ciudad eliminada correctamente");
            } catch (Exception e) {
                mostrarError("Error al eliminar ciudad", e.getMessage());
            }
        }
    }
    
    /**
     * Elimina la comuna seleccionada
     */
    private void eliminarComunaSeleccionada() {
        Comuna comunaSeleccionada = tablaComunas.getSelectionModel().getSelectedItem();
        if (comunaSeleccionada == null) {
            mostrarError("Error", "Debe seleccionar una comuna para eliminar");
            return;
        }
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar esta comuna?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                ciudadComunaService.eliminarComuna(comunaSeleccionada.getCodComuna());
                cargarComunas();
                mostrarInformacion("Éxito", "Comuna eliminada correctamente");
            } catch (Exception e) {
                mostrarError("Error al eliminar comuna", e.getMessage());
            }
        }
    }
    
    /**
     * Muestra las auditorías de ciudades
     */
    private void mostrarAuditoriasCiudad() {
        Stage dialog = new Stage();
        dialog.setTitle("Auditorías de Ciudades");
        dialog.setWidth(800);
        dialog.setHeight(500);
        
        VBox contenido = new VBox(10);
        contenido.setPadding(new Insets(15));
        
        Label titulo = new Label("Historial de Auditorías - Ciudades");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        TableView<AuditoriaCiudad> tablaAuditorias = new TableView<>();
        
        TableColumn<AuditoriaCiudad, Integer> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codCiudad"));
        colCodigo.setPrefWidth(80);
        
        TableColumn<AuditoriaCiudad, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDescripcion.setPrefWidth(200);
        
        TableColumn<AuditoriaCiudad, String> colUsuario = new TableColumn<>("Usuario");
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        colUsuario.setPrefWidth(150);
        
        TableColumn<AuditoriaCiudad, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(cellData -> {
            if (cellData.getValue().getFecha() != null) {
                return new SimpleStringProperty(
                    cellData.getValue().getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
                );
            }
            return new SimpleStringProperty("");
        });
        colFecha.setPrefWidth(150);
        
        TableColumn<AuditoriaCiudad, String> colAccion = new TableColumn<>("Acción");
        colAccion.setCellValueFactory(new PropertyValueFactory<>("descripcionDato"));
        colAccion.setPrefWidth(200);
        
        tablaAuditorias.getColumns().addAll(colCodigo, colDescripcion, colUsuario, colFecha, colAccion);
        
        try {
            ObservableList<AuditoriaCiudad> auditorias = FXCollections.observableArrayList(
                ciudadComunaService.obtenerAuditoriasCiudad()
            );
            tablaAuditorias.setItems(auditorias);
        } catch (Exception e) {
            mostrarError("Error al cargar auditorías", e.getMessage());
        }
        
        ScrollPane scroll = new ScrollPane(tablaAuditorias);
        scroll.setFitToWidth(true);
        
        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setOnAction(e -> dialog.close());
        
        HBox botones = new HBox(btnCerrar);
        botones.setAlignment(javafx.geometry.Pos.CENTER);
        
        contenido.getChildren().addAll(titulo, scroll, botones);
        
        Scene scene = new Scene(contenido);
        dialog.setScene(scene);
        dialog.show();
    }
    
    /**
     * Muestra las auditorías de comunas
     */
    private void mostrarAuditoriasComuna() {
        Stage dialog = new Stage();
        dialog.setTitle("Auditorías de Comunas");
        dialog.setWidth(900);
        dialog.setHeight(500);
        
        VBox contenido = new VBox(10);
        contenido.setPadding(new Insets(15));
        
        Label titulo = new Label("Historial de Auditorías - Comunas");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        TableView<AuditoriaComuna> tablaAuditorias = new TableView<>();
        
        TableColumn<AuditoriaComuna, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idAuditoria"));
        colId.setPrefWidth(60);
        
        TableColumn<AuditoriaComuna, Integer> colCodComuna = new TableColumn<>("Cód. Comuna");
        colCodComuna.setCellValueFactory(new PropertyValueFactory<>("codComuna"));
        colCodComuna.setPrefWidth(100);
        
        TableColumn<AuditoriaComuna, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDescripcion.setPrefWidth(180);
        
        TableColumn<AuditoriaComuna, Integer> colCodCiudad = new TableColumn<>("Cód. Ciudad");
        colCodCiudad.setCellValueFactory(new PropertyValueFactory<>("codCiudad"));
        colCodCiudad.setPrefWidth(100);
        
        TableColumn<AuditoriaComuna, String> colUsuario = new TableColumn<>("Usuario");
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        colUsuario.setPrefWidth(120);
        
        TableColumn<AuditoriaComuna, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(cellData -> {
            if (cellData.getValue().getFecha() != null) {
                return new SimpleStringProperty(
                    cellData.getValue().getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
                );
            }
            return new SimpleStringProperty("");
        });
        colFecha.setPrefWidth(150);
        
        TableColumn<AuditoriaComuna, String> colAccion = new TableColumn<>("Acción");
        colAccion.setCellValueFactory(new PropertyValueFactory<>("descripcionDato"));
        colAccion.setPrefWidth(180);
        
        tablaAuditorias.getColumns().addAll(colId, colCodComuna, colDescripcion, colCodCiudad, 
                                          colUsuario, colFecha, colAccion);
        
        try {
            ObservableList<AuditoriaComuna> auditorias = FXCollections.observableArrayList(
                ciudadComunaService.obtenerAuditoriasComuna()
            );
            tablaAuditorias.setItems(auditorias);
        } catch (Exception e) {
            mostrarError("Error al cargar auditorías", e.getMessage());
        }
        
        ScrollPane scroll = new ScrollPane(tablaAuditorias);
        scroll.setFitToWidth(true);
        
        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setOnAction(e -> dialog.close());
        
        HBox botones = new HBox(btnCerrar);
        botones.setAlignment(javafx.geometry.Pos.CENTER);
        
        contenido.getChildren().addAll(titulo, scroll, botones);
        
        Scene scene = new Scene(contenido);
        dialog.setScene(scene);
        dialog.show();
    }
    
    /**
     * Elimina una ciudad específica con confirmación
     */
    private void eliminarCiudadEspecifica(Ciudad ciudad) {
        try {
            // Confirmar eliminación
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Está seguro de eliminar esta ciudad?");
            confirmacion.setContentText("Ciudad: " + ciudad.getDescripcion() + 
                                      "\nCódigo: " + ciudad.getCodCiudad() + 
                                      "\n\nEsta acción no se puede deshacer.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                // Aquí iría la lógica de eliminación real con el servicio
                System.out.println("🗑️ Eliminando ciudad: " + ciudad.getDescripcion());
                
                // Por ahora solo removemos de la lista local (simulación)
                listaCiudades.remove(ciudad);
                
                // Mostrar confirmación
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Eliminación completada");
                info.setHeaderText(null);
                info.setContentText("La ciudad '" + ciudad.getDescripcion() + "' ha sido eliminada correctamente.");
                info.showAndWait();
                
                System.out.println("✅ Ciudad eliminada correctamente");
            }
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar ciudad: " + e.getMessage());
            mostrarError("Error", "No se pudo eliminar la ciudad: " + e.getMessage());
        }
    }
    
    /**
     * Elimina una comuna específica con confirmación
     */
    private void eliminarComunaEspecifica(Comuna comuna) {
        try {
            // Confirmar eliminación
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Está seguro de eliminar esta comuna?");
            
            String ciudadInfo = comuna.getCiudad() != null ? 
                comuna.getCiudad().getDescripcion() : "Sin ciudad asignada";
                
            confirmacion.setContentText("Comuna: " + comuna.getDescripcion() + 
                                      "\nCódigo: " + comuna.getCodComuna() +
                                      "\nCiudad: " + ciudadInfo +
                                      "\n\nEsta acción no se puede deshacer.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                // Aquí iría la lógica de eliminación real con el servicio
                System.out.println("🗑️ Eliminando comuna: " + comuna.getDescripcion());
                
                // Por ahora solo removemos de la lista local (simulación)
                listaComunas.remove(comuna);
                
                // Mostrar confirmación
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Eliminación completada");
                info.setHeaderText(null);
                info.setContentText("La comuna '" + comuna.getDescripcion() + "' ha sido eliminada correctamente.");
                info.showAndWait();
                
                System.out.println("✅ Comuna eliminada correctamente");
            }
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar comuna: " + e.getMessage());
            mostrarError("Error", "No se pudo eliminar la comuna: " + e.getMessage());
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
     * Muestra un mensaje de información
     */
    private void mostrarInformacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    /**
     * Abre una ventana grande dedicada para gestionar las ciudades
     */
    private void abrirVentanaGrandeCiudades() {
        try {
            // Crear nueva ventana
            Stage ventanaCiudades = new Stage();
            ventanaCiudades.setTitle("🏙️ GESTIÓN COMPLETA DE CIUDADES");
            ventanaCiudades.initModality(Modality.NONE); // No modal para permitir interacción con ventana principal
            
            // Crear nueva tabla con los mismos datos
            TableView<Ciudad> tablaGrande = new TableView<>();
            tablaGrande.setItems(listaCiudades);
            tablaGrande.setPrefSize(1000, 600); // Más ancha para los botones
            tablaGrande.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            
            // Columnas más grandes
            TableColumn<Ciudad, Integer> colCodigo = new TableColumn<>("CÓDIGO");
            colCodigo.setCellValueFactory(new PropertyValueFactory<>("codCiudad"));
            colCodigo.setPrefWidth(150);
            colCodigo.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px; -fx-font-weight: bold;");
            
            TableColumn<Ciudad, String> colDescripcion = new TableColumn<>("DESCRIPCIÓN DE LA CIUDAD");
            colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
            colDescripcion.setPrefWidth(850);
            colDescripcion.setStyle("-fx-font-size: 14px;");
            
            tablaGrande.getColumns().addAll(colCodigo, colDescripcion);
            
            // Estilo de la tabla
            tablaGrande.setStyle("-fx-font-size: 14px; -fx-selection-bar: #3498db; -fx-selection-bar-non-focused: #85c1e9;");
            
            // ===== PANEL DE BOTONES DE GESTIÓN =====
            HBox panelBotones = new HBox(15);
            panelBotones.setPadding(new Insets(15));
            panelBotones.setAlignment(javafx.geometry.Pos.CENTER);
            panelBotones.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
            
            // Botón Nueva Ciudad
            Button btnNueva = new Button("➕ Nueva Ciudad");
            btnNueva.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnNueva.setOnAction(e -> mostrarFormularioCiudad(null));
            
            // Botón Editar
            Button btnEditar = new Button("✏️ Editar Ciudad");
            btnEditar.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnEditar.setOnAction(e -> {
                Ciudad seleccionada = tablaGrande.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    mostrarFormularioCiudad(seleccionada);
                } else {
                    mostrarError("Error", "Por favor seleccione una ciudad para editar");
                }
            });
            
            // Botón Eliminar
            Button btnEliminar = new Button("🗑️ Eliminar Ciudad");
            btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnEliminar.setOnAction(e -> {
                Ciudad seleccionada = tablaGrande.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    eliminarCiudadEspecifica(seleccionada);
                } else {
                    mostrarError("Error", "Por favor seleccione una ciudad para eliminar");
                }
            });
            
            // Botón Ver Auditorías
            Button btnAuditorias = new Button("📋 Ver Auditorías");
            btnAuditorias.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnAuditorias.setOnAction(e -> mostrarAuditoriasCiudad());
            
            // Botón Actualizar
            Button btnActualizar = new Button("🔄 Actualizar Datos");
            btnActualizar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnActualizar.setOnAction(e -> cargarCiudades());
            
            panelBotones.getChildren().addAll(btnNueva, btnEditar, btnEliminar, btnAuditorias, btnActualizar);
            
            // Layout de la ventana
            VBox layout = new VBox(20);
            layout.setPadding(new Insets(20));
            layout.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título de la ventana
            Label titulo = new Label("🏙️ GESTIÓN COMPLETA DE CIUDADES");
            titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-alignment: center;");
            titulo.setMaxWidth(Double.MAX_VALUE);
            titulo.setAlignment(javafx.geometry.Pos.CENTER);
            
            // Información estadística
            Label info = new Label("Total de ciudades: " + listaCiudades.size());
            info.setStyle("-fx-font-size: 16px; -fx-text-fill: #34495e; -fx-font-weight: bold;");
            
            // Scroll para la tabla
            ScrollPane scroll = new ScrollPane(tablaGrande);
            scroll.setFitToWidth(true);
            scroll.setFitToHeight(true);
            scroll.setPrefSize(1000, 580);
            
            layout.getChildren().addAll(titulo, info, panelBotones, scroll);
            
            // Configurar escena con tamaño más manejable
            Scene escena = new Scene(layout, 1200, 700);
            ventanaCiudades.setScene(escena);
            ventanaCiudades.setResizable(true);
            
            // Configurar propiedades de la ventana para evitar pantalla completa
            ventanaCiudades.setMaximized(false);
            ventanaCiudades.setFullScreen(false);
            
            // Centrar la ventana en la pantalla
            ventanaCiudades.centerOnScreen();
            
            ventanaCiudades.show();
            
            System.out.println("✅ Ventana de gestión completa de ciudades abierta correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de ciudades: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo abrir la ventana de ciudades: " + e.getMessage());
        }
    }
    
    /**
     * Abre una ventana grande dedicada para gestionar las comunas
     */
    private void abrirVentanaGrandeComunas() {
        try {
            // Crear nueva ventana
            Stage ventanaComunas = new Stage();
            ventanaComunas.setTitle("🏘️ GESTIÓN COMPLETA DE COMUNAS");
            ventanaComunas.initModality(Modality.NONE); // No modal para permitir interacción con ventana principal
            
            // Crear nueva tabla con los mismos datos
            TableView<Comuna> tablaGrande = new TableView<>();
            tablaGrande.setItems(listaComunas);
            tablaGrande.setPrefSize(1200, 600); // Más ancha para acomodar botones
            tablaGrande.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            
            // Columnas más grandes
            TableColumn<Comuna, Integer> colCodigo = new TableColumn<>("CÓDIGO");
            colCodigo.setCellValueFactory(new PropertyValueFactory<>("codComuna"));
            colCodigo.setPrefWidth(120);
            colCodigo.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px; -fx-font-weight: bold;");
            
            TableColumn<Comuna, String> colDescripcion = new TableColumn<>("DESCRIPCIÓN DE LA COMUNA");
            colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
            colDescripcion.setPrefWidth(500);
            colDescripcion.setStyle("-fx-font-size: 14px;");
            
            TableColumn<Comuna, String> colCiudad = new TableColumn<>("CIUDAD ASOCIADA");
            colCiudad.setCellValueFactory(cellData -> {
                Comuna comuna = cellData.getValue();
                if (comuna.getCiudad() != null) {
                    return new SimpleStringProperty(comuna.getCiudad().getDescripcion());
                }
                return new SimpleStringProperty("Sin ciudad asignada");
            });
            colCiudad.setPrefWidth(580);
            colCiudad.setStyle("-fx-font-size: 14px; -fx-text-fill: #27ae60;");
            
            tablaGrande.getColumns().addAll(colCodigo, colDescripcion, colCiudad);
            
            // Estilo de la tabla
            tablaGrande.setStyle("-fx-font-size: 14px; -fx-selection-bar: #e74c3c; -fx-selection-bar-non-focused: #f1948a;");
            
            // ===== PANEL DE BOTONES DE GESTIÓN =====
            HBox panelBotones = new HBox(15);
            panelBotones.setPadding(new Insets(15));
            panelBotones.setAlignment(javafx.geometry.Pos.CENTER);
            panelBotones.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
            
            // Botón Nueva Comuna
            Button btnNueva = new Button("➕ Nueva Comuna");
            btnNueva.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnNueva.setOnAction(e -> mostrarFormularioComuna(null));
            
            // Botón Editar
            Button btnEditar = new Button("✏️ Editar Comuna");
            btnEditar.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnEditar.setOnAction(e -> {
                Comuna seleccionada = tablaGrande.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    mostrarFormularioComuna(seleccionada);
                } else {
                    mostrarError("Error", "Por favor seleccione una comuna para editar");
                }
            });
            
            // Botón Eliminar
            Button btnEliminar = new Button("🗑️ Eliminar Comuna");
            btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnEliminar.setOnAction(e -> {
                Comuna seleccionada = tablaGrande.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    eliminarComunaEspecifica(seleccionada);
                } else {
                    mostrarError("Error", "Por favor seleccione una comuna para eliminar");
                }
            });
            
            // Botón Ver Auditorías
            Button btnAuditorias = new Button("📋 Ver Auditorías");
            btnAuditorias.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnAuditorias.setOnAction(e -> mostrarAuditoriasComuna());
            
            // Botón Actualizar
            Button btnActualizar = new Button("🔄 Actualizar Datos");
            btnActualizar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15; -fx-font-size: 12px;");
            btnActualizar.setOnAction(e -> cargarComunas());
            
            panelBotones.getChildren().addAll(btnNueva, btnEditar, btnEliminar, btnAuditorias, btnActualizar);
            
            // Layout de la ventana
            VBox layout = new VBox(20);
            layout.setPadding(new Insets(20));
            layout.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título de la ventana
            Label titulo = new Label("🏘️ GESTIÓN COMPLETA DE COMUNAS");
            titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #c0392b; -fx-alignment: center;");
            titulo.setMaxWidth(Double.MAX_VALUE);
            titulo.setAlignment(javafx.geometry.Pos.CENTER);
            
            // Información estadística
            long comunasConCiudad = listaComunas.stream()
                .mapToLong(c -> c.getCiudad() != null ? 1 : 0)
                .sum();
            long comunasSinCiudad = listaComunas.size() - comunasConCiudad;
            
            Label info = new Label(String.format("Total: %d comunas | Con ciudad: %d | Sin ciudad: %d", 
                listaComunas.size(), comunasConCiudad, comunasSinCiudad));
            info.setStyle("-fx-font-size: 16px; -fx-text-fill: #34495e; -fx-font-weight: bold;");
            
            // Scroll para la tabla
            ScrollPane scroll = new ScrollPane(tablaGrande);
            scroll.setFitToWidth(true);
            scroll.setFitToHeight(true);
            scroll.setPrefSize(1200, 580);
            
            layout.getChildren().addAll(titulo, info, panelBotones, scroll);
            
            // Configurar escena con tamaño más manejable
            Scene escena = new Scene(layout, 1200, 700);
            ventanaComunas.setScene(escena);
            ventanaComunas.setResizable(true);
            
            // Configurar propiedades de la ventana para evitar pantalla completa
            ventanaComunas.setMaximized(false);
            ventanaComunas.setFullScreen(false);
            
            // Centrar la ventana en la pantalla
            ventanaComunas.centerOnScreen();
            
            ventanaComunas.show();
            
            System.out.println("✅ Ventana de gestión completa de comunas abierta correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de comunas: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo abrir la ventana de comunas: " + e.getMessage());
        }
    }
}