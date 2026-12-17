# Gestión Móvil de Oportunidades y Activaciones Corporativas

Aplicación móvil Android desarrollada en **Kotlin** con **Jetpack Compose**, diseñada para que el equipo comercial identifique, organice, priorice y gestione oportunidades de activación corporativa en terreno, integrando persistencia local (offline-first), sincronización con un microservicio REST y consulta de feriados para apoyar la planificación de activaciones.

---

## Integrantes del Equipo 11

- **Vicente Guajardo**
- **Cristopher Rojas**

---

## Entorno de Desarrollo y Stack Tecnológico

| Categoría | Tecnología / Herramienta | Versión / Detalle |
| :--- | :--- | :--- |
| **IDE** | Android Studio | Gradle Kotlin DSL (`build.gradle.kts`) |
| **Lenguaje** | Kotlin | JVM Target 11 |
| **SDK Android** | Compile / Target / Min SDK | `compileSdk 36` · `targetSdk 36` · `minSdk 24` |
| **Interfaz (UI)** | Jetpack Compose + Material 3 | Navegación con `navigation-compose 2.7.7` |
| **Arquitectura** | MVVM + Repository Pattern | `ViewModel`, `StateFlow`, `AppContainer` (DI manual) |
| **Persistencia Local** | Room | SQLite local con entidad `Oportunidad` v7 (`creadoPor`, `editadoPor`) |
| **Red y API REST** | Retrofit `2.11.0` + OkHttp `4.12.0` | `converter-kotlinx-serialization 2.11.0`, Logging Interceptor |
| **Seguridad** | jBCrypt `0.4` + KeyStore (`.jks`) | Hashing de contraseñas y firma digital APK v2 |
| **Testing y QA** | JUnit 4, MockK `1.13.12`, MockWebServer `4.12.0`, Robolectric `4.14.1` | Cobertura con **JaCoCo `0.8.12`** |

---

## Arquitectura del Proyecto

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)** con inyección de dependencias manual centralizada en `AppContainer.kt`:

- **`ui/`**: Pantallas en Jetpack Compose (`Oportunidades`, `Organizaciones`, `Contactos`, `Seguimiento`, `Alertas`, `Eventos`, `Feriados`, `Login`, `Registro`, `Recuperar`, `Perfil`, `Usuarios`) y sus respectivos `ViewModel`.
- **`data/local/`**: Base de datos **Room** (`AppDatabase`), entidades, DAOs, convertidores y datos semilla (`SeedData`).
- **`data/remote/`**: Cliente **Retrofit** (`ApiClient`, `OportunidadApi`, DTOs, mappers y `OportunidadRemoteDataSourceImpl`) conectado al microservicio de oportunidades mediante `BuildConfig.API_BASE_URL`.
- **`data/remote/externo/`**: Cliente separado para la API pública de **Nager.Date**, usado por la pantalla de feriados.
- **`data/repository/`**: Repositorios con estrategia de caché local + sincronización remota. La UI observa Room en tiempo real.

---

## Roles y Permisos

La app implementa **4 roles diferenciados** con matriz de permisos:

| Rol | Permisos principales |
| :--- | :--- |
| **ADMINISTRADOR** | Todos los permisos, incluida gestión de usuarios (`GESTIONAR_USUARIOS`) y configuración (`CONFIGURAR_APP`). |
| **SUPERVISOR** | Ver todas las oportunidades, crear/editar oportunidades ajenas, ver reportes globales, gestionar organizaciones/contactos. |
| **MARKETING** | Ver todas las oportunidades, crear oportunidades, ver seguimientos, organizaciones/contactos, alertas y reportes globales. |
| **EJECUTIVO** | Ver y crear oportunidades propias, ver seguimientos propios, ver organizaciones/contactos y alertas. |

La pantalla **Usuarios** (solo `ADMINISTRADOR`) permite listar usuarios, cambiar su rol y activar/desactivar cuentas.

---

## Credenciales de Prueba (Demo)

Usuarios precargados en `SeedData` para evaluación:

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `admin123` | Administrador |
| `cristopher` | `cris123` | Administrador |
| `vicente` | `vicente123` | Supervisor |
| `lucas` | `lucas123` | Marketing |
| `batistoni` | `batistoni123` | Marketing |

> Estas credenciales son de demostración. No se suben secretos reales al repositorio ni al README.

---

## Backend y Servicios Externos

### `oportunidades-service`

Microservicio Spring Boot ubicado en `microservicios/oportunidades-service`, puerto `8080` y documentación Swagger en `http://localhost:8080/swagger-ui.html`.

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/oportunidades` | Lista todas las oportunidades |
| `GET` | `/api/oportunidades/{id}` | Obtiene una oportunidad por ID |
| `POST` | `/api/oportunidades` | Crea una oportunidad |
| `PUT` | `/api/oportunidades/{id}` | Actualiza una oportunidad |
| `DELETE` | `/api/oportunidades/{id}` | Elimina una oportunidad |

### Conexión desde la app Android

Para desarrollo local, la apunta a `http://127.0.0.1:8080/`. Antes de abrir la app en emulador o dispositivo físico, redirigir el puerto:

```powershell
adb reverse tcp:8080 tcp:8080
```

### Nager.Date

La pantalla de feriados consume:

```text
GET https://date.nager.at/api/v3/PublicHolidays/{year}/CL
```

---

## Puesta en Marcha

### 1. Backend con H2 (recomendado para pruebas locales)

No requiere MySQL:

```powershell
cd microservicios\oportunidades-service
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Consola H2: `http://localhost:8080/h2-console`  
JDBC URL: `jdbc:h2:mem:oportunidades_db` · Usuario: `sa` · Contraseña: vacía.

### 2. Backend con MySQL

Requiere MySQL en `localhost:3306` y una base llamada `oportunidades_db`.

```powershell
cd microservicios\oportunidades-service
.\mvnw.cmd spring-boot:run
```

Ajustar las variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` según el entorno.

### 3. App Android

1. Abrir el proyecto en Android Studio.
2. Sincronizar Gradle y esperar a que KSP genere las clases de Room.
3. Ejecutar la app en un emulador con API 24 o superior.
4. Ejecutar `adb reverse tcp:8080 tcp:8080` antes de usar oportunidades.
5. Iniciar sesión con cualquiera de las credenciales de prueba.

---

## Funcionalidades Implementadas

- **Autenticación y roles:** Inicio de sesión, registro de nuevos usuarios, recuperación de contraseña (código demo `123456`), perfil y modificación de perfil, cierre de sesión con limpieza de sesión y pila de navegación.
- **Control de permisos por rol:** Matriz de permisos por cada uno de los 4 roles; pantalla de gestión de usuarios solo para `ADMINISTRADOR`.
- **Oportunidades:** Listado con filtro por estado, búsqueda, creación, edición y eliminación (según permisos). Cada tarjeta muestra "Creado por" y "Editado por".
- **Offline-first:** Persistencia local en Room; la UI observa cambios en tiempo real.
- **Feriados para planificación:** Pantalla **Feriados** que consume Nager.Date para Chile (`CL`).
- **Información de autoría:** Cada oportunidad registra `creadoPor` y `editadoPor` para trazabilidad de quién crea/edita.

---

## Pruebas Unitarias y Cobertura (JaCoCo)

El proyecto incluye pruebas unitarias que cubren repositorios, ViewModels, validaciones y autenticación.

Para ejecutar los tests y generar el reporte de cobertura:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:jacocoTestReport
```

El reporte HTML queda en `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

**Meta de cobertura:** ≥80% de cobertura lógica (líneas, instrucciones y ramas).

---

## APK firmado y llave

APK release firmado: [`apk/proyecto-app-movil-release.apk`](apk/proyecto-app-movil-release.apk)  
Llave de firma: `app/practica-release.jks` (trackeado en el repositorio)  
Detalle del proceso y verificación: [docs/APK_FIRMADO.md](docs/APK_FIRMADO.md)

![APK firmado](docs/img/imagen%20apk.png)

![Llave .jks](docs/img/imagen%20practica-release.jks%20y%20mas.png)

---

## Trello

El tablero de Trello del proyecto se usa para gestionar el backlog y el seguimiento de tareas.

> **Pendiente:** crear el tablero real en Trello y agregar el enlace y captura aquí. El archivo Excel provisional no cumple el requisito de la rúbrica.

---

## Evidencia de Commits por Persona

Commits realizados en `https://github.com/Orco-morado/proyecto-de-moviles` (repositorio público):

- **orco-morado (Vicente Guajardo):** desarrollador principal de la app móvil.
- **cristopherrojasv (Cristopher Rojas):** desarrollador del microservicio y colaboración en la app.

El historial de commits está disponible en la pestaña "Commits" del repositorio en GitHub.
