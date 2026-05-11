package com.sistema.sistema_ventas.controller;

import com.sistema.sistema_ventas.model.Pedido;
import com.sistema.sistema_ventas.model.ProductoPedido;
import com.sistema.sistema_ventas.repository.PedidoRepository;
import com.sistema.sistema_ventas.repository.ProductoPedidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    private final PedidoRepository pedidoRepo;
    private final ProductoPedidoRepository itemRepo;

    public PedidoController(PedidoRepository pedidoRepo, ProductoPedidoRepository itemRepo) {
        this.pedidoRepo = pedidoRepo;
        this.itemRepo = itemRepo;
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepo.findAll();
    }

    @GetMapping("/{id}/items")
    public List<ProductoPedido> listarItems(@PathVariable String id) {
        return itemRepo.findByIdPedido(id);
    }

    private String generarId() {
        String prefijo = "PED";
        int maxNum = 0;
        for (Pedido p : pedidoRepo.findAll()) {
            String id = p.getIdPedido();
            if (id != null && id.startsWith(prefijo)) {
                try {
                    int num = Integer.parseInt(id.substring(prefijo.length()));
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return prefijo + String.format("%03d", maxNum + 1);
    }

    // Endpoint principal: guarda pedido + items en una transacción
    @PostMapping("/completo")
    @Transactional
    public ResponseEntity<?> guardarCompleto(@RequestBody Map<String, Object> body) {
        try {
            // Construir Pedido
            Pedido pedido = new Pedido();
            String idPedido = generarId();
            pedido.setIdPedido(idPedido);
            pedido.setIdPersona((String) body.get("idPersona"));
            pedido.setNumeroPedido((String) body.get("numeroPedido"));
            pedido.setEstadoPedido(body.getOrDefault("estadoPedido", "pendiente").toString());

            String fecha = (String) body.get("fechaPedido");
            if (fecha != null && !fecha.isEmpty()) {
                pedido.setFechaPedido(java.sql.Date.valueOf(fecha));
            }

            pedidoRepo.save(pedido);

            // Guardar items
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
            if (items != null) {
                for (Map<String, Object> item : items) {
                    ProductoPedido pp = new ProductoPedido();
                    pp.setIdPedido(idPedido);
                    pp.setIdProd((String) item.get("idProd"));
                    pp.setCantidad(((Number) item.get("cantidad")).intValue());
                    pp.setPrecioUnitario(((Number) item.get("precioUnitario")).intValue());
                    itemRepo.save(pp);
                }
            }

            return ResponseEntity.ok(pedido);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al guardar pedido: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable String id, @RequestBody Pedido p) {
        try {
            p.setIdPedido(id);
            return ResponseEntity.ok(pedidoRepo.save(p));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al actualizar: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        try {
            List<ProductoPedido> items = itemRepo.findByIdPedido(id);
            itemRepo.deleteAll(items);
            pedidoRepo.deleteById(id);
            return ResponseEntity.ok("Eliminado");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al eliminar: " + e.getMessage());
        }
    }
}
