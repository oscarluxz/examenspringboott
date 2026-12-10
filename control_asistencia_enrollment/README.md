# Control de asistencia en Enrollment

Este ZIP contiene una implementación de referencia para Spring Boot del requerimiento:
`PATCH /api/workshops/{workshopId}/enrollments/{userId}/attendance`.

## Importante
No se adjuntó el proyecto original, por lo que este paquete usa nombres y estructuras convencionales.
Antes de copiarlo, ajusta:
- el `package` de cada clase;
- los nombres reales de entidades, repositorios, DTO de respuesta y mapper;
- el enum/estados de `Workshop`;
- las firmas de tus excepciones.

No reemplaces tus clases existentes sin comparar su contenido.

## Archivos incluidos
- `entity/Enrollment-attended.snippet.java`: atributo nuevo.
- `dto/AttendanceRequest.java`: record validado.
- `repository/EnrollmentRepository-method.snippet.java`: método de búsqueda.
- `service/EnrollmentAttendanceService.java`: reglas de negocio y actualización.
- `controller/EnrollmentAttendanceController.java`: endpoint protegido para ADMIN.
- `TESTS.md`: escenarios mínimos de prueba.

## Requisitos asumidos
- `Enrollment` tiene relaciones `workshop` y `user`.
- `Workshop` expone `getStatus()`.
- Los estados se llaman `EN_CURSO`, `FINALIZADO`, `PROGRAMADO` y `CANCELADO`.
- Existe un DTO `EnrollmentResponse` y un mapper `EnrollmentMapper`.
- Existen `ResourceNotFoundException` y `BusinessRuleException`.
- Spring Security está configurado para `@PreAuthorize("hasRole('ADMIN')")`.
- Se usa Spring Boot 3 / Jakarta Validation.

## Base de datos
Si usas `ddl-auto=update`, Hibernate puede crear la columna, pero para ambientes controlados se recomienda una migración Flyway/Liquibase. Ejemplo SQL incluido en `migration/V__add_attended_to_enrollment.sql`; cambia el número y nombre según tu historial de migraciones.
