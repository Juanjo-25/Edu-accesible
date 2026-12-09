# Banco de Estudio Universitario

Plataforma para estudiar con material verificado por universidad y materia: los estudiantes suben talleres,
parciales, exámenes, libros y fórmulas; un moderador los aprueba; un **Agente de IA** genera quizzes a partir
del material aprobado y **asesores reales** ofrecen tutorías con tarifa por hora, publican su hoja de vida y
reciben calificaciones de los estudiantes.

| Capa | Tecnología |
|------|------------|
| Backend | Java 21 · Spring Boot 3.3.13 · Arquitectura Hexagonal · Spring Security + JWT · Spring Data JPA · Apache PDFBox 3 · LangChain4j 1.8 (OpenAI / Gemini) |
| Base de datos y archivos | Supabase (PostgreSQL + Storage) |
| Frontend | React 18 · Vite 6 · React Router 6 · Tailwind CSS 3 · Lucide · Axios |
| Pruebas de API | Bruno (66 peticiones con tests y captura automática de token) |
| Despliegue | Vercel (frontend) · Render o Railway (backend con Docker) |

---

## Índice

1. [Estructura del repositorio](#1-estructura-del-repositorio)
2. [Requisitos](#2-requisitos)
3. [Levantar todo en local en 15 minutos](#3-levantar-todo-en-local-en-15-minutos)
4. [Modo rápido sin Supabase (2 minutos)](#4-modo-rápido-sin-supabase-2-minutos)
5. [Probar la API con Bruno](#5-probar-la-api-con-bruno)
6. [Desplegar en la nube](#6-desplegar-en-la-nube)
7. [Variables de entorno](#7-variables-de-entorno)
8. [Seguridad antes de abrir la plataforma](#8-seguridad-antes-de-abrir-la-plataforma)
9. [Solución de problemas](#9-solución-de-problemas)
10. [Referencia de endpoints](#10-referencia-de-endpoints)

---

## 1. Estructura del repositorio

```
Edu_accesible/
├── database/
│   ├── supabase_schema.sql            Tablas, índices, RLS, bucket y datos semilla (idempotente)
│   ├── migracion_solo_politecnico.sql Limpia el catálogo anterior (solo si ya cargaste la versión vieja)
│   ├── migracion_cv_calificaciones.sql Hoja de vida y calificaciones de asesores (bases creadas antes)
│   └── seed-files/calculo-limites-derivadas.pdf
├── backend/                           Java 21 + Spring Boot (Arquitectura Hexagonal)
│   ├── Dockerfile                     Multi-stage, listo para Render/Railway
│   ├── .env.example                   Plantilla de variables de entorno
│   ├── mvnw / mvnw.cmd                Maven Wrapper (no necesitas instalar Maven)
│   └── src/main/java/com/bancoestudio/
│       ├── domain/                    Modelos puros + puertos in/out (sin Spring ni JPA)
│       ├── application/service/       Casos de uso
│       └── infrastructure/            REST, JPA, JWT, Supabase Storage, PDFBox, LangChain4j
├── frontend/                          React 18 + Vite + Tailwind
│   ├── vercel.json                    Reescrituras para que las rutas funcionen al recargar
│   ├── .env.example
│   └── src/ (api, context, components, pages, hooks, utils)
└── bruno/                             Colección de Bruno (7 carpetas, entornos Local y Produccion)
```

**Usuarios semilla** (contraseña `Password123!` para todos):

| Rol | Correo | Al iniciar sesión va a |
|-----|--------|------------------------|
| ADMIN_JEFE | admin@bancoestudio.co | `/admin` |
| SUB_ADMIN | moderador@bancoestudio.co | `/moderacion` |
| ASESOR | asesor@bancoestudio.co | `/perfil` |
| ESTUDIANTE | estudiante@bancoestudio.co | `/asignaturas` |

**Catálogo inicial:** Politécnico Colombiano Jaime Isaza Cadavid (Medellín) con sus carreras de ingeniería. Las
materias, códigos y semestres salen de los planes de estudio oficiales vigentes que publica la institución en
[politecnicojic.edu.co](https://www.politecnicojic.edu.co/programas-ingenierias) (consultados el 2 de diciembre de 2026).
En el catálogo cada carrera ocupa el nivel "Facultad / Carrera" y tiene su propia copia de las materias que comparte con
otras (por ejemplo, Cálculo Diferencial).

| Carrera | Plan | Materias |
|---------|------|---------:|
| Ingeniería Informática | 8210 | 51 |
| Ingeniería Civil | 9512 | 87 |
| Ingeniería en Ciencia de Datos | 110A | 46 |
| Ingeniería en Automatización y Control | 7610 | 54 |
| Ingeniería en Seguridad y Salud en el Trabajo | 8711 | 59 |
| Ingeniería de Productividad y Calidad | 9210 | 78 |
| Ingeniería Agropecuaria | 8611 | 51 |

Se omitieron los cupos genéricos de electivas y líneas de profundización ("Electiva I", "Línea de profundización 1").
Las optativas con nombre propio sí están incluidas y lo indican en su descripción.

---

## 2. Requisitos

| Herramienta | Versión | Comprobar |
|-------------|---------|-----------|
| Java (JDK) | 21 o superior | `java -version` |
| Node.js | 20.19 o superior | `node -v` |
| Git | cualquiera | `git --version` |
| Cuenta en [Supabase](https://supabase.com) | plan gratuito | — |
| API key de IA (opcional) | [Google AI Studio](https://aistudio.google.com/apikey) (Gemini) u OpenAI | — |
| [Bruno](https://www.usebruno.com/downloads) | app de escritorio | — |

> Maven **no** es necesario: el backend trae `./mvnw`. Docker solo hace falta si quieres construir la imagen en tu máquina.

---

## 3. Levantar todo en local en 15 minutos

### Paso 1 · Crear el proyecto en Supabase (4 min)

1. Entra a [supabase.com/dashboard](https://supabase.com/dashboard) → **New project**.
2. Nombre: `banco-estudio`. Escribe una **Database Password** y guárdala (la necesitarás).
3. Región: la más cercana a tus usuarios (p. ej. *South America (São Paulo)* o *East US*). Crea el proyecto y espera ~2 min.

### Paso 2 · Crear tablas, datos semilla y bucket (1 min)

1. Menú lateral → **SQL Editor** → **New query**.
2. Copia **todo** el contenido de `database/supabase_schema.sql`, pégalo y pulsa **Run**.
3. Debe responder `Success. No rows returned`. El script es idempotente: puedes volver a ejecutarlo sin duplicar datos.

Esto crea las 12 tablas, los índices, activa Row Level Security, carga el **Politécnico Colombiano Jaime Isaza
Cadavid** con sus **7 carreras de ingeniería y 426 materias** del pensum oficial, los 4 usuarios de prueba, un asesor
con perfil y un material aprobado con texto (para probar el quiz de inmediato) y crea el bucket privado
**`materiales`** en Storage.

> ¿Ya habías ejecutado una versión anterior del script (con UNAL, UdeA, Univalle y UIS)? Ejecuta primero
> `database/migracion_solo_politecnico.sql` y después vuelve a ejecutar `database/supabase_schema.sql`.

> ¿Tu base ya existía antes de la hoja de vida y las calificaciones de asesores? Ejecuta
> `database/migracion_cv_calificaciones.sql` **antes** de desplegar el backend nuevo (o vuelve a ejecutar el script
> completo). Sin esas columnas el backend responde 500 al listar asesores.

### Paso 3 · Configurar Supabase Storage (2 min)

1. Menú lateral → **Storage** → verifica que existe el bucket **`materiales`** marcado como **Private**.
   (Si no aparece, créalo: *New bucket* → nombre `materiales` → desactiva *Public bucket*.)
2. Abre el bucket → **Create folder** → `seed` → entra a la carpeta → **Upload file** →
   sube `database/seed-files/calculo-limites-derivadas.pdf` **sin cambiarle el nombre**.
   Así funciona la descarga del material de ejemplo.
3. Copia la llave del servidor: **Project Settings → API Keys → pestaña "Legacy API keys"** → `service_role` (**Reveal** → copiar).

> ⚠️ La `service_role` salta todas las reglas de seguridad: **solo** va en el backend, nunca en el frontend ni en GitHub.
> El backend se probó con la llave `service_role` (formato JWT). Si tu proyecto solo muestra las llaves nuevas
> `sb_secret_...`, pruébala: el backend la envía en los encabezados `apikey` y `Authorization`. Si Storage
> responde 401, vuelve a la llave `service_role`.

4. Copia también la **Project URL** (Project Settings → Data API, p. ej. `https://abcdxyz.supabase.co`).

### Paso 4 · Cadena de conexión a la base de datos (1 min)

1. Arriba en el dashboard pulsa **Connect**.
2. Elige **Session pooler** (funciona con IPv4, que es lo que usan Render, Railway y la mayoría de redes domésticas).
3. Con los datos que muestra arma estas 3 variables (el host exacto cambia según tu región, cópialo tal cual):

```bash
DB_URL=jdbc:postgresql://aws-0-sa-east-1.pooler.supabase.com:5432/postgres?sslmode=require
DB_USERNAME=postgres.TU_PROJECT_REF
DB_PASSWORD=la_password_del_paso_1
```

> Usa el puerto **5432** (Session pooler). El *Transaction pooler* (6543) no admite las sentencias preparadas de Hibernate.

### Paso 5 · Backend (4 min)

```bash
cd backend
```

```bash
cp .env.example .env
```

Edita `backend/.env` con los valores de los pasos 3 y 4 y genera un secreto para los tokens JWT:

```bash
openssl rand -base64 48
```

Pega el resultado en `JWT_SECRET`. Para la IA, pon tu llave en `GEMINI_API_KEY` (o usa `AI_PROVIDER=demo` para generar quizzes sin IA).

> Si algún valor tiene caracteres especiales (`$`, `&`, espacios), enciérralo en comillas simples: `DB_PASSWORD='mi$clave'`.

Carga las variables y arranca (macOS / Linux):

```bash
set -a && source .env && set +a && ./mvnw spring-boot:run
```

En Windows (PowerShell):

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#].*=' } | ForEach-Object { $k, $v = $_ -split '=', 2; [Environment]::SetEnvironmentVariable($k.Trim(), $v.Trim()) }; .\mvnw.cmd spring-boot:run
```

La primera vez descarga dependencias (~2 min). Cuando veas `Started BancoEstudioApplication`, comprueba:

```bash
curl http://localhost:8080/actuator/health
```

Debe responder `{"status":"UP"}`.

### Paso 6 · Frontend (3 min)

En otra terminal:

```bash
cd frontend
```

```bash
cp .env.example .env
```

```bash
npm install
```

```bash
npm run dev
```

Abre **http://localhost:5173** e inicia sesión con cualquiera de los usuarios semilla.

**Recorrido sugerido para comprobar todo (5 min):**

1. `estudiante@` → Asignaturas → carrera *Ingeniería Informática* → busca "calculo" → *Cálculo Diferencial* → pestaña **Generador de Quiz IA** → genera y califica.
2. En la misma materia → **Subir aporte** (un PDF, indicando el **docente**: elígelo de la lista o escríbelo) → queda *Pendiente* (lo ves en **Mi perfil**).
3. En **Mi perfil** → postúlate como asesor.
4. Sal y entra como `moderador@` → **Moderación** → aprueba el aporte.
5. Entra como `admin@` → **Admin** → aprueba la postulación; prueba *Hacer Sub-Admin* y crea una materia.

---

## 4. Modo rápido sin Supabase (2 minutos)

Para desarrollar sin internet ni llaves: PostgreSQL local, archivos en disco e IA en modo demo.
La arquitectura hexagonal permite cambiar los adaptadores solo con variables de entorno.

```bash
createdb banco_estudio
```

```bash
psql -d banco_estudio -f database/supabase_schema.sql
```

```bash
cd backend && DB_URL=jdbc:postgresql://localhost:5432/banco_estudio DB_USERNAME=$USER DB_PASSWORD= STORAGE_PROVIDER=local AI_PROVIDER=demo ./mvnw spring-boot:run
```

(Ajusta `DB_USERNAME`/`DB_PASSWORD` a tu PostgreSQL local. El bucket de Storage del script se omite automáticamente fuera de Supabase.)

---

## 5. Probar la API con Bruno

### Desde la app de escritorio

1. Abre Bruno → **Open Collection** → selecciona la carpeta `bruno/` del repositorio.
2. Arriba a la derecha elige el entorno **Local** (o **Produccion** tras desplegar; edita su `baseUrl`).
3. Clic derecho sobre la colección → **Run** → *Run Collection*. Se ejecutan las 7 carpetas en orden.

| Carpeta | Qué prueba |
|---------|------------|
| 01-Autenticacion | Login de los 4 roles, registro, `/me`, errores 400/401 |
| 02-Catalogo | Métricas, Politécnico → carreras de ingeniería → materias (búsqueda sin tildes), detalle |
| 03-Materiales | Listado público, subida multipart de PDF con docente (obligatorio), mis aportes, URL firmada, 403 |
| 04-Moderacion | Bandeja, vista previa, aprobar, rechazar con motivo, jerarquía de roles, docentes de la materia y autocompletado |
| 05-Quiz-IA | Generación de quiz (todos los docentes o uno), validaciones |
| 06-Asesores | Tarjetas por materia, postulación, perfil de tutoría, hoja de vida y calificaciones (crear, permisos, moderar) |
| 07-Admin | Aprobar asesor, promover/revocar Sub-Admin, permisos y validaciones del catálogo (sin crear datos de prueba) |

**Captura automática de token:** cada login guarda su JWT en variables secretas del entorno
(`tokenAdmin`, `tokenSubAdmin`, `tokenAsesor`, `tokenEstudiante`, `tokenNuevo`) y las demás peticiones
las usan como `Bearer`. Los IDs necesarios (`materiaId`, `materialId`, `solicitudId`...) también se capturan con
scripts. Cada ejecución registra un estudiante con correo aleatorio, así que la colección se puede repetir.

### Desde la terminal

```bash
cd bruno && npx @usebruno/cli run -r --env Local
```

Resultado esperado: `Requests 66 (66 Passed)`.

---

## 6. Desplegar en la nube

### 6.1 Subir el código a GitHub

Crea un repositorio vacío en GitHub y, desde la raíz del proyecto:

```bash
git init && git add . && git commit -m "Banco de Estudio MVP"
```

```bash
git branch -M main && git remote add origin https://github.com/TU_USUARIO/banco-estudio.git && git push -u origin main
```

> `.gitignore` excluye `.env`, `node_modules` y `target`: tus llaves no se suben.

### 6.2 Backend en Render (opción recomendada)

1. [dashboard.render.com](https://dashboard.render.com) → **New → Web Service** → conecta tu repositorio.
2. Configura:
   - **Root Directory:** `backend`
   - **Language / Runtime:** `Docker` (lo detecta por el `Dockerfile`)
   - **Instance Type:** Free
3. **Environment Variables** → agrega las de la [tabla de la sección 7](#7-variables-de-entorno). `PORT` no hace falta: Render la inyecta.
   En `CORS_ALLOWED_ORIGINS` pon por ahora `https://*.vercel.app`; la ajustas en el paso 6.4.
4. **Advanced → Health Check Path:** `/actuator/health`.
5. **Create Web Service**. El primer build tarda ~6-8 min. Al terminar tendrás una URL como
   `https://banco-estudio-api.onrender.com`. Comprueba `https://.../actuator/health`.

> El plan gratuito de Render "duerme" el servicio tras 15 min sin uso: la primera petición después tarda ~1 min.

### 6.2-bis Backend en Railway (alternativa)

1. [railway.com](https://railway.com) → **New Project → Deploy from GitHub repo** → elige el repositorio.
2. En el servicio → **Settings → Source → Root Directory:** `/backend` (usa el `Dockerfile` automáticamente).
3. **Variables** → agrega las de la sección 7 (Railway también inyecta `PORT`).
4. **Settings → Networking → Generate Domain** para obtener la URL pública.

### 6.3 Frontend en Vercel

1. [vercel.com/new](https://vercel.com/new) → importa el repositorio.
2. **Root Directory:** `frontend` (Framework Preset: **Vite**, detectado automáticamente).
3. **Environment Variables:** `VITE_API_URL` = URL del backend **sin** `/api` al final (p. ej. `https://banco-estudio-api.onrender.com`).
4. **Deploy**. Obtendrás `https://tu-app.vercel.app`.

`frontend/vercel.json` redirige todas las rutas a `index.html`, así que `/asignaturas/5` o `/admin` funcionan al recargar.

> Si cambias `VITE_API_URL`, vuelve a desplegar: Vite la incrusta en el build.

### 6.4 Conectar ambos (CORS)

En Render/Railway edita `CORS_ALLOWED_ORIGINS`:

```
https://tu-app.vercel.app,https://*.vercel.app
```

Guarda (se redespliega solo). Abre `https://tu-app.vercel.app`, inicia sesión y repite el recorrido del paso 6 local.
Para probar producción con Bruno, cambia `baseUrl` en `bruno/environments/Produccion.bru`.

---

## 7. Variables de entorno

### Backend (`backend/.env` en local; panel de Render/Railway en producción)

| Variable | Obligatoria | Ejemplo / valor | Descripción |
|----------|:-----------:|-----------------|-------------|
| `DB_URL` | ✅ | `jdbc:postgresql://aws-0-...pooler.supabase.com:5432/postgres?sslmode=require` | Session pooler de Supabase |
| `DB_USERNAME` | ✅ | `postgres.abcdxyz` | Usuario del pooler |
| `DB_PASSWORD` | ✅ | — | Password de la base de datos |
| `JWT_SECRET` | ✅ | salida de `openssl rand -base64 48` | Mínimo 32 caracteres |
| `JWT_EXPIRATION_MINUTES` | | `1440` | Vigencia del token (24 h) |
| `CORS_ALLOWED_ORIGINS` | ✅ | `https://tu-app.vercel.app,https://*.vercel.app` | Orígenes del frontend, separados por coma |
| `STORAGE_PROVIDER` | | `supabase` (defecto) o `local` | `local` guarda en disco (solo desarrollo) |
| `SUPABASE_URL` | ✅* | `https://abcdxyz.supabase.co` | *Si `STORAGE_PROVIDER=supabase` |
| `SUPABASE_SERVICE_ROLE_KEY` | ✅* | `eyJhbGciOi...` | Llave `service_role` (solo backend) |
| `SUPABASE_BUCKET` | | `materiales` | Nombre del bucket |
| `AI_PROVIDER` | | `demo` (defecto), `gemini` u `openai` | Proveedor del Agente de IA |
| `GEMINI_API_KEY` | ✅* | — | *Si `AI_PROVIDER=gemini` |
| `GEMINI_MODEL` | | `gemini-3.5-flash-lite` | Modelo de Gemini (`gemini-2.5-flash` ya no está disponible para cuentas nuevas) |
| `OPENAI_API_KEY` | ✅* | — | *Si `AI_PROVIDER=openai` |
| `OPENAI_MODEL` | | `gpt-4o-mini` | Modelo de OpenAI |
| `PUBLIC_BASE_URL` | | `http://localhost:8080` | Solo para enlaces del almacenamiento `local` |
| `PORT` | | `8080` | Render y Railway la inyectan |

Si falta una variable obligatoria, el backend **no arranca** y el log dice exactamente cuál.

### Frontend (`frontend/.env` en local; panel de Vercel en producción)

| Variable | Ejemplo | Descripción |
|----------|---------|-------------|
| `VITE_API_URL` | `http://localhost:8080` | URL del backend sin `/api` |

---

## 8. Seguridad antes de abrir la plataforma

1. **Cambia las contraseñas de los usuarios semilla** (todos usan `Password123!`). En Supabase → SQL Editor:

   ```sql
   update usuarios
   set password_hash = extensions.crypt('UnaClaveLargaYUnica2025', extensions.gen_salt('bf', 10))
   where email = 'admin@bancoestudio.co';
   ```

   Repite con cada correo semilla (o bórralos: al borrar `estudiante@` también se borra el material de ejemplo).
2. Usa un `JWT_SECRET` largo y aleatorio distinto en cada entorno; cambiarlo invalida todas las sesiones.
3. Nunca pongas `SUPABASE_SERVICE_ROLE_KEY` ni llaves de IA en el frontend o en GitHub.
4. Row Level Security queda activo **sin políticas**: la API pública de Supabase (llave `anon`) no puede leer
   ninguna tabla. Toda la autorización pasa por Spring Security.
5. Restringe `CORS_ALLOWED_ORIGINS` a tus dominios reales.

---

## 9. Solución de problemas

| Síntoma | Causa probable | Solución |
|---------|----------------|----------|
| El backend no arranca: `Configura SUPABASE_URL y SUPABASE_SERVICE_ROLE_KEY` | Faltan variables de Storage | Defínelas o usa `STORAGE_PROVIDER=local` |
| `JWT_SECRET debe tener al menos 32 caracteres` | Secreto corto | Genera uno con `openssl rand -base64 48` |
| `AI_PROVIDER inválido` / `Falta la variable GEMINI_API_KEY` | Configuración de IA | Usa `gemini`, `openai` o `demo` y su llave |
| `Connection refused` / `Network is unreachable` hacia Supabase | Conexión directa (solo IPv6) | Usa la cadena del **Session pooler** |
| `prepared statement "S_1" already exists` | Transaction pooler (puerto 6543) | Cambia al Session pooler (5432) |
| `password authentication failed` | Usuario sin el sufijo del proyecto | El usuario es `postgres.TU_PROJECT_REF` |
| En el navegador: `blocked by CORS policy` | Falta el dominio del frontend | Agrégalo a `CORS_ALLOWED_ORIGINS` y redespliega |
| El frontend dice "No se pudo conectar con el servidor" | `VITE_API_URL` incorrecta o backend dormido | Revisa la variable (sin `/api`) y espera el arranque en frío de Render |
| Al recargar `/asignaturas/5` en Vercel sale 404 | Root Directory incorrecto | Debe ser `frontend` (ahí está `vercel.json`) |
| Subir material responde 502 | Llave de Storage o bucket incorrectos | Revisa `SUPABASE_SERVICE_ROLE_KEY` y que el bucket `materiales` exista |
| Descargar el material semilla responde 404 | No se subió el PDF de ejemplo | Paso 3.2: súbelo a `seed/calculo-limites-derivadas.pdf` |
| Asesores responde 500 y el log dice `column ... cv_storage_path does not exist` | Falta la migración de hoja de vida y calificaciones | Ejecuta `database/migracion_cv_calificaciones.sql` en el SQL Editor |
| El quiz responde 400 "no tiene materiales APROBADOS con texto" | La materia no tiene PDFs aprobados legibles | Sube un PDF con texto (no escaneado) y apruébalo en Moderación |
| El quiz responde 502 | Llave de IA inválida o sin cuota | Revisa la llave; mientras tanto `AI_PROVIDER=demo` |
| Las fórmulas del quiz se ven como `\(x^2\)` | MathJax no cargó desde `cdn.jsdelivr.net` (red, bloqueador o integridad SRI distinta) | Revisa la consola del navegador; si cambiaste la versión en `frontend/src/utils/mathjax.js`, recalcula su hash |
| Un usuario sigue viendo un rol viejo en el menú | Cache local del navegador | Al abrir **Mi perfil** se refresca; el backend siempre usa el rol actual |

---

## 10. Referencia de endpoints

Base: `{API}/api`. 🔓 público · 🔑 cualquier usuario autenticado · 🎓 ASESOR · 🛡️ SUB_ADMIN o ADMIN_JEFE · 👑 ADMIN_JEFE.

| Método | Ruta | Acceso | Descripción |
|--------|------|:------:|-------------|
| POST | `/auth/registro` | 🔓 | Crea una cuenta ESTUDIANTE y devuelve el JWT |
| POST | `/auth/login` | 🔓 | Devuelve `{ token, tipo, expiraEn, usuario }` |
| GET | `/auth/me` | 🔑 | Usuario autenticado con su rol actual |
| GET | `/estadisticas` | 🔓 | Métricas de la Home |
| GET | `/catalogo/universidades` | 🔓 | Universidades (destacadas primero) |
| GET | `/catalogo/universidades/{id}/facultades` | 🔓 | Facultades de una universidad |
| GET | `/catalogo/materias?universidadId&facultadId&q` | 🔓 | Búsqueda en cascada (sin tildes) |
| GET | `/catalogo/materias/{id}` | 🔓 | Detalle de materia con contadores |
| GET | `/materias/{id}/materiales?tipo&docenteId&sinDocente` | 🔓 | Materiales APROBADOS (filtrables por tipo y docente) |
| GET | `/materias/{id}/docentes` | 🔓 | Docentes con materiales publicados en la materia y su conteo |
| GET | `/catalogo/universidades/{id}/docentes?q` | 🔓 | Autocompletado de docentes de la universidad |
| POST | `/materias/{id}/materiales` | 🔑 | Subir aporte (multipart: `archivo`, `titulo`, `tipo`, `descripcion` y el docente: `docenteId` o `docenteNombre`) |
| GET | `/materiales/mis-aportes` | 🔑 | Aportes propios con su estado |
| GET | `/materiales/{id}/descarga?vista` | 🔑 | URL firmada temporal (Supabase Storage) |
| POST | `/materias/{id}/quiz` | 🔑 | Quiz con IA `{ cantidadPreguntas: 3-15, dificultad, docenteId? }` |
| GET | `/materias/{id}/asesores` | 🔓 | Asesores verificados de la materia, con su promedio de estrellas y si tienen hoja de vida |
| POST | `/asesores/solicitudes` | 🔑 | Postularse como asesor (solo ESTUDIANTE) |
| GET | `/asesores/solicitudes/mia` | 🔑 | Última postulación (204 si no hay) |
| GET / PUT | `/asesores/perfil` | 🎓 | Ver / editar perfil de tutoría |
| POST / DELETE | `/asesores/perfil/cv` | 🎓 | Publicar o reemplazar (multipart `archivo`, PDF ≤ 5 MB) / retirar la hoja de vida |
| GET | `/asesores/{id}/cv?vista` | 🔑 | URL firmada temporal de la hoja de vida |
| GET | `/asesores/{id}/calificaciones` | 🔓 | Promedio, cantidad por estrella y reseñas |
| GET / PUT / DELETE | `/asesores/{id}/calificaciones/mia` | 🔑 | Mi reseña (204 si no hay) / crear o actualizar `{ puntuacion: 1-5, comentario? }` / borrarla |
| GET | `/moderacion/materiales?estado` | 🛡️ | Bandeja de moderación |
| PATCH | `/moderacion/materiales/{id}/aprobar` | 🛡️ | Aprobar material |
| PATCH | `/moderacion/materiales/{id}/rechazar` | 🛡️ | Rechazar con `{ motivo }` opcional |
| DELETE | `/moderacion/calificaciones/{id}` | 🛡️ | Retirar una reseña ofensiva o falsa |
| GET | `/admin/solicitudes-asesor?estado` | 👑 | Postulaciones |
| PATCH | `/admin/solicitudes-asesor/{id}/aprobar` | 👑 | Aprobar asesor (rol + perfil) |
| PATCH | `/admin/solicitudes-asesor/{id}/rechazar` | 👑 | Rechazar con `{ motivo }` opcional |
| GET | `/admin/usuarios?q&rol` | 👑 | Buscar usuarios |
| PATCH | `/admin/usuarios/{id}/promover-subadmin` | 👑 | Asignar SUB_ADMIN |
| PATCH | `/admin/usuarios/{id}/revocar-subadmin` | 👑 | Revocar SUB_ADMIN |
| POST | `/admin/universidades` · `/admin/facultades` · `/admin/materias` | 👑 | Gestión del catálogo |

Todos los errores responden con el mismo formato:

```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "mensaje": "Revisa los datos enviados", "ruta": "/api/...", "campos": { "email": "Correo inválido" } }
```
