# Servicio Técnico · Gestión de Averías y Persistencia Relacional

Aplicación web MVC desarrollada con **Spring Boot**, **Spring Data JPA (Hibernate)**, **Thymeleaf** y **MariaDB/MySQL** para gestionar averías, clientes/usuarios, aparatos y marcas de un servicio técnico.

---

## 1. Descripción del dominio y entidades

El sistema representa la operativa de un servicio técnico de electrodomésticos:

* Los **usuarios** (clientes y personal técnico/administrador) registran o tienen asignadas **averías** con descripción, solución aplicada, coste, importe, estado (`EstadoAveria`) y fecha.
* Los **aparatos** (lavadora, frigorífico, horno, etc.) y las **marcas** (Bosch, Samsung, LG, etc.) mantienen una relación muchos a muchos (`N:M`) para modelar los equipos y fabricantes soportados.
* La integridad referencial entre `Usuario` (`1`) y `Averia` (`N`) se protege mediante `FetchType.LAZY`, ausencia de `CascadeType.REMOVE` / `orphanRemoval = true` y restricción `ON DELETE RESTRICT` en base de datos, impidiendo borrar un usuario que tenga averías asociadas.

### Entidades y relaciones

| Entidad | Tabla | Atributos principales | Relaciones |
| :--- | :--- | :--- | :--- |
| **Usuario** | `usuario` | `id_usuario` (PK), `nombre`, `direccion`, `telefono` (único), `movil`, `email`, `password`, `es_admin`, `mensaje` | `1:N` con `Averia` (`@OneToMany(mappedBy = "usuario", fetch = FetchType.LAZY)`, sin cascada de borrado) |
| **Averia** | `averia` | `id_averia` (PK), `id_usuario` (FK), `electrodomestico`, `marca`, `descripcion_averia`, `solucion`, `coste`, `importe`, `estado`, `fecha` | `N:1` con `Usuario` (`@ManyToOne(fetch = FetchType.LAZY, optional = false)`, `@JoinColumn(name = "id_usuario", nullable = false)`) |
| **Aparato** | `aparato` | `id_aparato` (PK), `nombre`, `slug`, `texto_especifico` | `N:M` con `Marca` (`@ManyToMany(fetch = FetchType.LAZY)`) |
| **Marca** | `marca` | `id_marca` (PK), `nombre`, `slug`, `texto_marca` | `N:M` con `Aparato` (`mappedBy = "marcas"`) |

---

## 2. Base de datos vacía y configuración de variables de entorno

### Script SQL de creación de la base de datos vacía

```sql
CREATE DATABASE IF NOT EXISTS reparaciones_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE reparaciones_db;
```

> Nota: al iniciar la aplicación con la base de datos vacía, `DatosInicialesRunner` puebla automáticamente las tablas de marcas, aparatos, usuarios (incluyendo un usuario sin averías) y averías de ejemplo. La clave foránea `averia.id_usuario -> usuario.id_usuario` debe mantenerse con `ON DELETE RESTRICT` para que el borrado de un usuario con averías devuelva HTTP `409`.

### Configuración de `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`

Configura estas variables de entorno antes de ejecutar la aplicación:

* **Linux / macOS:**

  ```bash
  export DB_URL="jdbc:mariadb://localhost:3306/reparaciones_db"
  export DB_USERNAME="root"
  export DB_PASSWORD="tu_contraseña"
  ./mvnw spring-boot:run
  ```
* **Windows PowerShell:**

  ```powershell
  $env:DB_URL="jdbc:mariadb://localhost:3306/reparaciones_db"
  $env:DB_USERNAME="root"
  $env:DB_PASSWORD="tu_contraseña"
  .\mvnw.cmd spring-boot:run
  ```
* **IDE (IntelliJ IDEA / VS Code / Eclipse):** añade `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en las variables de entorno de tu configuración de ejecución (*Run Configuration*) y arranca la clase principal de Spring Boot.

---

## 3. Rutas principales, capas y acceso a datos

### Rutas principales de la aplicación

| Ruta | Método HTTP | Descripción |
| :--- | :--- | :--- |
| `/averias` | `GET` | Muestra el listado paginado y filtrado de averías junto con el formulario de creación. |
| `/averias` | `POST` | Valida los datos del formulario/DTO y crea una nueva avería; si hay errores vuelve a `averias/index` recargando selectores y estados, y si es válido redirige (`302`) a `/averias`. |
| `/averias/{id}/editar` | `GET` | Recupera la avería indicada para editarla o lanza `RecursoNoEncontradoException` (`404`) si no existe. |
| `/averias/{id}/estado` | `POST` | Actualiza el estado de una avería dentro de una transacción (`@Transactional`). |
| `/usuarios` | `GET` / `POST` | Lista los usuarios con su total de averías asociadas y registra nuevos usuarios comprobando duplicidad de teléfono. |
| `/usuarios/{id}/eliminar` | `POST` | Elimina un usuario sin averías (`302` y redirección a `/usuarios`) o dispara `DataIntegrityViolationException` (`409 Conflict`) si tiene averías asociadas. |
| `/aparatos` (y rutas de marcas/catálogo) | `GET` / `POST` | Gestiona aparatos, marcas y su asociación `N:M`. |

### Capas de la aplicación y tecnologías de acceso a datos

* **Paquete `controlador` (`@Controller`):** atiende las peticiones HTTP, valida entradas con `@Valid` y `BindingResult`, invoca a los servicios y resuelve vistas Thymeleaf o redirecciones (`302`). No consulta repositorios directamente.
* **Paquete `servicio` (`@Service`):** encapsula la lógica de negocio y la demarcación transaccional (`@Transactional` / `@Transactional(readOnly = true)`), utilizando inyección por constructor y principio de responsabilidad única (SRP).
* **Paquete `repositorio`:** interfaces `JpaRepository` encargadas de las consultas, filtros, ordenación y paginación.
* **Paquetes `modelo` y `dto`:** entidades JPA (`Usuario`, `Averia`, `Aparato`, `Marca`, `EstadoAveria`) y objetos de formulario/proyección (`UsuarioForm`, `UsuarioResumenDto`, etc.) que separan la vista de la entidad persistente.
* **Paquetes `excepcion` y `config`:** `RecursoNoEncontradoException`, `ManejadorGlobalException` (`@ControllerAdvice` con respuestas HTTP `404` y `409` y vistas `error/404` / `error/409`) y `DatosInicialesRunner` (`CommandLineRunner` para carga inicial idempotente).
* **Tecnologías de acceso a datos:** **Spring Data JPA -> Hibernate ORM -> JDBC Driver (MariaDB/MySQL)**, con `spring.jpa.open-in-view=false` y `FetchType.LAZY` para garantizar que la lectura de asociaciones lazy ocurra dentro de la transacción de servicio.

---

## 4. Casos del checklist depurados y comprobados

Todos los puntos del checklist de depuración han sido verificados:

* **Controlador (`AveriaController`):**
  * Breakpoint en `crear()`: verificado con datos inválidos que `BindingResult.hasErrors()` es `true` y que se recargan selectores y estados antes de volver a `averias/index`.
  * Pestaña *Red* del navegador: alta válida responde `302` (*Post/Redirect/Get*) y redirige a `/averias`.
  * Probado `GET /averias/99999/editar`: lanza `RecursoNoEncontradoException` y devuelve HTTP `404` con la vista `error/404`.
  * Separación MVC respetada (sin repositorios en el controlador) mediante DTO/formulario de entrada.
* **Servicio (`AveriaService`):**
  * Breakpoint en `cambiarEstado()`: verificado dentro de `@Transactional` y observado el `UPDATE` generado por Hibernate al cerrar el método.
  * Breakpoint en `obtenerParaEditar()`: comprobada la lectura de los datos de `usuario` antes de salir de la transacción con `spring.jpa.open-in-view=false`.
  * Capa de servicio con inyección por constructor y responsabilidad única.
* **Repositorio (`AveriaRepository`):**
  * Pila comprobada: Spring Data JPA -> Hibernate ORM -> JDBC Driver (MariaDB/MySQL).
  * Consola SQL (`show-sql=true`): verificado el listado paginado sin `N+1` y que filtros y ordenación conservan `totalElements` y `totalPages`.
* **Manejo global de errores (`ManejadorGlobalException`):**
  * Breakpoint en `manejarIntegridadReferencial()`: probado eliminar un usuario con averías asociadas -> responde con estado HTTP `409` y vista `error/409`.
  * Probado eliminar un usuario sin averías (*Lucía Libre* con `0` averías) -> borrado correcto y redirección `302` a `/usuarios`.
  * Breakpoint en `manejarNoEncontrado()`: probado ID inexistente -> responde con estado HTTP `404` y vista limpia.