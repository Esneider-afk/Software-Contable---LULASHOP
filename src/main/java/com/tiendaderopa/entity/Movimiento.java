package com.tiendaderopa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "movimiento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 255)
    private String concepto;

    @Column(precision = 15, scale = 2)
    private BigDecimal debe = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal haber = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private Cuenta cuenta;

    @Column(name = "asiento_ref", length = 20)
    private String asientoRef;

    // CAMBIO 2: nuevo campo método de pago
    @Column(name = "metodo_pago", length = 30)
    private String metodoPago;

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}