# ESUCAR · App móvil (DSY1105)

App Android para estudiantes y docentes de ESUCAR: material por unidad, consultas al docente, barra de progreso y descarga para revisar sin conexión.

**Integrantes:** Karina Soto Muñoz · [Nombre Apellido] · [Nombre Apellido]

**Estructura del repositorio:**

| Carpeta | Contenido |
|---|---|
| `EsucarApp-Supabase/` | App Android (Kotlin, Jetpack Compose, Retrofit, ViewModel, Room, Coil) |
| `supabase/esquema.sql` | Backend: tablas, trigger y políticas RLS de Supabase |

---

## Versión con Supabase

En esta versión **no hay servidor Spring Boot**. El backend es **Supabase**, un servicio en la nube que entrega:

| Necesidad | Lo resuelve |
|---|---|
| Registro e inicio de sesión (JWT) | **Supabase Auth** |
| Base de datos online | **PostgreSQL** de Supabase (tablas `profiles`, `materiales`, `consultas`, `progreso`) |
| API REST | Automática para cada tabla (`rest/v1/...`) |
| Seguridad por rol | **RLS (Row Level Security)**: políticas en SQL |

La app sigue usando **Retrofit + ViewModel + Room**, igual que la versión anterior. Solo cambian `ApiService`, `RetrofitClient`, los modelos y los ViewModels.

**Ventaja principal:** el backend está en internet. No hace falta tener el PC encendido, ni IntelliJ, ni la IP, ni `adb reverse`; la app funciona en cualquier celular con internet.

---

## 1. Crear el proyecto en Supabase (una sola vez, unos 10 minutos)

1. Entra a **supabase.com**, crea una cuenta y luego **New project**. Ponle nombre `esucar`, elige una contraseña para la base de datos y la región más cercana (São Paulo).
2. Espera a que el proyecto termine de crearse (1 a 2 minutos).
3. **Desactiva la confirmación por email** (importante: si no, el login falla):
   - Ve a **Authentication → Sign In / Providers → Email**.
   - Desactiva **Confirm email** y guarda.
4. **Crea las tablas y la seguridad:**
   - Ve a **SQL Editor → New query**.
   - Pega todo el contenido de `supabase/esquema.sql` y toca **Run**. Debe decir *Success*.
5. **Copia la URL y la llave del proyecto:**
   - En **Project Settings → API** (o en el botón **Connect**), copia la **Project URL**, que se ve como `https://abcdxyz.supabase.co`.
   - Copia también la llave **anon public** o **publishable**. **No** uses la `service_role` ni la `secret`.

## 2. Configurar la app

1. Abre `EsucarApp-Supabase` en Android Studio.
2. En `network/RetrofitClient.kt` reemplaza los datos de tu proyecto:
   ```kotlin
   private const val SUPABASE_URL = "https://abcdxyz.supabase.co/"   // con / al final
   const val SUPABASE_KEY = "tu_llave_anon_o_publishable"
   ```
3. Presiona ▶ en el emulador o en el celular. Ya no hay que cambiar la IP ni usar `adb reverse`.

## 3. Probar

1. Registra un **docente** (`profesor` / `123456`) y un **estudiante** (`pepito` / `123456`).
   - Supabase exige una contraseña de **mínimo 6 caracteres**.
   - Internamente, el usuario se convierte en el email `profesor@esucar.app`.
2. Repite el mismo recorrido de la versión anterior:
   - El docente publica un material.
   - El estudiante lo ve, lo completa, lo descarga y envía una consulta.
   - El docente responde la consulta.
   - El estudiante ve la respuesta.
   - Activa el modo avión y entra a **Descargas**.
3. En Supabase puedes ver los datos en **Table Editor**, y los usuarios en **Authentication → Users**.

---

## Cómo cumple la rúbrica

| Criterio | Cómo se cumple |
|---|---|
| **Navegación segura** | La app no muestra pantallas privadas sin token ni con el rol equivocado (`RutaProtegida`). Todas las peticiones llevan el JWT de Supabase. Las **políticas RLS** hacen que el estudiante **solo reciba sus propias consultas y su progreso**, y que solo el docente pueda cargar material o responder. |
| **Registro y autenticación** | `POST auth/v1/signup` registra con `username` y `rol`; un *trigger* crea el perfil en `profiles`. `POST auth/v1/token` entrega el JWT y luego se lee el rol desde `profiles` para redirigir. |
| **Mensajes docente ↔ estudiante** | `POST rest/v1/consultas` (estudiante) y `PATCH rest/v1/consultas?id=eq.X` (docente responde). |
| **Docente carga material a una unidad** | `POST rest/v1/materiales` (RLS: solo DOCENTE). |
| **Barra de progreso** | `POST rest/v1/progreso` al completar; `GET rest/v1/progreso` para calcular el %. |
| **Descargar sin conexión** | Room (SQLite local), igual que la versión anterior. |

## Endpoints usados (ApiService.kt)

| Método | Ruta | Para qué |
|---|---|---|
| POST | `auth/v1/signup` | Registrar |
| POST | `auth/v1/token?grant_type=password` | Login → `access_token` |
| GET | `rest/v1/profiles?id=eq.<uuid>` | Leer el rol del usuario |
| GET / POST | `rest/v1/materiales` | Ver / cargar material |
| GET / POST | `rest/v1/consultas` | Ver / enviar consultas |
| PATCH | `rest/v1/consultas?id=eq.<id>` | Responder |
| GET / POST | `rest/v1/progreso` | Ver / marcar completado |

Todas las peticiones llevan el header `apikey` (lo agrega `RetrofitClient`). Las de las tablas llevan además `Authorization: Bearer <token>`.

## Problemas comunes

| Síntoma | Causa y solución |
|---|---|
| Login dice «Usuario o contraseña incorrectos» con datos correctos | Quedó activo **Confirm email**: desactívalo (paso 1.3) y vuelve a registrar el usuario. |
| «No se encontró el perfil del usuario» | No se ejecutó `esquema.sql` antes de registrar. Ejecútalo, borra el usuario en *Authentication → Users* y regístralo de nuevo. |
| Error 401 al cargar datos | URL o llave mal copiadas en `RetrofitClient.kt`, o la sesión expiró (dura 1 hora): vuelve a iniciar sesión. |
| Error 403 al publicar o enviar | Es la seguridad funcionando: ese rol no tiene permiso para esa acción (RLS). |
