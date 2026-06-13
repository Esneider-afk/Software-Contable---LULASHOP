```markdown
# 🛍️ LulaShop — Sistema Contable con IA Integrada

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen?style=for-the-badge&logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)
![Ollama](https://img.shields.io/badge/Ollama-llama3.1-black?style=for-the-badge)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple?style=for-the-badge&logo=bootstrap)
![License](https://img.shields.io/badge/Licencia-MIT-green?style=for-the-badge)

<br/>

> **Sistema contable automatizado para LulaShop — tienda de ropa para mujer y niños.**
> Genera asientos contables en doble partida de forma automática, visualiza reportes
> financieros en tiempo real y consulta tus finanzas en lenguaje natural con IA local.

<br/>

[Ver Demo](#-uso-del-sistema) · [Reportar Bug](../../issues) · [Solicitar Feature](../../issues)

</div>

---

## 📋 Tabla de Contenidos

- [Descripción General](#-descripción-general)
- [Características](#-características)
- [Tecnologías Utilizadas](#-tecnologías-utilizadas)
- [Arquitectura del Proyecto](#-arquitectura-del-proyecto)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación Paso a Paso](#-instalación-paso-a-paso)
- [Configuración](#-configuración)
- [Estructura de la Base de Datos](#-estructura-de-la-base-de-datos)
- [Uso del Sistema](#-uso-del-sistema)
- [API REST](#-api-rest)
- [Asistente de IA](#-asistente-de-ia)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Autores](#-autores)
- [Licencia](#-licencia)

---

## 📌 Descripción General

**LulaShop Sistema Contable** es una aplicación web de escritorio (localhost)
desarrollada a medida para la tienda **LulaShop**, negocio colombiano dedicado
a la reventa de ropa para mujer y niños con punto físico y registro en el RUT.

El sistema está pensado para usuarios **sin conocimientos contables previos**.
El operario solo registra lo que hizo (vendí, compré, pagué, gasté) y el software
genera automáticamente los **asientos contables en doble partida** siguiendo el
**Plan Único de Cuentas (PUC) colombiano**.

Adicionalmente, integra un **asistente de inteligencia artificial local**
(Ollama + llama3.1) que permite consultar el estado financiero del negocio
en lenguaje natural, como si se le hablara a un contador disponible las 24 horas,
completamente offline y sin costo adicional.

> 📚 Proyecto desarrollado como **trabajo de grado** en la
> Universidad de Tecnologías y Saberes — UTS.

---

## ✨ Características

### 🧾 Contabilidad Automática
- Generación automática de **asientos en doble partida** (débito / crédito)
- Soporte para múltiples tipos de transacción:
  - 🛍️ Venta de contado — Ropa Mujer
  - 👗 Venta de contado — Ropa Niños
  - 💳 Venta a crédito (mujer y niños)
  - 📦 Compra de mercancía (mujer y niños)
  - 💰 Pago a proveedores
  - 💸 Gastos operativos (arriendo, salarios, servicios, publicidad)
- Catálogo de cuentas basado en el **PUC colombiano** (25 cuentas preconfiguradas)
- Referencia única por asiento (`AST-XXXXXXXX`) para trazabilidad completa
- **Edición** de acciones completas: modifica concepto, fecha y monto manteniendo
  el balance contable
- **Eliminación** de acciones completas: borra todos los movimientos asociados
  al asiento seleccionado

### 📊 Reportes y Visualización
- **Dashboard** con 4 KPIs en tiempo real:
  - Total ventas del mes
  - Total gastos del mes
  - Utilidad neta del mes
  - Total activos
- **Gráfico de barras** con ventas diarias de la semana actual
- **Gráfico de dona** con balance Activos vs Pasivos
- **Libro diario** filtrable por rango de fechas con totales automáticos
- Reporte **semanal** con ventas y gastos de la semana
- Reporte **mensual** con ventas, gastos y utilidad del mes
- **Comparación** mes actual vs mes anterior con variación porcentual
- Diseño 100% **responsive** (PC, tablet y móvil)

### 🤖 Asistente de IA Local
- Chat flotante disponible en todas las páginas del sistema
- Conectado a **Ollama** corriendo en localhost — sin internet, sin costos, sin límites
- Consulta datos **reales** de la base de datos en cada respuesta
- Responde preguntas en **español** con formato amigable
- Modo offline: si Ollama no está activo, responde directamente con los datos de la BD

### 🔐 Seguridad
- Spring Security configurado
- CSRF deshabilitado para API REST
- CORS configurado para peticiones del frontend
- Acceso local únicamente (localhost)

---

## 🛠️ Tecnologías Utilizadas

| Capa | Tecnología | Versión |
|---|---|---|
| Backend | Java | 17 |
| Framework | Spring Boot | 4.0.6 |
| Build Tool | Gradle | 8.x |
| Persistencia | Spring Data JPA / Hibernate | - |
| Base de Datos | MySQL | 8.0 |
| Seguridad | Spring Security | 7.x |
| IA Local | Ollama + llama3.1 | Latest |
| HTTP Client | Spring WebFlux (WebClient) | - |
| Frontend | HTML5 + CSS3 + JavaScript | ES2020 |
| UI Framework | Bootstrap | 5.3 |
| Iconos | Bootstrap Icons | 1.11 |
| Gráficos | Chart.js | 4.x |
| Servidor | Apache Tomcat (embebido) | 11.x |

---

## 🏗️ Arquitectura del Proyecto

```
LulaShop usa una arquitectura MVC en capas:

┌─────────────────────────────────────────────┐
│              FRONTEND (Browser)              │
│   HTML + Bootstrap 5 + Chart.js + JS        │
│   index.html / libro-diario.html /           │
│   reportes.html                              │
└──────────────────┬──────────────────────────┘
                   │ HTTP REST (JSON)
                   │ localhost:9090/api
┌──────────────────▼──────────────────────────┐
│           SPRING BOOT BACKEND                │
│                                             │
│  Controllers  →  Services  →  Repositories  │
│                                             │
│  AsientoController   AsientoService         │
│  ReporteController   ReporteService         │
│  MovimientoController ChatService           │
│  ChatController                             │
└──────────┬───────────────────┬──────────────┘
           │                   │
┌──────────▼──────┐   ┌────────▼─────────────┐
│   MySQL 8.0     │   │   Ollama (local)      │
│                 │   │   localhost:11434     │
│  cuenta         │   │   modelo: llama3.1   │
│  movimiento     │   └──────────────────────┘
│  usuario        │
└─────────────────┘
```

**Flujo de una transacción:**
```
Usuario registra "Venta $50.000"
        ↓
AsientoController recibe POST /api/accion
        ↓
AsientoService genera asientos automáticos:
  → DÉBITO:  Caja General          $50.000
  → CRÉDITO: Ventas Ropa Mujer     $50.000
        ↓
MovimientoRepository guarda en MySQL
        ↓
Dashboard se actualiza en tiempo real
```

---

## 📦 Requisitos Previos

Antes de instalar, asegúrate de tener:

| Herramienta | Versión mínima | Descarga |
|---|---|---|
| Java JDK | 17 | [adoptium.net](https://adoptium.net) |
| MySQL Server | 8.0 | [mysql.com](https://dev.mysql.com/downloads/) |
| Gradle | 8.x (o usar wrapper) | Incluido en el proyecto |
| Ollama *(opcional)* | Latest | [ollama.com](https://ollama.com) |
| Git | Cualquiera | [git-scm.com](https://git-scm.com) |

---

## 🚀 Instalación Paso a Paso

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/lulashop-contable.git
cd lulashop-contable
```

### 2. Configurar MySQL

```bash
# Iniciar MySQL e ingresar como root
mysql -u root -p

# Si es primera vez y no tiene contraseña:
ALTER USER 'root'@'localhost' IDENTIFIED BY '1234';
FLUSH PRIVILEGES;
```

Luego ejecutar el script de base de datos:

```bash
mysql -u root -p1234 < src/main/resources/sql/schema.sql
```

O manualmente en el cliente MySQL, copiar y ejecutar el contenido
del archivo `schema.sql`.

### 3. Verificar la configuración

Abrir `src/main/resources/application.properties` y confirmar:

```properties
server.port=9090
spring.datasource.url=jdbc:mysql://localhost:3306/lulashop
spring.datasource.username=root
spring.datasource.password=1234
ollama.base-url=http://localhost:11434
ollama.model=llama3.1
```

### 4. Compilar y ejecutar

```bash
# Con el wrapper de Gradle (recomendado, no requiere Gradle instalado)
./gradlew bootRun

# En Windows:
gradlew.bat bootRun

# O compilar y ejecutar el JAR:
./gradlew build
java -jar build/libs/lulashop-0.0.1-SNAPSHOT.jar
```

### 5. Instalar Ollama *(opcional pero recomendado)*

```bash
# Linux / Mac:
curl -fsSL https://ollama.com/install.sh | sh

# Windows: descargar instalador desde https://ollama.com/download

# Descargar el modelo de IA:
ollama pull llama3.1

# Iniciar el servidor de Ollama:
ollama serve
```

> ⚠️ Si no instalas Ollama, el chat igualmente funciona respondiendo
> directamente con los datos de la base de datos, sin pasar por la IA.

### 6. Acceder al sistema

Abre tu navegador y ve a:

```
http://localhost:9090
```

---

## ⚙️ Configuración

### `application.properties`

```properties
# ==============================
# SERVIDOR
# ==============================
server.port=9090

# ==============================
# BASE DE DATOS
# ==============================
spring.datasource.url=jdbc:mysql://localhost:3306/lulashop?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=1234
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# ==============================
# JPA / HIBERNATE
# ==============================
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# ==============================
# OLLAMA (IA LOCAL)
# ==============================
ollama.base-url=http://localhost:11434
ollama.model=llama3.1

# ==============================
# LOGS
# ==============================
logging.level.com.tiendaderopa=INFO
```

### `build.gradle` — flag importante

```groovy
// Requerido para que Spring Boot resuelva
// los nombres de @PathVariable correctamente
tasks.withType(JavaCompile).configureEach {
    options.compilerArgs << '-parameters'
}
```

---

## 🗄️ Estructura de la Base de Datos

### Diagrama de tablas

```
┌──────────────────┐       ┌───────────────────────────┐
│     cuenta       │       │        movimiento          │
├──────────────────┤       ├───────────────────────────┤
│ id (PK)          │◄──────│ id (PK)                   │
│ codigo (UNIQUE)  │       │ fecha                     │
│ nombre           │       │ concepto                  │
│ tipo (ENUM)      │       │ debe (DECIMAL 15,2)        │
│ naturaleza(ENUM) │       │ haber (DECIMAL 15,2)       │
│ activa           │       │ cuenta_id (FK)            │
└──────────────────┘       │ asiento_ref               │
                           └───────────────────────────┘

┌──────────────────┐
│     usuario      │
├──────────────────┤
│ id (PK)          │
│ nombre           │
│ email (UNIQUE)   │
│ password         │
│ activo           │
└──────────────────┘
```

### Tipos de cuenta (PUC colombiano)

| Tipo | Naturaleza | Ejemplos |
|---|---|---|
| `ACTIVO` | Débito | Caja, Bancos, Inventario, Equipos |
| `PASIVO` | Crédito | Proveedores, IVA por pagar, Préstamos |
| `PATRIMONIO` | Crédito | Capital social, Utilidades |
| `INGRESO` | Crédito | Ventas ropa mujer, Ventas ropa niños |
| `COSTO_VENTA` | Débito | Costo de ventas mujer, Costo de ventas niños |
| `GASTO` | Débito | Salarios, Arriendo, Servicios públicos |

### Cuentas PUC preconfiguradas

| Código | Nombre | Tipo |
|---|---|---|
| 110505 | Caja General | ACTIVO |
| 111005 | Bancos - Cuenta Corriente | ACTIVO |
| 111505 | Bancos - Cuenta de Ahorros | ACTIVO |
| 130505 | Clientes | ACTIVO |
| 140505 | Mercancías (Inventario Ropa Mujer) | ACTIVO |
| 140510 | Mercancías (Inventario Ropa Niños) | ACTIVO |
| 220505 | Proveedores Nacionales | PASIVO |
| 236585 | IVA por Pagar | PASIVO |
| 250505 | Préstamos Bancarios | PASIVO |
| 310505 | Capital Social | PATRIMONIO |
| 413505 | Ventas Ropa Mujer | INGRESO |
| 413510 | Ventas Ropa Niños | INGRESO |
| 613505 | Costo de Ventas Ropa Mujer | COSTO_VENTA |
| 613510 | Costo de Ventas Ropa Niños | COSTO_VENTA |
| 510505 | Salarios y Prestaciones | GASTO |
| 511005 | Arriendo Local | GASTO |
| 511505 | Servicios Públicos | GASTO |
| 513505 | Publicidad y Propaganda | GASTO |
| 519005 | Gastos Varios | GASTO |

---

## 💻 Uso del Sistema

### Registrar una acción

1. Ir al **Dashboard** → clic en **"Registrar Acción"**
2. Seleccionar el tipo de transacción:

| Tipo | Cuándo usarlo |
|---|---|
| 🛍️ Venta Ropa Mujer | Cuando vendiste ropa de mujer |
| 👗 Venta Ropa Niños | Cuando vendiste ropa de niños |
| 📦 Compra Mercancía | Cuando recibiste mercancía de proveedor |
| 💳 Pago a Proveedor | Cuando pagaste una deuda a proveedor |
| 💸 Gasto Operativo | Arriendo, servicios, salarios, publicidad |

3. Ingresar monto, fecha y concepto
4. Clic en **"Registrar Asiento"**

El sistema genera automáticamente los asientos contables.

### Editar una acción

1. En el **Dashboard** o **Libro Diario**, clic en el ícono ✏️ de la fila
2. Modificar concepto, fecha o monto
3. Clic en **"Guardar Cambios"**

> Se actualizan todos los movimientos del asiento manteniendo el balance.

### Eliminar una acción

1. Clic en el ícono 🗑️ de la fila correspondiente
2. Confirmar en el diálogo de confirmación

> Se eliminan todos los movimientos (débito y crédito) asociados al asiento.

### Navegar por el sistema

| Página | URL | Descripción |
|---|---|---|
| Dashboard | `localhost:9090` | KPIs, gráficos, últimos movimientos |
| Libro Diario | `localhost:9090/libro-diario.html` | Todos los asientos filtrados por fecha |
| Reportes | `localhost:9090/reportes.html` | Gráficos semanales, mensuales y comparativos |

---

## 🔌 API REST

Base URL: `http://localhost:9090/api`

### Acciones contables

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/accion` | Registrar nueva acción (genera asientos) |

**Body ejemplo:**
```json
{
  "tipo": "venta-mujer",
  "monto": 50000,
  "costo": 30000,
  "tipoVenta": "contado",
  "fecha": "2026-06-10",
  "concepto": "Venta de 3 blusas"
}
```

**Tipos válidos:** `venta-mujer`, `venta-ninos`, `compra-mujer`,
`compra-ninos`, `pago-proveedor`, `gasto`

### Movimientos

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/movimientos/asiento/{ref}` | Obtener movimientos de una acción |
| `PUT` | `/movimientos/asiento/{ref}` | Editar acción completa |
| `DELETE` | `/movimientos/asiento/{ref}` | Eliminar acción completa |

**Body PUT ejemplo:**
```json
{
  "concepto": "Venta de 5 blusas corregido",
  "fecha": "2026-06-10",
  "monto": 75000
}
```

### Reportes

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/reportes/dashboard` | KPIs y datos del dashboard |
| `GET` | `/reportes/semana` | Reporte semana actual |
| `GET` | `/reportes/mes` | Reporte mes actual |
| `GET` | `/reportes/comparacion` | Comparación mes actual vs anterior |
| `GET` | `/reportes/libro-diario` | Movimientos por rango de fechas |

**Parámetros libro diario:**
```
GET /reportes/libro-diario?inicio=2026-06-01&fin=2026-06-30
```

### Chat IA

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/chat` | Enviar pregunta al asistente |

**Body:**
```json
{
  "pregunta": "¿Cómo van las ventas de esta semana?"
}
```

**Respuesta:**
```json
{
  "respuesta": "Las ventas de esta semana suman $450.000 COP..."
}
```

---

## 🤖 Asistente de IA

El chat flotante (ícono 🤖 en la esquina inferior derecha) permite
consultar las finanzas en lenguaje natural.

### Preguntas de ejemplo

```
¿Cómo van las ventas de esta semana?
¿Cuánto gasté este mes?
¿Cuál es la utilidad del mes?
¿Cuánto debo a proveedores?
¿Cuánto tengo en activos?
¿Cómo voy comparado con el mes pasado?
¿Cuánto gasté en arriendo?
¿Cuánto vendí en ropa de niños?
```

### Cómo funciona

```
Pregunta del usuario
       ↓
ChatService extrae datos reales de MySQL
(ventas semana, ventas mes, gastos, activos, pasivos...)
       ↓
Construye prompt con contexto financiero real
       ↓
Envía a Ollama (localhost:11434) → llama3.1
       ↓
Respuesta en español con números reales
       ↓
Si Ollama no está disponible:
→ Responde directamente con los datos de MySQL
```

---

## 📁 Estructura del Proyecto

```
lulashop-contable/
├── build.gradle
├── settings.gradle
├── README.md
└── src/
    └── main/
        ├── java/com/tiendaderopa/
        │   ├── TiendaRopaApplication.java
        │   ├── config/
        │   │   ├── SecurityConfig.java
        │   │   └── WebConfig.java
        │   ├── controller/
        │   │   ├── AsientoController.java
        │   │   ├── ChatController.java
        │   │   ├── MovimientoController.java
        │   │   └── ReporteController.java
        │   ├── dto/
        │   │   └── VentaDiariaDTO.java
        │   ├── entity/
        │   │   ├── Cuenta.java
        │   │   ├── Movimiento.java
        │   │   └── Usuario.java
        │   ├── repository/
        │   │   ├── CuentaRepository.java
        │   │   └── MovimientoRepository.java
        │   └── service/
        │       ├── AsientoService.java
        │       ├── ChatService.java
        │       └── ReporteService.java
        └── resources/
            ├── application.properties
            ├── sql/
            │   └── schema.sql
            └── static/
                ├── index.html
                ├── libro-diario.html
                ├── reportes.html
                ├── css/
                │   └── styles.css
                └── js/
                    └── app.js
```

---

## 🐛 Problemas Conocidos y Soluciones

### Error: `Name for argument not specified`
**Causa:** Gradle no compila nombres de parámetros por defecto.
**Solución:** Agregar al `build.gradle`:
```groovy
tasks.withType(JavaCompile).configureEach {
    options.compilerArgs << '-parameters'
}
```

### El chat dice "Error de conexión"
**Causa:** Ollama no está corriendo.
**Solución:**
```bash
ollama serve
```
El sistema responde igualmente con datos de la BD sin Ollama.

### La gráfica muestra un solo bloque azul
**Causa:** El endpoint devolvía `Object[]` en lugar de un DTO serializable.
**Solución:** Usar `VentaDiariaDTO` con campos `fecha` y `total` en el query JPQL.

### MySQL: `Access denied for user 'root'`
**Solución:**
```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY '1234';
FLUSH PRIVILEGES;
```

---

## 👤 Autores

**Desarrollado por:** Sneider  
**Institución:** Universidad de Tecnologías y Saberes — UTS  
**Cliente:** LulaShop — Tienda de ropa para mujer y niños  
**Año:** 2026  

---

## 📄 Licencia

Este proyecto está bajo la licencia **MIT**.
Puedes usarlo, modificarlo y distribuirlo libremente
citando al autor original.

```
MIT License — Copyright (c) 2026 Sneider / UTS
```

---

<div align="center">

Hecho con ❤️ para **LulaShop** 🛍️

*"La contabilidad nunca fue tan fácil"*

</div>
```
