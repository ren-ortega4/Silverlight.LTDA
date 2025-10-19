# 📦 Guía de Invocación de Packages de Oracle

Esta guía explica cómo invocar packages de Oracle (como `PKG_CLIENTE_ZAPATOS`) en tu aplicación Spring Boot.

## 🛠️ Configuración

### 1. Dependencias necesarias (ya configuradas en pom.xml)
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

### 2. Configuración de base de datos (application.properties)
```properties
spring.datasource.url=jdbc:oracle:thin:@n8yspohqld8ktttj_high?TNS_ADMIN=C:/wallet
spring.datasource.username=Proyecto
spring.datasource.password=Ortega03111.
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
```

## 🔧 Formas de Invocar el Package

### Método 1: Usando PackageService (Recomendado)

```java
@Autowired
private PackageService packageService;

// Invocación específica del procedimiento mostrar_zapatos_cliente
Map<String, Object> resultado = packageService.invocarMostrarZapatosCliente("12345678-9");

// Invocación genérica de cualquier procedimiento
Map<String, Object> parametros = Map.of("p_rut", "12345678-9");
Map<String, Object> resultado = packageService.invocarProcedimientoCliente("mostrar_zapatos_cliente", parametros);
```

### Método 2: Usando ClienteService

```java
@Autowired
private ClienteService clienteService;

// El ClienteService ya incluye métodos para invocar packages
Map<String, Object> resultado = clienteService.mostrarZapatosCliente("12345678-9");
```

### Método 3: API REST (opcional)

Puedes invocar el package a través de endpoints REST:

```bash
# GET - Mostrar zapatos de un cliente específico
curl "http://localhost:8080/api/packages/zapatos-cliente/12345678-9"

# POST - Invocar cualquier procedimiento
curl -X POST "http://localhost:8080/api/packages/invoke-procedure" \
  -H "Content-Type: application/json" \
  -d '{
    "procedureName": "mostrar_zapatos_cliente",
    "parameters": {
      "p_rut": "12345678-9"
    }
  }'
```

## 📋 Estructura del Package

Asumiendo que tu package Oracle tiene esta estructura:

```sql
CREATE OR REPLACE PACKAGE PKG_CLIENTE_ZAPATOS AS
    PROCEDURE mostrar_zapatos_cliente(p_rut IN VARCHAR2);
    -- Otros procedimientos y funciones...
END PKG_CLIENTE_ZAPATOS;
```

## 🧪 Pruebas Automáticas

La clase `PackageTestRunner` se ejecuta automáticamente al iniciar la aplicación y prueba:

1. ✅ Conexión básica a la base de datos
2. ✅ Invocación del package PKG_CLIENTE_ZAPATOS
3. ✅ Diferentes métodos de invocación

### Ver resultados de pruebas
Al iniciar la aplicación, verás en la consola:

```
============================================================
🧪 INICIANDO PRUEBAS DE PACKAGES DE ORACLE
============================================================

📋 Probando conexión básica a la base de datos...
✅ Conexión exitosa - Clientes encontrados: X

🔧 Probando invocación de package PKG_CLIENTE_ZAPATOS...
📞 Método 1: Invocación directa del package
✅ Resultado método 1: {resultado...}

============================================================
🏁 PRUEBAS COMPLETADAS
============================================================
```

## 🚀 Ejecutar la Aplicación

### Opción 1: Usando el script batch
```cmd
ejecutar_javafx.bat
```

### Opción 2: Usando Maven
```cmd
mvn clean compile
mvn javafx:run
```

### Opción 3: Usando Spring Boot directamente
```cmd
mvn spring-boot:run
```

## 🔍 Debugging

### Si hay errores de conexión:
1. Verifica que el wallet esté en `C:/wallet`
2. Confirma las credenciales en `application.properties`
3. Revisa los logs de Spring Boot

### Si hay errores en el package:
1. Verifica que el package `PKG_CLIENTE_ZAPATOS` existe en tu schema
2. Confirma que el procedimiento `mostrar_zapatos_cliente` existe
3. Revisa los parámetros del procedimiento

### Logs útiles:
```java
# Habilitar logs SQL en application.properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.org.springframework.jdbc=DEBUG
```

## 📚 Ejemplos de Código

### Ejemplo completo en un controlador:

```java
@RestController
public class EjemploController {
    
    @Autowired
    private PackageService packageService;
    
    @GetMapping("/ejemplo/{rut}")
    public ResponseEntity<?> ejemplo(@PathVariable String rut) {
        try {
            Map<String, Object> resultado = packageService.invocarMostrarZapatosCliente(rut);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Error: " + e.getMessage());
        }
    }
}
```

### Ejemplo en la interfaz JavaFX:

```java
// En tu clase JavaFX
private void onBotonPresionado() {
    String rutCliente = textFieldRut.getText();
    
    try {
        Map<String, Object> resultado = clienteService.mostrarZapatosCliente(rutCliente);
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resultado del Package");
        alert.setContentText("Package ejecutado: " + resultado.toString());
        alert.showAndWait();
        
    } catch (Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText("Error al invocar package: " + e.getMessage());
        alert.showAndWait();
    }
}
```

## ⚡ Tips y Mejores Prácticas

1. **Manejo de Errores**: Siempre envuelve las llamadas a packages en try-catch
2. **Logs**: Usa el logger para debug en lugar de System.out.println en producción
3. **Parámetros**: Valida los parámetros antes de pasarlos al package
4. **Transacciones**: Los packages pueden requerir manejo de transacciones
5. **Performance**: Para operaciones pesadas, considera usar @Async

## 🆘 Solución de Problemas Comunes

| Error | Solución |
|-------|----------|
| `Package PKG_CLIENTE_ZAPATOS not found` | Verifica que el package existe en tu schema |
| `Connection refused` | Revisa la configuración del wallet y credenciales |
| `Method not found` | Confirma el nombre exacto del procedimiento |
| `Invalid parameter` | Verifica tipos y nombres de parámetros |

---

¡Ya tienes todo configurado para invocar tu package de Oracle! 🎉