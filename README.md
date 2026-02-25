# Sistema de Gestion de Gastos e Ingresos (Spring Boot 3 + Java 17)

Backend profesional para gestionar gastos, ingresos, presupuestos y reportes con API REST, JWT, auditoria y CSV.

## Requisitos

- Java 17
- PostgreSQL 13+
- Gradle (o usar `./gradlew`)

## Configuracion

Variables de entorno principales:

- `SPRING_DATASOURCE_URL` (ej: `jdbc:postgresql://localhost:5432/finance_db`)
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET` (minimo 32 caracteres para HS256)
- `JWT_EXPIRATION_MINUTES` (por defecto 60)
- `JWT_ISSUER` (por defecto `sistema`)
- `CSV_MAX_ERRORS` (por defecto 100)
- `APP_ADMIN_EMAIL` (opcional, crea un ADMIN inicial)
- `APP_ADMIN_PASSWORD` (opcional, crea un ADMIN inicial)
- `APP_ADMIN_NAME` (opcional, default `Administrador`)

Ejemplo rapido:

```bash
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/finance_db
set SPRING_DATASOURCE_USERNAME=postgres
set SPRING_DATASOURCE_PASSWORD=postgres
set JWT_SECRET=super-secret-key-super-secret-key
./gradlew bootRun
```

Swagger/OpenAPI:

- `http://localhost:8080/swagger-ui.html`
- `http://localhost:8080/api-docs`

## Autenticacion

Todas las rutas (excepto `/api/auth/**` y swagger) requieren:

```
Authorization: Bearer <token>
```

## Endpoints principales

- Auth: `/api/auth/register`, `/api/auth/login`
- Usuarios: `/api/users` (ADMIN), `/api/users/me`
- Categorias: `/api/categories`
- Movimientos: `/api/movements`
- Presupuestos: `/api/budgets`
- Reportes: `/api/reports/*`
- Import/Export: `/api/data/import/*`, `/api/data/export/*`
- Bitacora: `/api/data/logs` (ADMIN)

## Ejemplos de requests/responses

Registro:

```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "Ana Perez",
  "email": "ana@example.com",
  "password": "Password123"
}
```

Respuesta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "expiresAt": "2025-01-01T12:00:00Z",
  "user": {
    "id": 1,
    "name": "Ana Perez",
    "email": "ana@example.com",
    "enabled": true,
    "roles": ["USER"],
    "createdAt": "2025-01-01T11:00:00Z",
    "updatedAt": "2025-01-01T11:00:00Z"
  }
}
```

Crear movimiento:

```http
POST /api/movements
Authorization: Bearer <token>
Content-Type: application/json

{
  "amount": 150.50,
  "date": "2025-01-15",
  "type": "EXPENSE",
  "categoryId": 2,
  "description": "Supermercado",
  "paymentMethod": "CARD",
  "tags": ["hogar", "mercado"],
  "status": "CLEARED"
}
```

Respuesta:

```json
{
  "id": 10,
  "amount": 150.50,
  "date": "2025-01-15",
  "type": "EXPENSE",
  "categoryId": 2,
  "categoryName": "Alimentos",
  "description": "Supermercado",
  "paymentMethod": "CARD",
  "tags": ["hogar", "mercado"],
  "status": "CLEARED",
  "createdAt": "2025-01-15T10:00:00Z",
  "updatedAt": "2025-01-15T10:00:00Z",
  "budgetExceeded": false
}
```

Reporte balance mensual:

```http
GET /api/reports/monthly-balance?month=2025-01
Authorization: Bearer <token>
```

Respuesta:

```json
{
  "month": "2025-01",
  "totalIncome": 3200.00,
  "totalExpense": 1450.50,
  "balance": 1749.50
}
```

## CSV Import/Export

Importar categorias:

- Endpoint: `POST /api/data/import/categories`
- Form-data: `file=<csv>`
- Header: `name,type,description`

Importar movimientos:

- Endpoint: `POST /api/data/import/movements`
- Form-data: `file=<csv>`
- Header: `amount,date,type,category,description,paymentMethod,tags,status`
- `category` usa el nombre exacto de la categoria del usuario
- `tags` separados por `;`

Exportar movimientos:

```
GET /api/data/export/movements?from=2025-01-01&to=2025-01-31&type=EXPENSE&categoryId=2&tag=hogar
```

## Migraciones

Flyway se ejecuta automaticamente al iniciar la aplicacion (ver `src/main/resources/db/migration`).

## Tests

Ejecutar:

```bash
./gradlew test
```
