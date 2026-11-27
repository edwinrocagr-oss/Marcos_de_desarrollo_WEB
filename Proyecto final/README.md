# HelpDesk — proyecto final UTP
Java 17+, Maven, Spring Boot 3.3.3, Thymeleaf, Bootstrap, JPA, PostgreSQL y JJWT 0.12.6.
1. Conservar la BD ticket_management existente o crearla en PostgreSQL.
2. Editar src/main/resources/application.properties con la contraseña local.
3. mvn clean spring-boot:run; abrir http://localhost:8081.
4. admin / AdminDemo2026! y consulta / Consulta2026! se crean si no existen. Cambiar contraseñas de demostración. Registro público crea VIEWER exclusivamente.
5. Los tickets antiguos sin owner_id son visibles solo para administradores; no se asignan automáticamente por nombre. No se borran. Realizar respaldo previo.
6. MySQL alternativo: crear ticket_management y configurar application-mysql.properties; mvn spring-boot:run -Dspring-boot.run.profiles=mysql (en PowerShell entre comillas el argumento -D). No probado.
7. JWT: POST /api/auth/login JSON username/password; usar token de respuesta como Authorization: Bearer TOKEN en /api/tickets. Sesiones para web, JWT para REST. Clave configurable JWT_SECRET, reemplazar antes de publicar; no subir contraseñas ni clave a repositorio público.
8. mvn test ejecuta PortalTest con H2; pruebas anteriores archivadas porque asumían acceso global y usuarios en memoria. No se ejecutaron aquí.

## Verificación manual
Registrar dos cuentas; crear ticket con una, verificar que la otra no puede acceder por URL ni API; admin responde, asigna y cierra; usuario ve respuesta y no puede responder cerrado. Probar creación de admin, desactivación, cambio de contraseña, CSV, categorías, token inválido y expirado. Comprobar persistencia tras reiniciar.

## Alcance
Categorías: alta y listado; perfil: cambio de contraseña. Búsqueda y paginación, resumen de estados y CSV. No incluye correo, adjuntos, recuperación de contraseña, edición de nombre/email ni filtros avanzados. No se ha compilado ni probado en navegador en el entorno de generación.
