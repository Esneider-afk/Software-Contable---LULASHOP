package com.tiendaderopa.service;

import com.tiendaderopa.entity.Cuenta;
import com.tiendaderopa.entity.Movimiento;
import com.tiendaderopa.repository.CuentaRepository;
import com.tiendaderopa.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AsientoService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    // Genera referencia única de asiento
    private String generarRef() {
        return "AST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // ================================================
    // VENTA DE CONTADO - ROPA MUJER
    // ================================================
    @Transactional
    public List<Movimiento> registrarVentaContadoMujer(BigDecimal monto, BigDecimal costo,
                                                        LocalDate fecha, String concepto) {
        String ref = generarRef();
        List<Movimiento> asientos = new ArrayList<>();

        // DÉBITO: Caja (entra dinero)
        Cuenta caja = cuentaRepository.findByCodigo("110505")
            .orElseThrow(() -> new RuntimeException("Cuenta Caja no encontrada"));
        Movimiento debCaja = new Movimiento();
        debCaja.setFecha(fecha);
        debCaja.setConcepto("Venta contado ropa mujer - " + concepto);
        debCaja.setDebe(monto);
        debCaja.setHaber(BigDecimal.ZERO);
        debCaja.setCuenta(caja);
        debCaja.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(debCaja));

        // CRÉDITO: Ventas ropa mujer (ingreso)
        Cuenta ventaMujer = cuentaRepository.findByCodigo("413505")
            .orElseThrow(() -> new RuntimeException("Cuenta Ventas Mujer no encontrada"));
        Movimiento credVenta = new Movimiento();
        credVenta.setFecha(fecha);
        credVenta.setConcepto("Venta contado ropa mujer - " + concepto);
        credVenta.setDebe(BigDecimal.ZERO);
        credVenta.setHaber(monto);
        credVenta.setCuenta(ventaMujer);
        credVenta.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(credVenta));

        // Si hay costo registrado, registrar costo de venta
        if (costo != null && costo.compareTo(BigDecimal.ZERO) > 0) {
            Cuenta costoVenta = cuentaRepository.findByCodigo("613505")
                .orElseThrow(() -> new RuntimeException("Cuenta Costo Venta no encontrada"));
            Movimiento debCosto = new Movimiento();
            debCosto.setFecha(fecha);
            debCosto.setConcepto("Costo venta ropa mujer - " + concepto);
            debCosto.setDebe(costo);
            debCosto.setHaber(BigDecimal.ZERO);
            debCosto.setCuenta(costoVenta);
            debCosto.setAsientoRef(ref);
            asientos.add(movimientoRepository.save(debCosto));

            Cuenta inventario = cuentaRepository.findByCodigo("140505")
                .orElseThrow(() -> new RuntimeException("Cuenta Inventario no encontrada"));
            Movimiento credInv = new Movimiento();
            credInv.setFecha(fecha);
            credInv.setConcepto("Salida inventario ropa mujer - " + concepto);
            credInv.setDebe(BigDecimal.ZERO);
            credInv.setHaber(costo);
            credInv.setCuenta(inventario);
            credInv.setAsientoRef(ref);
            asientos.add(movimientoRepository.save(credInv));
        }

        return asientos;
    }

    // ================================================
    // VENTA DE CONTADO - ROPA NIÑOS
    // ================================================
    @Transactional
    public List<Movimiento> registrarVentaContadoNinos(BigDecimal monto, BigDecimal costo,
                                                        LocalDate fecha, String concepto) {
        String ref = generarRef();
        List<Movimiento> asientos = new ArrayList<>();

        Cuenta caja = cuentaRepository.findByCodigo("110505")
            .orElseThrow(() -> new RuntimeException("Cuenta Caja no encontrada"));
        Movimiento debCaja = new Movimiento();
        debCaja.setFecha(fecha);
        debCaja.setConcepto("Venta contado ropa niños - " + concepto);
        debCaja.setDebe(monto);
        debCaja.setHaber(BigDecimal.ZERO);
        debCaja.setCuenta(caja);
        debCaja.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(debCaja));

        Cuenta ventaNinos = cuentaRepository.findByCodigo("413510")
            .orElseThrow(() -> new RuntimeException("Cuenta Ventas Niños no encontrada"));
        Movimiento credVenta = new Movimiento();
        credVenta.setFecha(fecha);
        credVenta.setConcepto("Venta contado ropa niños - " + concepto);
        credVenta.setDebe(BigDecimal.ZERO);
        credVenta.setHaber(monto);
        credVenta.setCuenta(ventaNinos);
        credVenta.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(credVenta));

        if (costo != null && costo.compareTo(BigDecimal.ZERO) > 0) {
            Cuenta costoVenta = cuentaRepository.findByCodigo("613510")
                .orElseThrow(() -> new RuntimeException("Cuenta Costo Venta Niños no encontrada"));
            Movimiento debCosto = new Movimiento();
            debCosto.setFecha(fecha);
            debCosto.setConcepto("Costo venta ropa niños - " + concepto);
            debCosto.setDebe(costo);
            debCosto.setHaber(BigDecimal.ZERO);
            debCosto.setCuenta(costoVenta);
            debCosto.setAsientoRef(ref);
            asientos.add(movimientoRepository.save(debCosto));

            Cuenta inventario = cuentaRepository.findByCodigo("140510")
                .orElseThrow(() -> new RuntimeException("Cuenta Inventario Niños no encontrada"));
            Movimiento credInv = new Movimiento();
            credInv.setFecha(fecha);
            credInv.setConcepto("Salida inventario ropa niños - " + concepto);
            credInv.setDebe(BigDecimal.ZERO);
            credInv.setHaber(costo);
            credInv.setCuenta(inventario);
            credInv.setAsientoRef(ref);
            asientos.add(movimientoRepository.save(credInv));
        }

        return asientos;
    }

    // ================================================
    // VENTA A CRÉDITO
    // ================================================
    @Transactional
    public List<Movimiento> registrarVentaCredito(BigDecimal monto, String tipoRopa,
                                                   LocalDate fecha, String concepto) {
        String ref = generarRef();
        List<Movimiento> asientos = new ArrayList<>();

        // DÉBITO: Clientes (cuenta por cobrar)
        Cuenta clientes = cuentaRepository.findByCodigo("130505")
            .orElseThrow(() -> new RuntimeException("Cuenta Clientes no encontrada"));
        Movimiento debCliente = new Movimiento();
        debCliente.setFecha(fecha);
        debCliente.setConcepto("Venta crédito " + tipoRopa + " - " + concepto);
        debCliente.setDebe(monto);
        debCliente.setHaber(BigDecimal.ZERO);
        debCliente.setCuenta(clientes);
        debCliente.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(debCliente));

        // CRÉDITO: Ventas
        String codigoVenta = tipoRopa.equalsIgnoreCase("mujer") ? "413505" : "413510";
        Cuenta ventas = cuentaRepository.findByCodigo(codigoVenta)
            .orElseThrow(() -> new RuntimeException("Cuenta Ventas no encontrada"));
        Movimiento credVenta = new Movimiento();
        credVenta.setFecha(fecha);
        credVenta.setConcepto("Venta crédito " + tipoRopa + " - " + concepto);
        credVenta.setDebe(BigDecimal.ZERO);
        credVenta.setHaber(monto);
        credVenta.setCuenta(ventas);
        credVenta.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(credVenta));

        return asientos;
    }

    // ================================================
    // COMPRA DE MERCANCÍA
    // ================================================
    @Transactional
    public List<Movimiento> registrarCompra(BigDecimal monto, String tipoRopa,
                                             LocalDate fecha, String concepto) {
        String ref = generarRef();
        List<Movimiento> asientos = new ArrayList<>();

        // DÉBITO: Inventario (entra mercancía)
        String codigoInventario = tipoRopa.equalsIgnoreCase("mujer") ? "140505" : "140510";
        Cuenta inventario = cuentaRepository.findByCodigo(codigoInventario)
            .orElseThrow(() -> new RuntimeException("Cuenta Inventario no encontrada"));
        Movimiento debInv = new Movimiento();
        debInv.setFecha(fecha);
        debInv.setConcepto("Compra mercancía " + tipoRopa + " - " + concepto);
        debInv.setDebe(monto);
        debInv.setHaber(BigDecimal.ZERO);
        debInv.setCuenta(inventario);
        debInv.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(debInv));

        // CRÉDITO: Proveedores (deuda con proveedor)
        Cuenta proveedores = cuentaRepository.findByCodigo("220505")
            .orElseThrow(() -> new RuntimeException("Cuenta Proveedores no encontrada"));
        Movimiento credProv = new Movimiento();
        credProv.setFecha(fecha);
        credProv.setConcepto("Compra mercancía " + tipoRopa + " - " + concepto);
        credProv.setDebe(BigDecimal.ZERO);
        credProv.setHaber(monto);
        credProv.setCuenta(proveedores);
        credProv.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(credProv));

        return asientos;
    }

    // ================================================
    // PAGO A PROVEEDOR
    // ================================================
    @Transactional
    public List<Movimiento> registrarPagoProveedor(BigDecimal monto,
                                                    LocalDate fecha, String concepto) {
        String ref = generarRef();
        List<Movimiento> asientos = new ArrayList<>();

        Cuenta proveedores = cuentaRepository.findByCodigo("220505")
            .orElseThrow(() -> new RuntimeException("Cuenta Proveedores no encontrada"));
        Movimiento debProv = new Movimiento();
        debProv.setFecha(fecha);
        debProv.setConcepto("Pago proveedor - " + concepto);
        debProv.setDebe(monto);
        debProv.setHaber(BigDecimal.ZERO);
        debProv.setCuenta(proveedores);
        debProv.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(debProv));

        Cuenta caja = cuentaRepository.findByCodigo("110505")
            .orElseThrow(() -> new RuntimeException("Cuenta Caja no encontrada"));
        Movimiento credCaja = new Movimiento();
        credCaja.setFecha(fecha);
        credCaja.setConcepto("Pago proveedor - " + concepto);
        credCaja.setDebe(BigDecimal.ZERO);
        credCaja.setHaber(monto);
        credCaja.setCuenta(caja);
        credCaja.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(credCaja));

        return asientos;
    }

    // ================================================
    // REGISTRO DE GASTO
    // ================================================
    @Transactional
    public List<Movimiento> registrarGasto(BigDecimal monto, String codigoGasto,
                                            LocalDate fecha, String concepto) {
        String ref = generarRef();
        List<Movimiento> asientos = new ArrayList<>();

        Cuenta cuentaGasto = cuentaRepository.findByCodigo(codigoGasto)
            .orElseThrow(() -> new RuntimeException("Cuenta de gasto no encontrada: " + codigoGasto));
        Movimiento debGasto = new Movimiento();
        debGasto.setFecha(fecha);
        debGasto.setConcepto("Gasto - " + concepto);
        debGasto.setDebe(monto);
        debGasto.setHaber(BigDecimal.ZERO);
        debGasto.setCuenta(cuentaGasto);
        debGasto.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(debGasto));

        Cuenta caja = cuentaRepository.findByCodigo("110505")
            .orElseThrow(() -> new RuntimeException("Cuenta Caja no encontrada"));
        Movimiento credCaja = new Movimiento();
        credCaja.setFecha(fecha);
        credCaja.setConcepto("Gasto - " + concepto);
        credCaja.setDebe(BigDecimal.ZERO);
        credCaja.setHaber(monto);
        credCaja.setCuenta(caja);
        credCaja.setAsientoRef(ref);
        asientos.add(movimientoRepository.save(credCaja));

        return asientos;
    }
}