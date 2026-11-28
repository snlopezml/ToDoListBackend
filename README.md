# ToDoList Backend

API REST del **Gestor de Tareas / To Do List**, proyecto de Programación 3 (UTEC).
La aplicación Android consume esta API para crear, consultar, completar y eliminar tareas.

App Android: https://github.com/snlopezml/ToDoList

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.1 |
| Spring Data JPA | Hibernate |
| Base de datos | H2 (modo archivo) en la PC, PostgreSQL en la nube |
| Seguridad | Tokens de sesión + BCrypt (`spring-security-crypto`) |
| Build | Maven (incluye `mvnw`) |

## Estructura

```
src/main/java/com/todolist/todolistbackend/
├── ToDoListBackendApplication.java     Punto de entrada
├── model/                              Entidades: Usuario, Sesion, Tarea, Solicitud
├── repository/                         Acceso a datos (Spring Data JPA)
├── dto/                                Datos que viajan entre la app y el servidor
├── service/SesionService.java          Crea y valida los tokens de sesión
├── controller/                         Endpoints REST (auth, tareas, solicitudes, compartidas)
└── config/                             Seguridad, errores y registro de tiempos
```

## Cómo correrlo

1. Abrir la carpeta en IntelliJ IDEA como proyecto Maven.
2. Ejecutar `ToDoListBackendApplication`.
3. El servidor queda en `http://localhost:8080`.

Desde la terminal: `./mvnw spring-boot:run` (en Windows: `mvnw.cmd spring-boot:run`).

## Usuarios y seguridad

- Cada persona crea su cuenta con **usuario y contraseña**. La contraseña se guarda cifrada con **BCrypt**.
- Al iniciar sesión el servidor entrega un **token** (vence a los 30 días). La app lo envía en cada petición:
  `Authorization: Bearer TOKEN`
- Sin token válido, la API responde **401**.
- Cada quien ve **solo sus tareas**. Para ver las de otra persona hay que enviarle una **solicitud**; si la acepta, se pueden ver sus tareas en modo solo lectura. Ella puede quitar el acceso cuando quiera.

## Endpoints

Los errores responden con un JSON: `{ "mensaje": "..." }`

**Cuenta** (sin token: registro e inicio de sesión)

| Método | Ruta | Acción |
|---|---|---|
| POST | `/api/auth/registro` | Crear cuenta `{ usuario, nombre, contrasena }` → `{ token, usuario }` |
| POST | `/api/auth/login` | Iniciar sesión `{ usuario, contrasena }` → `{ token, usuario }` |
| GET | `/api/auth/yo` | Datos del usuario actual |
| POST | `/api/auth/salir` | Cerrar sesión |

**Perfil**

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/perfil` | Mis datos, foto y resumen (tareas, completadas, con quién comparto) |
| PUT | `/api/perfil` | Cambiar nombre `{ "nombre": "..." }` |
| PUT | `/api/perfil/foto` | Subir foto `{ "foto": "<JPEG en Base64>" }` |
| DELETE | `/api/perfil/foto` | Quitar foto |
| PUT | `/api/perfil/contrasena` | Cambiar contraseña `{ "actual", "nueva" }` |
| PUT | `/api/perfil/tema` | Guardar el tema de la cuenta `{ "tema": "CLARO" }` (SISTEMA, CLARO u OSCURO) |

La contraseña nunca se puede consultar: se guarda cifrada con BCrypt y solo se puede cambiar.

**Tareas propias**

| Método | Ruta | Acción | Respuestas |
|---|---|---|---|
| GET | `/api/tareas` | Listar mis tareas | 200 |
| POST | `/api/tareas` | Crear tarea | 200, 400 si el texto está vacío |
| PUT | `/api/tareas/{id}` | Actualizar tarea | 200, 400, 404 si no existe o no es mía |
| DELETE | `/api/tareas/{id}` | Eliminar tarea | 204, 404 |

**Compartir**

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/solicitudes` | Solicitudes recibidas y enviadas |
| POST | `/api/solicitudes` | Pedir acceso `{ "usuario": "jennifer" }` |
| PUT | `/api/solicitudes/{id}/aceptar` | Aceptar (solo quien la recibe) |
| PUT | `/api/solicitudes/{id}/rechazar` | Rechazar |
| DELETE | `/api/solicitudes/{id}` | Cancelar, dejar de ver o quitar acceso |
| GET | `/api/compartidas` | Personas que me dieron acceso |
| GET | `/api/compartidas/{usuarioId}/tareas` | Tareas de esa persona (403 sin acceso) |

Ejemplo de tarea:

```json
{ "texto": "Estudiar para el parcial", "categoria": "Estudio", "completada": false }
```

## Base de datos

La base se crea sola en `data/tareasdb.mv.db` al iniciar el servidor (no se sube al repositorio).

Consola web: `http://localhost:8080/h2-console`

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/tareasdb` |
| Usuario | `sa` |
| Contraseña | *(vacía)* |

## Servidor en la nube

Para que la app funcione con la computadora apagada, el backend se publica en un hosting con PostgreSQL.

| Pieza | Servicio sugerido (plan gratuito) |
|---|---|
| Base de datos | [Neon](https://neon.tech) (PostgreSQL) |
| Backend | [Render](https://render.com) (Web Service con el `Dockerfile` de este repo) |

Variables de entorno en Render:

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://HOST/neondb?sslmode=require` |
| `DB_USER` | Usuario de Neon |
| `DB_PASSWORD` | Contraseña de Neon |

- En la PC no cambia nada: sin el perfil `prod`, sigue usando H2 y la consola `/h2-console`.
- En la nube, los datos se consultan desde el **SQL Editor** de Neon (también desde el teléfono).
- El plan gratuito de Render se suspende sin uso; la primera petición puede tardar cerca de un minuto.

## Tiempos de respuesta

Cada petición a `/api/tareas` se registra en la consola con el formato:

```
TIEMPOS : POST;/api/tareas;200;12
```

(método; ruta; estado HTTP; milisegundos). Se usa para medir la eficiencia del servidor en la investigación.

## Cómo aportar

1. Haz **Fork** del repositorio (o clónalo si eres colaborador).
2. Crea una rama: `git checkout -b tu-nombre/descripcion-del-cambio`
3. Haz commit de tus cambios con un mensaje claro.
4. Sube la rama y abre un **Pull Request** hacia `main`.
5. Otro integrante revisa el PR antes de integrarlo.
