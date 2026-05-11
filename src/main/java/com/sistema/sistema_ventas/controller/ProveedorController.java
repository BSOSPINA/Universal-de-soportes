package com.sistema.sistema_ventas.controller;

import com.sistema.sistema_ventas.model.Proveedor;
import com.sistema.sistema_ventas.repository.ProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "*")
public class ProveedorController {

    private final ProveedorRepository repo;

    public ProveedorController(ProveedorRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Proveedor> listar() {
        return repo.findAll();
    }

    private String generarId() {
        String prefijo = "PROV";
        int maxNum = 0;
        for (Proveedor p : repo.findAll()) {
            String id = p.getIdProv();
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
    public ResponseEntity<?> guardar(@RequestBody Proveedor p) {
        try {
            if (p.getIdProv() == null || p.getIdProv().isEmpty()) {
                p.setIdProv(generarId());
            }
            return ResponseEntity.ok(repo.save(p));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al guardar: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable String id, @RequestBody Proveedor p) {
        try {
            p.setIdProv(id);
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
