package com.tiendaderopa.service;

import com.tiendaderopa.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChatService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String ollamaModel;

    // ================================================
    // MÉTODO PRINCIPAL: procesa pregunta del usuario
    // ================================================
    public String procesarPregunta(String pregunta) {
        // 1. Extraer datos contables reales de la BD
        String contexto = extraerContextoContable(pregunta);

        // 2. Armar prompt para Ollama
        String prompt = construirPrompt(pregunta, contexto);

        // 3. Llamar a Ollama
        try {
            return llamarOllama(prompt);
        } catch (Exception e) {
            // Si Ollama no está disponible, responder con los datos directamente
            return respuestaDirecta(pregunta, contexto);
        }
    }

    // ================================================
    // EXTRAE DATOS REALES DE LA BASE DE DATOS
    // ================================================
    private String extraerContextoContable(String pregunta) {
        LocalDate hoy          = LocalDate.now();
        LocalDate inicioMes    = hoy.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMes       = hoy.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate inicioSemana = hoy.with(DayOfWeek.MONDAY);

        // Mes anterior
        LocalDate mesAnt      = hoy.minusMonths(1);
        LocalDate inicioMesAnt = mesAnt.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate finMesAnt    = mesAnt.with(TemporalAdjusters.lastDayOfMonth());

        BigDecimal ventasMes      = movimientoRepository.totalVentas(inicioMes, finMes);
        BigDecimal ventasSemana   = movimientoRepository.totalVentas(inicioSemana, hoy);
        BigDecimal gastosMes      = movimientoRepository.totalGastos(inicioMes, finMes);
        BigDecimal gastosSemana   = movimientoRepository.totalGastos(inicioSemana, hoy);
        BigDecimal ventasMesAnt   = movimientoRepository.totalVentas(inicioMesAnt, finMesAnt);
        BigDecimal gastosMesAnt   = movimientoRepository.totalGastos(inicioMesAnt, finMesAnt);
        BigDecimal totalActivos   = movimientoRepository.totalActivos();
        BigDecimal totalPasivos   = movimientoRepository.totalPasivos();

        return String.format("""
            DATOS CONTABLES ACTUALES (Tienda de Ropa):
            - Fecha actual: %s
            - Ventas del mes actual: $%s COP
            - Ventas de esta semana: $%s COP
            - Ventas del mes anterior: $%s COP
            - Gastos del mes actual: $%s COP
            - Gastos de esta semana: $%s COP
            - Gastos del mes anterior: $%s COP
            - Utilidad del mes: $%s COP
            - Total Activos: $%s COP
            - Total Pasivos (deudas): $%s COP
            """,
            hoy,
            ventasMes,
            ventasSemana,
            ventasMesAnt,
            gastosMes,
            gastosSemana,
            gastosMesAnt,
            ventasMes.subtract(gastosMes),
            totalActivos,
            totalPasivos
        );
    }

    // ================================================
    // CONSTRUYE EL PROMPT PARA OLLAMA
    // ================================================
    private String construirPrompt(String pregunta, String contexto) {
        return String.format("""
            Eres un asistente contable experto para una tienda de ropa colombiana.
            Responde en español, de manera clara y concisa.
            Usa los datos reales proporcionados para responder.
            Formatea los números con separadores de miles.
            
            %s
            
            Pregunta del usuario: %s
            
            Responde de forma amigable y directa, usando los datos reales.
            """, contexto, pregunta);
    }

    // ================================================
    // LLAMA A OLLAMA (IA LOCAL)
    // ================================================
    private String llamarOllama(String prompt) {
        WebClient client = WebClient.builder()
            .baseUrl(ollamaBaseUrl)
            .build();

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", ollamaModel);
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

        if (lower.contains("venta") && (lower.contains("semana") || lower.contains("semanal"))) {
            BigDecimal v = movimientoRepository.totalVentas(
                LocalDate.now().with(DayOfWeek.MONDAY), LocalDate.now());
            return "📊 Ventas de esta semana: **$" + v + " COP**";
        }
        if (lower.contains("venta") && (lower.contains("mes") || lower.contains("mensual"))) {
            LocalDate hoy = LocalDate.now();
            BigDecimal v  = movimientoRepository.totalVentas(
                hoy.with(TemporalAdjusters.firstDayOfMonth()),
                hoy.with(TemporalAdjusters.lastDayOfMonth()));
            return "📊 Ventas del mes: **$" + v + " COP**";
        }
        if (lower.contains("gasto")) {
            LocalDate hoy = LocalDate.now();
            BigDecimal g  = movimientoRepository.totalGastos(
                hoy.with(TemporalAdjusters.firstDayOfMonth()),
                hoy.with(TemporalAdjusters.lastDayOfMonth()));
            return "💸 Gastos del mes: **$" + g + " COP**";
        }
        if (lower.contains("activo")) {
            BigDecimal a = movimientoRepository.totalActivos();
            return "🏦 Total Activos: **$" + a + " COP**";
        }
        if (lower.contains("pasivo") || lower.contains("deuda") || lower.contains("proveedor")) {
            BigDecimal p = movimientoRepository.totalPasivos();
            return "📋 Total Pasivos (deudas): **$" + p + " COP**";
        }

        return "ℹ️ " + contexto.replace("\n", "<br>");
    }
}