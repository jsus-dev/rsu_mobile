# RECOLECTA · App móvil (RSU Reciclaje)

App Android del proyecto **RSU Reciclaje** para la Municipalidad Distrital de José Leonardo Ortiz. Es la parte móvil del sistema de recolección de residuos sólidos y la usan dos tipos de usuario:

- **Conductor:** ve su programación del día, registra su asistencia e inicia o finaliza recorridos con GPS.
- **Ciudadano:** consulta su zona y el horario de recolección, y califica el servicio.

La app consume la API del sistema web (Laravel). Mientras la API no esté publicada, se trabaja con **datos mock**.
---

## Estructura del proyecto

```
com.example.rsu_moviles/
├── RecolectaApp.java      → Application: Context global de la app
│
├── data/                  → TODO lo relacionado con datos
│   ├── local/             → Datos guardados en el celular (SessionManager: token y rol)
│   ├── mock/              → Datos de prueba mientras no exista la API
│   ├── model/             → Clases que representan las tablas de la BD (Usuario, Zona, Recorrido…)
│   ├── network/
│   │   ├── ApiClient.java       → Configuración de Retrofit (URL base, timeouts, interceptores)
│   │   ├── ApiService.java      → Endpoints de la API (@GET, @POST…)
│   │   ├── AuthInterceptor.java → Agrega el token y "Accept: application/json" a cada petición
│   │   ├── request/             → Lo que se ENVÍA a la API (LoginRequest, RegistroRequest…)
│   │   └── response/            → Lo que RESPONDE la API (ApiResponse<T>, LoginResponse…)
│   └── repository/        → Único punto de acceso a los datos (hoy usa mock, luego Retrofit)
│
├── service/               → Servicios en segundo plano (RastreoRecorridoService: GPS del recorrido)
│
├── ui/                    → TODO lo relacionado con pantallas
│   ├── adapter/           → Adapters de RecyclerView reutilizables entre módulos
│   ├── components/        → Componentes con lógica Java (custom views, diálogos, bottom sheets)
│   ├── auth/              → Bienvenida, tipo de acceso, login y registro
│   ├── conductor/         → Activity y pantallas del conductor (home, recorrido, asistencia, perfil)
│   ├── ciudadano/         → Activity y pantallas del ciudadano (home, calificar, perfil)
│   └── common/            → Pantallas compartidas por ambos roles (zona/MiZonaFragment)
│
└── utils/                 → Funciones de ayuda y constantes (Constantes, FechaUtils, MapaUtils…)
```

```
res/
├── drawable/      → Íconos (ic_*) y fondos/formas (bg_*)
├── layout/        → Todos los XML de pantallas y componentes
├── menu/          → Menús de la barra inferior (menu_bottom_conductor, menu_bottom_ciudadano)
├── navigation/    → Grafos de navegación (nav_auth, nav_conductor, nav_ciudadano)
├── values/        → colors, strings, dimens, themes
└── values-sw600dp/→ Medidas para tablets (solo lo que cambia)
```

> **Nota:** el nombre del módulo `conductor/` está pendiente de confirmar. Si el ayudante también usará la app, pasará a llamarse `trabajador/`.

### ¿Dónde va cada cosa?

| Voy a crear… | Va en… |
|---|---|
| Una pantalla nueva | `ui/<módulo>/` → `XxxFragment` + `XxxViewModel` (juntos) |
| El layout de esa pantalla | `res/layout/fragment_xxx.xml` |
| Una clase que representa una tabla | `data/model/` |
| Un endpoint nuevo | Método en `data/network/ApiService.java` |
| El cuerpo que se envía a un endpoint | `data/network/request/` |
| Una respuesta con forma especial | `data/network/response/` |
| Datos de prueba | `data/mock/` |
| La lógica para obtener esos datos | `data/repository/` |
| Un adapter de lista | `ui/adapter/` + su fila en `res/layout/item_xxx.xml` |
| Un componente solo visual | `res/layout/view_xxx.xml` (se usa con `<include>`) |
| Un componente con lógica Java | `ui/components/` |
| Un texto | `res/values/strings.xml` (nunca escrito directo en el layout) |
| Un color | `res/values/colors.xml` (nunca un `#HEX` en el layout) |
| Un margen o tamaño | `res/values/dimens.xml` (nunca `24dp` directo en el layout) |

---

## Ejecutar el proyecto

1. Clonar el repositorio y abrirlo en Android Studio.
2. Esperar a que termine **Gradle Sync**.
3. Ejecutar en un emulador o dispositivo físico.

### Cuentas de prueba (mock)

| Rol | Email | Contraseña |
|---|---|---|
| Conductor | `conductor@munijlo.gob.pe` | `123456` |
| Ciudadano | `maria@email.com` | `123456` |

Las cuentas creadas desde el Registro viven en memoria y se borran al cerrar la app.

### Conectar con la API

Cuando la API esté publicada, cambiar `BASE_URL` en `data/network/ApiClient.java` (debe terminar en `/`) y reemplazar las llamadas mock de cada Repository por las de `ApiService`.
