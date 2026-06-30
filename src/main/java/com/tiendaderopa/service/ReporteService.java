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
    
 // ================================================
 // BALANCE GENERAL
 // ================================================
 public Map<String, Object> balanceGeneral() {
     List<Object[]> activos    = movimientoRepository.activosPorCuenta();
     List<Object[]> pasivos    = movimientoRepository.pasivosPorCuenta();
     List<Object[]> patrimonio = movimientoRepository.patrimonioPorCuenta();

     BigDecimal totalActivos    = movimientoRepository.totalActivos();
     BigDecimal totalPasivos    = movimientoRepository.totalPasivos();
     BigDecimal totalPatrimonio = movimientoRepository.totalPatrimonio();

     // Utilidad del período suma al patrimonio
     LocalDate hoy       = LocalDate.now();
     LocalDate inicioAnio = hoy.withDayOfYear(1);
     BigDecimal ventas   = movimientoRepository.totalVentas(inicioAnio, hoy);
     BigDecimal gastos   = movimientoRepository.totalGastos(inicioAnio, hoy);
     BigDecimal utilidad = ventas.subtract(gastos);

     Map<String, Object> balance = new HashMap<>();
     balance.put("fecha",          hoy.toString());
     balance.put("activos",        mapearCuentas(activos));
     balance.put("pasivos",        mapearCuentas(pasivos));
     balance.put("patrimonio",     mapearCuentas(patrimonio));
     balance.put("totalActivos",   totalActivos);
     balance.put("totalPasivos",   totalPasivos);
     balance.put("totalPatrimonio",totalPatrimonio.add(utilidad));
     balance.put("utilidadAnio",   utilidad);
     balance.put("pasivosPatrimonio", totalPasivos.add(totalPatrimonio).add(utilidad));
     return balance;
 }

 // ================================================
 // ESTADO DE RESULTADOS
 // ================================================
 public Map<String, Object> estadoResultados(LocalDate inicio, LocalDate fin) {
     List<Object[]> ingresos = movimientoRepository.ingresosPorCuenta(inicio, fin);
     List<Object[]> gastos   = movimientoRepository.gastosPorCuenta(inicio, fin);

     BigDecimal totalIngresos = movimientoRepository.totalVentas(inicio, fin);
     BigDecimal totalGastos   = movimientoRepository.totalGastos(inicio, fin);
     BigDecimal utilidad      = totalIngresos.subtract(totalGastos);

     Map<String, Object> estado = new HashMap<>();
     estado.put("fechaInicio",    inicio.toString());
     estado.put("fechaFin",       fin.toString());
     estado.put("ingresos",       mapearCuentas(ingresos));
     estado.put("gastos",         mapearCuentas(gastos));
     estado.put("totalIngresos",  totalIngresos);
     estado.put("totalGastos",    totalGastos);
     estado.put("utilidad",       utilidad);
     estado.put("esUtilidad",     utilidad.compareTo(BigDecimal.ZERO) >= 0);
     return estado;
 }

 // ================================================
 // LIBRO MAYOR
 // ================================================
 public Map<String, Object> libroMayor(LocalDate inicio, LocalDate fin) {
     List<Object[]> cuentas = movimientoRepository.libroMayor(inicio, fin);

     List<Map<String, Object>> detalle = cuentas.stream().map(row -> {
         Map<String, Object> c = new HashMap<>();
         c.put("codigo",  row[0]);
         c.put("nombre",  row[1]);
         c.put("tipo",    row[2]);
         BigDecimal debe  = (BigDecimal) row[3];
         BigDecimal haber = (BigDecimal) row[4];
         c.put("debe",    debe);
         c.put("haber",   haber);
         c.put("saldo",   debe.subtract(haber));
         return c;
     }).toList();

     Map<String, Object> resultado = new HashMap<>();
     resultado.put("fechaInicio", inicio.toString());
     resultado.put("fechaFin",    fin.toString());
     resultado.put("cuentas",     detalle);
     return resultado;
 }

 // ================================================
 // UTILIDAD: convierte Object[] a List<Map>
 // ================================================
 private List<Map<String, Object>> mapearCuentas(List<Object[]> rows) {
     return rows.stream().map(row -> {
         Map<String, Object> m = new HashMap<>();
         m.put("codigo", row[0]);
         m.put("nombre", row[1]);
         m.put("valor",  row[2]);
         return m;
     }).toList();
 }
    
}