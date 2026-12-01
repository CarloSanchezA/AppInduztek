# AppInduztek

App Android (Kotlin + Jetpack Compose + Room) para registrar pruebas eléctricas,
mediciones y protocolos, con un backend Spring Boot + MySQL que sincroniza los datos.

## Estructura

```
AppInduztek2/
├── app/                     App Android
│   └── src/main/java/com/example/appinduztek/
│       ├── data/            Room (entidades, DAOs, repositorios)
│       │   ├── remote/      Retrofit + DTOs del backend
│       │   └── sync/        SincronizacionRepository (subida/descarga)
│       ├── viewmodel/       ViewModels + AppViewModelFactory
│       ├── ui/screens/      Pantallas Compose
│       └── navigation/      Rutas de navegación
├── backend/                 API REST Spring Boot + MySQL  → ver backend/README.md
├── database/                Script SQL de la base (schema + admin)
└── postman/                 Colección de pruebas del API  → ver postman/README.md
```

## Puesta en marcha

1. **Backend** (requiere MySQL corriendo):

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

   Detalle de endpoints y configuración en [backend/README.md](backend/README.md).
   La base se crea sola al arrancar; si prefieres dejarla preparada antes, importa
   [`database/appinduztek.sql`](database/appinduztek.sql).

2. **App Android**: abrir el proyecto en Android Studio y ejecutar en un emulador.

3. **Sincronizar**: iniciar sesión como administrador (`admin` / `Admin1234`) y usar
   la opción **Sincronizar con el servidor** del panel de administración (o el botón
   equivalente en el panel del técnico).

## Sincronización

- La URL por defecto es `http://10.0.2.2:8080/`, que es la PC anfitriona vista desde
  el emulador de Android Studio. En un teléfono físico hay que cambiarla por la IP
  local de la PC (ej. `http://192.168.1.10:8080/`) en la pantalla de sincronización.
- La URL se guarda en `SharedPreferences` (`ConfiguracionServidor`), así que se mantiene
  al cerrar la app y solo se escribe una vez.
- El botón **Probar conexión** hace un `GET /api/usuarios` y muestra el resultado sin
  sincronizar nada. El botón **Detectar servidor** busca el backend en la red Wi-Fi
  (`/24` del teléfono, puerto 8080) y rellena la URL automáticamente.
- El backend debe estar en la misma red que el teléfono y con el puerto 8080 accesible
  (`server.address=0.0.0.0` en `application.properties`).
- Cada registro usa un `uuid` como clave común entre Room y MySQL, porque los `id`
  autoincrementales son distintos en cada lado.
- El login valida primero contra Room y, si el usuario no existe en el teléfono, contra
  el backend (guardándolo localmente).

## Usar el APK desde un teléfono físico

Requisitos: PC y teléfono en la **misma red Wi-Fi**, MySQL de Laragon activo y el APK
de release instalado en el teléfono.

1. Averiguar la IP de la PC:

   ```powershell
   Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -notlike '127.*' -and $_.IPAddress -notlike '169.254.*' } | Select-Object IPAddress, InterfaceAlias
   ```

2. Abrir el puerto 8080 en el firewall (una sola vez, consola **como administrador**):

   ```powershell
   .\scripts\abrir-firewall-8080.ps1
   ```

3. Arrancar el backend y comprobar que responde en la IP de la LAN (no solo en localhost):

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

   ```powershell
   Invoke-WebRequest http://<IP_PC>:8080/api/usuarios -UseBasicParsing | Select-Object StatusCode
   ```

4. Instalar el APK firmado:

   ```powershell
   adb install -r app\build\outputs\apk\release\app-release.apk
   ```

   Si el teléfono ya tiene la app instalada desde Android Studio (variante *debug*,
   firmada con otra clave) el `adb install` falla con
   `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. En ese caso hay que desinstalar primero la
   versión anterior:

   ```powershell
   adb uninstall com.example.appinduztek
   adb install app\build\outputs\apk\release\app-release.apk
   ```

5. En la app, entrar a **Sincronizar** → pulsar **Detectar servidor** (o escribir
   `http://<IP_PC>:8080/`) → **Probar conexión** → **Sincronizar ahora**.

Si la prueba de conexión falla, revisar en este orden: que el backend esté corriendo,
que el teléfono esté en la misma red, que el firewall permita el 8080 y que la PC no
esté usando una red marcada como "Pública" sin la regla aplicada.

## Pruebas del API

La carpeta [postman/](postman/README.md) trae una colección con 53 peticiones y 128
aserciones que cubren login, CRUD, validaciones y el flujo completo de sincronización:

```powershell
npx.cmd --yes newman run postman\AppInduztek-Backend.postman_collection.json -e postman\AppInduztek-Local.postman_environment.json
```

## Pruebas unitarias (corrutinas)

Los tests viven en `app/src/test/` y corren en la JVM, sin emulador y sin backend:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

| Prueba | Archivo | Qué comprueba |
|--------|---------|---------------|
| 1 · Sincronización (del compañero) | `data/sync/SincronizacionRepositoryTest.kt` | 11 casos: subida de los datos locales, descarga de los del servidor, mediciones enlazadas por el `uuid` de su prueba, mediciones huérfanas descartadas y login remoto |
| 2 · Login (mía) | `viewmodel/UsuarioViewModelTest.kt` | 8 casos de `iniciarSesion`, `registrarUsuario` y `cambiarEstadoUsuario` sobre `viewModelScope` |

Ambas usan `kotlinx-coroutines-test`: `runTest` para las funciones `suspend` y
`MainDispatcherRule` + `advanceUntilIdle()` para las corrutinas de `viewModelScope`.
Los dobles en memoria (DAO y `ApiService` falsos) están en `app/src/test/java/com/example/appinduztek/fakes/`.

## APK firmado

El APK release se firma con el keystore local descrito en `keystore.properties`
(no se versiona, está en `.gitignore`):

```properties
storeFile=keystore/appinduztek-release.jks
storePassword=...
keyAlias=appinduztek
keyPassword=...
```

Para generarlo:

```powershell
.\gradlew.bat :app:assembleRelease
```

Queda en `app/build/outputs/apk/release/app-release.apk` y se verifica con:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --print-certs app\build\outputs\apk\release\app-release.apk
```

Si `keystore.properties` no existe, el release se firma con la clave de debug para
que el proyecto siga compilando en cualquier equipo. Para crear otro keystore:

```powershell
keytool -genkeypair -v -keystore keystore\appinduztek-release.jks -storetype PKCS12 -alias appinduztek -keyalg RSA -keysize 2048 -validity 10000
```
