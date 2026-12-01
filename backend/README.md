# AppInduztek Backend (Spring Boot + MySQL)

API REST que sincroniza los datos de la app Android **AppInduztek**.
Sigue la misma estructura que el ejemplo
[BackendSpringbootAtiendeAndroid](https://github.com/SergioFuentesDuoc/BackendSpringbootAtiendeAndroid.git):
`model` → `repository` → `service` → `controller` + `exception`.

## Requisitos

- JDK 21 o superior (el wrapper de Maven viene incluido, no hace falta instalar Maven).
- MySQL 8 corriendo en `localhost:3306`.

## Base de datos

La base `appinduztek` se crea sola en el primer arranque
(`createDatabaseIfNotExist=true`). Si tu MySQL usa otra cuenta, define las variables:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "tu_clave"
```

Si MySQL no tiene la opción de crear bases automáticamente, o prefieres dejar el
esquema listo de antemano, importa el script
[`database/appinduztek.sql`](../database/appinduztek.sql). Crea la base, las 4 tablas
(`usuarios`, `pruebas`, `mediciones`, `protocolos`) y siembra el administrador:

```powershell
mysql -u root < database/appinduztek.sql
```

> El script borra y vuelve a crear las tablas, así que **no lo importes sobre datos
> que quieras conservar**. Su esquema es idéntico al que genera Hibernate, por lo que
> el backend arranca sobre él sin modificarlo.

## Ejecutar

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080` y, gracias a
`server.address=0.0.0.0` en `application.properties`, también en la IP de la LAN
(`http://<IP_PC>:8080`), que es lo que necesita el APK en un teléfono físico.

Para que el teléfono pueda conectarse: PC y teléfono en la misma red Wi-Fi, puerto 8080
abierto en el firewall (ejecutar una vez `scripts\abrir-firewall-8080.ps1` como
administrador) y comprobar desde otro equipo que `http://<IP_PC>:8080/api/usuarios`
responde `200`.

Al iniciar se crea el administrador por defecto (si no existe):

| Usuario | Clave |
|---------|-------|
| `admin`  | `Admin1234` |

## Pruebas

```powershell
cd backend
.\mvnw.cmd test
```

Las pruebas usan H2 en memoria (`src/test/resources/application-test.properties`),
así que **no necesitan MySQL**. Incluyen pruebas HTTP reales del contrato que
consume Retrofit (`ApiSincronizacionTests`).

## Endpoints

### Usuarios
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/usuarios` | Lista todos |
| GET | `/api/usuarios/{id}` | Busca por id |
| POST | `/api/usuarios` | Crea (rechaza usuario duplicado) |
| POST | `/api/usuarios/login` | Valida usuario/clave (401 si falla) |
| PUT | `/api/usuarios` | **Upsert por uuid** (lo usa la app) |
| PUT | `/api/usuarios/{id}` | Actualiza por id |
| DELETE | `/api/usuarios/{id}` | Elimina |

### Pruebas
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/pruebas` | Lista todas |
| GET | `/api/pruebas/{id}` | Busca por id |
| GET | `/api/pruebas/tecnico/{tecnico}` | Filtra por técnico |
| GET | `/api/pruebas/estado/{estado}` | Filtra por estado |
| GET | `/api/pruebas/{id}/mediciones` | Mediciones de la prueba |
| POST | `/api/pruebas` | Crea |
| PUT | `/api/pruebas` | **Upsert por uuid** (lo usa la app) |
| PUT | `/api/pruebas/{id}` | Actualiza por id |
| PUT | `/api/pruebas/{id}/estado?estado=` | Cambia el estado |
| DELETE | `/api/pruebas/{id}` | Elimina (borra sus mediciones) |

### Mediciones
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/mediciones` | Lista todas |
| GET | `/api/mediciones/{id}` | Busca por id |
| GET | `/api/mediciones/prueba/{pruebaUuid}` | Mediciones por uuid de prueba |
| POST | `/api/mediciones` | Crea (404 si la prueba no existe) |
| PUT | `/api/mediciones` | **Upsert por uuid** (lo usa la app) |
| PUT | `/api/mediciones/{id}` | Actualiza por id |
| DELETE | `/api/mediciones/{id}` | Elimina |

### Protocolos
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/protocolos` | Lista todos |
| GET | `/api/protocolos/{id}` | Busca por id |
| POST | `/api/protocolos` | Crea |
| PUT | `/api/protocolos` | **Upsert por uuid** (lo usa la app) |
| PUT | `/api/protocolos/{id}` | Actualiza por id |
| DELETE | `/api/protocolos/{id}` | Elimina |

## Contrato de sincronización

El `id` autoincremental **no** sirve para sincronizar: cambia entre el teléfono y
el servidor. Por eso cada tabla tiene una columna `uuid` que actúa como clave común.

- La app envía los registros con `PUT /api/<recurso>` (sin id). El servidor busca
  por `uuid` y crea o actualiza el registro.
- Las mediciones viajan con el `uuid` de su prueba (`pruebaUuid`), no con `idPrueba`.
- El administrador se empareja por `usuario`, así que aunque el teléfono y el
  servidor generen uuid distintos no se duplica.

Ejemplo de subida de una medición:

```json
{
  "uuid": "8f14e45f-ceea-467f-a1c7-1b2c3d4e5f60",
  "pruebaUuid": "3c2a1b09-8f7e-4d6c-b5a4-9e8d7c6b5a40",
  "tipo": "Voltaje",
  "valor": 220.5,
  "unidad": "V",
  "observaciones": "",
  "fotoRuta": "/storage/emulated/0/Android/data/.../foto.jpg"
}
```

## Errores

Todas las excepciones se devuelven con el mismo JSON:

```json
{
  "timestamp": "2026-01-15T09:30:00",
  "status": 404,
  "message": "Prueba no encontrada: 42",
  "errors": { "campo": "mensaje" }
}
```
