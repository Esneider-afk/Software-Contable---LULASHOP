package com.tiendaderopa.service;

import com.tiendaderopa.dto.VentaDiariaDTO;
import com.tiendaderopa.entity.Cuenta;
import com.tiendaderopa.entity.Movimiento;
import com.tiendaderopa.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    public Map<String, Object> reporteSemana() {
        LocalDate hoy          = LocalDate.now();
        LocalDate inicioSemana = hoy.with(DayOfWeek.MONDAY);
        LocalDate finSemana    = hoy.with(DayOfWeek.SUNDAY);
        return construirReporte(inicioSemana, finSemana, "Semana actual");
    }

    public Map<String, Object> reporteMes() {
        LocalDate hoy      = LocalDate.now();
        LocalDate inicioMes = hoy.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMes    = hoy.with(TemporalAdjusters.lastDayOfMonth());
        return construirReporte(inicioMes, finMes, "Mes actual (" + hoy.getMonth() + ")");
    }

    public Map<String, Object> comparacionMeses() {
        LocalDate hoy = LocalDate.now();

        LocalDate inicioMesActual = hoy.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMesActual    = hoy.with(TemporalAdjusters.lastDayOfMonth());

        LocalDate mesAnterior       = hoy.minusMonths(1);
        LocalDate inicioMesAnterior = mesAnterior.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMesAnterior    = mesAnterior.with(TemporalAdjusters.lastDayOfMonth());

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("mesActual",   construirReporte(inicioMesActual,   finMesActual,   "Mes actual"));
        resultado.put("mesAnterior", construirReporte(inicioMesAnterior, finMesAnterior, "Mes anterior"));

        BigDecimal ventasActual   = (BigDecimal) ((Map<?,?>) resultado.get("mesActual")).get("totalVentas");
        BigDecimal ventasAnterior = (BigDecimal) ((Map<?,?>) resultado.get("mesAnterior")).get("totalVentas");

        if (ventasAnterior.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal variacion = ventasActual.subtract(ventasAnterior)
                .multiply(new BigDecimal("100"))
                .divide(ventasAnterior, 2, java.math.RoundingMode.HALF_UP);
            resultado.put("variacionVentas", variacion);
        } else {
            resultado.put("variacionVentas", BigDecimal.ZERO);
        }

        return resultado;
    }

    public Map<String, Object> dashboard() {
        LocalDate hoy      = LocalDate.now();
        LocalDate inicioMes = hoy.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMes    = hoy.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate inicioSemana = hoy.with(DayOfWeek.MONDAY);

        Map<String, Object> data = new HashMap<>();
        data.put("totalVentasMes", movimientoRepository.totalVentas(inicioMes, finMes));
        data.put("totalGastosMes", movimientoRepository.totalGastos(inicioMes, finMes));
        data.put("totalActivos",   movimientoRepository.totalActivos());
        data.put("totalPasivos",   movimientoRepository.totalPasivos());

        BigDecimal ventas = (BigDecimal) data.get("totalVentasMes");
        BigDecimal gastos = (BigDecimal) data.get("totalGastosMes");
        data.put("utilidadMes", ventas.subtract(gastos));

        // ✅ Ahora devuelve List<VentaDiariaDTO> — se serializa correctamente
        List<VentaDiariaDTO> ventasDiarias =
            movimientoRepository.ventasPorDia(inicioSemana, hoy);
        data.put("ventasDiarias", ventasDiarias);

        return data;
    }

    public List<Movimiento> libroDiario(LocalDate inicio, LocalDate fin) {
        return movimientoRepository.findByFechaBetweenOrderByFechaDesc(inicio, fin);
    }

    private Map<String, Object> construirReporte(LocalDate inicio, LocalDate fin, String periodo) {
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("periodo",     periodo);
        reporte.put("fechaInicio", inicio.toString());
        reporte.put("fechaFin",    fin.toString());
        reporte.put("totalVentas", movimientoRepository.totalVentas(inicio, fin));
        reporte.put("totalGastos", movimientoRepository.totalGastos(inicio, fin));

        BigDecimal ventas = movimientoRepository.totalVentas(inicio, fin);
        BigDecimal gastos = movimientoRepository.totalGastos(inicio, fin);
        reporte.put("utilidad", ventas.subtract(gastos));

        // ✅ También usa DTO
        List<VentaDiariaDTO> ventasDiarias = movimientoRepository.ventasPorDia(inicio, fin);
        reporte.put("ventasDiarias", ventasDiarias);

        return reporte;
    }
}