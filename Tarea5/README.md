# Tarea 5 — Desarrollo Web (Spring Boot + Spring Security)

Este repositorio corresponde a la implementación de la **Tarea 5**, desarrollada sobre el proyecto base en **Spring Boot** con **Java 17+**, **JPA** y **Thymeleaf**, incorporando autenticación y autorización con **Spring Security**, gestión y eliminación lógica de registros de avistamientos con auditoría, consulta de logs y estadísticas públicas.

## Funcionalidades implementadas

- **Administrador de registros (`/admin-registros`)**:
  - Despliega la galería de registros asociados a avistamientos ordenados de más reciente a más antiguo según la fecha y hora del avistamiento (`fecha_hora` en `avistamiento`).
  - Muestra cada registro junto con la fecha y hora del avistamiento, el nombre de la comuna del voluntario (`nombre` en `comuna` según `comuna_id` en `voluntario`) y el correo electrónico del voluntario (`email` en `voluntario`).
  - Permite marcar un registro como eliminado solicitando un motivo obligatorio (entre **5 y 200 caracteres**). Al confirmar, actualiza el estado del registro a `1` en la base de datos e inserta en la tabla `log` el mensaje:
    `eliminado registro {id-registro} por usuario admin, motivo: {motivo}`
  - Acceso restringido mediante Spring Security exclusivamente al usuario `cc5002` con contraseña `examen2026-2`.

- **Visor de mensajes de log (`/mensajes-log`)**:
  - Permite el acceso autenticado mediante Spring Security a los usuarios `cc5002` (`examen2026-2`) y `auditor` (`log-auditor`).
  - Muestra todo el contenido de la tabla `log` (`id`, `fecha` y `mensaje`), ordenado desde el registro más reciente al más antiguo.

- **Estadísticas de registros (`/estadisticas-registros`)**:
  - Vista de acceso público que presenta un gráfico con el total de registros vigentes y el total de registros eliminados.

## Decisiones y notas para la corrección

- **Archivos estáticos de registros**: Los archivos asociados a los registros se sirven desde `src/main/resources/static/uploads/` bajo la ruta `/uploads/...`, asegurando la carga directa en la galería administrativa.
- **Base de datos y auditoría**: Se aplicaron las modificaciones de esquema correspondientes en la base de datos (columna de estado de eliminación en `registro` y tabla `log` para trazabilidad de eliminaciones).
- **Seguridad y control de accesos**: Las rutas protegidas (`/admin-registros` y `/mensajes-log`) se configuraron con Spring Security según los roles/usuarios exigidos en el enunciado, dejando `/estadisticas-registros` abierta de forma pública.
- **Interfaz y validación**: Las vistas y estilos fueron revisados para mantener compatibilidad en navegadores y soporte en resolución mínima `1024x768`, cuidando la validez HTML5/CSS.