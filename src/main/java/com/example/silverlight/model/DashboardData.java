package com.example.silverlight.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardData {
    private List<ComunaEstadoRecord> comunas;
    private ResumenGeneral resumenGeneral;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResumenGeneral {
        private Integer totalClientes;
        private Integer totalClientesA;
        private Integer totalClientesB;
        private Long totalSaldoGeneral;
        private Long totalCreditoGeneral;
        private Integer totalComunas;
        private Long promedioSaldoPorCliente;
        private Long promedioCreditoPorCliente;
        private Double porcentajeEstadoA;
        private Double porcentajeEstadoB;
        
        // Constructor a partir de lista de comunas
        public ResumenGeneral(List<ComunaEstadoRecord> comunas) {
            this.totalClientes = comunas.stream().mapToInt(ComunaEstadoRecord::getCantidadClientes).sum();
            this.totalClientesA = comunas.stream().mapToInt(ComunaEstadoRecord::getCantidadEstadoA).sum();
            this.totalClientesB = comunas.stream().mapToInt(ComunaEstadoRecord::getCantidadEstadoB).sum();
            this.totalSaldoGeneral = comunas.stream().mapToLong(ComunaEstadoRecord::getTotalSaldo).sum();
            this.totalCreditoGeneral = comunas.stream().mapToLong(ComunaEstadoRecord::getTotalCredito).sum();
            this.totalComunas = (int) comunas.stream().filter(c -> c.getCantidadClientes() > 0).count();
            
            if (totalClientes > 0) {
                this.promedioSaldoPorCliente = totalSaldoGeneral / totalClientes;
                this.promedioCreditoPorCliente = totalCreditoGeneral / totalClientes;
                this.porcentajeEstadoA = (totalClientesA * 100.0) / totalClientes;
                this.porcentajeEstadoB = (totalClientesB * 100.0) / totalClientes;
            } else {
                this.promedioSaldoPorCliente = 0L;
                this.promedioCreditoPorCliente = 0L;
                this.porcentajeEstadoA = 0.0;
                this.porcentajeEstadoB = 0.0;
            }
        }
    }
}