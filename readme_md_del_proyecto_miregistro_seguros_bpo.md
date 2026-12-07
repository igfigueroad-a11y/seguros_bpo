# MiRegistro – Seguros BPO

Aplicación móvil nativa Android desarrollada en **Kotlin** y **Jetpack Compose** bajo arquitectura **MVVM**, conectada a un ecosistema de microservicios en **Java Spring Boot** desplegados con **Docker** y persistencia relacional en **MySQL (Laragon)** para la gestión, seguimiento y liquidación de siniestros asegurados.

* **Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles (Duoc UC)
* **Evaluación:** Evaluación Final Transversal (EFT)
* **Integrantes:**
  * **Ignacio Antonio Figueroa Díaz**
  * **Gabriel González**
* **Repositorio GitHub:** `https://github.com/igfigueroad-a11y/seguros_bpo`
* **Tablero de Planificación (Trello):https://trello.com/invite/b/6ab81da844cbc0df801f0a1a/ATTI6b98c05646e8181c5051319aa471b555093C1420/seguimiento-movil-del-estado-de-siniestros-para-clientes-de-servicios-bpo

---

## 1. Funcionalidades Principales por Rol

El sistema implementa control de acceso basado en roles (**RBAC**) mediante autenticación **JWT** y navegación dinámica en `AppNavigation.kt`:

### Asegurado (`ASEGURADO`)
* **Registro y autenticación segura:** Validación de nombre, RUT chileno, correo electrónico, contraseña robusta (mínimo 8 caracteres, 1 mayúscula, 1 número y 1 símbolo) y 3 preguntas de seguridad únicas.
* **Gestión de sesión y perfil:** Persistencia local de sesión (`SesionPreferencias`), cambio obligatorio de clave temporal, recuperación de contraseña y edición de clave desde el perfil.
* **Creación y consulta de siniestros:** Generación de reportes con código único (`SIN-XX-XXXXXX`), búsqueda por código validado por expresión regular y aislamiento de privacidad (`idAsegurado == idUsuario`).
* **Seguimiento en tiempo real y recursos nativos:** Línea de tiempo visual por etapas (*Recibido*, *En evaluación*, *En liquidación*, *Cerrado*), visualización de solicitudes del liquidador y carga de evidencias mediante **Cámara** (`FileProvider`) y **Galería / Archivos PDF**.

### Liquidador (`LIQUIDADOR`)
* **Panel operativo:** Indicadores resumen de casos asignados, en evaluación, pendientes de documentos y cerrados en el mes.
* **Gestión de etapas:** Actualización controlada del estado del siniestro según transiciones válidas, con bloqueo automático en casos cerrados o pendientes de aprobación.
* **Solicitud controlada de documentos:** Envío de solicitudes tipificadas con comentario obligatorio (máximo 200 caracteres y tope de 3 solicitudes pendientes simultáneas por caso).

### Analista (`ANALISTA`)
* **Centro de control:** Resumen de siniestros totales, sin asignar y avisos pendientes con notificaciones en tiempo real.
* **Confirmación y asignación:** Priorización de casos sin asignar, confirmación con observación única (máximo 180 caracteres) y asignación/reasignación de liquidadores.
* **Auditoría de comentarios y cuentas:** Visualización y eliminación de comentarios/solicitudes en siniestros y aprobación o rechazo de registros de nuevos asegurados.

### Administrador (`ADMIN`)
* **Gestión global:** Administración de cuentas internas, roles y emisión de claves temporales desde `PanelAdminScreen`.

---

## 2. Arquitectura y Stack Tecnológico

* **Frontend Móvil:** Kotlin, Jetpack Compose (Material Design 3 con tema claro/oscuro), MVVM, `StateFlow`, Coroutines, Navigation Compose, Retrofit 2 + Gson, `SharedPreferences` y `FileProvider`.
* **Backend & Persistencia:** Java 21, Spring Boot (API Gateway + microservicios `auth`, `asegurado`, `liquidador`, `analista`), Spring Security (JWT), Spring Data JPA, **Docker / Docker Compose** y **MySQL (Laragon)**.
* **Calidad y Pruebas:** Pruebas unitarias automatizadas con **JUnit 4** (`ValidacionesTest.kt`) cubriendo validaciones de formularios, reglas de negocio y lógica de `ViewModel`.

---

## 3. Endpoints REST Consumidos

### Microservicios Propios (vía API Gateway `http://10.0.2.2:8090/`)

| Servicio | Método | Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| `auth-service` | `POST` | `/auth/login` | Inicio de sesión y emisión de token JWT |
| `auth-service` | `POST` | `/auth/registro` | Registro de nuevo asegurado con preguntas de seguridad |
| `auth-service` | `GET` | `/auth/perfil` | Consulta de perfil del usuario autenticado |
| `auth-service` | `PUT` | `/auth/cambiar-clave` | Actualización de contraseña |
| `auth-service` | `POST` | `/auth/recuperar` | Validación de identidad y emisión de `resetToken` |
| `asegurado / liquidador` | `POST` | `/asegurado/siniestros` | Creación de un nuevo reporte de siniestro |
| `asegurado / liquidador` | `GET` | `/asegurado/siniestros/{numero}` | Consulta de detalle, etapa y documentos solicitados |
| `liquidador-service` | `GET` | `/liquidador/siniestros` | Listado de siniestros asignados al liquidador |
| `liquidador-service` | `GET` | `/liquidador/siniestros/{numero}` | Detalle completo, evidencias y solicitudes del caso |
| `liquidador-service` | `PUT` | `/liquidador/siniestros/{numero}/estado` | Actualización de etapa del siniestro |
| `liquidador-service` | `POST` | `/liquidador/siniestros/{numero}/documentos` | Solicitud de documento y envío de comentario al asegurado |
| `liquidador-service` | `PUT` | `/liquidador/siniestros/{numero}/documentos/{id}/recibido` | Confirmación de recepción de documento adjunto |
| `liquidador-service` | `DELETE` | `/liquidador/siniestros/{numero}/documentos/{id}` | Eliminación de comentario o solicitud de documento |
| `analista-service` | `GET` | `/analista/siniestros` | Listado general de siniestros para gestión y asignación |
| `analista-service` | `GET` | `/analista/liquidadores` | Listado de liquidadores disponibles |
| `analista-service` | `PUT` | `/analista/siniestros/{numero}/confirmar` | Confirmación de siniestro ingresado con observación única |
| `analista-service` | `PUT` | `/analista/siniestros/{numero}/asignar` | Asignación o reasignación de liquidador |
| `analista-service` | `GET` | `/analista/usuarios/pendientes` | Listado de cuentas pendientes de aprobación |
| `analista-service` | `PUT` | `/analista/usuarios/{id}/autorizar` | Aprobación o rechazo de cuenta de asegurado |

### API Externa Pública

| Servicio Externo | Método | Endpoint | Uso en la Aplicación |
| :--- | :--- | :--- | :--- |
| API Pública REST | `GET` | *(Indicar URL de API externa integrada, ej. `https://mindicador.cl/api`)* | Consulta informativa integrada en la interfaz mediante Retrofit sin interferir con los microservicios propios |

---

## 4. Instrucciones de Ejecución

### Paso 1: Base de datos en Laragon (MySQL)
1. Abrir **Laragon** e iniciar el servicio **MySQL** en el puerto `3306`.
2. Importar el respaldo `.sql` ubicado en la carpeta de base de datos del repositorio desde **HeidiSQL** o consola MySQL.

### Paso 2: Levantar Microservicios con Docker
1. Abrir una terminal en la carpeta raíz del backend (`seguros_bpo`).
2. Ejecutar:
   ```bash
   docker-compose up -d
   ```
3. Verificar con `docker ps` que el API Gateway y los microservicios Spring Boot estén activos.

### Paso 3: Ejecutar App Móvil y Pruebas en Android Studio
1. Abrir el proyecto Android (`MiRegistro`) en **Android Studio** y esperar la sincronización de Gradle.
2. Verificar en `RetrofitClient.kt` que la URL base apunte a `http://10.0.2.2:8090/` (para emulador) o a la IPv4 local del equipo (para dispositivo físico).
3. Para ejecutar las pruebas unitarias, abrir `app/src/test/java/cl/duocuc/miregistro/utils/ValidacionesTest.kt` y presionar **Run 'ValidacionesTest'**.
4. Presionar **Run 'app'** (`Shift + F10`) para desplegar la aplicación en el emulador.

---

## 5. APK Firmado y Configuración de Firma

* **Ubicación del APK firmado:** `app/release/app-release.apk`
* **Ubicación del almacén de claves (`.jks`):** `app/keystore/miregistro-release.jks` *(actualizar ruta si se guarda en la raíz del proyecto)*
* **Configuración Gradle:** Definida en `app/build.gradle.kts` dentro de los bloques `signingConfigs` y `buildTypes.release`.

---

## 6. Trabajo Colaborativo y Distribución de Aportes

* **Ignacio Antonio Figueroa Díaz:** Arquitectura MVVM, integración Retrofit con microservicios Spring Boot, flujos de Liquidador y Analista, validaciones de negocio, pruebas unitarias (`ValidacionesTest.kt`) y configuración Docker/Laragon.
* **Gabriel González:** Diseño de interfaces en Jetpack Compose (Material Design 3), flujos de Asegurado y Administración, integración de recursos nativos (Cámara y Galería), consumo de API externa y gestión de planificación en Trello.
