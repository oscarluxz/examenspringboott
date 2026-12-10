# Pruebas del endpoint

Ruta:
`PATCH /api/workshops/{workshopId}/enrollments/{userId}/attendance`

Cuerpo:
```json
{ "attended": true }
```

| Caso | Resultado esperado |
|---|---:|
| ADMIN, inscripción existente, taller EN_CURSO | 200 |
| ADMIN, inscripción existente, taller FINALIZADO | 200 |
| Inscripción inexistente | 404 |
| Taller PROGRAMADO | 409 |
| Taller CANCELADO | 409 |
| Usuario autenticado sin rol ADMIN | 403 |
| `attended: null` | 400 |
| `attended` omitido | 400 |

También prueba enviar `{ "attended": false }` para confirmar que se puede corregir una asistencia previamente marcada.
