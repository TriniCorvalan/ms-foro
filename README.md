# ms-foro

Microservicio de **foro** (categorías, temas y comentarios) del Sistema de Foros en Línea (DUOC Full Stack III — Exp 1 Semana 2).

Depende de **[ms-usuarios](https://github.com/TriniCorvalan/ms-usuarios)** para el login y la emisión del JWT (mismo `jwt.secret`).

- Puerto: **8082**
- Stack: Spring Boot 4, Spring Data JPA, Spring Security (valida JWT emitido por ms-usuarios), Oracle Cloud
- Referencia auth: [ms-usuarios](https://github.com/TriniCorvalan/ms-usuarios) (`POST /auth/login`)

## Endpoints

| Método | Ruta | Acceso | Descripción |
|--------|------|--------|-------------|
| GET | `/categorias` | Público | Listar |
| GET | `/categorias/{id}` | Público | Detalle |
| POST/PUT/DELETE | `/categorias` | ADMIN | Gestión |
| GET | `/temas?categoriaId=&q=` | Público | Listar / buscar (solo `ACTIVO`) |
| GET | `/temas/{id}` | Público | Ver tema (`BANEADO` → 404) |
| GET | `/temas/{id}/comentarios` | Público | Comentarios del tema (solo `ACTIVO`) |
| POST | `/temas` | Autenticado | Publicar |
| PUT/DELETE | `/temas/{id}` | Dueño o ADMIN | Editar / eliminar |
| POST | `/comentarios` | Autenticado | Comentar |
| PUT/DELETE | `/comentarios/{id}` | Dueño o ADMIN | Editar / eliminar |

## Configuración

Comparte el schema Oracle `FORO_APP` y el wallet con [ms-usuarios](https://github.com/TriniCorvalan/ms-usuarios) (tablas `CATEGORIA`, `TEMA`, `COMENTARIO`). El schema se crea aparte; aquí solo se configura la conexión.

1. Wallet en ruta sin espacios, p. ej. `~/oracle_wallets/foro` (mismo symlink que ms-usuarios).
2. Propiedades locales:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
3. `jwt.secret` debe ser **idéntico** al de ms-usuarios.

En Docker/AWS: env `DB_*` / `JWT_*` y wallet desde S3. Playbook: [tertulia-ng](https://github.com/TriniCorvalan/tertulia-ng#despliegue-aws-academy-ec2--playbook).

## Docker

```bash
cp .env.example .env
docker compose up --build
```

## Ejecutar

Primero obtén un token en [ms-usuarios](https://github.com/TriniCorvalan/ms-usuarios) (`POST http://localhost:8081/auth/login`), luego:

```bash
./mvnw spring-boot:run
```

Header en Postman: `Authorization: Bearer <token>`

El ban/desban de temas y comentarios lo realiza **ms-moderacion**. Este servicio oculta el contenido `BANEADO` en las lecturas públicas.

## Tests y cobertura (JaCoCo)

Meta de examen: **100% líneas y branches** (gate en `verify`).

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"   # macOS
./mvnw -B clean verify
open target/site/jacoco/index.html
```

### Exclusiones JaCoCo / Sonar

| Clase | Motivo |
|-------|--------|
| `ForoApplication` | Bootstrap Spring Boot |
| `OracleWalletBootstrap` | Carga wallet / S3 en arranque |
| `OracleJdbcUrl` | Construcción JDBC con TNS_ADMIN |

### SonarCloud

Workflow `.github/workflows/sonarqube.yml` (OIDC).  
Proyecto: `TriniCorvalan_ms-foro`.  
`publish-ecr` depende del quality gate (`needs: sonarqube`).
