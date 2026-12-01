# Tienda — Spring Boot + Vue

Backend REST en Spring Boot 4.2 (Java 21) y frontend en Vue 3 + TypeScript + Vite.

## Requisitos

- Java 21
- Node 22+ y pnpm
- Docker

## Levantar el proyecto

```bash
# 1. Base de datos (Postgres 18 en :5433)
docker compose up -d

# 2. Backend (API en :8082)
cd backend && ./mvnw spring-boot:run

# 3. Frontend (en :5173, con proxy /api -> :8082)
cd frontend && pnpm install && pnpm dev
```

Abrí http://localhost:5173

Usuario demo: `admin@tienda.local` / `admin1234` (rol ADMIN, puede crear/editar/borrar).

## Puertos

| Servicio | Puerto |
|---|---|
| Postgres | 5433 |
| API | 8082 |
| Frontend | 5173 |

Se eligieron esos puertos para no chocar con otros proyectos locales que ya usan 5432, 8080 y 8081.

## API

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register` | público |
| POST | `/api/auth/login` | público |
| GET | `/api/auth/me` | autenticado |
| GET | `/api/productos` | público |
| GET | `/api/productos/{id}` | público |
| POST / PUT / DELETE | `/api/productos` | ADMIN |
| GET | `/api/categorias` | público |
| POST / PUT / DELETE | `/api/categorias` | ADMIN |
| GET | `/actuator/health` | público |

### Filtros de `/api/productos`

`q` (búsqueda por nombre), `categoriaId`, `activo`, `page`, `size`, `sort`.

```bash
curl "http://localhost:8082/api/productos?q=teclado&activo=true&page=0&size=12&sort=precio,asc"
```

## Variables de entorno

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/tienda` |
| `DB_USER` | `tienda` |
| `DB_PASSWORD` | `tienda` |
| `JWT_SECRET` | secreto de desarrollo (**cambiar en producción**) |
| `CORS_ORIGINS` | `http://localhost:5173` |
| `PORT` | `8082` |
| `SEED_ENABLED` | `true` |

## Estructura

```
backend/src/main/java/com/acme/tienda/
├── auth/        registro, login, /me
├── security/    emisión de JWT
├── config/      seguridad, CORS, JWT, datos demo
├── usuario/     entidad y repositorio
├── categoria/   CRUD
├── producto/    CRUD + búsqueda con Specifications
└── common/      errores y paginación

frontend/src/
├── lib/         cliente HTTP y formateo
├── stores/      estado de sesión (Pinia)
├── router/      rutas y guardas
├── components/  header, card, formulario, paginación
└── views/       catálogo, login, registro
```

## Notas

- Las migraciones van con Flyway (`backend/src/main/resources/db/migration`).
  Con `ddl-auto: validate`, cambiar una entidad sin migración rompe el arranque: es intencional.
- Las búsquedas usan `Specification` en lugar de JPQL con parámetros nulos: Postgres
  no infiere el tipo de un parámetro nulo y falla con `lower(bytea)`.
