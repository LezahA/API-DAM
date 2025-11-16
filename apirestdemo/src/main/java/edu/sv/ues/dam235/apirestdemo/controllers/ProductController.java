package edu.sv.ues.dam235.apirestdemo.controllers;

import edu.sv.ues.dam235.apirestdemo.dtos.ApiResponse;
import edu.sv.ues.dam235.apirestdemo.dtos.ProductsDTO;
import edu.sv.ues.dam235.apirestdemo.services.ProductServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/products")

public class ProductController {

    final private ProductServices productServices;

    private ProductController(ProductServices productServices) {
        this.productServices = productServices;
    }

    @GetMapping
    public ResponseEntity<List<ProductsDTO>> getAllItems() {
        try {
            List<ProductsDTO> items = productServices.getAllProducts();
            if (items.isEmpty()) {
                return ResponseEntity.status(204).build();
            } else {
                return ResponseEntity.ok(items);
            }
        } catch (Exception e) {
            log.error("{}", e);
        }
        return null;
    }

    // Obtener por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        try {
            ProductsDTO product = productServices.getProductById(id);
            if (product != null) {
                return ResponseEntity.ok(product);
            } else {
                return ResponseEntity.status(404).body(new ApiResponse("Producto no encontrado."));
            }
        } catch (Exception e) {
            log.error("Error al obtener producto: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ApiResponse("Error al obtener producto."));
        }
    }

    // Crear producto
    @PostMapping
    public ResponseEntity<ApiResponse> create(@RequestBody ProductsDTO product) {
        try {
            ProductsDTO saved = productServices.createProduct(product);
            return ResponseEntity.ok(new ApiResponse("Producto creado exitosamente."));
        } catch (Exception e) {
            log.error("Error al crear producto: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ApiResponse("Error al crear producto."));
        }
    }

    // Actualizar
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Integer id, @RequestBody ProductsDTO product) {
        try {
            ProductsDTO updated = productServices.updateProduct(id, product);
            if (updated != null) {
                return ResponseEntity.ok(new ApiResponse("Producto actualizado correctamente."));
            } else {
                return ResponseEntity.status(404).body(new ApiResponse("Producto no encontrado."));
            }
        } catch (Exception e) {
            log.error("Error al actualizar producto: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ApiResponse("Error al actualizar producto."));
        }
    }

    // Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Integer id) {
        try {
            boolean deleted = productServices.deleteProduct(id);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse("Producto eliminado correctamente."));
            } else {
                return ResponseEntity.status(404).body(new ApiResponse("Producto no encontrado."));
            }
        } catch (Exception e) {
            log.error("Error al eliminar producto: {}", e.getMessage());
            return ResponseEntity.status(500).body(new ApiResponse("Error al eliminar producto."));
        }
    }
}
