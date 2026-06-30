package com.tiendaderopa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "deuda")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Deuda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // "pagar" = cuenta por pagar (empresa debe), "cobrar" = cuenta por cobrar (le deben)
    @Column(nullable = false, length = 10)
    private String tipo;

    @Column(nullable = false, length = 255)
    private String nombreTercero; // proveedor o cliente

    @Column(nullable = false, length = 500)
    private String concepto;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montoTotal;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montoPagado = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    @Column
    private LocalDate fechaVencimiento;

    // "pendiente", "parcial", "pagada"
    @Column(nullable = false, length = 15)
    private String estado = "pendiente";

    @Column(length = 300)
    private String notas;
}