package com.example.silverlight.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.silverlight.model.Cliente;
import com.example.silverlight.repository.ClienteRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private PackageService packageService;

    public List<Cliente> obtenerClientes(){
        return clienteRepository.findAll();
    } 

    public Cliente buscarPorRut(String rutCliente){
        return clienteRepository.findById(rutCliente).orElse(null);
    }
    
    /**
     * Invoca el package PKG_CLIENTE_ZAPATOS para mostrar zapatos del cliente
     * @param rutCliente RUT del cliente
     * @return Resultado del package
     */
    public Map<String, Object> mostrarZapatosCliente(String rutCliente) {
        return packageService.invocarMostrarZapatosCliente(rutCliente);
    }
    
    /**
     * Obtiene los zapatos de un cliente usando el package
     * @param rutCliente RUT del cliente
     * @return Lista de zapatos del cliente
     */
    public List<Map<String, Object>> obtenerZapatosCliente(String rutCliente) {
        return packageService.obtenerZapatosCliente(rutCliente);
    }
}
