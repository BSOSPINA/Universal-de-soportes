package com.sistema.sistema_ventas.controller;

import com.sistema.sistema_ventas.model.Persona;
import com.sistema.sistema_ventas.repository.PersonaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
@CrossOrigin(origins = "*")
public class PersonaController {

    private final PersonaRepository repo;

    public PersonaController(PersonaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Persona> listar() {
        return repo.findAll();
    }

    private String generarId(String idRol) {
        String prefijo;
        switch (idRol != null ? idRol : "") {
            case "ROL001": prefijo = "CLI"; break;
            case "ROL002": prefijo = "EMP"; break;
            case "ROL003": prefijo = "PROV"; break;
            default:       prefijo = "PER"; break;
        }
        // Buscar el mayor número existente con ese prefijo
        List<Persona> todas = repo.findAll();
        int maxNum = 0;
        for (Persona p : todas) {
            String id = p.getIdPersona();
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
    public ResponseEntity<?> guardar(@RequestBody Persona p) {
        try {
            if (p.getIdPersona() == null || p.getIdPersona().isEmpty()) {
                p.setIdPersona(generarId(p.getIdRol()));
            }
            return ResponseEntity.ok(repo.save(p));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al guardar: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable String id, @RequestBody Persona p) {
        try {
            p.setIdPersona(id);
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
