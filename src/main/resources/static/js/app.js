 	// =========================================
// CONTAROPA — app.js
// =========================================

const API = 'http://localhost:9090/api';

// =========================================
// UTILIDADES
// =========================================
function formatCOP(valor) {
    if (valor == null) return '$0';
    return new Intl.NumberFormat('es-CO', {
        style: 'currency', currency: 'COP',
        minimumFractionDigits: 0, maximumFractionDigits: 0
    }).format(valor);
}

function formatFecha(fecha) {
    if (!fecha) return '';
    return new Date(fecha + 'T00:00:00').toLocaleDateString('es-CO');
}

function showAlert(containerId, tipo, msg) {
    const el = document.getElementById(containerId);
    if (!el) return;
    el.innerHTML = `<div class="alert alert-${tipo} alert-dismissible fade show">
        ${msg}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>`;
}

function mostrarToast(msg, tipo = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.style.cssText =
            'position:fixed;bottom:90px;right:28px;z-index:9999;' +
            'display:flex;flex-direction:column;gap:8px;';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.style.cssText =
        `background:${tipo === 'success' ? '#10b981' : '#ef4444'};` +
        'color:white;padding:12px 18px;border-radius:10px;font-size:0.87rem;' +
        'box-shadow:0 4px 15px rgba(0,0,0,0.2);opacity:0;transition:opacity 0.3s;' +
        'max-width:320px;word-wrap:break-word;';
    toast.innerHTML = msg;
    container.appendChild(toast);
    setTimeout(() => toast.style.opacity = '1', 10);
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    }, 3500);
}

// =========================================
// DASHBOARD
// =========================================
let graficoVentasRef  = null;
let graficoBalanceRef = null;

async function cargarDashboard() {
    try {
        const res  = await fetch(`${API}/reportes/dashboard`);
        const data = await res.json();

        document.getElementById('kpiVentas').textContent   = formatCOP(data.totalVentasMes);
        document.getElementById('kpiGastos').textContent   = formatCOP(data.totalGastosMes);
        document.getElementById('kpiUtilidad').textContent = formatCOP(data.utilidadMes);
        document.getElementById('kpiActivos').textContent  = formatCOP(data.totalActivos);

        // Gráfico barras — ventas MENSUALES (últimos 12 meses)
        const resMes  = await fetch(`${API}/reportes/mes`);
        const dataMes = await resMes.json();
        const ventasMensuales = dataMes.ventasDiarias || [];
        const meses = ['Ene','Feb','Mar','Abr','May','Jun','Jul','Ago','Sep','Oct','Nov','Dic'];
        const hoy   = new Date();
        const totalesPorMes = new Array(12).fill(0);
        ventasMensuales.forEach(v => {
            const fecha = new Date(v.fecha + 'T00:00:00');
            totalesPorMes[fecha.getMonth()] += parseFloat(v.total) || 0;
        });
        const labelsF  = [];
        const valoresF = [];
        for (let i = 11; i >= 0; i--) {
            const mesIdx = (hoy.getMonth() - i + 12) % 12;
            labelsF.push(meses[mesIdx]);
            valoresF.push(totalesPorMes[mesIdx]);
        }

        const ctx = document.getElementById('graficoVentas');
        if (ctx) {
            if (graficoVentasRef) graficoVentasRef.destroy();
            graficoVentasRef = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: labelsF,
                    datasets: [{
                        label: 'Ventas ($)',
                        data: valoresF,
                        backgroundColor: 'rgba(37,99,235,0.7)',
                        borderColor: 'rgba(37,99,235,1)',
                        borderWidth: 1, borderRadius: 6
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { display: false } },
                    scales: {
                        y: { beginAtZero: true, ticks: { callback: v => formatCOP(v) } },
                        x: { grid: { display: false } }
                    }
                }
            });
        }

        // Gráfico dona — activos vs pasivos
        const ctxB = document.getElementById('graficoBalance');
        if (ctxB) {
            if (graficoBalanceRef) graficoBalanceRef.destroy();
            const activos = parseFloat(data.totalActivos) || 0;
            const pasivos = parseFloat(data.totalPasivos) || 0;
            graficoBalanceRef = new Chart(ctxB, {
                type: 'doughnut',
                data: {
                    labels: ['Activos', 'Pasivos'],
                    datasets: [{
                        data: [activos || 1, pasivos],
                        backgroundColor: ['#10b981', '#ef4444'],
                        borderWidth: 2
                    }]
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: { position: 'bottom' },
                        tooltip: { callbacks: { label: c => formatCOP(c.raw) } }
                    }
                }
            });
        }

    } catch (e) {
        console.error('Error cargando dashboard:', e);
    }
}

// =========================================
// ÚLTIMOS MOVIMIENTOS (index.html)
// =========================================
async function cargarUltimosMovimientos() {
    try {
        const hoy    = new Date();
        const inicio = new Date(hoy.getFullYear(), hoy.getMonth(), 1)
            .toISOString().split('T')[0];
        const fin    = hoy.toISOString().split('T')[0];

        const res  = await fetch(`${API}/reportes/libro-diario?inicio=${inicio}&fin=${fin}`);
        const data = await res.json();
        const tbody = document.getElementById('tablaMovimientos');
        if (!tbody) return;

        const ultimos = data.slice(0, 8);
        if (!ultimos.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-3">Sin movimientos este mes</td></tr>';
            return;
        }

        const refsVistas = new Set();

        tbody.innerHTML = ultimos.map(m => {
            const ref     = (m.asientoRef && m.asientoRef !== 'null') ? m.asientoRef : '';
            const esNueva = ref && !refsVistas.has(ref);
            if (ref) refsVistas.add(ref);

            return `<tr>
                <td>${formatFecha(m.fecha)}</td>
                <td>${m.concepto}</td>
                <td>
                    <span class="badge bg-light text-dark">${m.cuenta.codigo}</span>
                    ${m.cuenta.nombre}
                </td>
                <td class="text-end text-success fw-semibold">
                    ${parseFloat(m.debe) > 0 ? formatCOP(m.debe) : ''}
                </td>
                <td class="text-end text-danger fw-semibold">
                    ${parseFloat(m.haber) > 0 ? formatCOP(m.haber) : ''}
                </td>
                <td><small class="text-muted font-monospace">${ref || '-'}</small></td>
                <td>
                    ${esNueva ? `
                    <button class="btn btn-sm btn-outline-primary me-1"
                            onclick="abrirModalEditar('${ref}')"
                            title="Editar acción">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger"
                            onclick="eliminarAsiento('${ref}')"
                            title="Eliminar acción">
                        <i class="bi bi-trash"></i>
                    </button>` : '<span class="text-muted small">-</span>'}
                </td>
            </tr>`;
        }).join('');

    } catch (e) {
        console.error('Error cargando movimientos:', e);
    }
}

// =========================================
// LIBRO DIARIO (libro-diario.html)
// =========================================
async function filtrarLibro() {
    const inicio = document.getElementById('filtroInicio')?.value;
    const fin    = document.getElementById('filtroFin')?.value;
    if (!inicio || !fin) return;

    try {
        const res  = await fetch(`${API}/reportes/libro-diario?inicio=${inicio}&fin=${fin}`);
        const data = await res.json();
        const tbody = document.getElementById('tablaLibro');
        const badge = document.getElementById('totalRegistros');
        if (badge) badge.textContent = data.length + ' registros';

        if (!data.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No hay registros en ese período</td></tr>';
            return;
        }

        let totalDebe = 0, totalHaber = 0;
        const refsVistas = new Set();

        tbody.innerHTML = data.map(m => {
            totalDebe  += parseFloat(m.debe)  || 0;
            totalHaber += parseFloat(m.haber) || 0;
            const ref     = (m.asientoRef && m.asientoRef !== 'null') ? m.asientoRef : '';
            const esNueva = ref && !refsVistas.has(ref);
            if (ref) refsVistas.add(ref);
            return `<tr>
                <td>${formatFecha(m.fecha)}</td>
                <td>${ref ? `<small class="badge bg-secondary font-monospace">${ref}</small>` : '<small class="text-muted">-</small>'}</td>
                <td><span class="badge bg-light text-dark me-1">${m.cuenta.codigo}</span>${m.cuenta.nombre}<small class="text-muted ms-1">(${m.cuenta.tipo})</small></td>
                <td>${m.concepto}</td>
                <td class="text-end text-success">${parseFloat(m.debe) > 0 ? formatCOP(m.debe) : ''}</td>
                <td class="text-end text-danger">${parseFloat(m.haber) > 0 ? formatCOP(m.haber) : ''}</td>
                <td>${esNueva ? `
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="abrirModalEditar('${ref}')">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="eliminarAsiento('${ref}')">
                        <i class="bi bi-trash"></i>
                    </button>` : ''}
                </td>
            </tr>`;
        }).join('');

        const tfoot = document.getElementById('totalesLibro');
        if (tfoot) {
            tfoot.innerHTML = `<tr class="table-primary">
                <td colspan="5" class="text-end fw-bold">TOTALES</td>
                <td class="text-end fw-bold text-success">${formatCOP(totalDebe)}</td>
                <td class="text-end fw-bold text-danger">${formatCOP(totalHaber)}</td>
                <td></td>
            </tr>`;
        }
    } catch (e) {
        console.error('Error filtrando libro:', e);
    }
}

function filtrarEsteMes() {
    const hoy    = new Date();
    const inicio = new Date(hoy.getFullYear(), hoy.getMonth(), 1).toISOString().split('T')[0];
    const fin    = hoy.toISOString().split('T')[0];
    const elI = document.getElementById('filtroInicio');
    const elF = document.getElementById('filtroFin');
    if (elI) elI.value = inicio;
    if (elF) elF.value = fin;
    filtrarLibro();
}

// =========================================
// ELIMINAR ACCIÓN
// =========================================
async function eliminarAsiento(ref) {
    if (!ref || ref === '-') { mostrarToast('Referencia inválida.', 'danger'); return; }
    if (!confirm(`⚠️ ¿Eliminar la acción "${ref}"?\nEsta acción no se puede deshacer.`)) return;
    try {
        const res  = await fetch(`${API}/movimientos/asiento/${encodeURIComponent(ref)}`, { method: 'DELETE' });
        const data = await res.json();
        if (res.ok) {
            mostrarToast('✅ ' + data.mensaje, 'success');
            if (document.getElementById('tablaLibro'))       filtrarLibro();
            if (document.getElementById('tablaMovimientos')) { cargarUltimosMovimientos(); cargarDashboard(); }
        } else {
            mostrarToast('❌ Error: ' + (data.mensaje || 'No se pudo eliminar'), 'danger');
        }
    } catch (e) {
        mostrarToast('❌ Error de conexión: ' + e.message, 'danger');
    }
}

// =========================================
// EDITAR ACCIÓN — abrir modal
// =========================================
let refEditando = null;

async function abrirModalEditar(ref) {
    if (!ref || ref === '-' || ref === 'null') { mostrarToast('Referencia inválida.', 'danger'); return; }
    refEditando = ref;
    try {
        const res = await fetch(`${API}/movimientos/asiento/${encodeURIComponent(ref)}`);
        if (!res.ok) { mostrarToast('No se encontró la acción: ' + ref, 'danger'); return; }
        const movs = await res.json();
        if (!movs || movs.length === 0) { mostrarToast('La acción no tiene movimientos.', 'danger'); return; }

        const primero     = movs[0];
        const montoActual = movs.reduce((max, m) => {
            const v = Math.max(parseFloat(m.debe) || 0, parseFloat(m.haber) || 0);
            return v > max ? v : max;
        }, 0);

        const elRef      = document.getElementById('editRef');
        const elFecha    = document.getElementById('editFecha');
        const elConcepto = document.getElementById('editConcepto');
        const elMonto    = document.getElementById('editMonto');
        const elResumen  = document.getElementById('editResumenAsiento');
        const elMetodo   = document.getElementById('editMetodoPago');

        if (elRef)      elRef.textContent = ref;
        if (elFecha)    elFecha.value     = primero.fecha;
        if (elConcepto) elConcepto.value  = primero.concepto;
        if (elMonto)    elMonto.value     = montoActual > 0 ? montoActual : '';
        if (elMetodo && primero.metodoPago) elMetodo.value = primero.metodoPago;

        if (elResumen) {
            elResumen.innerHTML = movs.map(m =>
                `<span class="badge bg-light text-dark me-1">${m.cuenta.codigo}</span>${m.cuenta.nombre}: ` +
                (parseFloat(m.debe)  > 0 ? `<span class="text-success fw-semibold">Débito ${formatCOP(m.debe)}</span> ` : '') +
                (parseFloat(m.haber) > 0 ? `<span class="text-danger fw-semibold">Crédito ${formatCOP(m.haber)}</span>` : '')
            ).join('<br>');
        }

        const modalEl = document.getElementById('modalEditar');
        if (modalEl) new bootstrap.Modal(modalEl).show();
        else mostrarToast('Error: modal no encontrado.', 'danger');
    } catch (e) {
        mostrarToast('Error al cargar la acción: ' + e.message, 'danger');
    }
}

// =========================================
// EDITAR ACCIÓN — guardar
// =========================================
async function guardarEdicion() {
    if (!refEditando) return;
    const concepto   = document.getElementById('editConcepto')?.value?.trim();
    const fecha      = document.getElementById('editFecha')?.value;
    const monto      = parseFloat(document.getElementById('editMonto')?.value) || 0;
    const metodoPago = document.getElementById('editMetodoPago')?.value || null;

    if (!concepto) { mostrarToast('El concepto no puede estar vacío.', 'danger'); return; }

    try {
        const res  = await fetch(`${API}/movimientos/asiento/${encodeURIComponent(refEditando)}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ concepto, fecha, monto, metodoPago })
        });
        const data = await res.json();
        if (res.ok) {
            bootstrap.Modal.getInstance(document.getElementById('modalEditar'))?.hide();
            mostrarToast('✅ Acción actualizada correctamente', 'success');
            refEditando = null;
            if (document.getElementById('tablaLibro'))       filtrarLibro();
            if (document.getElementById('tablaMovimientos')) { cargarUltimosMovimientos(); cargarDashboard(); }
        } else {
            mostrarToast('❌ Error: ' + (data.mensaje || 'No se pudo guardar'), 'danger');
        }
    } catch (e) {
        mostrarToast('❌ Error de conexión: ' + e.message, 'danger');
    }
}

// =========================================
// REGISTRAR ACCIÓN
// =========================================
function actualizarFormulario() {
    const tipo    = document.getElementById('tipoAccion')?.value;
    const esVenta = tipo === 'venta-mujer' || tipo === 'venta-ninos';
    const esGasto = tipo === 'gasto';
    const ct = document.getElementById('campoTipoVenta');
    const cc = document.getElementById('campoCosto');
    const cg = document.getElementById('campoGasto');
    if (ct) ct.style.display = esVenta ? '' : 'none';
    if (cc) cc.style.display = esVenta ? '' : 'none';
    if (cg) cg.style.display = esGasto ? '' : 'none';
}

async function registrarAccion() {
    const tipo        = document.getElementById('tipoAccion')?.value;
    const monto       = parseFloat(document.getElementById('monto')?.value);
    const costo       = parseFloat(document.getElementById('costo')?.value) || null;
    const tipoVenta   = document.getElementById('tipoVenta')?.value;
    const codigoGasto = document.getElementById('codigoGasto')?.value;
    const fecha       = document.getElementById('fechaAccion')?.value;
    const concepto    = document.getElementById('concepto')?.value;
    const metodoPago  = document.getElementById('metodoPago')?.value || null;

    if (!monto || monto <= 0) { showAlert('alertaAccion', 'warning', 'Ingresa un monto válido.'); return; }
    if (!concepto?.trim())    { showAlert('alertaAccion', 'warning', 'Ingresa un concepto.');     return; }

    try {
        const res  = await fetch(`${API}/accion`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ tipo, monto, costo, tipoVenta, codigoGasto, fecha, concepto, metodoPago })
        });
        const data = await res.json();
        if (res.ok) {
            bootstrap.Modal.getInstance(document.getElementById('modalAccion'))?.hide();
            mostrarToast(`✅ ${data.mensaje} — Ref: ${data.referencia}`, 'success');
            setTimeout(() => {
                if (typeof cargarDashboard          === 'function') cargarDashboard();
                if (typeof cargarUltimosMovimientos === 'function') cargarUltimosMovimientos();
            }, 700);
        } else {
            showAlert('alertaAccion', 'danger', '❌ Error: ' + data.error);
        }
    } catch (e) {
        showAlert('alertaAccion', 'danger', '❌ Error de conexión: ' + e.message);
    }
}

// =========================================
// REPORTES
// =========================================
let graficoRptRef  = null;
let graficoDonaRef = null;
let graficoCmpRef  = null;

function actualizarTarjetasReporte(data) {
    const el = id => document.getElementById(id);
    if (el('rptVentas'))   el('rptVentas').textContent   = formatCOP(data.totalVentas);
    if (el('rptGastos'))   el('rptGastos').textContent   = formatCOP(data.totalGastos);
    if (el('rptUtilidad')) el('rptUtilidad').textContent = formatCOP(data.utilidad);
}

// Semana actual — los 7 días de lunes a domingo
async function cargarReporteSemana() {
    try {
        setTabActivo(0);
        const res  = await fetch(`${API}/reportes/semana`);
        const data = await res.json();
        actualizarTarjetasReporte(data);

        const ventasDiarias = data.ventasDiarias || [];
        const hoy    = new Date();
        const diaSem = hoy.getDay() === 0 ? 6 : hoy.getDay() - 1;
        const diasNombre = ['Lun','Mar','Mié','Jue','Vie','Sáb','Dom'];
        const labels  = [];
        const valores = [];

        for (let i = 0; i < 7; i++) {
            const d = new Date(hoy);
            d.setDate(hoy.getDate() - diaSem + i);
            const key = d.toISOString().split('T')[0];
            labels.push(diasNombre[i]);
            const encontrado = ventasDiarias.find(v => v.fecha === key);
            valores.push(encontrado ? parseFloat(encontrado.total) || 0 : 0);
        }

        renderGraficoBarras(labels, valores, 'Ventas por día');
        renderGraficoDona(data.totalVentas, data.totalGastos);
        ocultarComparacion();
    } catch (e) { console.error(e); }
}

// Mes actual — agrupado por semanas
async function cargarReporteMes() {
    try {
        setTabActivo(1);
        const res  = await fetch(`${API}/reportes/mes`);
        const data = await res.json();
        actualizarTarjetasReporte(data);

        const ventasDiarias = data.ventasDiarias || [];
        const hoy       = new Date();
        const anio      = hoy.getFullYear();
        const mes       = hoy.getMonth();
        const diasEnMes = new Date(anio, mes + 1, 0).getDate();
        const semanas   = [];
        let totalSem    = 0;
        let numSem      = 1;

        for (let d = 1; d <= diasEnMes; d++) {
            const key = `${anio}-${String(mes + 1).padStart(2,'0')}-${String(d).padStart(2,'0')}`;
            const enc = ventasDiarias.find(v => v.fecha === key);
            totalSem += enc ? parseFloat(enc.total) || 0 : 0;
            if (d % 7 === 0 || d === diasEnMes) {
                semanas.push({ label: `Sem ${numSem}`, total: totalSem });
                numSem++;
                totalSem = 0;
            }
        }

        renderGraficoBarras(semanas.map(s => s.label), semanas.map(s => s.total), 'Ventas por semana');
        renderGraficoDona(data.totalVentas, data.totalGastos);
        ocultarComparacion();
    } catch (e) { console.error(e); }
}

function renderGraficoBarras(labels, valores, titulo) {
    const ctx = document.getElementById('graficoReporte');
    if (!ctx) return;
    if (graficoRptRef) graficoRptRef.destroy();
    graficoRptRef = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels.length ? labels : ['Sin datos'],
            datasets: [{
                label: titulo,
                data: valores.length ? valores : [0],
                backgroundColor: 'rgba(37,99,235,0.7)',
                borderColor: 'rgba(37,99,235,1)',
                borderWidth: 1, borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: {
                y: { beginAtZero: true, ticks: { callback: v => formatCOP(v) } },
                x: { grid: { display: false } }
            }
        }
    });
}

function renderGraficoDona(ventas, gastos) {
    const ctx = document.getElementById('graficoDona');
    if (!ctx) return;
    if (graficoDonaRef) graficoDonaRef.destroy();
    graficoDonaRef = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Ventas', 'Gastos'],
            datasets: [{
                data: [parseFloat(ventas) || 0, parseFloat(gastos) || 0],
                backgroundColor: ['#10b981', '#ef4444'],
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { position: 'bottom' },
                tooltip: { callbacks: { label: c => formatCOP(c.raw) } }
            }
        }
    });
}

async function cargarComparacion() {
    try {
        setTabActivo(2);
        const res  = await fetch(`${API}/reportes/comparacion`);
        const data = await res.json();
        const actual   = data.mesActual;
        const anterior = data.mesAnterior;
        actualizarTarjetasReporte(actual);

        const ctx = document.getElementById('graficoComparacion');
        if (ctx) {
            if (graficoCmpRef) graficoCmpRef.destroy();
            graficoCmpRef = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: ['Ventas', 'Gastos', 'Utilidad'],
                    datasets: [
                        {
                            label: 'Mes Actual',
                            data: [
                                parseFloat(actual.totalVentas)  || 0,
                                parseFloat(actual.totalGastos)  || 0,
                                parseFloat(actual.utilidad)     || 0
                            ],
                            backgroundColor: 'rgba(37,99,235,0.7)',
                            borderRadius: 6
                        },
                        {
                            label: 'Mes Anterior',
                            data: [
                                parseFloat(anterior.totalVentas) || 0,
                                parseFloat(anterior.totalGastos) || 0,
                                parseFloat(anterior.utilidad)    || 0
                            ],
                            backgroundColor: 'rgba(100,116,139,0.5)',
                            borderRadius: 6
                        }
                    ]
                },
                options: {
                    responsive: true,
                    scales: { y: { beginAtZero: true, ticks: { callback: v => formatCOP(v) } } }
                }
            });
        }
        mostrarComparacion();
    } catch (e) { console.error(e); }
}

function setTabActivo(idx) {
    document.querySelectorAll('#tabsReporte .nav-link')
        .forEach((t, i) => t.classList.toggle('active', i === idx));
}
function ocultarComparacion() {
    const s = document.getElementById('seccionComparacion');
    if (s) s.style.setProperty('display', 'none', 'important');
}
function mostrarComparacion() {
    const s = document.getElementById('seccionComparacion');
    if (s) s.style.removeProperty('display');
}

// =========================================
// DEUDAS (deudas.html)
// =========================================
let deudaEditandoId = null;

async function cargarDeudas() {
    try {
        const [resPagar, resCobrar] = await Promise.all([
            fetch(`${API}/deudas/tipo/pagar`),
            fetch(`${API}/deudas/tipo/cobrar`)
        ]);
        const porPagar  = await resPagar.json();
        const porCobrar = await resCobrar.json();
        renderTablaDeudas('tablaPorPagar',  porPagar,  'pagar');
        renderTablaDeudas('tablaPorCobrar', porCobrar, 'cobrar');
        actualizarResumenDeudas(porPagar, porCobrar);
    } catch (e) {
        console.error('Error cargando deudas:', e);
    }
}

function actualizarResumenDeudas(porPagar, porCobrar) {
    const sumar = (arr) => arr.reduce((s, d) => {
        const pendiente = (parseFloat(d.montoTotal) || 0) - (parseFloat(d.montoPagado) || 0);
        return s + Math.max(0, pendiente);
    }, 0);
    const elPagar  = document.getElementById('totalPorPagar');
    const elCobrar = document.getElementById('totalPorCobrar');
    const elSaldo  = document.getElementById('saldoNeto');
    const totalPagar  = sumar(porPagar);
    const totalCobrar = sumar(porCobrar);
    if (elPagar)  elPagar.textContent  = formatCOP(totalPagar);
    if (elCobrar) elCobrar.textContent = formatCOP(totalCobrar);
    if (elSaldo) {
        const saldo = totalCobrar - totalPagar;
        elSaldo.textContent = formatCOP(Math.abs(saldo));
        elSaldo.className   = 'fw-bold mb-0 ' + (saldo >= 0 ? 'text-success' : 'text-danger');
    }
}

function badgeEstado(estado) {
    const map = { pendiente: 'bg-warning text-dark', parcial: 'bg-info text-dark', pagada: 'bg-success' };
    return `<span class="badge ${map[estado] || 'bg-secondary'}">${estado}</span>`;
}

function renderTablaDeudas(tbodyId, deudas, tipo) {
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    if (!deudas.length) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center text-muted py-3">Sin registros</td></tr>`;
        return;
    }
    tbody.innerHTML = deudas.map(d => {
        const pendiente = Math.max(0, (parseFloat(d.montoTotal) || 0) - (parseFloat(d.montoPagado) || 0));
        const vence     = d.fechaVencimiento ? formatFecha(d.fechaVencimiento) : '-';
        const vencido   = d.fechaVencimiento &&
                          new Date(d.fechaVencimiento + 'T00:00:00') < new Date() &&
                          d.estado !== 'pagada';
        return `<tr class="${vencido ? 'table-danger' : ''}">
            <td>${d.nombreTercero}</td>
            <td>${d.concepto}</td>
            <td class="text-end">${formatCOP(d.montoTotal)}</td>
            <td class="text-end text-success">${formatCOP(d.montoPagado)}</td>
            <td class="text-end fw-semibold ${pendiente > 0 ? 'text-danger' : 'text-success'}">${formatCOP(pendiente)}</td>
            <td>${vence}${vencido ? ' <span class="badge bg-danger">Vencido</span>' : ''}</td>
            <td>${badgeEstado(d.estado)}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="abrirModalDeuda('${tipo}', ${d.id})">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="eliminarDeuda(${d.id})">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>`;
    }).join('');
}

function abrirModalNuevaDeuda(tipo) {
    deudaEditandoId = null;
    document.getElementById('modalDeudaTitulo').textContent =
        tipo === 'pagar' ? '➕ Nueva Deuda por Pagar' : '➕ Nueva Cuenta por Cobrar';
    document.getElementById('deudaTipo').value        = tipo;
    document.getElementById('deudaNombreTercero').value = '';
    document.getElementById('deudaConcepto').value      = '';
    document.getElementById('deudaMontoTotal').value    = '';
    document.getElementById('deudaMontoPagado').value   = '';
    document.getElementById('deudaFechaVencimiento').value = '';
    document.getElementById('deudaNotas').value         = '';
    document.getElementById('deudaFechaInicio').value   = new Date().toISOString().split('T')[0];
    new bootstrap.Modal(document.getElementById('modalDeuda')).show();
}

async function abrirModalDeuda(tipo, id) {
    try {
        const res  = await fetch(`${API}/deudas/tipo/${tipo}`);
        const list = await res.json();
        const d    = list.find(x => x.id === id);
        if (!d) { mostrarToast('No se encontró la deuda.', 'danger'); return; }
        deudaEditandoId = id;
        document.getElementById('modalDeudaTitulo').textContent =
            tipo === 'pagar' ? '✏️ Editar Deuda por Pagar' : '✏️ Editar Cuenta por Cobrar';
        document.getElementById('deudaTipo').value                 = d.tipo;
        document.getElementById('deudaNombreTercero').value        = d.nombreTercero;
        document.getElementById('deudaConcepto').value             = d.concepto;
        document.getElementById('deudaMontoTotal').value           = d.montoTotal;
        document.getElementById('deudaMontoPagado').value          = d.montoPagado;
        document.getElementById('deudaFechaInicio').value          = d.fechaInicio;
        document.getElementById('deudaFechaVencimiento').value     = d.fechaVencimiento || '';
        document.getElementById('deudaNotas').value                = d.notas || '';
        new bootstrap.Modal(document.getElementById('modalDeuda')).show();
    } catch (e) {
        mostrarToast('Error al cargar deuda: ' + e.message, 'danger');
    }
}

async function guardarDeuda() {
    const body = {
        tipo:             document.getElementById('deudaTipo').value,
        nombreTercero:    document.getElementById('deudaNombreTercero').value.trim(),
        concepto:         document.getElementById('deudaConcepto').value.trim(),
        montoTotal:       parseFloat(document.getElementById('deudaMontoTotal').value) || 0,
        montoPagado:      parseFloat(document.getElementById('deudaMontoPagado').value) || 0,
        fechaInicio:      document.getElementById('deudaFechaInicio').value,
        fechaVencimiento: document.getElementById('deudaFechaVencimiento').value || null,
        notas:            document.getElementById('deudaNotas').value.trim() || null
    };
    if (!body.nombreTercero) { mostrarToast('Ingresa el nombre del tercero.', 'danger'); return; }
    if (!body.concepto)      { mostrarToast('Ingresa el concepto.',            'danger'); return; }
    if (body.montoTotal <= 0){ mostrarToast('Ingresa un monto válido.',        'danger'); return; }

    try {
        const url    = deudaEditandoId ? `${API}/deudas/${deudaEditandoId}` : `${API}/deudas`;
        const method = deudaEditandoId ? 'PUT' : 'POST';
        const res    = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const data = await res.json();
        if (res.ok) {
            bootstrap.Modal.getInstance(document.getElementById('modalDeuda'))?.hide();
            mostrarToast('✅ ' + data.mensaje, 'success');
            cargarDeudas();
        } else {
            mostrarToast('❌ Error: ' + (data.error || 'No se pudo guardar'), 'danger');
        }
    } catch (e) {
        mostrarToast('❌ Error de conexión: ' + e.message, 'danger');
    }
}

async function eliminarDeuda(id) {
    if (!confirm('¿Eliminar esta deuda? Esta acción no se puede deshacer.')) return;
    try {
        const res  = await fetch(`${API}/deudas/${id}`, { method: 'DELETE' });
        const data = await res.json();
        if (res.ok) { mostrarToast('✅ ' + data.mensaje, 'success'); cargarDeudas(); }
        else          mostrarToast('❌ Error al eliminar', 'danger');
    } catch (e) {
        mostrarToast('❌ Error de conexión: ' + e.message, 'danger');
    }
}

// =========================================
// CHAT CON IA — persistente + minimizable
// =========================================
window.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('tipoAccion')) actualizarFormulario();

    // Restaurar historial solo si existe y no está vacío
    const guardado     = localStorage.getItem('chatHistorial');
    const chatMessages = document.getElementById('chatMessages');
    if (chatMessages && guardado) {
        chatMessages.innerHTML = guardado;
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }
});

function guardarHistorialChat() {
    const chatMessages = document.getElementById('chatMessages');
    if (chatMessages) localStorage.setItem('chatHistorial', chatMessages.innerHTML);
}

// Abre/cierra el panel del chat
function toggleChat() {
    const panel = document.getElementById('chatPanel');
    if (!panel) return;
    panel.classList.toggle('open');
    // Scroll al fondo al abrir
    if (panel.classList.contains('open')) {
        const messages = document.getElementById('chatMessages');
        if (messages) messages.scrollTop = messages.scrollHeight;
    }
}

// Limpia el historial del chat
function limpiarChat() {
    const messages = document.getElementById('chatMessages');
    if (!messages) return;
    messages.innerHTML = `
        <div class="msg-bot">
            <i class="bi bi-robot me-2"></i>
            ¡Hola! Soy tu asistente contable. Puedes preguntarme:<br>
            • ¿Cómo van las ventas de esta semana?<br>
            • ¿Cuánto debo a proveedores?<br>
            • ¿Cuál es la utilidad del mes?<br>
            • ¿Qué clientes me deben?
        </div>`;
    localStorage.removeItem('chatHistorial');
}

async function enviarMensaje() {
    const input    = document.getElementById('chatInput');
    const messages = document.getElementById('chatMessages');
    if (!input || !messages) return;
    const texto = input.value.trim();
    if (!texto) return;

    messages.innerHTML += `<div class="msg-user">${texto}</div>`;
    input.value = '';
    const thinkingId = 'thinking-' + Date.now();
    messages.innerHTML += `<div class="msg-thinking" id="${thinkingId}">
        <i class="bi bi-hourglass-split me-2"></i>Consultando datos...
    </div>`;
    messages.scrollTop = messages.scrollHeight;

    try {
        const res  = await fetch(`${API}/chat`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ pregunta: texto })
        });
        const data = await res.json();
        document.getElementById(thinkingId)?.remove();
        messages.innerHTML += `<div class="msg-bot">
            <i class="bi bi-robot me-2"></i>
            ${data.respuesta.replace(/\n/g, '<br>')}
        </div>`;
    } catch (e) {
        document.getElementById(thinkingId)?.remove();
        messages.innerHTML += `<div class="msg-bot text-danger">
            <i class="bi bi-exclamation-triangle me-2"></i>
            Error de conexión con el backend.
        </div>`;
    }
    messages.scrollTop = messages.scrollHeight;
    guardarHistorialChat();
}

function exportarPDF() {
    const { jsPDF } = window.jspdf;
    const doc = new jsPDF();

    // Título
    doc.setFontSize(18);
    doc.setTextColor(37, 99, 235);
    doc.text('LULASHOP — Reporte Financiero', 14, 22);

    // Fecha
    doc.setFontSize(10);
    doc.setTextColor(100);
    doc.text('Generado el: ' + new Date().toLocaleDateString('es-CO', {
        weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
    }), 14, 30);

    // KPIs
    const ventas   = document.getElementById('rptVentas')?.textContent   || '$0';
    const gastos   = document.getElementById('rptGastos')?.textContent   || '$0';
    const utilidad = document.getElementById('rptUtilidad')?.textContent || '$0';

    doc.autoTable({
        startY: 38,
        head: [['Indicador', 'Valor']],
        body: [
            ['Total Ventas',  ventas],
            ['Total Gastos',  gastos],
            ['Utilidad Neta', utilidad]
        ],
        headStyles: { fillColor: [37, 99, 235] },
        alternateRowStyles: { fillColor: [240, 245, 255] }
    });

    doc.save('reporte-lulashop-' + new Date().toISOString().split('T')[0] + '.pdf');
    mostrarToast('✅ PDF generado correctamente', 'success');
	
	// =========================================
	// EXPORTAR PDF — Reportes
	// =========================================
	function exportarPDF() {
	    const { jsPDF } = window.jspdf;
	    const doc = new jsPDF();
	    const hoy = new Date().toLocaleDateString('es-CO', {
	        year: 'numeric', month: 'long', day: 'numeric'
	    });

	    doc.setFontSize(20);
	    doc.setTextColor(37, 99, 235);
	    doc.text('LULASHOP', 14, 18);
	    doc.setFontSize(12);
	    doc.setTextColor(80);
	    doc.text('Tienda de Ropa — Reporte Financiero', 14, 25);
	    doc.setFontSize(10);
	    doc.setTextColor(120);
	    doc.text('Generado el: ' + hoy, 14, 31);

	    const ventas   = document.getElementById('rptVentas')?.textContent   || '$0';
	    const gastos   = document.getElementById('rptGastos')?.textContent   || '$0';
	    const utilidad = document.getElementById('rptUtilidad')?.textContent || '$0';

	    doc.autoTable({
	        startY: 38,
	        head: [['Indicador', 'Valor']],
	        body: [
	            ['Total Ventas',  ventas],
	            ['Total Gastos',  gastos],
	            ['Utilidad Neta', utilidad]
	        ],
	        headStyles: { fillColor: [37, 99, 235] },
	        alternateRowStyles: { fillColor: [240, 245, 255] }
	    });

	    doc.save('reporte-lulashop-' + new Date().toISOString().split('T')[0] + '.pdf');
	    mostrarToast('✅ PDF generado correctamente', 'success');
	}
	
}