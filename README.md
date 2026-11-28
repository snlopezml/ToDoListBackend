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
| Base de datos | H2 (modo archivo) |
| Build | Maven (incluye `mvnw`) |

## Estructura

```
src/main/java/com/todolist/todolistbackend/
├── ToDoListBackendApplication.java   Punto de entrada
├── model/Tarea.java                  Entidad (tabla "tareas")
├── repository/TareaRepository.java   Acceso a datos
├── controller/TareaController.java   Endpoints REST
└── config/TiempoRespuestaFilter.java Registro de tiempos de respuesta
```

## Cómo correrlo

1. Abrir la carpeta en IntelliJ IDEA como proyecto Maven.
2. Ejecutar `ToDoListBackendApplication`.
3. El servidor queda en `http://localhost:8080`.

Desde la terminal: `./mvnw spring-boot:run` (en Windows: `mvnw.cmd spring-boot:run`).

## Endpoints

| Método | Ruta | Acción | Respuestas |
|---|---|---|---|
| GET | `/api/tareas` | Listar tareas | 200 |
| POST | `/api/tareas` | Crear tarea | 200, 400 si el texto está vacío |
| PUT | `/api/tareas/{id}` | Actualizar tarea | 200, 400, 404 si no existe |
| DELETE | `/api/tareas/{id}` | Eliminar tarea | 204, 404 si no existe |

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
