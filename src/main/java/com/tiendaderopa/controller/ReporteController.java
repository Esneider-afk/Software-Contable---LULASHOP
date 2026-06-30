package com.tiendaderopa.controller;

import com.tiendaderopa.entity.Movimiento;
import com.tiendaderopa.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(reporteService.dashboard());
    }

    @GetMapping("/semana")
    public ResponseEntity<Map<String, Object>> semana() {
        return ResponseEntity.ok(reporteService.reporteSemana());
    }

    @GetMapping("/mes")
    public ResponseEntity<Map<String, Object>> mes() {
        return ResponseEntity.ok(reporteService.reporteMes());
    }

    @GetMapping("/comparacion")
    public ResponseEntity<Map<String, Object>> comparacion() {
        return ResponseEntity.ok(reporteService.comparacionMeses());
    }

    @GetMapping("/libro-diario")
    public ResponseEntity<List<Movimiento>> libroDiario(
            @RequestParam(name = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam(name = "fin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin
    ) {

        if (inicio == null) {
            inicio = LocalDate.now().withDayOfMonth(1);
        }

        if (fin == null) {
            fin = LocalDate.now();
        }

        return ResponseEntity.ok(
                reporteService.libroDiario(inicio, fin)
        );
    }
    
    @GetMapping("/balance-general")
    public ResponseEntity<Map<String, Object>> balanceGeneral() {
        return ResponseEntity.ok(reporteService.balanceGeneral());
    }

    @GetMapping("/estado-resultados")
    public ResponseEntity<Map<String, Object>> estadoResultados(
            @RequestParam(name = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        if (inicio == null) inicio = LocalDate.now().withDayOfMonth(1);
        if (fin    == null) fin    = LocalDate.now();
        return ResponseEntity.ok(reporteService.estadoResultados(inicio, fin));
    }

    @GetMapping("/libro-mayor")
    public ResponseEntity<Map<String, Object>> libroMayor(
            @RequestParam(name = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        if (inicio == null) inicio = LocalDate.now().withDayOfMonth(1);
        if (fin    == null) fin    = LocalDate.now();
        return ResponseEntity.ok(reporteService.libroMayor(inicio, fin));
    }
    
}