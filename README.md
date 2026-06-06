# Sistema de Gestión de Ventas e Inventario - El Buen Precio S.A.C.

Sistema de escritorio Java para la gestión de ventas, inventario y control de distribución diseñado para la Distribuidora "El Buen Precio" S.A.C. en Lima, Perú.

## Requisitos del Sistema

- **Sistema Operativo:** Windows 10 o superior (también compatible con Linux/macOS con JRE)
- **Java Runtime:** JRE 17 LTS o superior
- **Base de Datos:** MySQL 8.0 o superior
- **Memoria RAM:** Mínimo 2 GB, recomendado 4 GB
- **Resolución de Pantalla:** Mínimo 1366x768

## Tecnologías Utilizadas

| Capa         | Tecnología      | Versión   |
|-------------|----------------|-----------|
| Lenguaje    | Java SE        | 17 LTS    |
| GUI         | Java Swing     | -         |
| BD          | MySQL          | 8.0+      |
| Conector    | MySQL Connector/J | 8.x    |
| Build Tool  | Apache Maven   | 3.9+      |
| Seguridad   | jBCrypt        | 0.4       |
| PDF         | iText 7        | 7.2.x     |
| Excel       | Apache POI     | 5.2.x     |
| Tests       | JUnit          | 5.10.x    |
| Logs        | SLF4J + Logback | 2.x      |

## Estructura del Proyecto

```
sistema-ventas/
├── src/main/java/com/elbuenprecio/sistema/
│   ├── Main.java                     # Punto de entrada
│   ├── controller/                   # Controladores (lógica de negocio)
│   ├── dao/                          # Acceso a datos (JDBC)
│   ├── model/                        # Entidades del dominio (POJOs)
│   ├── view/                         # Interfaces de usuario (Swing)
│   │   └── componentes/              # Componentes reutilizables
│   └── util/                         # Utilidades
├── src/main/resources/
│   ├── db.properties                 # Configuración BD
│   └── logback.xml                   # Configuración logs
├── src/test/java/                    # Pruebas unitarias
├── scripts/sql/
│   ├── schema.sql                    # DDL completo
│   ├── data_inicial.sql              # Datos iniciales
│   └── backup.sql                    # Script de respaldo
├── pom.xml                           # Configuración Maven
└── README.md
```

## Instalación

### 1. Instalar MySQL y crear la base de datos

1. Instale MySQL 8.0+ si no lo tiene.
2. Abra una terminal y ejecute:
   ```bash
   mysql -u root -p < scripts/sql/schema.sql
   mysql -u root -p < scripts/sql/data_inicial.sql
   ```
3. Cree el usuario de aplicación (opcional pero recomendado):
   ```sql
   CREATE USER 'app_elbuen_precio'@'localhost' IDENTIFIED BY 'app_password';
   GRANT ALL PRIVILEGES ON elbuen_precio_db.* TO 'app_elbuen_precio'@'localhost';
   FLUSH PRIVILEGES;
   ```

### 2. Configurar conexión a la base de datos

Edite el archivo `src/main/resources/db.properties` con sus credenciales:

```properties
db.url=jdbc:mysql://localhost:3306/elbuen_precio_db?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true
db.usuario=app_elbuen_precio
db.password=app_password
```

### 3. Compilar y ejecutar

```bash
# Compilar el proyecto
mvn clean package

# Ejecutar el JAR
java -jar target/sistema-ventas-1.0.0.jar
```

## Usuario Inicial

| Usuario | Contraseña | Rol          |
|---------|-----------|--------------|
| admin   | Admin1234 | Administrador |

## Módulos del Sistema

1. **Login y Roles** - Autenticación con BCrypt, roles: admin, vendedor, almacenero
2. **Dashboard** - KPIs del día, alertas de stock, últimas ventas
3. **Registro de Ventas (POS)** - Búsqueda de productos, carrito de compras, método de pago
4. **Gestión de Productos** - CRUD con eliminación lógica y búsqueda en tiempo real
5. **Control de Inventario** - Entradas/salidas/mermas, semáforo de colores, alertas
6. **Gestión de Clientes** - CRUD con validación DNI, historial de compras
7. **Gestión de Proveedores** - CRUD con validación RUC
8. **Reportes** - Ventas por período, productos más vendidos, movimientos; exportación PDF/Excel
9. **Cierre de Caja** - Resumen diario por método de pago

## Respaldo de Base de Datos

Ejecute el script de respaldo incluido:

**Windows:**
```bash
scripts\backup.bat
```

**Manual:**
```bash
mysqldump -u app_elbuen_precio -p elbuen_precio_db > backup_%DATE%.sql
```

## Solución de Problemas

**Error: "No se encontró el archivo db.properties"**
- Asegúrese de que el archivo esté en `src/main/resources/db.properties`
- Verifique que el classpath incluya resources

**Error: "Access denied for user"**
- Verifique las credenciales en db.properties
- Ejecute el GRANT mencionado en la instalación

**Error de conexión MySQL**
- Verifique que MySQL esté ejecutándose: `net start mysql`
- Verifique que el puerto 3306 esté abierto
- Pruebe la conexión con: `mysql -u app_elbuen_precio -p -h localhost`

**La interfaz se ve pequeña**
- El sistema está diseñado para resolución mínima de 1366x768
- Ajuste la escala de Windows al 100%

## Licencia

Este software es propiedad de Distribuidora "El Buen Precio" S.A.C.
Desarrollado para el Curso Integrador de Sistemas Software.
