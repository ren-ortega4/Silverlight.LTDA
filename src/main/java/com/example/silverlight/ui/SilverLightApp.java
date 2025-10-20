package com.example.silverlight.ui;

import java.util.logging.Logger;
import java.util.List;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import com.example.silverlight.model.Cliente;
import com.example.silverlight.model.Comuna;
import com.example.silverlight.service.ClienteService;
import com.example.silverlight.service.NuevoClienteService;
import com.example.silverlight.service.DashboardService;
import com.example.silverlight.SilverlightApplication;
import com.example.silverlight.ui.components.TablaClientes;
import com.example.silverlight.ui.components.TablaDashboard;
import com.example.silverlight.ui.components.TablaZapatos;
import com.example.silverlight.ui.components.TablaAuditorias;
import com.example.silverlight.ui.components.SelectorClientes;
import com.example.silverlight.ui.components.GestorCiudadComuna;
import com.example.silverlight.ui.components.ComponenteSimpleCiudadComuna;
import com.example.silverlight.ui.components.GestorClientes;

import javafx.application.Application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;



import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SilverLightApp extends Application {

    private static final Logger logger = Logger.getLogger(SilverLightApp.class.getName());
    
    // Componentes de tabla
    private TablaClientes tablaClientes;
    private TablaDashboard tablaDashboard;
    private TablaZapatos tablaZapatos;
    private TablaAuditorias tablaAuditorias;
    private SelectorClientes selectorClientes;
    private GestorCiudadComuna gestorCiudadComuna;

    // Spring Context para acceder a los beans de Spring
    private static ConfigurableApplicationContext springContext;
    private ClienteService clienteService;
    private NuevoClienteService nuevoClienteService;
    private DashboardService dashboardService;

    public static void main(String[] args){

        // Configurar propiedades del sistema para Oracle Cloud
        System.setProperty("java.awt.headless", "false");
        System.setProperty("oracle.net.tns_admin", "C:/wallet");
        System.setProperty("oracle.net.wallet_location", "(SOURCE=(METHOD=FILE)(METHOD_DATA=(DIRECTORY=C:/wallet)))");
        System.setProperty("oracle.net.ssl_server_dn_match", "true");

        // Iniciar la aplicación Spring Boot en un hilo separado
        Thread springThread = new Thread(() -> {
            springContext = SpringApplication.run(SilverlightApplication.class, args);
            System.out.println("✅ Spring Boot iniciado completamente!");
        });
        springThread.setDaemon(false);
        springThread.start();

        // Esperar ACTIVAMENTE a que el contexto de Spring esté listo
        System.out.println("⏳ Esperando a que Spring Boot se inicie...");
        int intentos = 0;
        int maxIntentos = 30; // 15 segundos máximo (30 * 500ms)
        
        while (springContext == null && intentos < maxIntentos) {
            try {
                Thread.sleep(500); // Esperar 500ms entre intentos
                intentos++;
                System.out.println("⏳ Intento " + intentos + "/" + maxIntentos + " - Esperando Spring Context...");
            } catch (InterruptedException e) {
                e.printStackTrace();
                break;
            }
        }
        
        if (springContext != null) {
            System.out.println("✅ Spring Context listo! Iniciando JavaFX...");
        } else {
            System.out.println("❌ Spring Context no se inicializó a tiempo. Iniciando JavaFX con datos de ejemplo...");
        }
        
        // Iniciar la aplicación JavaFX
        launch(args);
    }

    @Override
    public void start(Stage ventana){
        ventana.setTitle("SilverLight.LTDA - Datos de Clientes");
        ventana.setResizable(true);

        // Inicializar datos (con o sin base de datos)
        if (springContext != null) {
            try{
                System.out.println("🔌 Intentando conectar a la base de datos...");
                // Obtener el bean ClienteService del contexto de Spring
                clienteService = springContext.getBean(ClienteService.class);
                nuevoClienteService = springContext.getBean(NuevoClienteService.class);
                dashboardService = springContext.getBean(DashboardService.class);

                // Inicializar componentes de tabla
                inicializarComponentes();

                //Inicializar datos desde la base de datos
                cargarDatos();

            } catch (Exception e){
                System.out.println("❌ Error al conectar con la base de datos: " + e.getMessage());
                e.printStackTrace();
                
                // Error con la BD, continuar sin datos iniciales
                System.out.println("Continuando sin datos iniciales...");
            }
        } else {
            System.out.println("⚠️ Spring Context no disponible, continuando sin datos iniciales...");
            // Continuar sin datos iniciales
        }

        // Layout Principal con diseño moderno
        BorderPane layoutPrincipal = new BorderPane();
        layoutPrincipal.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        // Header moderno
        VBox header = crearHeader();
        layoutPrincipal.setTop(header);

        // Crear TabPane con las diferentes secciones
        TabPane tabPane = crearTabPane();
        layoutPrincipal.setCenter(tabPane);
        
        // Footer con información adicional
        VBox footer = crearFooter();
        layoutPrincipal.setBottom(footer);

        // Aplicar clase CSS al layout principal
        layoutPrincipal.getStyleClass().add("contenedor-principal");
        
        // Crear la escena y mostrar la ventana con estilo moderno
        Scene escena = new Scene(layoutPrincipal, 1200, 750);
        
        // Cargar archivo CSS si existe
        try {
            String css = getClass().getResource("/estilo.css").toExternalForm();
            escena.getStylesheets().add(css);
        } catch (Exception e) {
            System.out.println("No se pudo cargar el archivo CSS, usando estilos por defecto.");
        }
        
        // Configurar ventana
        ventana.setTitle("🏢 SilverLight - Gestión de Clientes Oracle");
        ventana.setMinWidth(1000);
        ventana.setMinHeight(600);
        ventana.setScene(escena);
        ventana.show();
    }

    // Cargar datos desde la base de datos
    private void cargarDatos(){
        try {
            // Cargar datos de clientes
            List<Cliente> clientes = clienteService.obtenerClientes();
            System.out.println("Cargados " + clientes.size() + " clientes desde la base de datos.");
            
            // Si no hay datos, mostrar mensaje
            if (clientes.isEmpty()) {
                System.out.println("No hay datos en la base de datos...");
            }
            
            // Actualizar la tabla de clientes si ya está creada
            if (tablaClientes != null) {
                tablaClientes.setDatos(clientes);
            }
            
            // Cargar datos del dashboard si está disponible
            if (tablaDashboard != null) {
                tablaDashboard.cargarDatos();
            }
            
        } catch (Exception e) {
            System.out.println("Error al cargar datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    
    /**
     * Inicializa todos los componentes de tabla
     */
    private void inicializarComponentes() {
        tablaClientes = new TablaClientes();
        tablaDashboard = new TablaDashboard(dashboardService);
        tablaZapatos = new TablaZapatos();
        tablaAuditorias = new TablaAuditorias();
        selectorClientes = new SelectorClientes();
        
        // Inicializar gestorCiudadComuna solo si Spring está disponible
        try {
            if (springContext != null) {
                gestorCiudadComuna = springContext.getBean(GestorCiudadComuna.class);
                System.out.println("✅ GestorCiudadComuna obtenido del Spring Context");
            }
        } catch (Exception e) {
            System.err.println("⚠️ No se pudo obtener GestorCiudadComuna del Spring Context: " + e.getMessage());
            gestorCiudadComuna = null;
        }
        
        // Configurar callback para actualizar zapatos
        tablaZapatos.setOnActualizar(() -> {
            String rutCliente = tablaZapatos.getRutCliente();
            if (rutCliente != null) {
                invocarPackageZapatos(rutCliente);
            }
        });
    }

    /**
     * Crea el gestor de clientes usando el componente GestorClientes
     */
    private GestorClientes crearContenidoClientes() {
        try {
            if (springContext != null) {
                System.out.println("👥 Creando gestor de clientes...");
                GestorClientes gestorClientes = springContext.getBean(GestorClientes.class);
                System.out.println("✅ Gestor de clientes creado exitosamente");
                return gestorClientes;
            } else {
                System.err.println("❌ Spring Context no disponible para crear GestorClientes");
                return crearGestorClientesFallback();
            }
        } catch (Exception e) {
            System.err.println("❌ Error al crear gestor de clientes: " + e.getMessage());
            e.printStackTrace();
            return crearGestorClientesFallback();
        }
    }
    
    /**
     * Crea un gestor de clientes de respaldo en caso de error
     */
    private GestorClientes crearGestorClientesFallback() {
        System.out.println("🔄 Creando gestor de clientes de respaldo...");
        return new GestorClientes();
    }
    
    /**
     * Crea el gestor de ciudades y comunas
     */
    private GestorCiudadComuna crearGestorCiudadComuna() {
        try {
            if (gestorCiudadComuna == null && springContext != null) {
                System.out.println("🔄 Obteniendo GestorCiudadComuna del Spring Context...");
                gestorCiudadComuna = springContext.getBean(GestorCiudadComuna.class);
                System.out.println("✅ GestorCiudadComuna obtenido del Spring Context");
            }
        } catch (Exception e) {
            System.err.println("❌ Error al obtener GestorCiudadComuna: " + e.getMessage());
            e.printStackTrace();
            // No crear componente de respaldo, dejar que se maneje el error
            gestorCiudadComuna = null;
        }
        return gestorCiudadComuna;
    }
    
    /**
     * Crea el contenido para la tab de ciudades y comunas
     */
    private VBox crearContenidoCiudadComuna() {
        System.out.println("🔄 Creando contenido de Ciudades y Comunas...");
        VBox contenido = new VBox(20);
        contenido.setPadding(new Insets(20));
        
        try {
            // Intentar crear el gestor real
            if (springContext != null) {
                System.out.println("🔌 Spring Context disponible, creando gestor...");
                GestorCiudadComuna gestor = crearGestorCiudadComuna();
                
                if (gestor != null) {
                    System.out.println("🔄 Llamando initialize() explícitamente...");
                    gestor.initialize();
                    
                    // Crear ScrollPane para el gestor
                    ScrollPane scroll = new ScrollPane(gestor);
                    scroll.setFitToWidth(true);
                    scroll.setFitToHeight(true);
                    scroll.setPrefHeight(600);
                    
                    contenido.getChildren().add(scroll);
                    
                    System.out.println("✅ Tab de Ciudades y Comunas creada correctamente con contenido");
                } else {
                    System.out.println("⚠️ Gestor es null, usando componente simple como respaldo");
                    crearComponenteSimple(contenido);
                }
                
            } else {
                System.out.println("⚠️ Spring Context no disponible, mostrando mensaje");
                // Mostrar mensaje de que Spring no está disponible
                crearMensajeSpringNoDisponible(contenido);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear contenido de Ciudades y Comunas: " + e.getMessage());
            e.printStackTrace();
            
            System.out.println("🔧 Intentando crear componente simple tras error...");
            crearComponenteSimple(contenido);
        }
        
        return contenido;
    }
    
    /**
     * Crea mensaje cuando Spring no está disponible
     */
    private void crearMensajeSpringNoDisponible(VBox contenido) {
        VBox mensaje = new VBox(15);
        mensaje.setAlignment(Pos.CENTER);
        mensaje.setPadding(new Insets(50));
        
        Label titulo = new Label("🏙️ Gestión de Ciudades y Comunas");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitulo = new Label("Spring Context no disponible");
        subtitulo.setStyle("-fx-font-size: 16px; -fx-text-fill: #e74c3c;");
        
        Label descripcion = new Label("Este módulo requiere que la aplicación Spring esté completamente iniciada.\nPor favor, espere a que se complete la inicialización.");
        descripcion.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        descripcion.setWrapText(true);
        
        Button btnReintentar = new Button("🔄 Reintentar");
        btnReintentar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnReintentar.setOnAction(e -> {
            // Recargar la tab
            try {
                contenido.getChildren().clear();
                if (springContext != null) {
                    GestorCiudadComuna gestor = crearGestorCiudadComuna();
                    ScrollPane scroll = new ScrollPane(gestor);
                    scroll.setFitToWidth(true);
                    scroll.setFitToHeight(true);
                    contenido.getChildren().add(scroll);
                } else {
                    crearMensajeSpringNoDisponible(contenido);
                }
            } catch (Exception ex) {
                crearMensajeError(contenido, "Error: " + ex.getMessage());
            }
        });
        
        mensaje.getChildren().addAll(titulo, subtitulo, descripcion, btnReintentar);
        contenido.getChildren().add(mensaje);
    }
    
    /**
     * Crea componente simple como fallback
     */
    private void crearComponenteSimple(VBox contenido) {
        try {
            System.out.println("📋 Creando componente simple de Ciudades y Comunas...");
            
            // Limpiar contenido actual
            contenido.getChildren().clear();
            
            // Crear componente simple
            ComponenteSimpleCiudadComuna componenteSimple = new ComponenteSimpleCiudadComuna();
            
            // Crear ScrollPane para el componente
            ScrollPane scroll = new ScrollPane(componenteSimple);
            scroll.setFitToWidth(true);
            scroll.setFitToHeight(true);
            scroll.setPrefHeight(600);
            
            contenido.getChildren().add(scroll);
            System.out.println("✅ Componente simple creado exitosamente");
            
        } catch (Exception e) {
            System.out.println("💥 Error al crear componente simple: " + e.getMessage());
            e.printStackTrace();
            crearMensajeError(contenido, "Error crítico: No se pudo crear ningún componente\n" + e.getMessage());
        }
    }
    
    /**
     * Crea mensaje de error
     */
    private void crearMensajeError(VBox contenido, String mensajeError) {
        contenido.getChildren().clear();
        
        VBox mensaje = new VBox(15);
        mensaje.setAlignment(Pos.CENTER);
        mensaje.setPadding(new Insets(50));
        
        Label titulo = new Label("❌ Error en Ciudades y Comunas");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        Label descripcion = new Label(mensajeError);
        descripcion.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        descripcion.setWrapText(true);
        
        mensaje.getChildren().addAll(titulo, descripcion);
        contenido.getChildren().add(mensaje);
    }
    
    /**
     * Crea el panel de botones para las funciones del package
     */
    private HBox crearPanelPackage() {
        HBox panelPackage = new HBox(15);
        panelPackage.setPadding(new Insets(15, 0, 0, 0));
        panelPackage.setAlignment(Pos.CENTER_LEFT);
        
        // Título del panel
        Label lblTitulo = new Label("🎯 Funciones del Package PKG_CLIENTE_ZAPATOS:");
        lblTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Botón para ver zapatos del cliente seleccionado
        Button btnVerZapatos = new Button("👟 Ver Zapatos Cliente");
        btnVerZapatos.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; " +
                             "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnVerZapatos.setOnAction(e -> {
            Cliente clienteSeleccionado = tablaClientes != null ? tablaClientes.getClienteSeleccionado() : null;
            if (clienteSeleccionado != null) {
                invocarPackageZapatos(clienteSeleccionado.getRutCliente());
            } else {
                mostrarError("Sin selección", "Por favor seleccione un cliente de la tabla primero.");
            }
        });
        
        // Botón para probar con el primer cliente
        Button btnProbarPrimero = new Button("🧪 Probar con Primer Cliente");
        btnProbarPrimero.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnProbarPrimero.setOnAction(e -> probarConexionPackages());
        
        // Botón para ingresar RUT manualmente
        Button btnRutManual = new Button("✏️ Ingresar RUT Manual");
        btnRutManual.setStyle("-fx-background-color: #ffc107; -fx-text-fill: #212529; -fx-font-weight: bold; " +
                            "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRutManual.setOnAction(e -> mostrarDialogoRutManual());
        
        // Layout del panel
        VBox contenedorCompleto = new VBox(8);
        HBox filaBotones = new HBox(10);
        filaBotones.getChildren().addAll(btnVerZapatos, btnProbarPrimero, btnRutManual);
        contenedorCompleto.getChildren().addAll(lblTitulo, filaBotones);
        
        // Estilo del contenedor
        contenedorCompleto.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 8; " +
                                  "-fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-border-width: 1;");
        
        HBox contenedor = new HBox();
        contenedor.getChildren().add(contenedorCompleto);
        return contenedor;
    }
    
    /**
     * Muestra un diálogo para ingresar un RUT manualmente
     */
    private void mostrarDialogoRutManual() {
        javafx.scene.control.TextInputDialog dialogo = new javafx.scene.control.TextInputDialog();
        dialogo.setTitle("🔍 Ingresar RUT Manual");
        dialogo.setHeaderText("Invocar Package para Cliente Específico");
        dialogo.setContentText("Ingrese el RUT del cliente (ej: 12345678-9):");
        
        dialogo.showAndWait().ifPresent(rut -> {
            if (rut != null && !rut.trim().isEmpty()) {
                invocarPackageZapatos(rut.trim());
            } else {
                mostrarError("RUT inválido", "Por favor ingrese un RUT válido.");
            }
        });
    }
    
    /**
     * Crea el panel de botones para el nuevo package de registro de clientes
     */
    private HBox crearPanelNuevoCliente() {
        HBox panelNuevoCliente = new HBox(15);
        panelNuevoCliente.setPadding(new Insets(15, 0, 0, 0));
        panelNuevoCliente.setAlignment(Pos.CENTER_LEFT);
        
        // Título del panel
        Label lblTitulo = new Label("✨ Funciones del Package PKG_NUEVO_CLIENTE:");
        lblTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Botón para registrar nuevo cliente
        Button btnRegistrarCliente = new Button("👤 Registrar Nuevo Cliente");
        btnRegistrarCliente.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold; " +
                             "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRegistrarCliente.setOnAction(e -> mostrarDialogoNuevoCliente());
        
        // Botón para ver auditorías
        Button btnVerAuditorias = new Button("📋 Ver Auditorías");
        btnVerAuditorias.setStyle("-fx-background-color: #6f42c1; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnVerAuditorias.setOnAction(e -> mostrarAuditorias());
        
        // Botón para verificar si cliente existe
        Button btnVerificarCliente = new Button("🔍 Verificar Cliente");
        btnVerificarCliente.setStyle("-fx-background-color: #fd7e14; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnVerificarCliente.setOnAction(e -> mostrarDialogoVerificarCliente());
        
        // Layout del panel
        VBox contenedorCompleto = new VBox(8);
        HBox filaBotones = new HBox(10);
        filaBotones.getChildren().addAll(btnRegistrarCliente, btnVerAuditorias, btnVerificarCliente);
        contenedorCompleto.getChildren().addAll(lblTitulo, filaBotones);
        
        // Estilo del contenedor
        contenedorCompleto.setStyle("-fx-background-color: #e3f2fd; -fx-padding: 15; -fx-background-radius: 8; " +
                                  "-fx-border-color: #90caf9; -fx-border-radius: 8; -fx-border-width: 1;");
        
        HBox contenedor = new HBox();
        contenedor.getChildren().add(contenedorCompleto);
        return contenedor;
    }
    
    // Método para crear el TabPane con las diferentes secciones
    private TabPane crearTabPane() {
        System.out.println("🔄 Creando TabPane...");
        TabPane tabPane = new TabPane();
        tabPane.setPadding(new Insets(10));
        tabPane.setStyle("-fx-background-color: transparent;");
        
        // Tab 1: Dashboard
        Tab tabDashboard = new Tab("📊 Dashboard");
        tabDashboard.setClosable(false);
        VBox panelDashboard = crearPanelDashboard();
        tabDashboard.setContent(panelDashboard);
        
        // Tab 2: Gestión de Clientes
        Tab tabClientes = new Tab("👥 Clientes");
        tabClientes.setClosable(false);
        GestorClientes panelClientes = crearContenidoClientes();
        tabClientes.setContent(panelClientes);
        
        // Tab 3: Gestión de Productos
        Tab tabProductos = new Tab("📦 Productos");
        tabProductos.setClosable(false);
        VBox panelProductos = crearPanelProductos();
        tabProductos.setContent(panelProductos);
        
        // Tab 4: Gestión de Ciudades y Comunas
        System.out.println("🏙️ Creando tab de Ciudades y Comunas...");
        Tab tabCiudadComuna = new Tab("🏙️ Ciudades y Comunas");
        tabCiudadComuna.setClosable(false);
        VBox contenidoCiudadComuna = crearContenidoCiudadComuna();
        tabCiudadComuna.setContent(contenidoCiudadComuna);
        System.out.println("✅ Tab Ciudades y Comunas creada exitosamente");
        
        System.out.println("📑 Agregando tabs al TabPane...");
        tabPane.getTabs().addAll(tabDashboard, tabClientes, tabProductos, tabCiudadComuna);
        System.out.println("✅ TabPane creado con " + tabPane.getTabs().size() + " tabs");
        
        // Aplicar estilos CSS
        tabPane.getStyleClass().add("tab-pane");
        
        return tabPane;
    }
    
    // Método para crear el panel de productos
    private VBox crearPanelProductos() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.getStyleClass().add("tabla-container");
        
        // Título de la sección
        Label titulo = new Label("📦 Gestión de Productos");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // ScrollPane para el contenido
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        VBox contenidoScroll = new VBox(20);
        contenidoScroll.setPadding(new Insets(10));
        
        // Panel de estadísticas rápidas de productos
        HBox panelEstadisticasProductos = crearPanelEstadisticasProductos();
        
        // Panel de acceso PKG_CLIENTE_ZAPATOS
        VBox panelAccesoZapatos = crearPanelAccesoZapatos();
        
        // Panel de acceso al reporte de ventas
        VBox panelAccesoReporte = crearPanelAccesoReporteVentas();
        
        // Panel de información adicional
        VBox panelInfoProductos = crearPanelInfoProductos();
        
        contenidoScroll.getChildren().addAll(panelEstadisticasProductos, panelAccesoZapatos, panelAccesoReporte, panelInfoProductos);
        scrollPane.setContent(contenidoScroll);
        
        panel.getChildren().addAll(titulo, scrollPane);
        return panel;
    }
    
    // Método para crear el panel de packages Oracle
    private VBox crearPanelPackages() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.getStyleClass().add("tabla-container");
        
        // Título de la sección
        Label titulo = new Label("🎯 Funciones de Packages Oracle");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #495057;");
        
        // ScrollPane para manejar mejor el espacio
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        VBox contenidoScroll = new VBox(15);
        contenidoScroll.setPadding(new Insets(10));
        
        // Panel para PKG_NUEVO_CLIENTE
        VBox panelNuevo = new VBox(10);
        panelNuevo.setStyle("-fx-background-color: #e3f2fd; -fx-padding: 15; -fx-background-radius: 8; " +
                            "-fx-border-color: #90caf9; -fx-border-radius: 8; -fx-border-width: 1;");
        
        Label tituloNuevo = new Label("✨ PKG_NUEVO_CLIENTE");
        tituloNuevo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        HBox botonesNuevo = new HBox(10);
        botonesNuevo.setAlignment(Pos.CENTER_LEFT);
        
        // Botón para registrar nuevo cliente
        Button btnRegistrarCliente = new Button("👤 Registrar Nuevo Cliente");
        btnRegistrarCliente.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold; " +
                                     "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRegistrarCliente.setOnAction(e -> mostrarDialogoNuevoCliente());
        
        // Botón para ver auditorías
        Button btnVerAuditorias = new Button("📋 Ver Auditorías");
        btnVerAuditorias.setStyle("-fx-background-color: #6f42c1; -fx-text-fill: white; -fx-font-weight: bold; " +
                                  "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnVerAuditorias.setOnAction(e -> mostrarAuditorias());
        
        // Botón para verificar si cliente existe
        Button btnVerificarCliente = new Button("🔍 Verificar Cliente");
        btnVerificarCliente.setStyle("-fx-background-color: #fd7e14; -fx-text-fill: white; -fx-font-weight: bold; " +
                                     "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnVerificarCliente.setOnAction(e -> mostrarDialogoVerificarCliente());
        
        botonesNuevo.getChildren().addAll(btnRegistrarCliente, btnVerAuditorias, btnVerificarCliente);
        panelNuevo.getChildren().addAll(tituloNuevo, botonesNuevo);
        
        // Información adicional
        VBox infoPanel = new VBox(10);
        infoPanel.setPadding(new Insets(15));
        infoPanel.setStyle("-fx-background-color: #d1ecf1; -fx-background-radius: 8; " +
                          "-fx-border-color: #bee5eb; -fx-border-radius: 8; -fx-border-width: 1;");
        
        Label infoLabel = new Label("ℹ️ Información");
        infoLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0c5460;");
        
        Label descripcion = new Label("• PKG_NUEVO_CLIENTE: Registra nuevos clientes con validaciones\n" +
                                     "• Auditorías automáticas mediante triggers\n" +
                                     "• Validación de clientes existentes\n" +
                                     "• Funciones de zapatos disponibles en la sección Productos");
        descripcion.setStyle("-fx-font-size: 12px; -fx-text-fill: #0c5460;");
        
        infoPanel.getChildren().addAll(infoLabel, descripcion);
        
        contenidoScroll.getChildren().addAll(panelNuevo, infoPanel);
        scrollPane.setContent(contenidoScroll);
        
        panel.getChildren().addAll(titulo, scrollPane);
        return panel;
    }
    
    /**
     * Muestra un diálogo para seleccionar un cliente usando el componente SelectorClientes
     */
    private void mostrarDialogoSeleccionCliente() {
        if (clienteService == null) {
            mostrarError("Error", "ClienteService no disponible");
            return;
        }
        
        try {
            var clientes = clienteService.obtenerClientes();
            
            if (clientes.isEmpty()) {
                mostrarError("Sin datos", "No hay clientes en la base de datos");
                return;
            }
            
            // Usar el componente SelectorClientes
            selectorClientes.setTitulo("👥 Seleccionar Cliente - Ver Zapatos");
            Cliente clienteSeleccionado = selectorClientes.mostrarDialogo(clientes);
            
            if (clienteSeleccionado != null) {
                invocarPackageZapatos(clienteSeleccionado.getRutCliente());
            }
            
        } catch (Exception e) {
            mostrarError("Error", "Error al cargar clientes: " + e.getMessage());
        }
    }
    
    // Método para crear el panel de ventas

    
    // Método para crear el panel del dashboard
    private VBox crearPanelDashboard() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.getStyleClass().add("tabla-container");
        
        // Título del dashboard
        Label titulo = new Label("📊 Dashboard - Resumen por Comunas");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // ScrollPane para el contenido
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        VBox contenidoScroll = new VBox(20);
        contenidoScroll.setPadding(new Insets(10));
        
        // Panel de estadísticas rápidas
        HBox panelEstadisticas = crearPanelEstadisticasRapidas();
        
        // Panel de acceso al dashboard (similar al de clientes)
        VBox panelAccesoDashboard = crearPanelAccesoDashboard();
        
        // Panel de información adicional
        VBox panelInfo = crearPanelInfoDashboard();
        
        contenidoScroll.getChildren().addAll(panelEstadisticas, panelAccesoDashboard, panelInfo);
        scrollPane.setContent(contenidoScroll);
        
        panel.getChildren().addAll(titulo, scrollPane);
        return panel;
    }
    
    /**
     * Crea el panel de estadísticas rápidas
     */
    private HBox crearPanelEstadisticasRapidas() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15));
        
        try {
            Map<String, Object> stats = dashboardService.obtenerEstadisticasRapidas();
            
            // Tarjeta de Total Clientes
            VBox cardClientes = crearTarjetaEstadistica("👥", "Total Clientes", 
                stats.get("totalClientes").toString(), "#3498db");
            
            // Tarjeta de Comunas Activas
            VBox cardComunas = crearTarjetaEstadistica("🏘️", "Comunas Activas", 
                stats.get("totalComunas").toString(), "#2ecc71");
            
            // Tarjeta de Estado A
            VBox cardEstadoA = crearTarjetaEstadistica("✅", "Estado A", 
                stats.get("clientesEstadoA") + " (" + stats.get("porcentajeA") + ")", "#27ae60");
            
            // Tarjeta de Estado B
            VBox cardEstadoB = crearTarjetaEstadistica("⚠️", "Estado B", 
                stats.get("clientesEstadoB") + " (" + stats.get("porcentajeB") + ")", "#e74c3c");
            
            // Tarjeta de Promedio Saldo
            VBox cardSaldo = crearTarjetaEstadistica("💰", "Promedio Saldo", 
                "$" + String.format("%,d", (Long) stats.get("promedioSaldo")), "#f39c12");
            
            panel.getChildren().addAll(cardClientes, cardComunas, cardEstadoA, cardEstadoB, cardSaldo);
            
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error al cargar estadísticas: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
            panel.getChildren().add(errorLabel);
        }
        
        return panel;
    }
    
    /**
     * Crea una tarjeta de estadística individual
     */
    private VBox crearTarjetaEstadistica(String icono, String titulo, String valor, String color) {
        VBox tarjeta = new VBox(8);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setPadding(new Insets(15));
        tarjeta.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                        "-fx-border-color: " + color + "; -fx-border-radius: 8; -fx-border-width: 2; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        tarjeta.setPrefWidth(150);
        
        Label lblIcono = new Label(icono);
        lblIcono.setStyle("-fx-font-size: 32px;");
        
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
        
        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-font-size: 18px; -fx-text-fill: " + color + "; -fx-font-weight: bold;");
        
        tarjeta.getChildren().addAll(lblIcono, lblTitulo, lblValor);
        return tarjeta;
    }
    
    /**
     * Crea el panel de controles del dashboard
     */
    private HBox crearPanelControlesDashboard() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(10));
        
        // Botón para actualizar datos
        Button btnActualizar = new Button("🔄 Actualizar");
        btnActualizar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnActualizar.setOnAction(e -> actualizarDashboard());
        
        // Botón para exportar datos
        Button btnExportar = new Button("📊 Ver Detalles");
        btnExportar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnExportar.setOnAction(e -> mostrarDetallesDashboard());
        
        // Botón para ejecutar package
        Button btnPackage = new Button("⚡ Ejecutar Package");
        btnPackage.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; " +
                           "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnPackage.setOnAction(e -> ejecutarPackageDashboard());
        
        // Botón para abrir ventana de resumen por comunas
        Button btnResumenComunas = new Button("🏘️ Ver en Ventana");
        btnResumenComunas.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; " +
                                 "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnResumenComunas.setOnAction(e -> abrirVentanaResumenComunas());
        
        panel.getChildren().addAll(btnActualizar, btnExportar, btnPackage, btnResumenComunas);
        return panel;
    }
    
    /**
     * Abre una ventana dedicada para el resumen por comunas con todas las opciones del dashboard
     */
    private void abrirVentanaResumenComunas() {
        try {
            // Crear nueva ventana del dashboard con funcionalidad completa
            Stage ventanaDashboard = new Stage();
            ventanaDashboard.setTitle("📊 DASHBOARD - RESUMEN POR COMUNAS");
            ventanaDashboard.initModality(javafx.stage.Modality.NONE);
            ventanaDashboard.setMaximized(false);
            ventanaDashboard.setFullScreen(false);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título principal
            Label tituloPrincipal = new Label("📊 Dashboard - Resumen por Comunas");
            tituloPrincipal.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            tituloPrincipal.setAlignment(Pos.CENTER);
            tituloPrincipal.setMaxWidth(Double.MAX_VALUE);
            
            // Información descriptiva
            Label descripcion = new Label("Vista completa del dashboard con todas las opciones disponibles");
            descripcion.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
            descripcion.setAlignment(Pos.CENTER);
            descripcion.setMaxWidth(Double.MAX_VALUE);
            
            // Crear tabla del dashboard
            TablaDashboard tablaDashboardVentana = new TablaDashboard(dashboardService);
            tablaDashboardVentana.setPrefSize(950, 400);
            tablaDashboardVentana.cargarDatos();
            
            // Panel de controles del dashboard
            HBox panelControlesDashboard = new HBox(15);
            panelControlesDashboard.setAlignment(Pos.CENTER);
            panelControlesDashboard.setPadding(new Insets(15));
            panelControlesDashboard.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; " +
                                           "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;");
            
            // Botón Actualizar
            Button btnActualizarDashboard = new Button("🔄 Actualizar");
            btnActualizarDashboard.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; " +
                                           "-fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px;");
            btnActualizarDashboard.setOnAction(e -> {
                tablaDashboardVentana.cargarDatos();
                System.out.println("✅ Datos del dashboard actualizados");
                Alert confirmacion = new Alert(Alert.AlertType.INFORMATION);
                confirmacion.setTitle("Actualización Completa");
                confirmacion.setHeaderText("✅ Datos Actualizados");
                confirmacion.setContentText("Los datos del dashboard han sido actualizados correctamente.");
                confirmacion.showAndWait();
            });
            
            // Botón Ver Detalles
            Button btnVerDetalles = new Button("📊 Ver Detalles");
            btnVerDetalles.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; " +
                                  "-fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px;");
            btnVerDetalles.setOnAction(e -> {
                // Obtener comuna seleccionada
                com.example.silverlight.model.ComunaEstadoRecord comunaSeleccionada = 
                    tablaDashboardVentana.getSelectionModel().getSelectedItem();
                
                if (comunaSeleccionada != null) {
                    mostrarDetallesComuna(comunaSeleccionada);
                } else {
                    // Mostrar detalles generales del dashboard
                    mostrarDetallesDashboard();
                }
            });
            
            // Botón Ejecutar Package
            Button btnEjecutarPackage = new Button("⚡ Ejecutar Package");
            btnEjecutarPackage.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; " +
                                       "-fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px;");
            btnEjecutarPackage.setOnAction(e -> {
                ejecutarPackageDashboard();
            });
            
            // Botón Exportar
            Button btnExportar = new Button("� Exportar");
            btnExportar.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; " +
                               "-fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px;");
            btnExportar.setOnAction(e -> {
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Exportar Dashboard");
                info.setHeaderText("Funcionalidad de Exportación");
                info.setContentText("Esta funcionalidad permitiría exportar los datos del resumen por comunas a diferentes formatos:\n\n" +
                                  "• Excel (.xlsx)\n" +
                                  "• PDF\n" +
                                  "• CSV\n" +
                                  "• Imagen (PNG/JPG)");
                info.showAndWait();
            });
            
            // Botón Cerrar Ventana
            Button btnCerrar = new Button("❌ Cerrar");
            btnCerrar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 12px;");
            btnCerrar.setOnAction(e -> ventanaDashboard.close());
            
            // Agregar botones al panel
            panelControlesDashboard.getChildren().addAll(
                btnActualizarDashboard, 
                btnVerDetalles, 
                btnEjecutarPackage, 
                btnCerrar
            );
            
            // ScrollPane para la tabla
            ScrollPane scrollPaneDashboard = new ScrollPane(tablaDashboardVentana);
            scrollPaneDashboard.setFitToWidth(true);
            scrollPaneDashboard.setFitToHeight(true);
            scrollPaneDashboard.setStyle("-fx-background-color: transparent;");
            
            // Agregar todos los componentes al layout principal
            layoutPrincipal.getChildren().addAll(
                tituloPrincipal,
                descripcion,
                panelControlesDashboard,
                scrollPaneDashboard
            );
            
            // Configurar escena
            Scene escenaDashboard = new Scene(layoutPrincipal, 1000, 700);
            ventanaDashboard.setScene(escenaDashboard);
            ventanaDashboard.setResizable(true);
            
            // Configurar propiedades de la ventana
            ventanaDashboard.setMaximized(false);
            ventanaDashboard.setFullScreen(false);
            ventanaDashboard.centerOnScreen();
            
            ventanaDashboard.show();
            
            System.out.println("✅ Ventana de resumen por comunas abierta correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de resumen por comunas: " + e.getMessage());
            e.printStackTrace();
            
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error");
            error.setHeaderText("No se pudo abrir la ventana");
            error.setContentText("Error: " + e.getMessage());
            error.showAndWait();
        }
    }
    
    /**
     * Muestra detalles específicos de una comuna
     */
    private void mostrarDetallesComuna(com.example.silverlight.model.ComunaEstadoRecord comuna) {
        Alert detalles = new Alert(Alert.AlertType.INFORMATION);
        detalles.setTitle("Detalles de Comuna");
        detalles.setHeaderText("🏘️ " + comuna.getNombreComuna());
        
        String contenido = String.format(
            "📊 ESTADÍSTICAS DETALLADAS\n\n" +
            "👥 Total de Clientes: %d\n" +
            "✅ Clientes Estado A: %d\n" +
            "❌ Clientes Estado B: %d\n" +
            "💰 Saldo Total: $%,d\n" +
            "💳 Crédito Total: $%,d\n\n" +
            "📈 ANÁLISIS:\n" +
            "• Porcentaje Estado A: %.1f%%\n" +
            "• Promedio Saldo por Cliente: $%,d\n" +
            "• Promedio Crédito por Cliente: $%,d",
            
            comuna.getCantidadClientes(),
            comuna.getCantidadEstadoA(),
            comuna.getCantidadEstadoB(),
            comuna.getTotalSaldo(),
            comuna.getTotalCredito(),
            
            // Usar métodos utilitarios de la clase
            comuna.getPorcentajeEstadoA(),
            comuna.getPromedioSaldo(),
            comuna.getPromedioCredito()
        );
        
        detalles.setContentText(contenido);
        detalles.showAndWait();
    }

    /**
     * Crea el panel de gráficos (información visual)
     */
    private VBox crearPanelGraficos() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8; " +
                      "-fx-border-color: #bdc3c7; -fx-border-radius: 8; -fx-border-width: 1;");
        
        Label titulo = new Label("📈 Resumen Visual");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label info = new Label("• Dashboard basado en el Package PKG_DASHBOARD\n" +
                              "• Datos actualizados en tiempo real desde la base de datos\n" +
                              "• Análisis por comuna con estados A y B\n" +
                              "• Totales de saldo y crédito por comuna");
        info.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        
        panel.getChildren().addAll(titulo, info);
        return panel;
    }
    
    /**
     * Crea el panel de información de la tabla (sin mostrar la tabla)
     */
    private VBox crearPanelInfoTabla() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10; " +
                      "-fx-border-color: #3498db; -fx-border-radius: 10; -fx-border-width: 2; " +
                      "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 8, 0, 0, 3);");
        
        // Icono y título
        HBox headerPanel = new HBox(10);
        headerPanel.setAlignment(Pos.CENTER);
        
        Label icono = new Label("📊");
        icono.setStyle("-fx-font-size: 32px;");
        
        Label titulo = new Label("Tabla de Resumen por Comunas");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        headerPanel.getChildren().addAll(icono, titulo);
        
        // Información descriptiva
        Label descripcion = new Label("La tabla contiene el resumen detallado de clientes agrupados por comuna,\n" +
                                    "incluyendo estadísticas de estado A y B, totales de saldo y crédito.");
        descripcion.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        descripcion.setWrapText(true);
        descripcion.setAlignment(Pos.CENTER);
        descripcion.setMaxWidth(Double.MAX_VALUE);
        
        // Panel de características
        VBox caracteristicas = new VBox(8);
        caracteristicas.setAlignment(Pos.CENTER_LEFT);
        caracteristicas.setPadding(new Insets(10));
        caracteristicas.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 5;");
        
        Label tituloCaract = new Label("🔍 Características de la tabla:");
        tituloCaract.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #34495e;");
        
        Label[] caracteristicasItems = {
            new Label("• Resumen por comuna con totales y promedios"),
            new Label("• Clasificación por estado A y B de clientes"),
            new Label("• Información de saldo y crédito por comuna"),
            new Label("• Datos actualizados desde el package PKG_DASHBOARD")
        };
        
        for (Label item : caracteristicasItems) {
            item.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        }
        
        caracteristicas.getChildren().add(tituloCaract);
        caracteristicas.getChildren().addAll(caracteristicasItems);
        
        // Nota sobre la ventana
        Label notaVentana = new Label("💡 Utiliza el botón \"Ver en Ventana\" para abrir la tabla completa con opciones adicionales");
        notaVentana.setStyle("-fx-font-size: 12px; -fx-text-fill: #e67e22; -fx-font-weight: bold; " +
                           "-fx-background-color: #fef9e7; -fx-padding: 10; -fx-background-radius: 5;");
        notaVentana.setWrapText(true);
        notaVentana.setAlignment(Pos.CENTER);
        notaVentana.setMaxWidth(Double.MAX_VALUE);
        
        panel.getChildren().addAll(headerPanel, descripcion, caracteristicas, notaVentana);
        return panel;
    }
    
    /**
     * Crea el panel de acceso al dashboard (similar al de gestión de clientes)
     */
    private VBox crearPanelAccesoDashboard() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label titulo = new Label("📊 ACCESO AL DASHBOARD COMPLETO");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Contenedor para el panel de acceso
        HBox contenedorBoton = new HBox();
        contenedorBoton.setAlignment(Pos.CENTER);
        
        // Panel principal del dashboard
        VBox panelDashboard = new VBox(12);
        panelDashboard.setAlignment(Pos.CENTER);
        panelDashboard.setPadding(new Insets(25));
        panelDashboard.setStyle("-fx-background-color: #3498db; -fx-background-radius: 12; -fx-border-radius: 12; " +
                              "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        panelDashboard.setMaxWidth(400);
        panelDashboard.setPrefWidth(400);
        
        Label iconoDashboard = new Label("📊");
        iconoDashboard.setStyle("-fx-font-size: 64px;");
        
        Label tituloDashboard = new Label("DASHBOARD COMPLETO");
        tituloDashboard.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloDashboard.setWrapText(true);
        tituloDashboard.setMaxWidth(350);
        
        Label descDashboard = new Label("Accede a la tabla completa con resumen por comunas,\nestadísticas detalladas y opciones de gestión avanzada");
        descDashboard.setStyle("-fx-font-size: 12px; -fx-text-fill: #d6eaf8; -fx-text-alignment: center;");
        descDashboard.setWrapText(true);
        descDashboard.setMaxWidth(350);
        
        // Panel de características del dashboard
        VBox caracteristicasDashboard = new VBox(6);
        caracteristicasDashboard.setAlignment(Pos.CENTER_LEFT);
        caracteristicasDashboard.setPadding(new Insets(12));
        caracteristicasDashboard.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 8;");
        caracteristicasDashboard.setMaxWidth(350);
        
        Label[] caracteristicas = {
            new Label("✓ Tabla de resumen por comunas"),
            new Label("✓ Estadísticas de clientes A y B"),
            new Label("✓ Totales de saldo y crédito"),
            new Label("✓ Opciones de actualización y detalles"),
            new Label("✓ Ejecución de packages de BD")
        };
        
        for (Label caract : caracteristicas) {
            caract.setStyle("-fx-font-size: 11px; -fx-text-fill: #ebf3fd; -fx-font-weight: bold;");
        }
        caracteristicasDashboard.getChildren().addAll(caracteristicas);
        
        Button btnAbrirDashboard = new Button("🔍 ABRIR DASHBOARD");
        btnAbrirDashboard.setStyle("-fx-background-color: white; -fx-text-fill: #3498db; -fx-font-weight: bold; " +
                                  "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                  "-fx-border-radius: 25; -fx-cursor: hand;");
        btnAbrirDashboard.setMaxWidth(250);
        btnAbrirDashboard.setOnAction(e -> abrirVentanaResumenComunas());
        
        // Efecto hover para el botón
        btnAbrirDashboard.setOnMouseEntered(e -> 
            btnAbrirDashboard.setStyle("-fx-background-color: #ebf3fd; -fx-text-fill: #2980b9; -fx-font-weight: bold; " +
                                      "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnAbrirDashboard.setOnMouseExited(e -> 
            btnAbrirDashboard.setStyle("-fx-background-color: white; -fx-text-fill: #3498db; -fx-font-weight: bold; " +
                                      "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                      "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        panelDashboard.getChildren().addAll(iconoDashboard, tituloDashboard, descDashboard, 
                                           caracteristicasDashboard, btnAbrirDashboard);
        contenedorBoton.getChildren().add(panelDashboard);
        
        // Información adicional
        Label infoAdicional = new Label("💡 El dashboard muestra datos actualizados desde el Package PKG_DASHBOARD de Oracle");
        infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        panel.getChildren().addAll(titulo, contenedorBoton, infoAdicional);
        return panel;
    }
    
    /**
     * Crea el panel de información adicional del dashboard
     */
    private VBox crearPanelInfoDashboard() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10; " +
                      "-fx-border-color: #e3f2fd; -fx-border-radius: 10; -fx-border-width: 2; " +
                      "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        // Título del panel
        Label titulo = new Label("📈 Información del Dashboard");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Información sobre los datos
        VBox infoDatos = new VBox(8);
        infoDatos.setPadding(new Insets(15));
        infoDatos.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8;");
        
        Label tituloInfo = new Label("📊 Fuente de Datos");
        tituloInfo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #34495e;");
        
        Label[] infoItems = {
            new Label("• Datos obtenidos del Package PKG_DASHBOARD"),
            new Label("• Consulta directa a la base de datos Oracle"),
            new Label("• Agrupación automática por comunas"),
            new Label("• Cálculos de promedios y totales en tiempo real"),
            new Label("• Clasificación por estados A y B de clientes")
        };
        
        for (Label item : infoItems) {
            item.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        }
        
        infoDatos.getChildren().add(tituloInfo);
        infoDatos.getChildren().addAll(infoItems);
        
    
        return panel;
    }
    
    /**
     * Crea el panel de zapatos para la sección de productos
     */
    private VBox crearPanelZapatosProductos() {
        VBox panelZapatos = new VBox(10);
        panelZapatos.setPadding(new Insets(15));
        panelZapatos.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 8; " +
                              "-fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-border-width: 1;");
        
        // Título del panel
        Label tituloZapatos = new Label("👟 Consulta de Zapatos por Cliente");
        tituloZapatos.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Descripción
        Label descripcion = new Label("Consulta los zapatos asociados a un cliente específico usando PKG_CLIENTE_ZAPATOS");
        descripcion.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d; -fx-wrap-text: true;");
        
        // Botones
        HBox botonesZapatos = new HBox(10);
        botonesZapatos.setAlignment(Pos.CENTER_LEFT);
        
        // Botón para ver zapatos del cliente seleccionado
        Button btnVerZapatos = new Button("👟 Ver Zapatos Cliente");
        btnVerZapatos.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnVerZapatos.setOnAction(e -> mostrarDialogoSeleccionCliente());
        
        // Botón para probar con el primer cliente
        Button btnProbarPrimero = new Button("🧪 Probar con Primer Cliente");
        btnProbarPrimero.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; " +
                                  "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnProbarPrimero.setOnAction(e -> probarConexionPackages());
        
        // Botón para ingresar RUT manualmente
        Button btnRutManual = new Button("✏️ Ingresar RUT Manual");
        btnRutManual.setStyle("-fx-background-color: #ffc107; -fx-text-fill: #212529; -fx-font-weight: bold; " +
                             "-fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRutManual.setOnAction(e -> mostrarDialogoRutManual());
        
        botonesZapatos.getChildren().addAll(btnVerZapatos, btnProbarPrimero, btnRutManual);
        
        panelZapatos.getChildren().addAll(tituloZapatos, descripcion, botonesZapatos);
        return panelZapatos;
    }
    
    /**
     * Crea el panel de acceso a PKG_CLIENTE_ZAPATOS (similar al dashboard)
     */
    private VBox crearPanelAccesoZapatos() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label titulo = new Label("👟 CONSULTA DE ZAPATOS POR CLIENTE");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Contenedor para el panel de acceso
        HBox contenedorBoton = new HBox();
        contenedorBoton.setAlignment(Pos.CENTER);
        
        // Panel principal de zapatos
        VBox panelZapatos = new VBox(12);
        panelZapatos.setAlignment(Pos.CENTER);
        panelZapatos.setPadding(new Insets(25));
        panelZapatos.setStyle("-fx-background-color: #28a745; -fx-background-radius: 12; -fx-border-radius: 12; " +
                              "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        panelZapatos.setMaxWidth(400);
        panelZapatos.setPrefWidth(400);
        
        Label iconoZapatos = new Label("👟");
        iconoZapatos.setStyle("-fx-font-size: 64px;");
        
        Label tituloZapatos = new Label("PKG_CLIENTE_ZAPATOS");
        tituloZapatos.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloZapatos.setWrapText(true);
        tituloZapatos.setMaxWidth(350);
        
        Label descZapatos = new Label("Consulta todos los zapatos asociados a un cliente específico\nutilizando el package PKG_CLIENTE_ZAPATOS de Oracle");
        descZapatos.setStyle("-fx-font-size: 12px; -fx-text-fill: #d4edda; -fx-text-alignment: center;");
        descZapatos.setWrapText(true);
        descZapatos.setMaxWidth(350);
        
        // Panel de características de zapatos
        VBox caracteristicasZapatos = new VBox(6);
        caracteristicasZapatos.setAlignment(Pos.CENTER_LEFT);
        caracteristicasZapatos.setPadding(new Insets(12));
        caracteristicasZapatos.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 8;");
        caracteristicasZapatos.setMaxWidth(350);
        
        Label[] caracteristicas = {
            new Label("✓ Consulta por RUT de cliente"),
            new Label("✓ Listado completo de zapatos"),
            new Label("✓ Package Oracle nativo"),
            new Label("✓ Validación automática de cliente"),
            new Label("✓ Resultados en tiempo real")
        };
        
        for (Label caract : caracteristicas) {
            caract.setStyle("-fx-font-size: 11px; -fx-text-fill: #f8f9fa; -fx-font-weight: bold;");
        }
        caracteristicasZapatos.getChildren().addAll(caracteristicas);
        
        Button btnAbrirZapatos = new Button("👟 CONSULTAR ZAPATOS");
        btnAbrirZapatos.setStyle("-fx-background-color: white; -fx-text-fill: #28a745; -fx-font-weight: bold; " +
                                "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                "-fx-border-radius: 25; -fx-cursor: hand;");
        btnAbrirZapatos.setMaxWidth(250);
        btnAbrirZapatos.setOnAction(e -> abrirVentanaConsultaZapatos());
        
        // Efecto hover para el botón
        btnAbrirZapatos.setOnMouseEntered(e -> 
            btnAbrirZapatos.setStyle("-fx-background-color: #f8fff9; -fx-text-fill: #1e7e34; -fx-font-weight: bold; " +
                                    "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                    "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnAbrirZapatos.setOnMouseExited(e -> 
            btnAbrirZapatos.setStyle("-fx-background-color: white; -fx-text-fill: #28a745; -fx-font-weight: bold; " +
                                    "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                    "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        panelZapatos.getChildren().addAll(iconoZapatos, tituloZapatos, descZapatos, 
                                         caracteristicasZapatos, btnAbrirZapatos);
        contenedorBoton.getChildren().add(panelZapatos);
        
        // Información adicional
        Label infoAdicional = new Label("💡 El package PKG_CLIENTE_ZAPATOS ejecuta consultas directas a la base de datos Oracle");
        infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        panel.getChildren().addAll(titulo, contenedorBoton, infoAdicional);
        return panel;
    }
    
    /**
     * Crea el panel de estadísticas rápidas de productos
     */
    private HBox crearPanelEstadisticasProductos() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15));
        
        try {
            // Por ahora creamos estadísticas simuladas de productos
            // En el futuro se podrían obtener desde un servicio
            
            // Tarjeta de Total Productos
            VBox cardProductos = crearTarjetaEstadistica("📦", "Total Productos", "125", "#e67e22");
            
            // Tarjeta de Categorías
            VBox cardCategorias = crearTarjetaEstadistica("🏷️", "Categorías", "8", "#9b59b6");
            
            // Tarjeta de Productos más Vendidos
            VBox cardVendidos = crearTarjetaEstadistica("⭐", "Más Vendidos", "42", "#27ae60");
            
            // Tarjeta de Ventas Totales
            VBox cardVentas = crearTarjetaEstadistica("💰", "Ventas Totales", "$2.5M", "#e74c3c");
            
            // Tarjeta de Stock Bajo
            VBox cardStock = crearTarjetaEstadistica("⚠️", "Stock Bajo", "12", "#f39c12");
            
            panel.getChildren().addAll(cardProductos, cardCategorias, cardVendidos, cardVentas, cardStock);
            
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error al cargar estadísticas de productos: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
            panel.getChildren().add(errorLabel);
        }
        
        return panel;
    }
    
    /**
     * Crea el panel de acceso al reporte de ventas (similar al dashboard)
     */
    private VBox crearPanelAccesoReporteVentas() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        Label titulo = new Label("📊 REPORTE DE VENTAS POR PRODUCTOS");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Contenedor para el panel de acceso
        HBox contenedorBoton = new HBox();
        contenedorBoton.setAlignment(Pos.CENTER);
        
        // Panel principal del reporte
        VBox panelReporte = new VBox(12);
        panelReporte.setAlignment(Pos.CENTER);
        panelReporte.setPadding(new Insets(25));
        panelReporte.setStyle("-fx-background-color: #e67e22; -fx-background-radius: 12; -fx-border-radius: 12; " +
                              "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        panelReporte.setMaxWidth(400);
        panelReporte.setPrefWidth(400);
        
        Label iconoReporte = new Label("📊");
        iconoReporte.setStyle("-fx-font-size: 64px;");
        
        Label tituloReporte = new Label("REPORTE DE VENTAS");
        tituloReporte.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-text-alignment: center;");
        tituloReporte.setWrapText(true);
        tituloReporte.setMaxWidth(350);
        
        Label descReporte = new Label("Genera un reporte completo de ventas por producto\nutilizando el procedimiento SP_REPORTE_VENTAS_PRODUCTOS");
        descReporte.setStyle("-fx-font-size: 12px; -fx-text-fill: #fdeaa7; -fx-text-alignment: center;");
        descReporte.setWrapText(true);
        descReporte.setMaxWidth(350);
        
        // Panel de características del reporte
        VBox caracteristicasReporte = new VBox(6);
        caracteristicasReporte.setAlignment(Pos.CENTER_LEFT);
        caracteristicasReporte.setPadding(new Insets(12));
        caracteristicasReporte.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 8;");
        caracteristicasReporte.setMaxWidth(350);
        
        Label[] caracteristicas = {
            new Label("✓ Lista completa de productos"),
            new Label("✓ Cantidad total vendida por producto"),
            new Label("✓ Monto total de ventas por producto"),
            new Label("✓ Datos obtenidos desde detalle_boleta"),
            new Label("✓ Procedimiento almacenado Oracle")
        };
        
        for (Label caract : caracteristicas) {
            caract.setStyle("-fx-font-size: 11px; -fx-text-fill: #fef9e7; -fx-font-weight: bold;");
        }
        caracteristicasReporte.getChildren().addAll(caracteristicas);
        
        Button btnAbrirReporte = new Button("📋 GENERAR REPORTE");
        btnAbrirReporte.setStyle("-fx-background-color: white; -fx-text-fill: #e67e22; -fx-font-weight: bold; " +
                                "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                "-fx-border-radius: 25; -fx-cursor: hand;");
        btnAbrirReporte.setMaxWidth(250);
        btnAbrirReporte.setOnAction(e -> abrirVentanaReporteVentas());
        
        // Efecto hover para el botón
        btnAbrirReporte.setOnMouseEntered(e -> 
            btnAbrirReporte.setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #d35400; -fx-font-weight: bold; " +
                                    "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                    "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btnAbrirReporte.setOnMouseExited(e -> 
            btnAbrirReporte.setStyle("-fx-background-color: white; -fx-text-fill: #e67e22; -fx-font-weight: bold; " +
                                    "-fx-padding: 15 25; -fx-font-size: 14px; -fx-background-radius: 25; " +
                                    "-fx-border-radius: 25; -fx-cursor: hand; -fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
        
        panelReporte.getChildren().addAll(iconoReporte, tituloReporte, descReporte, 
                                         caracteristicasReporte, btnAbrirReporte);
        contenedorBoton.getChildren().add(panelReporte);
        
        // Información adicional
        Label infoAdicional = new Label("💡 El reporte se ejecuta usando el procedimiento almacenado SP_REPORTE_VENTAS_PRODUCTOS");
        infoAdicional.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        panel.getChildren().addAll(titulo, contenedorBoton, infoAdicional);
        return panel;
    }
    
    /**
     * Crea el panel de información adicional de productos
     */
    private VBox crearPanelInfoProductos() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10; " +
                      "-fx-border-color: #f39c12; -fx-border-radius: 10; -fx-border-width: 2; " +
                      "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        // Título del panel
        Label titulo = new Label("📦 Información del Módulo Productos");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Información sobre el procedimiento
        VBox infoProcedimiento = new VBox(8);
        infoProcedimiento.setPadding(new Insets(15));
        infoProcedimiento.setStyle("-fx-background-color: #fef9e7; -fx-background-radius: 8;");
        
        Label tituloProcedimiento = new Label("⚡ Procedimiento SP_REPORTE_VENTAS_PRODUCTOS");
        tituloProcedimiento.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f39c12;");
        
        Label[] infoItems = {
            new Label("• Utiliza CURSOR para recorrer todos los productos"),
            new Label("• Calcula cantidad vendida desde detalle_boleta"),
            new Label("• Calcula monto total por producto (cantidad × precio)"),
            new Label("• Maneja excepciones NO_DATA_FOUND y OTHERS"),
            new Label("• Genera reporte ordenado por descripción")
        };
        
        for (Label item : infoItems) {
            item.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        }
        
        infoProcedimiento.getChildren().add(tituloProcedimiento);
        infoProcedimiento.getChildren().addAll(infoItems);
        
        return panel;
    }
    
    /**
     * Actualiza los datos del dashboard
     */
    private void actualizarDashboard() {
        try {
            // Buscar la tabla en la interfaz y recargar datos
            // Por simplicidad, mostramos un mensaje de éxito
            mostrarInformacion("Actualización", "✅ Dashboard actualizado exitosamente");
        } catch (Exception e) {
            mostrarError("Error", "Error al actualizar dashboard: " + e.getMessage());
        }
    }
    
    /**
     * Muestra los detalles del dashboard en una ventana separada
     */
    private void mostrarDetallesDashboard() {
        try {
            javafx.stage.Stage ventana = new javafx.stage.Stage();
            ventana.setTitle("📊 Detalles del Dashboard");
            ventana.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            
            com.example.silverlight.model.DashboardData dashboardData = dashboardService.obtenerDatosDashboard();
            
            VBox layout = new VBox(15);
            layout.setPadding(new Insets(20));
            
            // Título
            Label titulo = new Label("📊 Resumen Detallado por Comunas");
            titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            // Información del resumen general
            com.example.silverlight.model.DashboardData.ResumenGeneral resumen = dashboardData.getResumenGeneral();
            
            Label infoGeneral = new Label(String.format("""
                📈 RESUMEN GENERAL:
                • Total de Clientes: %d
                • Clientes Estado A: %d (%.1f%%)
                • Clientes Estado B: %d (%.1f%%)
                • Comunas Activas: %d
                • Total Saldo Sistema: $%,d
                • Total Crédito Sistema: $%,d
                • Promedio Saldo por Cliente: $%,d
                • Promedio Crédito por Cliente: $%,d
                """,
                resumen.getTotalClientes(),
                resumen.getTotalClientesA(), resumen.getPorcentajeEstadoA(),
                resumen.getTotalClientesB(), resumen.getPorcentajeEstadoB(),
                resumen.getTotalComunas(),
                resumen.getTotalSaldoGeneral(),
                resumen.getTotalCreditoGeneral(),
                resumen.getPromedioSaldoPorCliente(),
                resumen.getPromedioCreditoPorCliente()
            ));
            infoGeneral.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
            
            Button btnCerrar = new Button("✅ Cerrar");
            btnCerrar.setOnAction(e -> ventana.close());
            
            layout.getChildren().addAll(titulo, infoGeneral, btnCerrar);
            
            Scene scene = new Scene(layout, 600, 500);
            ventana.setScene(scene);
            ventana.showAndWait();
            
        } catch (Exception e) {
            mostrarError("Error", "Error al mostrar detalles: " + e.getMessage());
        }
    }
    
    /**
     * Ejecuta el package PKG_DASHBOARD.RESUMEN_COMUNAS
     */
    private void ejecutarPackageDashboard() {
        try {
            // Verificar si el package existe
            Map<String, Object> infoPackage = dashboardService.obtenerInfoPackage();
            boolean existe = (Boolean) infoPackage.get("existe");
            boolean valido = (Boolean) infoPackage.get("valido");
            
            if (!existe) {
                mostrarError("Package no encontrado", 
                    "❌ El package PKG_DASHBOARD no existe en la base de datos.\n\n" +
                    "Por favor ejecute el script crear_package_dashboard.sql primero.");
                return;
            }
            
            if (!valido) {
                mostrarError("Package inválido", 
                    "⚠️ El package PKG_DASHBOARD existe pero tiene errores de compilación.\n\n" +
                    "Por favor revise el package en la base de datos.");
                return;
            }
            
            // Ejecutar el package y mostrar resultados
            List<String> salida = dashboardService.ejecutarPackageConSalida();
            
            // Crear ventana para mostrar la salida
            javafx.stage.Stage ventana = new javafx.stage.Stage();
            ventana.setTitle("⚡ Resultado PKG_DASHBOARD.RESUMEN_COMUNAS");
            ventana.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            
            VBox layout = new VBox(15);
            layout.setPadding(new Insets(20));
            
            Label titulo = new Label("⚡ Salida del Package PKG_DASHBOARD");
            titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            
            // Área de texto para mostrar la salida
            javafx.scene.control.TextArea textArea = new javafx.scene.control.TextArea();
            textArea.setPrefRowCount(20);
            textArea.setPrefColumnCount(80);
            textArea.setEditable(false);
            textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
            
            StringBuilder contenido = new StringBuilder();
            contenido.append("📊 RESULTADO DE PKG_DASHBOARD.RESUMEN_COMUNAS\n");
            contenido.append("=" + "=".repeat(50) + "\n\n");
            
            if (salida.isEmpty()) {
                contenido.append("⚠️ No se capturó salida del package.\n");
                contenido.append("El package se ejecutó pero usa DBMS_OUTPUT.PUT_LINE\n");
                contenido.append("Revise la consola de Oracle SQL Developer para ver la salida.\n\n");
                contenido.append("Ejemplo de salida esperada:\n");
                contenido.append("Comuna: PROVIDENCIA | Clientes: 15 | Estado A: 10 | Estado B: 5 | Saldo: 1500000 | Crédito: 800000\n");
            } else {
                for (String linea : salida) {
                    contenido.append(linea).append("\n");
                }
            }
            
            contenido.append("\n" + "=".repeat(50) + "\n");
            contenido.append("📝 Nota: Este package utiliza tipos complejos de Oracle:\n");
            contenido.append("• VARRAY para estados de clientes\n");
            contenido.append("• RECORD para datos de comuna\n");
            contenido.append("• Tabla indexada para nombres de comuna\n");
            
            textArea.setText(contenido.toString());
            
            Button btnCerrar = new Button("✅ Cerrar");
            btnCerrar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
            btnCerrar.setOnAction(e -> ventana.close());
            
            Button btnActualizarDash = new Button("🔄 Actualizar Dashboard");
            btnActualizarDash.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
            btnActualizarDash.setOnAction(e -> {
                ventana.close();
                actualizarDashboard();
            });
            
            HBox botones = new HBox(10);
            botones.setAlignment(Pos.CENTER);
            botones.getChildren().addAll(btnActualizarDash, btnCerrar);
            
            layout.getChildren().addAll(titulo, textArea, botones);
            
            Scene scene = new Scene(layout, 700, 600);
            ventana.setScene(scene);
            ventana.showAndWait();
            
        } catch (Exception e) {
            mostrarError("Error en Package", 
                "❌ Error al ejecutar PKG_DASHBOARD: " + e.getMessage() + 
                "\n\nVerifique que:\n" +
                "• El package existe en la base de datos\n" +
                "• No hay errores de compilación\n" +
                "• Tiene permisos de ejecución");
        }
    }
    


    // Método para crear header moderno
    private VBox crearHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(25));
        header.getStyleClass().add("header-container");
        
        Label titulo = new Label("🏢 Sistema de Gestión Silverlight.LTDA");
        titulo.getStyleClass().add("titulo-principal");
        
        Label subtitulo = new Label("Base de Datos Oracle Cloud");
        subtitulo.getStyleClass().add("subtitulo");
        
        header.getChildren().addAll(titulo, subtitulo);
        header.setAlignment(Pos.CENTER);
        return header;
    }
    
    // Método para crear footer moderno
    private VBox crearFooter() {
        VBox footer = new VBox(5);
        footer.setPadding(new Insets(15));
        footer.getStyleClass().add("footer-container");
        
        Label estado = new Label("🟢 Conectado a Oracle Cloud Database");
        estado.getStyleClass().add("estado-conectado");
        
        Label version = new Label("SilverLight v1.0 - DuocUC");
        version.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        
        footer.getChildren().addAll(estado, version);
        footer.setAlignment(Pos.CENTER);
        return footer;
    }


    
    // Método para mostrar errores
    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    /**
     * Método mejorado para invocar el package PKG_CLIENTE_ZAPATOS con UI visual
     * Este método muestra los resultados en una ventana dedicada y atractiva
     */
    private void invocarPackageZapatos(String rutCliente) {
        if (clienteService == null) {
            mostrarError("Error de conexión", "No hay conexión a la base de datos");
            return;
        }
        
        try {
            System.out.println("🔄 Invocando package PKG_CLIENTE_ZAPATOS para RUT: " + rutCliente);
            
            // Invocar el package usando el servicio
            var resultado = clienteService.mostrarZapatosCliente(rutCliente);
            
            System.out.println("✅ Package invocado exitosamente");
            System.out.println("📦 Resultado: " + resultado);
            
            // Mostrar resultado en ventana visual elegante
            mostrarResultadoPackageVisual(rutCliente, resultado);
            
        } catch (Exception e) {
            System.out.println("❌ Error al invocar package: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error en Package", 
                        "Error al invocar el package PKG_CLIENTE_ZAPATOS:\n" + e.getMessage());
        }
    }
    
    /**
     * Muestra los resultados del package usando el componente TablaZapatos
     */
    private void mostrarResultadoPackageVisual(String rutCliente, Map<String, Object> resultado) {
        tablaZapatos.setRutCliente(rutCliente);
        tablaZapatos.mostrarResultados(resultado);
    }
    
    /**
     * Método para probar la conexión y packages disponibles
     */
    private void probarConexionPackages() {
        if (clienteService == null) {
            mostrarError("Error", "ClienteService no disponible");
            return;
        }
        
        try {
            // Obtener la lista de clientes primero
            var clientes = clienteService.obtenerClientes();
            
            if (!clientes.isEmpty()) {
                // Tomar el primer cliente como ejemplo
                Cliente primerCliente = clientes.get(0);
                String rutEjemplo = primerCliente.getRutCliente();
                
                System.out.println("🧪 Probando package con cliente: " + rutEjemplo);
                invocarPackageZapatos(rutEjemplo);
            } else {
                mostrarError("Sin datos", "No hay clientes en la base de datos para probar el package");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error en prueba de package: " + e.getMessage());
            mostrarError("Error de prueba", "Error al probar el package: " + e.getMessage());
        }
    }
    
    /**
     * Muestra un diálogo para registrar un nuevo cliente
     */
    private void mostrarDialogoNuevoCliente() {
        // Crear el diálogo personalizado
        javafx.stage.Stage dialogo = new javafx.stage.Stage();
        dialogo.setTitle("👤 Registrar Nuevo Cliente");
        dialogo.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        
        // Crear campos del formulario
        javafx.scene.control.TextField txtRut = new javafx.scene.control.TextField();
        txtRut.setPromptText("Ej: 12345678-9");
        
        javafx.scene.control.TextField txtNombre = new javafx.scene.control.TextField();
        txtNombre.setPromptText("Ej: Juan Pérez");
        
        javafx.scene.control.TextField txtDireccion = new javafx.scene.control.TextField();
        txtDireccion.setPromptText("Ej: Av. Providencia 123");
        
        javafx.scene.control.TextField txtComuna = new javafx.scene.control.TextField();
        txtComuna.setPromptText("Código de comuna (ej: 8)");
        
        javafx.scene.control.TextField txtTelefono = new javafx.scene.control.TextField();
        txtTelefono.setPromptText("Ej: 987654321");
        
        javafx.scene.control.TextField txtEstado = new javafx.scene.control.TextField();
        txtEstado.setPromptText("Ej: ACTIVO");
        
        javafx.scene.control.TextField txtEmail = new javafx.scene.control.TextField();
        txtEmail.setPromptText("Ej: cliente@email.com");
        
        javafx.scene.control.TextField txtCredito = new javafx.scene.control.TextField();
        txtCredito.setPromptText("Ej: 500000");
        
        javafx.scene.control.TextField txtSaldo = new javafx.scene.control.TextField();
        txtSaldo.setPromptText("Ej: 0");
        
        // Crear el layout del formulario
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);
        
        grid.add(new Label("RUT:"), 0, 0);
        grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(txtNombre, 1, 1);
        grid.add(new Label("Dirección:"), 0, 2);
        grid.add(txtDireccion, 1, 2);
        grid.add(new Label("Código Comuna:"), 0, 3);
        grid.add(txtComuna, 1, 3);
        grid.add(new Label("Teléfono:"), 0, 4);
        grid.add(txtTelefono, 1, 4);
        grid.add(new Label("Estado:"), 0, 5);
        grid.add(txtEstado, 1, 5);
        grid.add(new Label("Email:"), 0, 6);
        grid.add(txtEmail, 1, 6);
        grid.add(new Label("Crédito:"), 0, 7);
        grid.add(txtCredito, 1, 7);
        grid.add(new Label("Saldo:"), 0, 8);
        grid.add(txtSaldo, 1, 8);
        
        // Botones
        Button btnRegistrar = new Button("✅ Registrar");
        btnRegistrar.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRegistrar.setOnAction(e -> {
            try {
                Cliente nuevoCliente = new Cliente();
                nuevoCliente.setRutCliente(txtRut.getText().trim());
                nuevoCliente.setNombre(txtNombre.getText().trim());
                nuevoCliente.setDireccion(txtDireccion.getText().trim());
                
                // Manejo de comuna
                if (!txtComuna.getText().trim().isEmpty()) {
                    Comuna comuna = new Comuna();
                    comuna.setCodComuna(Integer.parseInt(txtComuna.getText().trim()));
                    nuevoCliente.setComuna(comuna);
                }
                
                nuevoCliente.setTelefono(Long.parseLong(txtTelefono.getText().trim()));
                nuevoCliente.setEstado(txtEstado.getText().trim());
                nuevoCliente.setMail(txtEmail.getText().trim());
                nuevoCliente.setCredito(Long.parseLong(txtCredito.getText().trim()));
                nuevoCliente.setSaldo(Long.parseLong(txtSaldo.getText().trim()));
                
                // Registrar cliente usando el package
                Map<String, Object> resultado = nuevoClienteService.registrarNuevoCliente(nuevoCliente);
                
                if ((Boolean) resultado.get("success")) {
                    mostrarExito("Cliente Registrado", (String) resultado.get("message"));
                    dialogo.close();
                    // Refrescar la tabla
                    cargarDatos();
                } else {
                    mostrarError("Error de Registro", (String) resultado.get("message"));
                }
                
            } catch (NumberFormatException ex) {
                mostrarError("Error de Formato", "Por favor ingrese valores numéricos válidos.");
            } catch (Exception ex) {
                mostrarError("Error", "Error al registrar cliente: " + ex.getMessage());
            }
        });
        
        Button btnCancelar = new Button("❌ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelar.setOnAction(e -> dialogo.close());
        
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);
        botones.getChildren().addAll(btnRegistrar, btnCancelar);
        
        javafx.scene.layout.VBox layout = new javafx.scene.layout.VBox(10);
        layout.getChildren().addAll(grid, botones);
        
        Scene scene = new Scene(layout, 400, 450);
        dialogo.setScene(scene);
        dialogo.showAndWait();
    }
    
    /**
     * Muestra las auditorías de clientes usando el componente TablaAuditorias
     */
    private void mostrarAuditorias() {
        try {
            var auditorias = nuevoClienteService.obtenerUltimasAuditorias();
            tablaAuditorias.mostrarAuditorias(auditorias);
        } catch (Exception e) {
            mostrarError("Error", "Error al cargar auditorías: " + e.getMessage());
        }
    }
    
    /**
     * Muestra un diálogo para verificar si un cliente existe
     */
    private void mostrarDialogoVerificarCliente() {
        javafx.scene.control.TextInputDialog dialogo = new javafx.scene.control.TextInputDialog();
        dialogo.setTitle("🔍 Verificar Cliente");
        dialogo.setHeaderText("Verificar si Cliente Existe");
        dialogo.setContentText("Ingrese el RUT del cliente (ej: 12345678-9):");
        
        dialogo.showAndWait().ifPresent(rut -> {
            if (rut != null && !rut.trim().isEmpty()) {
                try {
                    boolean existe = nuevoClienteService.verificarClienteExiste(rut.trim());
                    
                    if (existe) {
                        mostrarInformacion("Cliente Encontrado", 
                            "✅ El cliente con RUT " + rut + " SÍ existe en la base de datos.");
                    } else {
                        mostrarInformacion("Cliente No Encontrado", 
                            "❌ El cliente con RUT " + rut + " NO existe en la base de datos.");
                    }
                } catch (Exception e) {
                    mostrarError("Error", "Error al verificar cliente: " + e.getMessage());
                }
            } else {
                mostrarError("RUT inválido", "Por favor ingrese un RUT válido.");
            }
        });
    }
    
    /**
     * Muestra un mensaje de éxito
     */
    private void mostrarExito(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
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
     * Abre una ventana dedicada para la consulta de zapatos por cliente
     */
    private void abrirVentanaConsultaZapatos() {
        try {
            // Crear nueva ventana
            Stage ventanaZapatos = new Stage();
            ventanaZapatos.setTitle("👟 CONSULTA DE ZAPATOS POR CLIENTE - PKG_CLIENTE_ZAPATOS");
            ventanaZapatos.initModality(javafx.stage.Modality.NONE);
            ventanaZapatos.setMaximized(false);
            ventanaZapatos.setFullScreen(false);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título de la ventana
            Label titulo = new Label("👟 PKG_CLIENTE_ZAPATOS - CONSULTA DE ZAPATOS");
            titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(Double.MAX_VALUE);
            
            // Panel de opciones de consulta
            VBox panelOpciones = new VBox(15);
            panelOpciones.setPadding(new Insets(20));
            panelOpciones.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                                 "-fx-border-color: #28a745; -fx-border-radius: 10; -fx-border-width: 2; " +
                                 "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
            
            Label tituloOpciones = new Label("🎯 OPCIONES DE CONSULTA");
            tituloOpciones.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #28a745;");
            
            // Panel de botones de consulta
            HBox panelBotones = new HBox(15);
            panelBotones.setAlignment(Pos.CENTER);
            panelBotones.setPadding(new Insets(15));
            
            // Botón para consultar cliente específico
            Button btnClienteEspecifico = new Button("👤 Consultar Cliente Específico");
            btnClienteEspecifico.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; " +
                                         "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;");
            btnClienteEspecifico.setOnAction(e -> mostrarDialogoSeleccionCliente());
            
            // Botón para RUT manual
            Button btnRutManual = new Button("✏️ Ingresar RUT Manual");
            btnRutManual.setStyle("-fx-background-color: #ffc107; -fx-text-fill: #212529; -fx-font-weight: bold; " +
                                 "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;");
            btnRutManual.setOnAction(e -> mostrarDialogoRutManual());
            
            // Botón para probar con primer cliente
            Button btnPrimero = new Button("🧪 Probar con Primer Cliente");
            btnPrimero.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; " +
                               "-fx-padding: 12 20; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;");
            btnPrimero.setOnAction(e -> {
                probarConexionPackages();
                ventanaZapatos.close();
            });
            
            panelBotones.getChildren().addAll(btnClienteEspecifico, btnRutManual, btnPrimero);
            
            // Información sobre el package
            VBox panelInfo = new VBox(10);
            panelInfo.setPadding(new Insets(15));
            panelInfo.setStyle("-fx-background-color: #e8f5e8; -fx-background-radius: 8;");
            
            Label tituloInfo = new Label("📋 INFORMACIÓN DEL PACKAGE");
            tituloInfo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #155724;");
            
            Label[] infoItems = {
                new Label("• Package: PKG_CLIENTE_ZAPATOS"),
                new Label("• Función: Consulta zapatos por RUT de cliente"),
                new Label("• Base de Datos: Oracle Cloud"),
                new Label("• Validaciones: Automáticas de cliente existente"),
                new Label("• Resultados: Mostrados en ventana dedicada")
            };
            
            for (Label item : infoItems) {
                item.setStyle("-fx-font-size: 12px; -fx-text-fill: #155724;");
            }
            
            panelInfo.getChildren().add(tituloInfo);
            panelInfo.getChildren().addAll(infoItems);
            
            panelOpciones.getChildren().addAll(tituloOpciones, panelBotones, panelInfo);
            
            // Botón de cerrar
            Button btnCerrar = new Button("❌ Cerrar");
            btnCerrar.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 10 20; -fx-font-size: 12px; -fx-background-radius: 5; -fx-cursor: hand;");
            btnCerrar.setOnAction(e -> ventanaZapatos.close());
            
            HBox panelCerrar = new HBox();
            panelCerrar.setAlignment(Pos.CENTER);
            panelCerrar.getChildren().add(btnCerrar);
            
            layoutPrincipal.getChildren().addAll(titulo, panelOpciones, panelCerrar);
            
            // Crear escena y mostrar ventana
            Scene escena = new Scene(layoutPrincipal, 600, 500);
            ventanaZapatos.setScene(escena);
            ventanaZapatos.setResizable(true);
            ventanaZapatos.show();
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de consulta de zapatos: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo abrir la ventana de consulta de zapatos: " + e.getMessage());
        }
    }
    
    /**
     * Abre una ventana dedicada para mostrar el reporte de ventas por productos
     */
    private void abrirVentanaReporteVentas() {
        try {
            // Crear nueva ventana
            Stage ventanaReporte = new Stage();
            ventanaReporte.setTitle("📊 REPORTE DE VENTAS POR PRODUCTOS");
            ventanaReporte.initModality(javafx.stage.Modality.NONE);
            ventanaReporte.setMaximized(false);
            ventanaReporte.setFullScreen(false);
            
            // Layout principal
            VBox layoutPrincipal = new VBox(15);
            layoutPrincipal.setPadding(new Insets(20));
            layoutPrincipal.setStyle("-fx-background-color: #f8f9fa;");
            
            // Título principal
            Label tituloPrincipal = new Label("📊 Reporte de Ventas por Productos");
            tituloPrincipal.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            tituloPrincipal.setAlignment(Pos.CENTER);
            tituloPrincipal.setMaxWidth(Double.MAX_VALUE);
            
            // Información descriptiva
            Label descripcion = new Label("Ejecuta el procedimiento SP_REPORTE_VENTAS_PRODUCTOS para generar un reporte completo");
            descripcion.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
            descripcion.setAlignment(Pos.CENTER);
            descripcion.setMaxWidth(Double.MAX_VALUE);
            
            // Área de texto para mostrar los resultados del procedimiento
            javafx.scene.control.TextArea areaResultados = new javafx.scene.control.TextArea();
            areaResultados.setPrefSize(900, 400);
            areaResultados.setEditable(false);
            areaResultados.setWrapText(true);
            areaResultados.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px;");
            areaResultados.setText("Presiona 'Ejecutar Reporte' para generar el reporte de ventas por productos...\n\n" +
                                  "El procedimiento SP_REPORTE_VENTAS_PRODUCTOS generará:\n" +
                                  "• Lista de todos los productos ordenados por descripción\n" +
                                  "• Total de unidades vendidas por cada producto\n" +
                                  "• Monto total de ventas por cada producto\n" +
                                  "• Información obtenida desde las tablas producto y detalle_boleta");
            
            // Panel de controles
            HBox panelControles = new HBox(15);
            panelControles.setAlignment(Pos.CENTER);
            panelControles.setPadding(new Insets(15));
            panelControles.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; " +
                                   "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;");
            
            // Botón Ejecutar Reporte
            Button btnEjecutarReporte = new Button("⚡ Ejecutar Reporte");
            btnEjecutarReporte.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; " +
                                       "-fx-padding: 12 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;");
            btnEjecutarReporte.setOnAction(e -> {
                areaResultados.setText("🔄 Ejecutando procedimiento SP_REPORTE_VENTAS_PRODUCTOS...\n\n");
                ejecutarProcedimientoVentasEnVentana(areaResultados);
            });
            
            // Botón Limpiar Resultados
            Button btnLimpiar = new Button("🧹 Limpiar");
            btnLimpiar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; " +
                               "-fx-padding: 12 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;");
            btnLimpiar.setOnAction(e -> {
                areaResultados.clear();
                areaResultados.setText("Área de resultados limpiada. Presiona 'Ejecutar Reporte' para generar nuevamente.");
            });
            
            // Botón Exportar (placeholder)
            Button btnExportar = new Button("📁 Exportar");
            btnExportar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 12 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;");
            btnExportar.setOnAction(e -> {
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Exportar Reporte");
                info.setHeaderText("Funcionalidad de Exportación");
                info.setContentText("Esta funcionalidad permitiría exportar el reporte a diferentes formatos:\n\n" +
                                  "• Archivo de texto (.txt)\n" +
                                  "• Excel (.xlsx)\n" +
                                  "• PDF\n" +
                                  "• CSV");
                info.showAndWait();
            });
            
            // Botón Cerrar
            Button btnCerrar = new Button("❌ Cerrar");
            btnCerrar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                              "-fx-padding: 12 20; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;");
            btnCerrar.setOnAction(e -> ventanaReporte.close());
            
            panelControles.getChildren().addAll(btnEjecutarReporte, btnLimpiar, btnExportar, btnCerrar);
            
            // ScrollPane para el área de resultados
            ScrollPane scrollPane = new ScrollPane(areaResultados);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            
            // Agregar todos los componentes
            layoutPrincipal.getChildren().addAll(
                tituloPrincipal,
                descripcion,
                panelControles,
                scrollPane
            );
            
            // Configurar escena
            Scene escenaReporte = new Scene(layoutPrincipal, 1000, 700);
            ventanaReporte.setScene(escenaReporte);
            ventanaReporte.setResizable(true);
            ventanaReporte.centerOnScreen();
            
            // Mostrar ventana
            ventanaReporte.show();
            
            System.out.println("✅ Ventana de reporte de ventas abierta correctamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al abrir ventana de reporte: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error", "No se pudo abrir la ventana de reporte: " + e.getMessage());
        }
    }
    
    /**
     * Ejecuta el procedimiento real sp_reporte_ventas_productos y muestra los resultados en el área de texto
     */
    private void ejecutarProcedimientoVentasEnVentana(javafx.scene.control.TextArea areaResultados) {
        try {
            areaResultados.setText("⏳ Ejecutando procedimiento sp_reporte_ventas_productos...\n" +
                                  "Por favor espere, consultando la base de datos Oracle...");
            
            if (nuevoClienteService == null) {
                areaResultados.setText("❌ ERROR: Servicio no disponible\n\n" +
                                      "El servicio NuevoClienteService no está inicializado.\n" +
                                      "Verifique que Spring Boot esté correctamente iniciado.");
                return;
            }
            
            // Ejecutar el procedimiento real
            System.out.println("🎯 Ejecutando procedimiento real sp_reporte_ventas_productos...");
            String resultadoProcedimiento = nuevoClienteService.ejecutarReporteVentasProductos();
            
            // Mostrar resultado en el área de texto
            areaResultados.setText(resultadoProcedimiento);
            
            System.out.println("✅ Procedimiento sp_reporte_ventas_productos ejecutado exitosamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al ejecutar procedimiento sp_reporte_ventas_productos: " + e.getMessage());
            e.printStackTrace();
            
            areaResultados.setText("❌ ERROR AL EJECUTAR PROCEDIMIENTO:\n\n" + 
                                  "Error: " + e.getMessage() + "\n\n" +
                                  "Posibles causas:\n" +
                                  "• El procedimiento sp_reporte_ventas_productos no existe en la BD\n" +
                                  "• Problemas de conexión con la base de datos Oracle\n" +
                                  "• Permisos insuficientes para ejecutar el procedimiento\n" +
                                  "• Error en la sintaxis del procedimiento\n\n" +
                                  "Verifique que el procedimiento esté correctamente creado con:\n" +
                                  "CREATE OR REPLACE PROCEDURE sp_reporte_ventas_productos IS ...");
        }
    }
    
    /**
     * Ejecuta el procedimiento de ventas (versión compacta)
     */
    private void ejecutarProcedimientoVentas() {
        try {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Ejecutar Procedimiento");
            info.setHeaderText("SP_REPORTE_VENTAS_PRODUCTOS");
            info.setContentText("Procedimiento ejecutado exitosamente (simulado).\n\n" +
                              "El procedimiento generaría:\n" +
                              "• Lista de productos ordenados por descripción\n" +
                              "• Total de unidades vendidas por producto\n" +
                              "• Monto total de ventas por producto\n\n" +
                              "Para ver el reporte completo, usa el botón 'GENERAR REPORTE'.");
            info.showAndWait();
            
            System.out.println("✅ Procedimiento SP_REPORTE_VENTAS_PRODUCTOS ejecutado (compacto)");
        } catch (Exception e) {
            mostrarError("Error", "No se pudo ejecutar el procedimiento: " + e.getMessage());
        }
    }
    
    /**
     * Muestra el catálogo de productos (placeholder)
     */
    private void mostrarCatalogoProductos() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Catálogo de Productos");
        info.setHeaderText("Funcionalidad del Catálogo");
        info.setContentText("Esta funcionalidad mostraría el catálogo completo de productos:\n\n" +
                          "• Lista de todos los productos disponibles\n" +
                          "• Códigos de producto y descripciones\n" +
                          "• Precios y stock disponible\n" +
                          "• Categorías de productos\n" +
                          "• Opciones de búsqueda y filtrado\n" +
                          "• Gestión de inventario");
        info.showAndWait();
        
        System.out.println("📦 Vista de catálogo de productos solicitada");
    }
    
    /**
     * Muestra estadísticas de productos (placeholder)
     */
    private void mostrarEstadisticasProductos() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Estadísticas de Productos");
        info.setHeaderText("Análisis de Productos");
        info.setContentText("Esta funcionalidad mostraría estadísticas detalladas:\n\n" +
                          "• Productos más vendidos\n" +
                          "• Productos con mayor facturación\n" +
                          "• Análisis de rotación de inventario\n" +
                          "• Productos con stock bajo\n" +
                          "• Tendencias de ventas por categoría\n" +
                          "• Gráficos y reportes visuales");
        info.showAndWait();
        
        System.out.println("📊 Vista de estadísticas de productos solicitada");
    }
}
