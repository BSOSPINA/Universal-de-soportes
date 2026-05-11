package com.sistema.sistema_ventas.controller;

import com.sistema.sistema_ventas.model.Producto;
import com.sistema.sistema_ventas.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoRepository repo;

    public ProductoController(ProductoRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Producto> listar() {
        return repo.findAll();
    }

    private String generarId() {
        String prefijo = "PRD";
        int maxNum = 0;
        for (Producto p : repo.findAll()) {
            String id = p.getIdProd();
            if (id != null && id.startsWith(prefijo)) {
                try {
                    int num = Integer.parseInt(id.substring(prefijo.length()));
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return prefijo + String.format("%03d", maxNum + 1);
    }

    @PostMapping
    public ResponseEntity<?> guardar(@RequestBody Producto p) {
        try {
            if (p.getIdProd() == null || p.getIdProd().isEmpty()) {
                p.setIdProd(generarId());
            }
            return ResponseEntity.ok(repo.save(p));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al guardar: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable String id, @RequestBody Producto p) {
        try {
            p.setIdProd(id);
            return ResponseEntity.ok(repo.save(p));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al actualizar: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        try {
            repo.deleteById(id);
            return ResponseEntity.ok("Eliminado");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al eliminar: " + e.getMessage());
        }
    }
}
