package com.tiendaderopa.service;

import com.tiendaderopa.entity.Deuda;
import com.tiendaderopa.repository.DeudaRepository;
import com.tiendaderopa.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private DeudaRepository deudaRepository;

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String ollamaModel;

    // ================================================
    // MÉTODO PRINCIPAL
    // ================================================
    public String procesarPregunta(String pregunta) {
        String contexto = extraerContextoContable(pregunta);
        String prompt   = construirPrompt(pregunta, contexto);
        try {
            return llamarOllama(prompt);
        } catch (Exception e) {
            return respuestaDirecta(pregunta, contexto);
        }
    }

    // ================================================
    // EXTRAE DATOS CONTABLES + DEUDAS + ESTADOS
    // ================================================
    private String extraerContextoContable(String pregunta) {
        LocalDate hoy          = LocalDate.now();
        LocalDate inicioMes    = hoy.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMes       = hoy.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate inicioSemana = hoy.with(DayOfWeek.MONDAY);
        LocalDate inicioAnio   = hoy.withDayOfYear(1);
        LocalDate mesAnt       = hoy.minusMonths(1);
        LocalDate inicioMesAnt = mesAnt.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMesAnt    = mesAnt.with(TemporalAdjusters.lastDayOfMonth());

        BigDecimal ventasMes    = movimientoRepository.totalVentas(inicioMes, finMes);
        BigDecimal ventasSemana = movimientoRepository.totalVentas(inicioSemana, hoy);
        BigDecimal gastosMes    = movimientoRepository.totalGastos(inicioMes, finMes);
        BigDecimal gastosSemana = movimientoRepository.totalGastos(inicioSemana, hoy);
        BigDecimal ventasMesAnt = movimientoRepository.totalVentas(inicioMesAnt, finMesAnt);
        BigDecimal gastosMesAnt = movimientoRepository.totalGastos(inicioMesAnt, finMesAnt);
        BigDecimal totalActivos = movimientoRepository.totalActivos();
        BigDecimal totalPasivos = movimientoRepository.totalPasivos();
        BigDecimal totalPatrimonio = movimientoRepository.totalPatrimonio();

        // Utilidad anual para balance
        BigDecimal ventasAnio  = movimientoRepository.totalVentas(inicioAnio, hoy);
        BigDecimal gastosAnio  = movimientoRepository.totalGastos(inicioAnio, hoy);
        BigDecimal utilidadAnio = ventasAnio.subtract(gastosAnio);

        // ── Contexto contable base ──
        StringBuilder ctx = new StringBuilder(String.format("""
            DATOS CONTABLES ACTUALES (Tienda de Ropa LULASHOP):
            - Fecha actual: %s
            - Ventas del mes actual: $%s COP
            - Ventas de esta semana: $%s COP
            - Ventas del mes anterior: $%s COP
            - Gastos del mes actual: $%s COP
            - Gastos de esta semana: $%s COP
            - Gastos del mes anterior: $%s COP
            - Utilidad del mes: $%s COP
            - Ventas acumuladas del año: $%s COP
            - Gastos acumulados del año: $%s COP
            - Utilidad acumulada del año: $%s COP
            """,
            hoy,
            ventasMes, ventasSemana, ventasMesAnt,
            gastosMes, gastosSemana, gastosMesAnt,
            ventasMes.subtract(gastosMes),
            ventasAnio, gastosAnio, utilidadAnio
        ));

        // ── Balance General ──
        ctx.append(String.format("""
            BALANCE GENERAL (a la fecha %s):
            - Total Activos: $%s COP
            - Total Pasivos: $%s COP
            - Total Patrimonio: $%s COP
            - Utilidad del año (va al patrimonio): $%s COP
            - Pasivos + Patrimonio: $%s COP
            - Ecuación contable cuadra: %s
            """,
            hoy,
            totalActivos,
            totalPasivos,
            totalPatrimonio,
            utilidadAnio,
            totalPasivos.add(totalPatrimonio).add(utilidadAnio),
            Math.abs(totalActivos.subtract(
                totalPasivos.add(totalPatrimonio).add(utilidadAnio)
            ).doubleValue()) < 1 ? "SÍ" : "NO (revisar registros)"
        ));

        // ── Desglose activos por cuenta ──
        List<Object[]> activos = movimientoRepository.activosPorCuenta();
        if (!activos.isEmpty()) {
            ctx.append("\nDESGLOSE ACTIVOS:\n");
            activos.forEach(row ->
                ctx.append(String.format("  - [%s] %s: $%s COP\n", row[0], row[1], row[2]))
            );
        }

        // ── Desglose pasivos por cuenta ──
        List<Object[]> pasivos = movimientoRepository.pasivosPorCuenta();
        if (!pasivos.isEmpty()) {
            ctx.append("\nDESGLOSE PASIVOS:\n");
            pasivos.forEach(row ->
                ctx.append(String.format("  - [%s] %s: $%s COP\n", row[0], row[1], row[2]))
            );
        }

        // ── Estado de Resultados del mes ──
        List<Object[]> ingresos = movimientoRepository.ingresosPorCuenta(inicioMes, finMes);
        List<Object[]> gastosCuentas = movimientoRepository.gastosPorCuenta(inicioMes, finMes);

        if (!ingresos.isEmpty()) {
            ctx.append("\nESTADO DE RESULTADOS (mes actual):\n");
            ctx.append("  INGRESOS:\n");
            ingresos.forEach(row ->
                ctx.append(String.format("    - [%s] %s: $%s COP\n", row[0], row[1], row[2]))
            );
        }
        if (!gastosCuentas.isEmpty()) {
            ctx.append("  GASTOS:\n");
            gastosCuentas.forEach(row ->
                ctx.append(String.format("    - [%s] %s: $%s COP\n", row[0], row[1], row[2]))
            );
            ctx.append(String.format("  RESULTADO DEL MES: $%s COP (%s)\n",
                ventasMes.subtract(gastosMes),
                ventasMes.compareTo(gastosMes) >= 0 ? "UTILIDAD" : "PÉRDIDA"
            ));
        }

        // ── Libro Mayor del mes (resumen) ──
        List<Object[]> mayor = movimientoRepository.libroMayor(inicioMes, finMes);
        if (!mayor.isEmpty()) {
            ctx.append("\nLIBRO MAYOR (mes actual — saldos por cuenta):\n");
            mayor.forEach(row -> {
                BigDecimal debe  = (BigDecimal) row[3];
                BigDecimal haber = (BigDecimal) row[4];
                BigDecimal saldo = debe.subtract(haber);
                ctx.append(String.format("  - [%s] %s (%s): Débito $%s | Crédito $%s | Saldo $%s\n",
                    row[0], row[1], row[2], debe, haber, saldo
                ));
            });
        }

        // ── Deudas por pagar ──
        List<Deuda> porPagar = deudaRepository.findByTipoOrderByFechaVencimientoAsc("pagar");
        if (!porPagar.isEmpty()) {
            ctx.append("\nCUENTAS POR PAGAR (lo que la empresa debe):\n");
            porPagar.forEach(d -> {
                BigDecimal pendiente = d.getMontoTotal().subtract(d.getMontoPagado());
                boolean vencida = d.getFechaVencimiento() != null &&
                                  d.getFechaVencimiento().isBefore(hoy);
                ctx.append(String.format(
                    "  - Proveedor: %s | Concepto: %s | Total: $%s | Pagado: $%s | Pendiente: $%s | Estado: %s | Vencimiento: %s%s\n",
                    d.getNombreTercero(), d.getConcepto(),
                    d.getMontoTotal(), d.getMontoPagado(), pendiente,
                    d.getEstado(),
                    d.getFechaVencimiento() != null ? d.getFechaVencimiento() : "sin fecha",
                    vencida && !"pagada".equals(d.getEstado()) ? " ⚠️ VENCIDA" : ""
                ));
            });
            BigDecimal totalPendiente = porPagar.stream()
                .map(d -> d.getMontoTotal().subtract(d.getMontoPagado()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            ctx.append(String.format("  TOTAL PENDIENTE POR PAGAR: $%s COP\n", totalPendiente));
        } else {
            ctx.append("\nCUENTAS POR PAGAR: No hay deudas registradas.\n");
        }

        // ── Cuentas por cobrar ──
        List<Deuda> porCobrar = deudaRepository.findByTipoOrderByFechaVencimientoAsc("cobrar");
        if (!porCobrar.isEmpty()) {
            ctx.append("\nCUENTAS POR COBRAR (lo que clientes deben):\n");
            porCobrar.forEach(d -> {
                BigDecimal pendiente = d.getMontoTotal().subtract(d.getMontoPagado());
                boolean vencida = d.getFechaVencimiento() != null &&
                                  d.getFechaVencimiento().isBefore(hoy);
                ctx.append(String.format(
                    "  - Cliente: %s | Concepto: %s | Total: $%s | Cobrado: $%s | Pendiente: $%s | Estado: %s | Vencimiento: %s%s\n",
                    d.getNombreTercero(), d.getConcepto(),
                    d.getMontoTotal(), d.getMontoPagado(), pendiente,
                    d.getEstado(),
                    d.getFechaVencimiento() != null ? d.getFechaVencimiento() : "sin fecha",
                    vencida && !"pagada".equals(d.getEstado()) ? " ⚠️ VENCIDA" : ""
                ));
            });
            BigDecimal totalPendiente = porCobrar.stream()
                .map(d -> d.getMontoTotal().subtract(d.getMontoPagado()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            ctx.append(String.format("  TOTAL PENDIENTE POR COBRAR: $%s COP\n", totalPendiente));
        } else {
            ctx.append("\nCUENTAS POR COBRAR: No hay cuentas registradas.\n");
        }

        return ctx.toString();
    }

    // ================================================
    // CONSTRUYE EL PROMPT PARA OLLAMA
    // ================================================
    private String construirPrompt(String pregunta, String contexto) {
        return String.format("""
            Eres un asistente contable experto para una tienda de ropa colombiana llamada LULASHOP.
            Responde en español, de manera clara y concisa.
            Usa los datos reales proporcionados para responder.
            Formatea los números con separadores de miles.
            Si te preguntan por un cliente o proveedor específico, busca su nombre en los datos.
            Si te preguntan por el balance general, usa los datos de activos, pasivos y patrimonio.
            Si te preguntan por el estado de resultados, usa los ingresos y gastos del período.
            Si te preguntan por el libro mayor, usa los saldos por cuenta.
            Si una deuda está vencida, indícalo claramente con ⚠️.
            Hoy es: %s
            
            %s
            
            Pregunta del usuario: %s
            
            Responde de forma amigable y directa usando los datos reales.
            """, LocalDate.now(), contexto, pregunta);
    }

    // ================================================
    // LLAMA A OLLAMA
    // ================================================
    private String llamarOllama(String prompt) {
        WebClient client = WebClient.builder()
            .baseUrl(ollamaBaseUrl)
            .build();

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model",  ollamaModel);
        requestBody.put("prompt", prompt);
        requestBody.put("stream", false);

        Map<?, ?> response = client.post()
            .uri("/api/generate")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        if (response != null && response.containsKey("response")) {
            return (String) response.get("response");
        }
        throw new RuntimeException("Ollama no respondió");
    }

    // ================================================
    // RESPUESTA DIRECTA (sin Ollama)
    // ================================================
    private String respuestaDirecta(String pregunta, String contexto) {
        String lower = pregunta.toLowerCase();
        LocalDate hoy = LocalDate.now();

        // ── Balance General ──
        if (lower.contains("balance") || lower.contains("activo") || lower.contains("pasivo") || lower.contains("patrimonio")) {
            BigDecimal activos    = movimientoRepository.totalActivos();
            BigDecimal pasivos    = movimientoRepository.totalPasivos();
            BigDecimal patrimonio = movimientoRepository.totalPatrimonio();
            BigDecimal utilidad   = movimientoRepository.totalVentas(hoy.withDayOfYear(1), hoy)
                                    .subtract(movimientoRepository.totalGastos(hoy.withDayOfYear(1), hoy));
            return String.format(
                "🏦 <strong>Balance General al %s:</strong><br>" +
                "• Activos: <strong>$%s COP</strong><br>" +
                "• Pasivos: <strong>$%s COP</strong><br>" +
                "• Patrimonio: <strong>$%s COP</strong><br>" +
                "• Utilidad del año: <strong>$%s COP</strong>",
                hoy, activos, pasivos, patrimonio, utilidad
            );
        }

        // ── Estado de Resultados ──
        if (lower.contains("estado de resultado") || lower.contains("utilidad") || lower.contains("pérdida") || lower.contains("resultado")) {
            LocalDate inicioMes = hoy.with(TemporalAdjusters.firstDayOfMonth());
            BigDecimal ventas   = movimientoRepository.totalVentas(inicioMes, hoy);
            BigDecimal gastos   = movimientoRepository.totalGastos(inicioMes, hoy);
            BigDecimal utilidad = ventas.subtract(gastos);
            String resultado    = utilidad.compareTo(BigDecimal.ZERO) >= 0 ? "UTILIDAD ✅" : "PÉRDIDA ⚠️";
            return String.format(
                "📊 <strong>Estado de Resultados (mes actual):</strong><br>" +
                "• Total Ingresos: <strong>$%s COP</strong><br>" +
                "• Total Gastos: <strong>$%s COP</strong><br>" +
                "• %s: <strong>$%s COP</strong>",
                ventas, gastos, resultado, utilidad.abs()
            );
        }

        // ── Libro Mayor ──
        if (lower.contains("libro mayor") || lower.contains("mayor") || lower.contains("saldo por cuenta")) {
            LocalDate inicioMes = hoy.with(TemporalAdjusters.firstDayOfMonth());
            List<Object[]> mayor = movimientoRepository.libroMayor(inicioMes, hoy);
            if (mayor.isEmpty()) return "ℹ️ No hay movimientos en el libro mayor este mes.";
            StringBuilder sb = new StringBuilder("📒 <strong>Libro Mayor (mes actual):</strong><br>");
            mayor.forEach(row -> {
                BigDecimal debe  = (BigDecimal) row[3];
                BigDecimal haber = (BigDecimal) row[4];
                sb.append(String.format("• [%s] %s — Débito: $%s | Crédito: $%s<br>",
                    row[0], row[1], debe, haber));
            });
            return sb.toString();
        }

        // ── Deudas por pagar ──
        if (lower.contains("debo") || lower.contains("por pagar") || lower.contains("proveedor")) {
            List<Deuda> porPagar = deudaRepository.findByTipoOrderByFechaVencimientoAsc("pagar");
            if (porPagar.isEmpty()) return "✅ No tienes deudas por pagar registradas.";
            String especifico = buscarNombreEnPregunta(pregunta, porPagar);
            if (especifico != null) {
                return formatearDeudas(porPagar.stream()
                    .filter(d -> d.getNombreTercero().toLowerCase().contains(especifico))
                    .collect(Collectors.toList()), "pagar");
            }
            return formatearDeudas(porPagar, "pagar");
        }

        // ── Cuentas por cobrar ──
        if (lower.contains("cobrar") || lower.contains("me deben") || lower.contains("cliente")) {
            List<Deuda> porCobrar = deudaRepository.findByTipoOrderByFechaVencimientoAsc("cobrar");
            if (porCobrar.isEmpty()) return "ℹ️ No tienes cuentas por cobrar registradas.";
            String especifico = buscarNombreEnPregunta(pregunta, porCobrar);
            if (especifico != null) {
                return formatearDeudas(porCobrar.stream()
                    .filter(d -> d.getNombreTercero().toLowerCase().contains(especifico))
                    .collect(Collectors.toList()), "cobrar");
            }
            return formatearDeudas(porCobrar, "cobrar");
        }

        // ── Deudas vencidas ──
        if (lower.contains("vencid") || lower.contains("atrasad")) {
            List<Deuda> vencidas = deudaRepository.findByEstadoNotOrderByFechaVencimientoAsc("pagada")
                .stream()
                .filter(d -> d.getFechaVencimiento() != null &&
                             d.getFechaVencimiento().isBefore(hoy))
                .collect(Collectors.toList());
            if (vencidas.isEmpty()) return "✅ No tienes deudas vencidas.";
            return "⚠️ <strong>Deudas vencidas:</strong><br>" + formatearDeudas(vencidas, "todas");
        }

        // ── Ventas semana ──
        if (lower.contains("venta") && (lower.contains("semana") || lower.contains("semanal"))) {
            BigDecimal v = movimientoRepository.totalVentas(hoy.with(DayOfWeek.MONDAY), hoy);
            return "📊 Ventas de esta semana: <strong>$" + v + " COP</strong>";
        }

        // ── Ventas mes ──
        if (lower.contains("venta") && (lower.contains("mes") || lower.contains("mensual"))) {
            BigDecimal v = movimientoRepository.totalVentas(
                hoy.with(TemporalAdjusters.firstDayOfMonth()), hoy);
            return "📊 Ventas del mes: <strong>$" + v + " COP</strong>";
        }

        // ── Gastos ──
        if (lower.contains("gasto")) {
            BigDecimal g = movimientoRepository.totalGastos(
                hoy.with(TemporalAdjusters.firstDayOfMonth()), hoy);
            return "💸 Gastos del mes: <strong>$" + g + " COP</strong>";
        }

        return "ℹ️ " + contexto.replace("\n", "<br>");
    }

    // ================================================
    // UTILIDADES
    // ================================================
    private String buscarNombreEnPregunta(String pregunta, List<Deuda> deudas) {
        String lower = pregunta.toLowerCase();
        for (Deuda d : deudas) {
            String nombre = d.getNombreTercero().toLowerCase();
            for (String palabra : nombre.split(" ")) {
                if (palabra.length() > 3 && lower.contains(palabra)) {
                    return nombre;
                }
            }
        }
        return null;
    }

    private String formatearDeudas(List<Deuda> deudas, String tipo) {
        if (deudas.isEmpty()) return "ℹ️ No hay registros.";
        String emoji  = tipo.equals("pagar")  ? "💳" : tipo.equals("cobrar") ? "💰" : "⚠️";
        String titulo = tipo.equals("pagar")  ? "Por Pagar" : tipo.equals("cobrar") ? "Por Cobrar" : "Deudas";
        StringBuilder sb = new StringBuilder(emoji + " <strong>" + titulo + ":</strong><br>");
        BigDecimal totalPendiente = BigDecimal.ZERO;
        for (Deuda d : deudas) {
            BigDecimal pendiente = d.getMontoTotal().subtract(d.getMontoPagado());
            totalPendiente = totalPendiente.add(pendiente);
            boolean vencida = d.getFechaVencimiento() != null &&
                              d.getFechaVencimiento().isBefore(LocalDate.now()) &&
                              !"pagada".equals(d.getEstado());
            sb.append(String.format("• %s — Pendiente: $%s COP [%s]%s<br>",
                d.getNombreTercero(), pendiente, d.getEstado(),
                vencida ? " ⚠️ VENCIDA" : ""));
        }
        sb.append("<strong>Total pendiente: $").append(totalPendiente).append(" COP</strong>");
        return sb.toString();
    }
}