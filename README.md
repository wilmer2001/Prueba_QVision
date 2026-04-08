# Bon-bonite QA Automation

**Prueba Técnica QA | Tester: Wilmer Rodriguez | Fecha: 07/04/2026**

---

## Tabla de Contenidos

1. [Descripción](#descripción)
2. [Stack Tecnológico](#stack-tecnológico)
3. [Arquitectura del Proyecto](#arquitectura-del-proyecto)
4. [Patrones de Diseño](#patrones-de-diseño)
5. [Estructura de Carpetas](#estructura-de-carpetas)
6. [Plan de Pruebas](#plan-de-pruebas)
7. [Casos de Prueba](#casos-de-prueba)
8. [Prerrequisitos](#prerrequisitos)
9. [Ejecución](#ejecución)
10. [Reportes y Evidencias](#reportes-y-evidencias)
11. [Bugs Encontrados](#bugs-encontrados)
12. [Convenciones del Proyecto](#convenciones-del-proyecto)
13. [Troubleshooting](#troubleshooting)

---

## Descripción

Proyecto de automatización de pruebas funcionales para el sitio web [https://www.bon-bonite.com](https://www.bon-bonite.com), desarrollado con **Java + Selenium WebDriver + Cucumber BDD**.

Cubre los flujos críticos del e-commerce: registro de usuario, login, navegación por categorías, envío del formulario PQRS, gestión de cuenta y bonos de regalo.

---

## Stack Tecnológico

| Herramienta | Versión | Rol |
|---|---|---|
| Java | 11 | Lenguaje de programación |
| Selenium WebDriver | 4.18.1 | Control del navegador Chrome |
| Cucumber | 7.15.0 | Framework BDD (Gherkin en español) |
| JUnit | 4.13.2 | Motor de ejecución de tests |
| WebDriverManager | 5.7.0 | Descarga automática del ChromeDriver |
| Maven | 3.x | Gestión de dependencias y build |

---

## Arquitectura del Proyecto

```
TestRunner (JUnit + Cucumber)
        │
        ├── Lee archivos .feature (Gherkin)
        │
        ├── Ejecuta Step Definitions
        │       │
        │       └── Llaman a Page Objects (POM)
        │               │
        │               └── Interactúan con Selenium WebDriver
        │                           │
        │                           └── Controla Google Chrome
        │
        └── Hooks (@Before / @After)
                ├── Inicializa/cierra WebDriver (DriverManager Singleton)
                ├── Registra usuarios de prueba según el tag del escenario
                └── Captura screenshots en caso de fallo
```

### Flujo de ejecución por escenario

```
mvn test
  └─> Surefire encuentra TestRunner.java
        └─> Cucumber lee los .feature
              └─> Para cada Scenario:
                    1. @Before (order=1) → getDriver() → abre Chrome
                    2. @Before (order=2) → precondiciones por tag (@ESC-002, @miCuenta)
                    3. Steps Given/When/Then → orquestan Page Objects
                    4. Page Objects → Selenium interactúa con el DOM
                    5. @After → screenshot si falla, quitDriver()
```

---

## Patrones de Diseño

### Page Object Model (POM)
Cada página del sitio está representada por una clase Java que encapsula sus localizadores y acciones. Los Steps nunca interactúan con el DOM directamente.

```
BasePage  (clase abstracta — métodos comunes: waitForElement, typeIn, clickOn)
  ├── LoginRegisterPage   → /mi-cuenta/  (login + registro WooCommerce)
  ├── PQRSPage            → /pqrs/       (formulario Forminator con Select2)
  ├── MiCuentaPage        → /mi-cuenta/edit-account/
  └── HomePage            → /            (navegación principal)
```

### Singleton — DriverManager
El `WebDriver` se crea una sola vez por ejecución y se reutiliza en todos los Steps. Se destruye en el `@After` al finalizar cada escenario.

### BDD — Cucumber + Gherkin
Los casos de prueba están escritos en lenguaje natural (Given/When/Then), separando la descripción del comportamiento de la implementación técnica.

### Hooks con orden y filtros de tag
`@Before(order=1)` inicializa el driver siempre. `@Before(order=2, value="@tag")` aplica precondiciones solo a los escenarios que llevan ese tag.

---

## Estructura de Carpetas

```
bonbonite-automation/
├── pom.xml
└── src/
    └── test/
        ├── java/com/bonbonite/
        │   ├── pages/
        │   │   ├── BasePage.java             → Clase base: WebDriverWait, typeIn, clickOn
        │   │   ├── HomePage.java             → Navegación por menú y categorías
        │   │   ├── LoginRegisterPage.java    → Login y registro de usuarios
        │   │   ├── MiCuentaPage.java         → Edición de perfil e historial de pedidos
        │   │   └── PQRSPage.java             → Formulario PQRS (Forminator + Select2)
        │   ├── steps/
        │   │   ├── Hooks.java                → Setup/Teardown + screenshots de fallos
        │   │   ├── LoginSteps.java           → Steps de ESC-002
        │   │   ├── RegistroSteps.java        → Steps de ESC-001 y ESC-007
        │   │   ├── NavegacionSteps.java      → Steps de ESC-003 y ESC-006
        │   │   ├── PQRSSteps.java            → Steps de ESC-004
        │   │   └── MiCuentaSteps.java        → Steps de ESC-005
        │   ├── runner/
        │   │   └── TestRunner.java           → Runner principal: rutas, plugins, tags
        │   └── utils/
        │       └── DriverManager.java        → Singleton del WebDriver
        └── resources/
            ├── features/
            │   ├── registro.feature          → ESC-001, ESC-007
            │   ├── login.feature             → ESC-002
            │   ├── navegacion_modulos.feature → ESC-003
            │   ├── pqrs.feature              → ESC-004
            │   ├── mi_cuenta.feature         → ESC-005
            │   └── bonos_regalo.feature      → ESC-006
            └── cucumber.properties
```

---

## Plan de Pruebas

### Alcance

**Incluido:**
- Registro de nuevo usuario (flujo exitoso y fallido)
- Inicio de sesión con credenciales válidas e inválidas
- Navegación por categorías del menú principal
- Envío del formulario PQRS (completo y con campos vacíos)
- Gestión de datos del perfil (email) e historial de pedidos
- Navegación al módulo de Bonos de regalo

**Excluido:**
- Proceso de compra / checkout / pagos
- Gestión del carrito de compras
- Funcionalidades de administrador
- Pruebas de carga o rendimiento
- Pruebas en otros navegadores (solo Chrome)

### Tipo de pruebas
- **Funcionales** — verifican que cada flujo de usuario produce el resultado correcto
- **Regresión** — la suite completa puede ejecutarse ante cualquier cambio en el sitio
- **Smoke** — subset de escenarios `@exitoso` para validación rápida post-deploy

### Criterios de entrada
- El sitio `https://www.bon-bonite.com` está disponible y accesible
- Java 11+ y Maven 3.x instalados en el equipo
- Google Chrome instalado

### Criterios de salida
- La suite completa pasa con 0 escenarios fallidos
- Los reportes HTML/JSON/XML están generados en `target/cucumber-reports/`

### Riesgos identificados

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Anti-spam de Forminator bloquea envíos repetidos | Alto | Email único generado con `System.currentTimeMillis()` |
| WooCommerce requiere usuario pre-existente para login | Alto | Hook `@Before` registra el usuario antes del escenario |
| Tiempos de respuesta variables del servidor | Medio | `WebDriverWait` explícitas con polling configurable |
| Cambios en el DOM del sitio rompen localizadores | Medio | Selectores por `name`/`id` — más estables que XPath absolutos |
| ChromeDriver desactualizado respecto a Chrome | Bajo | WebDriverManager descarga la versión correcta automáticamente |

### Ambiente de pruebas

| Parámetro | Valor |
|---|---|
| URL base | https://www.bon-bonite.com |
| Navegador | Google Chrome (última versión estable) |
| Sistema Operativo | Windows 11 |
| Modo de ejecución | Headed (ventana visible) |
| Timeout global | 8 segundos (BasePage) |
| Timeout PQRS | 35 segundos (polling cada 2s) |

---

## Casos de Prueba

### ESC-001 — Registro exitoso de nuevo usuario

| Campo | Detalle |
|---|---|
| **Módulo** | Registro de Usuario |
| **Prioridad** | Alta |
| **Precondición** | El usuario NO tiene una cuenta registrada en el sitio |
| **URL** | https://www.bon-bonite.com/mi-cuenta/ |

**Pasos:**
1. Navegar a `/mi-cuenta/`
2. Hacer clic en el botón para mostrar el formulario de registro
3. Ingresar cédula (valor único generado en runtime)
4. Ingresar nombres, apellidos, email (único en runtime), contraseña y confirmación
5. Aceptar el tratamiento de datos personales
6. Hacer clic en "Registrarme"

**Resultado esperado:** El sistema redirige al panel de Mi Cuenta y el usuario queda autenticado.

---

### ESC-002 — Inicio de sesión exitoso

| Campo | Detalle |
|---|---|
| **Módulo** | Login |
| **Prioridad** | Alta |
| **Precondición** | Existe una cuenta con cédula `123456781` y contraseña `123456QA2` |
| **URL** | https://www.bon-bonite.com/mi-cuenta/ |

**Pasos:**
1. Navegar a `/mi-cuenta/`
2. Ingresar cédula `123456781`
3. Ingresar contraseña `123456QA2`
4. Hacer clic en "Iniciar Sesión"

**Resultado esperado:** El sistema autentica al usuario y lo redirige al panel de Mi Cuenta.

---

### ESC-003 — Navegación por módulos de categorías

| Campo | Detalle |
|---|---|
| **Módulo** | Navegación |
| **Prioridad** | Media |
| **Precondición** | Ninguna — el usuario puede ser anónimo |
| **URL** | https://www.bon-bonite.com |

**Pasos (se repiten para cada categoría):**
1. Navegar a la página principal
2. Hacer clic en el módulo del menú: Zapatos / Bolsos / Cinturones / Accesorios / Outlet
3. Verificar que la URL cambia a la categoría correspondiente
4. Verificar que se muestran productos en la página

**Resultado esperado:** La página de categoría carga correctamente y muestra productos.

---

### ESC-004 — Envío exitoso del formulario PQRS

| Campo | Detalle |
|---|---|
| **Módulo** | PQRS |
| **Prioridad** | Media |
| **Precondición** | Ninguna — formulario público |
| **URL** | https://www.bon-bonite.com/pqrs/ |

**Datos de entrada:**

| Campo | Valor |
|---|---|
| Punto de Venta | Virtual (Bon-Bonite Virtual) |
| Nombre Completo | Juan Perez Rodriguez |
| Dirección | Calle 10 20-30 Medellin |
| Tipo Documento | CC |
| Número Documento | 123456789 |
| Teléfono | 3001234567 |
| Email | generado en runtime |
| Tipo | Consultas y solicitudes de información |
| Causal | Operación no solicitada |
| Descripción | Solicito informacion sobre disponibilidad de productos |

**Pasos:**
1. Navegar a `/pqrs/` y esperar que el formulario Forminator cargue
2. Completar todos los campos del formulario
3. Marcar el checkbox de consentimiento de datos
4. Hacer clic en "CREAR PQRS"
5. Esperar la respuesta del servidor (hasta 35 segundos)

**Resultado esperado:** El sistema muestra mensaje de confirmación de envío exitoso.

---

### ESC-005 — Modificación de datos del usuario

| Campo | Detalle |
|---|---|
| **Módulo** | Mi Cuenta |
| **Prioridad** | Alta |
| **Precondición** | Existe cuenta con cédula `123456789` y contraseña `Test1234*` |
| **URL** | https://www.bon-bonite.com/mi-cuenta/ |

**Pasos:**
1. Iniciar sesión con las credenciales de prueba
2. Navegar a "Detalles de la cuenta"
3. Actualizar el email a `juan.updated@test.com`
4. Hacer clic en "Guardar cambios"

**Resultado esperado:** El sistema muestra mensaje de actualización exitosa.

---

### ESC-006 — Navegación al módulo Bonos de regalo

| Campo | Detalle |
|---|---|
| **Módulo** | Bonos de Regalo |
| **Prioridad** | Baja |
| **Precondición** | Ninguna |
| **URL** | https://www.bon-bonite.com |

**Pasos:**
1. Navegar a la página principal
2. Hacer clic en "Bonos de regalo" en el menú
3. Verificar que la página de bonos carga
4. Verificar que el título de la página contiene "Bonos"

**Resultado esperado:** La página de Bonos de regalo carga y muestra la información disponible.

---

### ESC-007 — Registro fallido con contraseñas que no coinciden

| Campo | Detalle |
|---|---|
| **Módulo** | Registro de Usuario |
| **Prioridad** | Alta |
| **Precondición** | Ninguna |
| **URL** | https://www.bon-bonite.com/mi-cuenta/ |

**Pasos:**
1. Navegar a `/mi-cuenta/` y mostrar el formulario de registro
2. Completar los datos con contraseña `Test1234*` y confirmación `Diferente1*`
3. Aceptar tratamiento de datos y hacer clic en "Registrarme"

**Resultado esperado:** El sistema muestra mensaje de error indicando que las contraseñas no coinciden y el usuario NO queda registrado.

---

## Prerrequisitos

1. **Java 11+** instalado y configurado en `PATH`
2. **Maven 3.x** instalado
3. **Google Chrome** instalado (ChromeDriver se gestiona automáticamente)

Verificar instalación:
```bash
java -version
mvn -version
```

---

## Ejecución

```bash
# Ejecutar todos los escenarios
mvn test

# Ejecutar por tag de escenario
mvn test -Dcucumber.filter.tags="@ESC-001"
mvn test -Dcucumber.filter.tags="@ESC-004"

# Ejecutar por módulo
mvn test -Dcucumber.filter.tags="@registro"
mvn test -Dcucumber.filter.tags="@login"
mvn test -Dcucumber.filter.tags="@pqrs"
mvn test -Dcucumber.filter.tags="@miCuenta"
mvn test -Dcucumber.filter.tags="@navegacion"
mvn test -Dcucumber.filter.tags="@bonosRegalo"

# Ejecutar solo escenarios exitosos (smoke test)
mvn test -Dcucumber.filter.tags="@exitoso"

# Excluir escenarios en desarrollo
mvn test -Dcucumber.filter.tags="not @wip"
```

---

## Reportes y Evidencias

Después de cada ejecución, los reportes se generan automáticamente en:

```
target/
└── cucumber-reports/
    ├── cucumber.html   → Reporte visual con pasos, duración y screenshots de fallos
    ├── cucumber.json   → Integrable con Jenkins, Azure DevOps, Allure
    └── cucumber.xml    → Formato JUnit compatible con cualquier servidor de CI
```

Los **screenshots** se capturan automáticamente cuando un escenario falla y se adjuntan al reporte HTML con el nombre del escenario.

---

## Bugs Encontrados

Durante el desarrollo de la automatización se identificaron los siguientes comportamientos del sitio:

### BUG-001 — Campo "Causal" no documentado en la interfaz PQRS

| Campo | Detalle |
|---|---|
| **Severidad** | Media |
| **Módulo** | PQRS |
| **Descripción** | El formulario PQRS contiene un campo select "Causal" (`select-4`) que no está referenciado en ninguna documentación pública del sitio. Si no se selecciona, el formulario no se envía correctamente. |
| **Impacto** | Usuarios que no noten el campo pueden abandonar el formulario sin completarlo |
| **Estado** | Identificado — se maneja en la automatización con selección automática |

---

### BUG-002 — Anti-spam de Forminator bloquea reenvíos del mismo email

| Campo | Detalle |
|---|---|
| **Severidad** | Baja (comportamiento esperado del plugin) |
| **Módulo** | PQRS |
| **Descripción** | El plugin Forminator rechaza envíos del formulario PQRS si el mismo email ya fue usado en una ejecución anterior, sin mostrar un mensaje de error claro al usuario. |
| **Impacto** | En automatización, los tests fallarían si se reutiliza el mismo email entre ejecuciones |
| **Estado** | Mitigado — se genera un email único con `System.currentTimeMillis()` en cada ejecución |

---

### BUG-003 — Formulario de login usa clases CSS no estándar de WooCommerce

| Campo | Detalle |
|---|---|
| **Severidad** | Baja |
| **Módulo** | Login |
| **Descripción** | El tema personalizado de Bon-bonite reemplaza la clase `.woocommerce-form-login` por clases CSS del tipo `flex flex-col`. Esto rompe selectores estándar de automatización basados en las clases de WooCommerce. |
| **Impacto** | Herramientas de automatización que asuman la estructura estándar de WooCommerce fallarán |
| **Estado** | Mitigado — se usa el selector `#username` (ID nativo) como referencia principal |

---

## Convenciones del Proyecto

### Nombrado de archivos

| Tipo | Convención | Ejemplo |
|---|---|---|
| Page Object | `NombrePage.java` | `LoginRegisterPage.java` |
| Step Definition | `ModuloSteps.java` | `PQRSSteps.java` |
| Feature | `nombre_modulo.feature` | `pqrs.feature` |

### Tags de Cucumber

| Tag | Uso |
|---|---|
| `@ESC-00X` | Identificador único del escenario |
| `@exitoso` | Flujo happy path |
| `@fallido` | Flujo de error o validación negativa |
| `@wip` | Escenario en desarrollo (excluido de la suite principal) |
| `@miCuenta` | Activa el Hook de setup de usuario para Mi Cuenta |

### Agregar un nuevo Page Object

1. Crear la clase en `src/test/java/com/bonbonite/pages/` extendiendo `BasePage`
2. Declarar localizadores como campos `private final By`
3. Exponer solo métodos públicos de alto nivel (no exponer `WebElement` directamente)
4. Crear su Step Definition en `src/test/java/com/bonbonite/steps/`
5. Crear el archivo `.feature` en `src/test/resources/features/`

---

## Troubleshooting

### ChromeDriver incompatible con la versión de Chrome instalada
**Síntoma:** `SessionNotCreatedException: Chrome version must be between X and Y`
**Solución:** WebDriverManager resuelve esto automáticamente. Si persiste, actualizar la dependencia en `pom.xml`:
```xml
<webdrivermanager.version>5.7.0</webdrivermanager.version>
```

### TimeoutException en la carga del formulario PQRS
**Síntoma:** `TimeoutException` buscando `name-1` o `.forminator-ui`
**Causa:** El formulario Forminator tarda en cargar sus scripts
**Solución:** El `navigateToPQRS()` ya incluye un refresh + `WebDriverWait(10s)`. Si persiste, revisar conectividad con el sitio.

### Tests de Mi Cuenta fallan con "No se pudo iniciar sesión"
**Síntoma:** `AssertionError: No se pudo iniciar sesión ni registrar al usuario de prueba`
**Causa:** El usuario de prueba puede no existir o la contraseña fue cambiada manualmente
**Solución:** El Hook `@miCuenta` intenta registrar el usuario automáticamente antes de cada escenario. Si el sitio rechaza el registro, verificar manualmente que la cuenta `123456789` / `Test1234*` existe.

### Los tests corren pero el reporte HTML no se genera
**Síntoma:** No existe `target/cucumber-reports/cucumber.html`
**Causa:** El build falló antes de que Cucumber escribiera los reportes
**Solución:** Revisar los logs de Maven. Asegurarse de que el `TestRunner.java` está en el path configurado en Surefire:
```xml
<include>**/runner/TestRunner.java</include>
```

### Escenario falla en entorno local pero pasa en otra máquina
**Causa probable:** Diferencia en versión de Chrome o resolución de pantalla
**Solución:** El driver ya se inicializa con `--start-maximized`. Verificar que la versión de Chrome es la misma en ambas máquinas.
