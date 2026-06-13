package com.tiendaderopa.controller;

import com.tiendaderopa.entity.Movimiento;
import com.tiendaderopa.service.AsientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AsientoController {

    @Autowired
    private AsientoService asientoService;

    // DTO interno para recibir datos del frontend
    public record AccionRequest(
        String tipo,          // venta-mujer, venta-ninos, compra-mujer, compra-ninos, pago-proveedor, gasto
        BigDecimal monto,
        BigDecimal costo,     // solo para ventas (costo de la mercancía)
        String tipoVenta,     // contado o credito
        String codigoGasto,   // para gastos específicos
        LocalDate fecha,
        String concepto
    ) {}

    @PostMapping("/accion")
    public ResponseEntity<?> registrarAccion(@RequestBody AccionRequest req) {
        try {
            List<Movimiento> asientos;
            LocalDate fecha = req.fecha() != null ? req.fecha() : LocalDate.now();

            switch (req.tipo()) {
                case "venta-mujer" -> {
                    if ("credito".equalsIgnoreCase(req.tipoVenta())) {
                        asientos = asientoService.registrarVentaCredito(
                            req.monto(), "mujer", fecha, req.concepto());
                    } else {
                        asientos = asientoService.registrarVentaContadoMujer(
                            req.monto(), req.costo(), fecha, req.concepto());
                    }
                }
                case "venta-ninos" -> {
                    if ("credito".equalsIgnoreCase(req.tipoVenta())) {
                        asientos = asientoService.registrarVentaCredito(
                            req.monto(), "ninos", fecha, req.concepto());
                    } else {
                        asientos = asientoService.registrarVentaContadoNinos(
                            req.monto(), req.costo(), fecha, req.concepto());
                    }
                }
                case "compra-mujer" ->
                    asientos = asientoService.registrarCompra(
                        req.monto(), "mujer", fecha, req.concepto());
                case "compra-ninos" ->
                    asientos = asientoService.registrarCompra(
                        req.monto(), "ninos", fecha, req.concepto());
                case "pago-proveedor" ->
                    asientos = asientoService.registrarPagoProveedor(
                        req.monto(), fecha, req.concepto());
                case "gasto" -> {
                    String cod = req.codigoGasto() != null ? req.codigoGasto() : "519005";
                    asientos = asientoService.registrarGasto(
                        req.monto(), cod, fecha, req.concepto());
                }
                default -> {
                    return ResponseEntity.badRequest()
                        .body(Map.of("error", "Tipo de acción no reconocido: " + req.tipo()));
                }
            }

            return ResponseEntity.ok(Map.of(
                "mensaje", "Asientos registrados correctamente",
                "asientos", asientos.size(),
                "referencia", asientos.get(0).getAsientoRef()
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", e.getMessage()));
        }
    }
}