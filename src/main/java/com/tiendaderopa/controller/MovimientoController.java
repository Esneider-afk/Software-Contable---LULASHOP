package com.tiendaderopa.controller;

import com.tiendaderopa.entity.Movimiento;
import com.tiendaderopa.entity.Cuenta;
import com.tiendaderopa.repository.MovimientoRepository;
import com.tiendaderopa.repository.CuentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movimientos")
@CrossOrigin(origins = "*")
public class MovimientoController {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    // ================================================
    // GET: movimientos de una acción por referencia
    // ================================================
    @GetMapping("/asiento/{ref}")
    public ResponseEntity<List<Movimiento>> porAsiento(
            @PathVariable("ref") String ref) {

        List<Movimiento> movs =
            movimientoRepository.findByAsientoRefOrderByIdAsc(ref);

        if (movs.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(movs);
    }

    // ================================================
    // DELETE: eliminar acción completa por referencia
    // ================================================
    @DeleteMapping("/asiento/{ref}")
    public ResponseEntity<Map<String, String>> eliminarAccion(
            @PathVariable("ref") String ref) {

        List<Movimiento> movs =
            movimientoRepository.findByAsientoRefOrderByIdAsc(ref);

        if (movs.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        movimientoRepository.deleteAll(movs);

        return ResponseEntity.ok(Map.of(
            "mensaje",    "Acción " + ref + " eliminada correctamente",
            "eliminados", String.valueOf(movs.size())
        ));
    }

    // ================================================
    // PUT: editar acción completa por referencia
    // ================================================
    public record EditarAccionRequest(
        String    concepto,
        LocalDate fecha,
        BigDecimal monto
    ) {}

    @PutMapping("/asiento/{ref}")
    public ResponseEntity<?> editarAccion(
            @PathVariable("ref") String ref,
            @RequestBody EditarAccionRequest req) {

        List<Movimiento> movs =
            movimientoRepository.findByAsientoRefOrderByIdAsc(ref);

        if (movs.isEmpty()) {
            return ResponseEntity.status(404).body(
                Map.of("mensaje", "No se encontró la acción con referencia: " + ref)
            );
        }

        for (Movimiento m : movs) {
            if (req.concepto() != null && !req.concepto().isBlank()) {
                m.setConcepto(req.concepto());
            }
            if (req.fecha() != null) {
                m.setFecha(req.fecha());
            }
            // Solo actualizar monto si viene un valor mayor a 0
            if (req.monto() != null && req.monto().compareTo(BigDecimal.ZERO) > 0) {
                if (m.getDebe().compareTo(BigDecimal.ZERO) > 0) {
                    m.setDebe(req.monto());
                } else if (m.getHaber().compareTo(BigDecimal.ZERO) > 0) {
                    m.setHaber(req.monto());
                }
            }
        }

        List<Movimiento> guardados = movimientoRepository.saveAll(movs);

        return ResponseEntity.ok(Map.of(
            "mensaje",      "Acción actualizada correctamente",
            "actualizados", String.valueOf(guardados.size()),
            "referencia",   ref
        ));
    }
}