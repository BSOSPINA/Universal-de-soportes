package com.sistema.sistema_ventas.controller;

import com.sistema.sistema_ventas.model.FacturaVenta;
import com.sistema.sistema_ventas.repository.FacturaVentaRepository;
import com.sistema.sistema_ventas.service.FacturaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/factura_auto")
@CrossOrigin(origins = "*")
public class FacturaAutoController {

    private final FacturaService facturaService;
    private final FacturaVentaRepository repo;

    public FacturaAutoController(FacturaService facturaService, FacturaVentaRepository repo) {
        this.facturaService = facturaService;
        this.repo = repo;
    }

    private String generarId() {
        String prefijo = "FAC";
        int maxNum = 0;
        for (FacturaVenta f : repo.findAll()) {
            String id = f.getIdFactura();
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
    public ResponseEntity<?> generarFactura(@RequestParam String idPedido,
                                            @RequestParam String idMetodo,
                                            @RequestParam String idEmpleado) {
        try {
            String idFactura = generarId();
            FacturaVenta f = facturaService.generarFactura(idFactura, idPedido, idMetodo, idEmpleado);
            return ResponseEntity.ok(f);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    // Actualizar solo el estado
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable String id, @RequestParam String estado) {
        try {
            FacturaVenta f = repo.findById(id).orElseThrow(() -> new RuntimeException("Factura no encontrada"));
            f.setEstadoFactura(estado);
            return ResponseEntity.ok(repo.save(f));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
}
