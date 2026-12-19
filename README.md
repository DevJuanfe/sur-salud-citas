# Sur Salud: sistema de gestión de citas médicas en la nube

API REST construida con Spring Boot 3.4, arquitectura MVC en capas, Spring Data JPA (Hibernate), base de datos H2 y documentación interactiva con Swagger (Springdoc OpenAPI).

Asignatura: Lenguajes de Programación para Aplicaciones en la Nube, Politécnico Internacional.
Estudiante: Juan Felipe Ardila Salazar.

## Requisitos

- JDK 17 o superior
- Apache Maven 3.9 o superior (o el Maven integrado de IntelliJ IDEA)
- Docker (solo si se desea probar la imagen localmente)

## Ejecución local

```bash
mvn clean package
java -jar target/sur-salud-citas.jar
```

| Recurso | URL local |
| --- | --- |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Especificación OpenAPI | http://localhost:8080/v3/api-docs |
| Consola H2 | http://localhost:8080/h2-console |
| Estado del servicio | http://localhost:8080/actuator/health |

Datos de conexión de la consola H2: JDBC URL `jdbc:h2:mem:sursalud`, usuario `sa`, contraseña vacía.

## Estructura del proyecto

```text
src/main/java/com/sursalud/citas
├── config        Configuración de OpenAPI y reloj de la aplicación
├── controller    Capa de presentación (endpoints REST)
├── dto           Objetos de transferencia con validaciones
├── exception     Excepciones de negocio y manejador global de errores
├── mapper        Conversión entidad a DTO
├── model         Entidades JPA (Paciente, Medico, Cita, EstadoCita)
├── repository    Acceso a datos con Spring Data JPA
├── seed          Datos semilla iniciales
└── service       Lógica de negocio y reglas de agendamiento
```

## Endpoints

| Método | Ruta | Descripción |
| --- | --- | --- |
| GET | /pacientes | Consultar pacientes (filtro opcional `documento`) |
| GET | /pacientes/{id} | Consultar paciente |
| GET | /pacientes/{id}/citas | Historial de citas del paciente |
| POST | /pacientes | Crear paciente |
| PUT | /pacientes/{id} | Actualizar paciente |
| DELETE | /pacientes/{id} | Eliminar paciente sin citas |
| GET | /medicos | Consultar médicos (filtros `especialidad`, `activos`) |
| GET | /medicos/{id} | Consultar médico |
| POST | /medicos | Crear médico |
| PUT | /medicos/{id} | Actualizar médico |
| PATCH | /medicos/{id}/disponibilidad | Activar, inactivar o cambiar franja de atención |
| DELETE | /medicos/{id} | Eliminar médico sin citas |
| GET | /medicos/{id}/agenda | Agenda del médico en una fecha |
| GET | /medicos/{id}/horarios-disponibles | Bloques libres en una fecha |
| GET | /medicos/{id}/pacientes | Pacientes del médico |
| GET | /citas | Consultar citas (filtros `pacienteId`, `medicoId`, `fecha`, `estado`) |
| GET | /citas/{id} | Consultar cita |
| POST | /citas | Crear cita |
| PUT | /citas/{id} | Reprogramar cita |
| PATCH | /citas/{id}/estado | Cambiar estado |
| DELETE | /citas/{id} | Cancelar cita (borrado lógico) |
| DELETE | /citas/{id}/definitivo | Eliminar cita cancelada (borrado físico) |
| GET | /reportes/resumen | Reporte administrativo por rango de fechas |
| GET | /reportes/ocupacion | Ocupación de agendas por médico |

## Despliegue en Render

1. Publicar el proyecto en un repositorio de GitHub.
2. En https://dashboard.render.com seleccionar New, luego Web Service, y conectar el repositorio.
3. Elegir Language: Docker, Branch: main, Instance Type: Free.
4. En Advanced, definir Health Check Path: `/actuator/health`.
5. Crear el servicio y esperar el mensaje de despliegue exitoso.
6. Abrir `https://<nombre-servicio>.onrender.com/swagger-ui.html`.

También puede usarse el archivo `render.yaml` desde New, luego Blueprint.

## Variables de entorno

| Variable | Valor por defecto | Uso |
| --- | --- | --- |
| PORT | 8080 | Puerto HTTP (Render lo asigna automáticamente) |
| DB_URL | jdbc:h2:mem:sursalud | URL JDBC |
| DB_USERNAME | sa | Usuario de base de datos |
| DB_PASSWORD | (vacío) | Contraseña de base de datos |
| H2_CONSOLE_ENABLED | true | Habilita la consola H2 |
| SEED_ENABLED | true | Carga los datos semilla |
