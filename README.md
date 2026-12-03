# UniConect (ProjecMovil)

Aplicación Android nativa (Kotlin + Jetpack Compose) para la comunidad universitaria. Soporta dos perfiles (**Estudiante** y **Maestro**) con módulos de foro/anuncios, biblioteca, grupos especiales, reseñas y ajustes.

## Stack técnico

- **Lenguaje:** Kotlin 2.2.10
- **UI:** Jetpack Compose + Material 3 (Compose BOM 2026.02.01)
- **Arquitectura:** MVVM (`presentation/domain/data/di`)
- **Navegación:** Navigation Compose
- **Asincronía:** Kotlin Coroutines + Flow / StateFlow
- **Red:** Retrofit 2.11.0 + OkHttp 4.12.0 + Kotlinx Serialization 1.7.3
- **Persistencia local:** Room 2.7.2 (SQLite, `uniconet.db`) + DataStore Preferences 1.1.1
- **Almacenamiento de archivos:** almacenamiento interno (`FileStorageHelper`, `BookDownloadHelper`, `MaestroArchivoHelper`)
- **Otros:** Biometric, Camera/FileProvider, PdfRenderer, KSP

## Configuración del proyecto

- **applicationId:** `com.uniconet.app`
- **versionName:** `vp.26.3.2`
- **versionCode:** `1`
- **minSdk:** 24
- **targetSdk / compileSdk:** 37
- **AGP:** 9.4.1

## API

La URL base se configura por build type en `app/build.gradle.kts` mediante `BuildConfig.API_BASE_URL`:

- **Debug:** `http://52.7.137.127:8080/api/`
- **Release:** `https://api.uniconet.app/v1/api/`

Endpoints principales (`UniconetApi.kt`): `auth/login`, `auth/change-password`, `books`, `foro/anuncios`, `foro/anuncios/{id}/comentarios`, `grupos`, `grupos/{id}/accion`.

## Estructura (resumen)

```text
app/src/main/java/com/uniconet/app/
├── core/                # util, biometric, notifications
├── data/
│   ├── local/           # Room (database/dao/entity), SessionManager, helpers de archivos
│   ├── remote/          # api, dto, mapper
│   └── repository/      # implementaciones de repositorios
├── di/                  # AppContainer, NetworkModule, ViewModelFactory
├── domain/              # model, repository, usecase
├── navigation/          # AppNavigation, Rutas
└── presentation/        # pantallas, viewmodels, ui states, components, theme
```

## Ejecución

1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Verificar SDK local (`local.properties`, no versionado).
3. Ejecutar en dispositivo/emulador Android API 24+.

### Compilación por terminal

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

## Firma release (APK/AAB)

La configuración de firma lee `keystore.properties` (no versionado) desde la raíz del proyecto. Variables esperadas:

```properties
storeFile=MVVM.jks
storePassword=***
keyAlias=***
keyPassword=***
```

Generar artefactos firmados:

```bash
./gradlew :app:assembleRelease :app:bundleRelease
```

Salidas:
- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`

## Notas

- `local.properties`, `keystore.properties`, `*.jks` y `*.keystore` deben permanecer fuera de Git.
- La app usa caché local en Room y fallback local en repositorios cuando la API no responde.
- Algunas funciones dependen de la disponibilidad del backend y de configuración de dispositivo (biometría, cámara, notificaciones).
