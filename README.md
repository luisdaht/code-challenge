## Tecnologías utilizadas

- Java 17
- Spring Boot 3.4.1
- Spring WebFlux
- Spring Data R2DBC
- Base de datos H2 (en memoria)
- Gradle
- Docker y Docker Compose
- Swagger / OpenAPI

---

## Perfiles de ejecución

La aplicación soporta dos perfiles:

- inmem  
  - Utiliza una colección en memoria para el almacenamiento de datos.

- h2  
  - Utiliza una base de datos H2 en memoria mediante R2DBC.

El perfil activo se define mediante variables de entorno.

---

## Configuración del archivo .env

Antes de levantar la aplicación con Docker, crear un archivo `.env` tomando como base `env.example`.

Ejemplo de configuración:

```
SPRING_PROFILES_ACTIVE=h2  
DB_URL=r2dbc:h2:mem:///studentdb  
DB_USERNAME=admin  
DB_PASSWORD=admin
```

Para utilizar el perfil de colección en memoria:

```
SPRING_PROFILES_ACTIVE=inmem
```
---

## Ejecutar la aplicación con Docker

Con Docker y Docker Compose instalados, ejecutar el siguiente comando desde la raíz del proyecto:

```
docker compose up -d --build
```

La aplicación quedará disponible en:

http://localhost:8080

---
## Endpoints disponibles

- `[POST] /student`  
  - Crea un nuevo estudiante.  
  - Valida campos obligatorios, estado válido y duplicados.
  ```
  {
    "id": 1,
    "name": "Luis David",
    "surname": "Huallpa Tapia",
    "status": "ACTIVE",
    "age": 30
  }
  ```

- `[GET] /student`  
  - Retorna la lista de estudiantes activos.

---

## Documentación de la API

La documentación Swagger se encuentra disponible en:

http://localhost:8080/webjars/swagger-ui/index.html

---

## Ejecución de tests

Para ejecutar los tests de forma local:

```
./gradlew test
```

