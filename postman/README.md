# Pruebas del API con Postman / Newman

Colección lista para ejecutar contra el backend Spring Boot de `backend/`.

| Archivo | Para qué sirve |
|---|---|
| `AppInduztek-Backend.postman_collection.json` | 53 peticiones y 128 aserciones en 6 carpetas numeradas |
| `AppInduztek-Local.postman_environment.json` | Entorno con `baseUrl`, usuario y clave del admin |

## Cómo ejecutarla

### En Postman

1. **Import** → arrastra los dos archivos JSON.
2. Arriba a la derecha selecciona el entorno **AppInduztek · Local**.
3. Arranca el backend (requiere MySQL corriendo):

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

4. Abre la colección → **Run** → **Run AppInduztek · Backend Spring Boot**.

### Por consola con Newman

```powershell
npx.cmd --yes newman run postman\AppInduztek-Backend.postman_collection.json -e postman\AppInduztek-Local.postman_environment.json
```

Resultado esperado:

```
requests   53   failed 0
assertions 128  failed 0
```

## Orden de ejecución

Las carpetas están numeradas y **comparten variables**, así que hay que ejecutarlas
en orden (o la colección completa de una vez):

| Carpeta | Qué comprueba |
|---|---|
| `00 · Estado y autenticación` | El backend responde, el admin sembrado por `data.sql` existe, login 200/401/400 |
| `01 · Usuarios` | CRUD, `409` por usuario repetido, `404` tras borrar y que `PUT` **no pierda el `uuid`** |
| `02 · Pruebas` | CRUD, filtros por técnico (nombre con espacio → `%20`) y por estado, cambio de estado, `400` por campo obligatorio |
| `03 · Mediciones` | Medición enlazada por `pruebaUuid`, consulta por `pruebaUuid` y por id, `404` de medición huérfana, **borrado en cascada** |
| `04 · Protocolos` | CRUD y `409` por nombre repetido |
| `05 · Flujo de sincronización` | Reproduce `SincronizacionRepository.sincronizarTodo()`: sube → baja → vuelve a subir → limpia |

Las carpetas `02` y `03` se pasan `pruebaId` / `pruebaUuid`; si ejecutas solo la `03`
sin haber corrido la `02`, fallará por variables vacías.

## Variables

La colección trae valores por defecto, así que el entorno es opcional (solo sirve
para poder cambiar la URL sin editar la colección).

| Variable | Valor | Uso |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Host del backend |
| `adminUsuario` | `admin` | Admin sembrado por `data.sql` |
| `adminClave` | `Admin1234` | Su clave |
| `usuarioId`, `usuarioUuid`, … | — | Se rellenan solas desde las respuestas |

Para el emulador Android la URL es `http://10.0.2.2:8080`; para un teléfono físico,
la IP local de la PC.

## Notas

- **No deja basura en la base**: cada carpeta crea sus propios registros con `uuid`
  aleatorio y los borra al terminar, incluido el borrado en cascada de las mediciones.
  La colección se puede ejecutar repetidamente sin reiniciar el backend.
- Solo requiere el admin de `data.sql`; no modifica datos existentes (las únicas
  peticiones destructivas son sobre registros creados por la propia colección).
- Los `uuid` se generan en un *pre-request script* con `{{$guid}}`, así que dos
  ejecuciones seguidas nunca chocan con los nombres únicos (`usuario`, nombre de
  protocolo).
- Los endpoints `PUT` sin `id` (`/api/usuarios`, `/api/pruebas`, `/api/mediciones`,
  `/api/protocolos`) son los que usa la app para subir datos; el resto es CRUD
  administrativo y consultas de descarga.
