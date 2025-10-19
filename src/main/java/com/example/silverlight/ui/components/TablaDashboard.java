package com.example.silverlight.ui.components;

import com.example.silverlight.model.ComunaEstadoRecord;
import com.example.silverlight.service.DashboardService;

import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Componente reutilizable para mostrar la tabla del dashboard con estadísticas por comuna
 */
public class TablaDashboard extends TableView<ComunaEstadoRecord> {
    
    private DashboardService dashboardService;
    
    public TablaDashboard() {
        super();
        inicializarTabla();
    }
    
    public TablaDashboard(DashboardService dashboardService) {
        super();
        this.dashboardService = dashboardService;
        inicializarTabla();
    }
    
    /**
     * Inicializa la configuración de la tabla
     */
    private void inicializarTabla() {
        this.setPrefHeight(400);
        configurarColumnas();
    }
    
    /**
     * Configura las columnas de la tabla del dashboard
     */
    private void configurarColumnas() {
        // Columna Comuna
        TableColumn<ComunaEstadoRecord, String> colComuna = new TableColumn<>("🏘️ Comuna");
        colComuna.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getNombreComuna()));
        colComuna.setPrefWidth(150);
        
        // Columna Total Clientes
        TableColumn<ComunaEstadoRecord, String> colTotal = new TableColumn<>("👥 Total");
        colTotal.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getCantidadClientes().toString()));
        colTotal.setPrefWidth(80);
        colTotal.setStyle("-fx-alignment: CENTER;");
        
        // Columna Estado A
        TableColumn<ComunaEstadoRecord, String> colEstadoA = new TableColumn<>("✅ Estado A");
        colEstadoA.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getCantidadEstadoA() + " (" + 
                String.format("%.1f%%", data.getValue().getPorcentajeEstadoA()) + ")"));
        colEstadoA.setPrefWidth(120);
        colEstadoA.setStyle("-fx-alignment: CENTER;");
        
        // Columna Estado B
        TableColumn<ComunaEstadoRecord, String> colEstadoB = new TableColumn<>("⚠️ Estado B");
        colEstadoB.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getCantidadEstadoB() + " (" + 
                String.format("%.1f%%", data.getValue().getPorcentajeEstadoB()) + ")"));
        colEstadoB.setPrefWidth(120);
        colEstadoB.setStyle("-fx-alignment: CENTER;");
        
        // Columna Total Saldo
        TableColumn<ComunaEstadoRecord, String> colSaldo = new TableColumn<>("💰 Total Saldo");
        colSaldo.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                "$" + String.format("%,d", data.getValue().getTotalSaldo())));
        colSaldo.setPrefWidth(120);
        colSaldo.setStyle("-fx-alignment: CENTER;");
        
        // Columna Total Crédito
        TableColumn<ComunaEstadoRecord, String> colCredito = new TableColumn<>("💳 Total Crédito");
        colCredito.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                "$" + String.format("%,d", data.getValue().getTotalCredito())));
        colCredito.setPrefWidth(120);
        colCredito.setStyle("-fx-alignment: CENTER;");
        
        this.getColumns().addAll(colComuna, colTotal, colEstadoA, colEstadoB, colSaldo, colCredito);
    }
    
    /**
     * Carga los datos del dashboard
     */
    public void cargarDatos() {
        if (dashboardService == null) {
            System.err.println("DashboardService no está disponible");
            return;
        }
        
        try {
            com.example.silverlight.model.DashboardData dashboardData = 
                dashboardService.obtenerDatosDashboard();
            this.setItems(FXCollections.observableArrayList(dashboardData.getComunas()));
        } catch (Exception e) {
            System.err.println("Error al cargar datos del dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Establece el servicio de dashboard
     */
    public void setDashboardService(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }
    
    /**
     * Actualiza los datos de la tabla
     */
    public void actualizar() {
        cargarDatos();
    }
}