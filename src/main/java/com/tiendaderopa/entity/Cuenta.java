package com.tiendaderopa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "cuenta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCuenta tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Naturaleza naturaleza;

    @Column(nullable = false)
    private Boolean activa = true;

    // ==============================
    // ENUMS
    // ==============================
    public enum TipoCuenta {
        ACTIVO, PASIVO, PATRIMONIO, INGRESO, COSTO_VENTA, GASTO
    }

    public enum Naturaleza {
        DEBITO, CREDITO
    }
}