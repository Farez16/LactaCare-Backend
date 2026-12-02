# LactaCare Backend: API REST en Spring Boot para lactarios institucionales

[![Pruebas](https://github.com/Farez16/LactaCare-Backend/actions/workflows/pruebas.yml/badge.svg)](https://github.com/Farez16/LactaCare-Backend/actions/workflows/pruebas.yml)

Backend de **LactaCare**, un sistema para gestionar los lactarios (salas de lactancia) de una institución: reservas de cubículos, registro de la extracción de leche, ubicación de cada contenedor en un refrigerador, retiro, reportes y un asistente con IA. Da servicio a la [app Android](https://github.com/Farez16/Lacta-Care-APP) y al frontend web del proyecto.

Proyecto académico de la materia **Desarrollo de Aplicaciones Móviles (M4A)** del Instituto Superior Tecnológico del Azuay, desarrollado de diciembre de 2025 a enero de 2026 por un equipo de 8 personas: 2 en la app móvil, 3 en el frontend web y 3 en el backend. El backend lo hizo un **equipo de 3 personas**; yo colaboré en la integración con la app móvil y en el asistente con IA. Se publica con permiso del equipo.

## Qué hace

| Área | Funciones |
| --- | --- |
| Autenticación | Login con correo y contraseña o con Google (validación del ID Token), JWT, registro de pacientes, recuperación de contraseña con código por correo y contraseña temporal para el personal |
| Pacientes | Perfil, bebé, contactos de emergencia, reservas y su inventario de leche |
| Personal y administración | Empleados con horarios y días laborables, roles, instituciones, lactarios con cubículos y ubicación, refrigeradores y alertas de temperatura |
| Leche materna | Atenciones, contenedores con fecha de caducidad, ubicación por piso, fila y columna, solicitudes de retiro y una tarea programada que marca los caducados cada hora |
| Asistente con IA | Chat con Gemini que responde con los PDF cargados por el administrador y con la lista de lactarios, incluida la sala más cercana a la ubicación de la usuaria |
| App móvil (`MOVIL/`) | 14 endpoints `/api/movil/**` pensados para las pantallas de la app: agenda y estadísticas del médico, atención completa, inventario, reservas, cubículos y perfil |

En total son unos 175 endpoints REST sobre 24 entidades JPA. Con el backend corriendo, la documentación está en `http://localhost:8080/swagger-ui/index.html`.

## Arquitectura

```mermaid
flowchart LR
    APP[App Android] --> API
    WEB[Frontend web] --> API
    subgraph API[Spring Boot]
        C[Controladores REST y MOVIL/] --> S[Servicios]
        S --> D[DAOs Spring Data JPA]
    end
    D --> DB[(MySQL)]
    S --> G[API de Gemini]
    S --> M[Correo SMTP]
    S --> GA[Google: verificación del ID Token]
```

## Stack

| Tecnología | Versión |
| --- | --- |
| Java | 21 |
| Spring Boot (Web, Data JPA, Security, Mail, Validation) | 3.4.0 |
| MySQL | 8 |
| JJWT | 0.12.6 |
| Google API Client (login con Google) | 2.7.0 |
| Apache PDFBox (texto de los PDF del asistente) | 2.0.33 |
| springdoc-openapi (Swagger UI) | 2.7.0 |
| Lombok y Maven | |

## Cómo ejecutarlo

1. Levanta MySQL con Docker (las credenciales del archivo son de ejemplo):

   ```bash
   docker compose up -d
   ```

2. Copia `src/main/resources/application-example.properties` a `src/main/resources/application.properties` (ese archivo no se versiona) y completa lo que necesites: clave de Gemini, correo SMTP y credenciales de Google. Con los valores de ejemplo el backend arranca, pero el chat, el correo y el login con Google no funcionan.

3. Arranca el backend. La primera vez, Hibernate crea las tablas:

   ```bash
   mvn spring-boot:run
   ```

4. Opcional: carga los datos de ejemplo, todos ficticios:

   ```bash
   docker exec -i lactacare-mysql mysql -ulactacare -pcambiar-esta-clave lactacare < datos-ejemplo/datos-ejemplo.sql
   ```

   Usuarios: `paciente@lactacare.test`, `medico@lactacare.test` y `admin@lactacare.test`, con la contraseña `Demo1234`.

5. Para la app en el emulador de Android, usa `BACKEND_URL=http://10.0.2.2:8080/`.

## Pruebas

```bash
mvn test
```

No necesitan MySQL ni `application.properties`: usan una base H2 en memoria y el perfil `test` (`src/test/resources/application-test.properties`).

- **Seguridad de la API** (`SeguridadApiTest`, MockMvc con la cadena real de Spring Security): sin token o con un token alterado se responde 401; con un rol sin permiso, 403; y una paciente recibe 403 si pide el perfil, el inventario o las reservas de otra.
- **Servicios:** inicio de sesión y registro (`AuthenticationServiceTest`), choques de horario y bloques disponibles de las reservas (`ReservaServiceImplTest`) y la tarea que marca la leche caducada (`ContenedorScheduledTaskTest`).

## Mi parte

Fui Scrum Master del equipo móvil y desarrollador de la app. En el backend me encargué de:

- **Integración con la app móvil:** el paquete `MOVIL/`, con los controladores, DTOs y endpoints que la app necesitaba y faltaban (agenda y estadísticas del médico, registro de una atención completa con sus contenedores, inventario, solicitudes de retiro, cubículos, reservas y perfil), y la tarea programada que marca los contenedores caducados.
- **Asistente con IA:** el chatbot con la API de Gemini (`GeminiService`), que arma el contexto con el texto de los PDF que carga el administrador (extraído con PDFBox) y con los lactarios registrados, y calcula la sala más cercana a partir de la ubicación.

## Estado

Proyecto académico terminado. Se probó dentro del equipo; no se usó con usuarios reales.

## Revisión posterior (diciembre de 2026)

Al publicarlo revisé el código y lo dejé ejecutable en local:

- **Trabajo final integrado:** el equipo tenía los últimos cambios sin commit, incluido todo `MOVIL/`. Quedaron en un solo commit.
- **Secretos:** una clave de Gemini estaba escrita en el código en los commits antiguos. Se eliminó de todo el historial y la auditoría con gitleaks queda limpia. Las claves reales viven solo en `application.properties`, que no se versiona; `application-example.properties` tiene valores ficticios.
- **Compilación:** `UserInfoResponse` tenía el constructor duplicado (Lombok y uno escrito a mano) y Maven no compilaba.
- **Entorno local:** `docker-compose.yml` con MySQL y un script de datos ficticios para los tres roles.
- **Pruebas e integración continua:** pruebas de seguridad con MockMvc y de los servicios principales, que GitHub Actions corre en cada push.
- **API protegida (corregido):** la API estaba abierta: `anyRequest().permitAll()`, y el filtro JWT corría fuera de la cadena de Spring Security, así que el listado de pacientes o el de empleados respondían sin token. Ahora el JWT es obligatorio en todo, salvo login, registro, recuperación de contraseña y las validaciones del formulario de registro, y hay permisos por rol (paciente, médico y administrador). Sin token se responde 401 y con un rol sin permiso, 403. Lo probé con los tres roles desde la app.
- **Cada paciente solo ve sus datos (corregido):** con sesión, una paciente podía pedir el inventario, el perfil o las reservas de otra cambiando el id en la ruta. Ahora el backend compara el id del token con el de la ruta, la reserva o el contenedor, y responde 403 si no coinciden. Los listados generales de reservas pasaron a ser solo del personal.

Pendiente, en orden de importancia:

- **Estados consistentes:** la web crea reservas `PENDIENTE` y la app usa `EN RESERVA`. Conviene acordar un solo estado con un enum compartido.
- **Errores al convertir a JSON:** algunos endpoints (`/api/movil/reservas` y `/api/contenedores-leche`, entre otros) devuelven entidades con relaciones perezosas y fallan con 500. Hay que devolver DTOs.
- **Más pruebas:** hoy cubren la seguridad y los servicios principales; faltan los controladores de `MOVIL/` y el chatbot.
- **Configuración:** quitar el logging en `DEBUG`, el `ddl-auto=update` y los endpoints de depuración antes de cualquier despliegue. Hoy esos endpoints solo los puede usar el administrador.
