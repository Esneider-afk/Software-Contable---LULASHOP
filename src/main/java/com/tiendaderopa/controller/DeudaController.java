package com.tiendaderopa.controller;

import com.tiendaderopa.entity.Deuda;
import com.tiendaderopa.repository.DeudaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/deudas")
@CrossOrigin(origins = "*")
public class DeudaController {

    @Autowired
    private DeudaRepository deudaRepository;

    // GET todas las deudas activas (no pagadas completamente)
    @GetMapping
    public List<Deuda> listar() {
        return deudaRepository.findByEstadoNotOrderByFechaVencimientoAsc("pagada");
    }

    // GET por tipo: "pagar" o "cobrar"
    @GetMapping("/tipo/{tipo}")
    public List<Deuda> porTipo(@PathVariable("tipo") String tipo) {
        return deudaRepository.findByTipoOrderByFechaVencimientoAsc(tipo);
    }

    // POST crear nueva deuda
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Deuda deuda) {
        try {
            if (deuda.getMontoPagado() == null)
                deuda.setMontoPagado(BigDecimal.ZERO);
            actualizarEstado(deuda);
            Deuda guardada = deudaRepository.save(deuda);
            return ResponseEntity.ok(Map.of(
                "mensaje", "Deuda registrada correctamente",
                "id", guardada.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // PUT editar deuda (incluyendo abonar)
    @PutMapping("/{id}")
    public ResponseEntity<?> editar(
            @PathVariable("id") Long id,
            @RequestBody Deuda datos) {
        Optional<Deuda> opt = deudaRepository.findById(id);
        if (opt.isEmpty())
            return ResponseEntity.notFound().build();

        Deuda deuda = opt.get();
        if (datos.getNombreTercero() != null) deuda.setNombreTercero(datos.getNombreTercero());
        if (datos.getConcepto()      != null) deuda.setConcepto(datos.getConcepto());
        if (datos.getMontoTotal()    != null) deuda.setMontoTotal(datos.getMontoTotal());
        if (datos.getMontoPagado()   != null) deuda.setMontoPagado(datos.getMontoPagado());
        if (datos.getFechaInicio()   != null) deuda.setFechaInicio(datos.getFechaInicio());
        if (datos.getFechaVencimiento() != null) deuda.setFechaVencimiento(datos.getFechaVencimiento());
        if (datos.getNotas()         != null) deuda.setNotas(datos.getNotas());

        actualizarEstado(deuda);
        deudaRepository.save(deuda);
        return ResponseEntity.ok(Map.of("mensaje", "Deuda actualizada correctamente"));
    }

    // DELETE eliminar deuda
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable("id") Long id) {
        if (!deudaRepository.existsById(id))
            return ResponseEntity.notFound().build();
        deudaRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("mensaje", "Deuda eliminada correctamente"));
    }

    // Calcula y asigna el estado automáticamente
    private void actualizarEstado(Deuda deuda) {
        BigDecimal total  = deuda.getMontoTotal()  != null ? deuda.getMontoTotal()  : BigDecimal.ZERO;
        BigDecimal pagado = deuda.getMontoPagado() != null ? deuda.getMontoPagado() : BigDecimal.ZERO;
        if (pagado.compareTo(BigDecimal.ZERO) == 0)
            deuda.setEstado("pendiente");
        else if (pagado.compareTo(total) >= 0)
            deuda.setEstado("pagada");
        else
            deuda.setEstado("parcial");
    }
}