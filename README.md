# Tienda

Catálogo de productos con panel de administración: API REST en Spring Boot 4.2 (Java 21)
y frontend en Vue 3 + TypeScript.

## Arranque rápido con Docker

Requiere solo Docker.

```bash
cp .env.example .env
# Completar JWT_SECRET (32 caracteres o más) y BOOTSTRAP_ADMIN_PASSWORD
docker compose up -d --build
```

- Catálogo: http://localhost:8088
- API en el mismo origen: http://localhost:8088/api/productos
- Contrato OpenAPI: http://localhost:8088/v3/api-docs
- Salud de la API: http://localhost:8088/actuator/health

El servicio `api` corre con el perfil `prod`. Si falta `JWT_SECRET`, el arranque falla y
el mensaje nombra la variable.

## Arranque en desarrollo

Requiere Java 21, Node 22 con pnpm y Docker.

```bash
# 1. Base de datos (Postgres 18 en :5433)
docker compose up -d db

# 2. Backend (API en :8082)
cd backend && ./mvnw spring-boot:run

# 3. Frontend (en :5173, con proxy /api → :8082)
cd frontend && pnpm install && pnpm dev
```

Usuario demo en desarrollo: `admin@tienda.local` / `admin1234`.

## Perfiles

| Perfil | Seeder de demo | Secreto JWT | Bootstrap admin | Swagger UI |
|---|---|---|---|---|
| por defecto (`dev`) | sí | tiene default de desarrollo | opcional | sí |
| `prod` | **no** | **obligatorio por entorno** | sí, por entorno | no |

En `prod` el primer administrador se crea con `BOOTSTRAP_ADMIN_EMAIL` y
`BOOTSTRAP_ADMIN_PASSWORD`. Es idempotente: si el email ya existe, no toca la cuenta.
Sin esas variables no hay usuario que pueda crear productos, porque el registro público
solo crea cuentas con rol `USER`.

## Puertos

| Servicio | Puerto |
|---|---|
| Postgres | 5433 |
| API | 8082 |
| Frontend (dev) | 5173 |
| Frontend (contenedor) | 8088 |

Se eligieron para no chocar con otros proyectos locales que ya usan 5432, 8080 y 8081.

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
| GET | `/v3/api-docs` | público |
| GET | `/actuator/health` | público |

### Filtros de `/api/productos`

`q` (búsqueda por nombre), `categoriaId`, `activo`, `page`, `size`, `sort`.

```bash
curl "http://localhost:8082/api/productos?q=teclado&activo=true&page=0&size=12&sort=precio,asc"
```

### Límite de intentos de login

Después de 5 fallos en 1 minuto desde la misma IP, la API responde `429` con
`Retry-After` durante 1 minuto. Es configurable:

```yaml
app:
  auth:
    limite:
      intentos: 5
      ventana: PT1M
      bloqueo: PT1M
```

El limitador es en memoria y por instancia. Con varias réplicas de la API, cada una lleva
su propia cuenta.

## Tests

```bash
cd backend && ./mvnw verify
```

13 tests de integración contra un Postgres real que levanta Testcontainers. Necesitan
Docker. Cubren autenticación, autorización por rol, paginación, búsqueda, el timestamp de
actualización y el limitador de login.

## Integración continua

`.github/workflows/ci.yml` corre en cada pull request a `main`:

- `backend (build + tests)`: `./mvnw -B verify` (15 tests con Testcontainers)
- `frontend (typecheck + build)`: `pnpm install --frozen-lockfile`, `pnpm test` y `pnpm build` (28 tests)

Ambos checks son **obligatorios** para mergear a `main`, con la rama actualizada
antes del merge (`strict`). Un pull request con un check en rojo no se puede mergear.

## Variables de entorno

| Variable | Perfil | Default |
|---|---|---|
| `DB_URL` | ambos | `jdbc:postgresql://localhost:5433/tienda` |
| `DB_USER` | ambos | `tienda` |
| `DB_PASSWORD` | ambos | `tienda` |
| `JWT_SECRET` | `prod` obligatoria | secreto de desarrollo |
| `BOOTSTRAP_ADMIN_EMAIL` | `prod` | vacío |
| `BOOTSTRAP_ADMIN_PASSWORD` | `prod` | vacío |
| `CORS_ORIGINS` | ambos | `http://localhost:5173` |
| `PORT` | ambos | `8082` |
| `SEED_ENABLED` | dev | `true` |

## Estructura

```
backend/src/main/java/com/acme/tienda/
├── auth/        registro, login, /me
├── security/    emisión de JWT y límite de intentos
├── config/      seguridad, CORS, JWT, OpenAPI, datos demo, bootstrap admin
├── usuario/     entidad y repositorio
├── categoria/   CRUD
├── producto/    CRUD + búsqueda con Specifications
└── common/      errores y paginación

frontend/src/
├── lib/         cliente HTTP y formateo
├── stores/      estado de sesión (Pinia)
├── router/      rutas y guardas
├── components/  header, card, formulario, paginación
└── views/       catálogo, categorías, login, registro
```

## Notas de implementación

- Las migraciones van con Flyway (`backend/src/main/resources/db/migration`). Con
  `ddl-auto: validate`, cambiar una entidad sin migración rompe el arranque. Es
  intencional.
- Las búsquedas usan `Specification` en lugar de JPQL con parámetros nulos: Postgres no
  infiere el tipo de un parámetro nulo y falla con `lower(bytea)`.
- Los timestamps se truncan a microsegundos en `@PrePersist`/`@PreUpdate` porque Postgres
  guarda microsegundos. Sin truncar, la respuesta en memoria no coincide con la lectura
  posterior del mismo registro.
- `ProductoService.actualizar` hace `saveAndFlush` antes de mapear el DTO: `@PreUpdate`
  corre en el flush, así que mapear antes devolvía el timestamp anterior.

## Licencia

MIT. Ver [LICENSE](LICENSE).
