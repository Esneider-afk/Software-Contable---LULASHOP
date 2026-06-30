package com.tiendaderopa.repository;

import com.tiendaderopa.dto.VentaDiariaDTO;
import com.tiendaderopa.entity.Movimiento;
import com.tiendaderopa.entity.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByFechaBetweenOrderByFechaDesc(LocalDate inicio, LocalDate fin);

    List<Movimiento> findByCuentaOrderByFechaDesc(Cuenta cuenta);

    // ✅ NUEVO: buscar por referencia de asiento directamente en BD
    List<Movimiento> findByAsientoRefOrderByIdAsc(String asientoRef);

    @Query("""
        SELECT COALESCE(SUM(m.debe), 0)
        FROM Movimiento m
        WHERE m.cuenta.tipo = :tipo
        AND m.fecha BETWEEN :inicio AND :fin
    """)
    BigDecimal sumDebeByTipoAndFecha(
        @Param("tipo") Cuenta.TipoCuenta tipo,
        @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin
    );

    @Query("""
        SELECT COALESCE(SUM(m.haber), 0)
        FROM Movimiento m
        WHERE m.cuenta.tipo = :tipo
        AND m.fecha BETWEEN :inicio AND :fin
    """)
    BigDecimal sumHaberByTipoAndFecha(
        @Param("tipo") Cuenta.TipoCuenta tipo,
        @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin
    );

    @Query("""
        SELECT COALESCE(SUM(m.haber), 0)
        FROM Movimiento m
        WHERE m.cuenta.tipo = 'INGRESO'
        AND m.fecha BETWEEN :inicio AND :fin
    """)
    BigDecimal totalVentas(
        @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin
    );

    @Query("""
        SELECT COALESCE(SUM(m.debe), 0)
        FROM Movimiento m
        WHERE m.cuenta.tipo = 'GASTO'
        AND m.fecha BETWEEN :inicio AND :fin
    """)
    BigDecimal totalGastos(
        @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin
    );

    @Query("""
        SELECT COALESCE(SUM(m.debe) - SUM(m.haber), 0)
        FROM Movimiento m
        WHERE m.cuenta.tipo = 'ACTIVO'
    """)
    BigDecimal totalActivos();

    @Query("""
        SELECT COALESCE(SUM(m.haber) - SUM(m.debe), 0)
        FROM Movimiento m
        WHERE m.cuenta.tipo = 'PASIVO'
    """)
    BigDecimal totalPasivos();

    @Query("""
        SELECT new com.tiendaderopa.dto.VentaDiariaDTO(
            CAST(m.fecha AS string),
            COALESCE(SUM(m.haber), 0)
        )
        FROM Movimiento m
        WHERE m.cuenta.tipo = 'INGRESO'
        AND m.fecha BETWEEN :inicio AND :fin
        GROUP BY m.fecha
        ORDER BY m.fecha
    """)
    List<VentaDiariaDTO> ventasPorDia(
        @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin
    );
    
 // ================================================
 // BALANCE GENERAL
 // ================================================

 // Activos por cuenta (para desglose)
 @Query("""
     SELECT m.cuenta.codigo, m.cuenta.nombre,
            COALESCE(SUM(m.debe) - SUM(m.haber), 0)
     FROM Movimiento m
     WHERE m.cuenta.tipo = 'ACTIVO'
     GROUP BY m.cuenta.codigo, m.cuenta.nombre
     ORDER BY m.cuenta.codigo
 """)
 List<Object[]> activosPorCuenta();

 // Pasivos por cuenta (para desglose)
 @Query("""
     SELECT m.cuenta.codigo, m.cuenta.nombre,
            COALESCE(SUM(m.haber) - SUM(m.debe), 0)
     FROM Movimiento m
     WHERE m.cuenta.tipo = 'PASIVO'
     GROUP BY m.cuenta.codigo, m.cuenta.nombre
     ORDER BY m.cuenta.codigo
 """)
 List<Object[]> pasivosPorCuenta();

 // Patrimonio por cuenta
 @Query("""
     SELECT m.cuenta.codigo, m.cuenta.nombre,
            COALESCE(SUM(m.haber) - SUM(m.debe), 0)
     FROM Movimiento m
     WHERE m.cuenta.tipo = 'PATRIMONIO'
     GROUP BY m.cuenta.codigo, m.cuenta.nombre
     ORDER BY m.cuenta.codigo
 """)
 List<Object[]> patrimonioPorCuenta();

 // Total patrimonio
 @Query("""
     SELECT COALESCE(SUM(m.haber) - SUM(m.debe), 0)
     FROM Movimiento m
     WHERE m.cuenta.tipo = 'PATRIMONIO'
 """)
 BigDecimal totalPatrimonio();

 // ================================================
 // ESTADO DE RESULTADOS
 // ================================================

 // Ingresos por cuenta en período
 @Query("""
     SELECT m.cuenta.codigo, m.cuenta.nombre,
            COALESCE(SUM(m.haber), 0)
     FROM Movimiento m
     WHERE m.cuenta.tipo = 'INGRESO'
     AND m.fecha BETWEEN :inicio AND :fin
     GROUP BY m.cuenta.codigo, m.cuenta.nombre
     ORDER BY m.cuenta.codigo
 """)
 List<Object[]> ingresosPorCuenta(
     @Param("inicio") LocalDate inicio,
     @Param("fin") LocalDate fin
 );

 // Gastos por cuenta en período
 @Query("""
     SELECT m.cuenta.codigo, m.cuenta.nombre,
            COALESCE(SUM(m.debe), 0)
     FROM Movimiento m
     WHERE m.cuenta.tipo = 'GASTO'
     AND m.fecha BETWEEN :inicio AND :fin
     GROUP BY m.cuenta.codigo, m.cuenta.nombre
     ORDER BY m.cuenta.codigo
 """)
 List<Object[]> gastosPorCuenta(
     @Param("inicio") LocalDate inicio,
     @Param("fin") LocalDate fin
 );

 // ================================================
 // LIBRO MAYOR
 // ================================================
 @Query("""
     SELECT m.cuenta.codigo, m.cuenta.nombre, m.cuenta.tipo,
            COALESCE(SUM(m.debe), 0), COALESCE(SUM(m.haber), 0)
     FROM Movimiento m
     WHERE m.fecha BETWEEN :inicio AND :fin
     GROUP BY m.cuenta.codigo, m.cuenta.nombre, m.cuenta.tipo
     ORDER BY m.cuenta.codigo
 """)
 List<Object[]> libroMayor(
     @Param("inicio") LocalDate inicio,
     @Param("fin") LocalDate fin
 );
    
}