# 🛍️ Software Contable — LULASHOP

Sistema contable automatizado con IA integrada, desarrollado para **LulaShop**, 
tienda de ropa para mujer y niños en Colombia.

El usuario registra acciones simples (ventas, compras, pagos, gastos) y el sistema genera automáticamente los asientos contables en doble partida según el **PUC colombiano**. Incluye un asistente de IA local que responde preguntas financieras en lenguaje natural.

---

## 🧰 Stack Tecnológico

| Capa | Tecnología |
|---|---|
| Backend | Java 17 + Spring Boot 4.0.6 |
| Base de datos | MySQL 8.0 |
| IA Local | Ollama + llama3.1 |
| Frontend | HTML5 + Bootstrap 5.3 + Chart.js |
| Build | Gradle |
| Seguridad | Spring Security |

---

## ✨ Funcionalidades Principales

- 📒 **Asientos automáticos** en doble partida al registrar cualquier acción
- 📊 **Dashboard** con ventas, gastos, utilidad y activos del mes en tiempo real
- 📈 **Gráficos** de ventas semanales y balance activos vs pasivos
- 📅 **Libro diario** filtrable por rango de fechas
- 🔄 **Reportes** semanales, mensuales y comparación entre meses
- ✏️ **Editar y eliminar** acciones manteniendo el balance contable
- 🤖 **Chat con IA** que consulta datos reales de la BD y responde en español
- 📴 **100% local** — sin internet, sin servidores externos, sin costos de IA

---

## 🚀 Instalación Rápida

### 1. Clonar el repositorio

```bash
git clone https://github.com/Esneider-afk/Software-Contable---LULASHOP.git
cd Software-Contable---LULASHOP
```

### 2. Crear la base de datos

```bash
mysql -u root -p1234 < src/main/resources/sql/schema.sql
```

### 3. Ejecutar el proyecto

```bash
./gradlew bootRun
```

### 4. Abrir en el navegador

```
http://localhost:9090
```

### 5. Activar el asistente de IA (opcional)

```bash
ollama pull llama3.1
ollama serve
```

> Si Ollama no está activo, el chat responde igualmente con datos de la base de datos.

---

## ⚙️ Configuración

Archivo: `src/main/resources/application.properties`

```properties
server.port=9090
spring.datasource.url=jdbc:mysql://localhost:3306/lulashop
spring.datasource.username=root
spring.datasource.password=1234
ollama.base-url=http://localhost:11434
ollama.model=llama3.1
```

---

## 📁 Estructura del Proyecto

```
src/main/
├── java/com/tiendaderopa/
│   ├── controller/        # Endpoints REST
│   ├── service/           # Lógica de negocio y contabilidad
│   ├── repository/        # Acceso a base de datos
│   ├── entity/            # Entidades JPA (Cuenta, Movimiento, Usuario)
│   ├── dto/               # Objetos de transferencia de datos
│   └── config/            # Seguridad y CORS
└── resources/
    ├── application.properties
    └── static/
        ├── index.html          # Dashboard
        ├── libro-diario.html   # Asientos contables
        ├── reportes.html       # Gráficos y reportes
        ├── css/styles.css
        └── js/app.js
```

---

## 💬 Ejemplos de preguntas al asistente IA

```
¿Cómo van las ventas de esta semana?
¿Cuánto gasté este mes?
¿Cuánto debo a proveedores?
¿Cuál es la utilidad del mes?
¿Cómo voy comparado con el mes pasado?
```

---

## 🐛 Solución de Problemas Comunes

**Error `Name for argument not specified`**

```groovy
// Agregar en build.gradle:
tasks.withType(JavaCompile).configureEach {
    options.compilerArgs << '-parameters'
}
```

**El chat no responde con IA**

```bash
ollama serve
```

**Error de conexión a MySQL**

```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY '1234';
FLUSH PRIVILEGES;
```

---

## 👤 Autor

**Sneider** — Universidad de Tecnologías y Saberes (UTS)
Proyecto de grado · 2026

---

*Desarrollado para* **LulaShop** 🛍️
