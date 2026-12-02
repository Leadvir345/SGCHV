# SGCHV · Sistema de Gestión y Control de Historial Vehicular

MVP (producto mínimo viable) hecho con **Java 21, Servlets y JSP** para un taller mecánico.
Permite registrar clientes con un ID único, su "garaje virtual" de vehículos, la hoja de ingreso
(check-in) de cada visita, la fila de órdenes de trabajo para los mecánicos y el historial
completo de servicios de cada auto.

> Tarea integradora · Estructuras de Datos · Universidad Tecnológica Emiliano Zapata

---

## 1. Qué necesitas

| Herramienta | Versión | Nota |
|---|---|---|
| Java (JDK) | 21 | En esta PC: Amazon Corretto 21 |
| Apache Tomcat | 11 (también funciona en 10.1) | En esta PC: `C:\apache-tomcat-11.0.24` |
| IntelliJ IDEA | Ultimate (trae el soporte para Tomcat) | |
| Maven | viene dentro de IntelliJ y en `mvnw.cmd` | No hace falta instalarlo |

## 2. Cómo ejecutarlo en IntelliJ (forma recomendada)

1. **Abrir el proyecto:** `File > Open…` y elige la carpeta **`SGCHV`** (la que tiene `pom.xml`).
   Si te pregunta, elige *Trust Project*. Espera a que Maven termine de descargar (barra de abajo).
2. **Revisar el JDK:** `File > Project Structure > Project > SDK` debe decir **21**.
3. **Crear la configuración de Tomcat:** `Run > Edit Configurations… > +` → **Tomcat Server > Local**.
   En *Application server* da clic en *Configure…* y elige la carpeta `C:\apache-tomcat-11.0.24`.
4. **Pestaña Deployment:** `+ > Artifact… > sgchv:war exploded`.
   En **Application context** escribe `/sgchv`.
5. **Pestaña Server:** en *URL* deja `http://localhost:8080/sgchv/`.
6. Da clic en **Run ▶**. Se abre el navegador con la pantalla de inicio de sesión.

> Si cambias un JSP o el CSS y no ves el cambio, usa *Update application* (Ctrl+F10) o reinicia Tomcat.
> Si al arrancar sale un error de "dos servlets con la misma URL", usa `Build > Rebuild Project`
> (borra clases viejas que se quedaron compiladas).

## 3. Cómo ejecutarlo sin IntelliJ

Doble clic en **`ejecutar.cmd`** (o escríbelo en una terminal dentro de la carpeta `SGCHV`).
El script compila con Maven, prepara una copia de Tomcat en `target\tomcat` (no modifica tu Tomcat)
y lo arranca. Luego abre <http://localhost:8080/sgchv/>.

Si tu Tomcat está en otra carpeta: `ejecutar.cmd "D:\ruta\apache-tomcat-11.x"`

> No lo corras al mismo tiempo que el Tomcat de IntelliJ: los dos usan el puerto 8080.

## 4. Usuarios de prueba

| Usuario | Contraseña | Perfil | Qué puede hacer |
|---|---|---|---|
| `recepcion` | `recepcion123` | Recepcionista (administrador) | Todo: clientes, vehículos, check-in, órdenes y consultas |
| `gerente` | `gerente123` | Gerente (administrador) | Lo mismo que recepción |
| `mecanico1` | `mecanico123` | Mecánico | Su tablero, la cola y las órdenes en modo consulta; toma y termina órdenes |
| `mecanico2` | `mecanico123` | Mecánico | Igual que `mecanico1` |

Están en `UsuariosDelSistema.java` (un arreglo). En un sistema real las contraseñas irían cifradas.

## 5. Dónde se guardan los datos

- Mientras Tomcat corre, todo vive en **nuestras estructuras** (lista, pila y cola) en memoria.
- Cada vez que algo cambia, se guarda en el archivo
  `C:\Users\<tu usuario>\sgchv-datos\sgchv.dat`.
- Si ese archivo **no existe** (o es de una versión anterior y no se puede leer) se cargan los
  **datos de ejemplo**: 4 clientes, 6 vehículos, 6 servicios terminados, 1 orden en proceso y 3 en la cola.
  Todos los nombres, placas y números de serie son ficticios.
- **Para empezar de cero** (por ejemplo, antes de la presentación): detén Tomcat, borra ese archivo
  y vuelve a arrancar.

## 6. Cómo está organizado el código (patrón MVC)

```
SGCHV/
├── pom.xml                        ← dependencias y versión de Java (Maven)
├── ejecutar.cmd                   ← compilar y correr sin IntelliJ
└── src/
    ├── main/java/mx/edu/utez/sgchv/
    │   ├── estructuras/           ← NUESTRAS estructuras (TAD): Nodo, ListaEnlazada, Pila, Cola e Iterador
    │   ├── modelo/                ← MODELO: Cliente, Vehiculo, HojaIngreso, OrdenTrabajo, Catalogos...
    │   ├── servicio/              ← LÓGICA: TallerService (reglas del taller) y Algoritmos (Merge Sort y búsqueda binaria)
    │   ├── persistencia/          ← ArchivoDatos (guardar y leer el archivo)
    │   └── web/                   ← CONTROLADORES: un servlet por módulo, el filtro de seguridad y el arranque
    │       ├── LoginServlet         (/login y /logout)
    │       ├── admin/PanelServlet   (/admin/inicio y /admin/buscar)
    │       ├── admin/ClienteServlet (/admin/clientes...)
    │       ├── admin/VehiculoServlet(/admin/vehiculos...)
    │       ├── admin/OrdenServlet   (/admin/checkin y /admin/ordenes...)
    │       └── mecanico/MecanicoServlet (/mecanico/...)
    ├── main/webapp/
    │   ├── WEB-INF/vistas/        ← VISTAS: páginas JSP (no se pueden abrir directo desde el navegador)
    │   ├── css/estilos.css
    │   └── js/checkin.js          ← diagrama del auto interactivo
    └── test/java/                 ← pruebas unitarias (JUnit 5)
```

**¿Cómo viaja una petición?**
Navegador → **FiltroSeguridad** (¿hay sesión y el perfil es correcto?) → **Servlet** (lee el formulario)
→ **TallerService** (aplica las reglas y usa las estructuras) → el servlet guarda el resultado en el `request`
→ **JSP** (arma el HTML) → navegador.

## 7. Dónde se usa cada estructura y cada algoritmo

| Qué | Clase | Qué guarda o hace | Dónde se usa |
|---|---|---|---|
| **Arreglo** | `String[]`, `boolean[]`, `int[]`, `Usuario[]` | Catálogos fijos (transmisiones, 17 zonas de carrocería, testigos...), resultados del check-in (arreglos paralelos) y usuarios | `Catalogos`, `HojaIngreso`, `UsuariosDelSistema`, `OrdenServlet.registrarIngreso`, `autenticar` |
| **Lista enlazada** | `ListaEnlazada<T>` | Clientes, garaje virtual de cada cliente y registro general de órdenes | `registrarCliente`, `registrarVehiculo`, `buscarVehiculoPorPlacas`, `buscarOrdenPorFolio` |
| **Pila** | `Pila<T>` | Historial de servicios de cada vehículo (tope = visita más reciente) | `registrarIngreso` (apilar), `Vehiculo.getUltimaOrden` (verTope), `historialAnterior`, `ultimasOrdenes` (desapilar) |
| **Cola** | `Cola<T>` | Órdenes de trabajo que esperan a un mecánico | `registrarIngreso` (encolar), `tomarSiguienteOrden` (desencolar), `siguienteEnCola` (verFrente), `posicionEnCola` |
| **Merge Sort** | `Algoritmos.mergeSort` | Ordena los clientes por nombre de la A a la Z (divide, ordena cada mitad y mezcla) | Pantalla **Clientes** (`buscarClientes`) |
| **Búsqueda binaria** | `Algoritmos.busquedaBinariaPorId` | Busca un cliente por su ID partiendo el arreglo a la mitad en cada paso | `buscarClientePorId`: buscador, expediente del cliente, alta de vehículo |
| **TAD** | `ListaEnlazada`, `Pila`, `Cola` | Cada clase define sus datos (nodos, tamaño) y sus operaciones sin que el resto del sistema sepa cómo están hechas por dentro | Todo el sistema las usa solo con sus métodos (`agregar`, `apilar`, `encolar`...) |

¿Por qué la búsqueda binaria funciona con los clientes? Porque cada cliente nuevo recibe el número
siguiente (CLI-0001, CLI-0002...) y se agrega **al final** de la lista, así que el arreglo siempre
queda ordenado por ID.

En las pantallas verás etiquetas azules (por ejemplo `Cola · FIFO` o `Merge Sort (A-Z)`) que indican qué
estructura o algoritmo está trabajando en esa sección. Sirven para explicarlo en la presentación.

## 8. Recorrido sugerido para la presentación

1. Entrar como **recepcion** → panel con indicadores y la **cola** visual.
2. Buscar `CLI-0003` (o solo `3`) → expediente del cliente encontrado con **búsqueda binaria**.
3. Buscar `PRM-123-A` → expediente del Nissan Versa con su **historial (pila)**.
4. **Clientes** → la lista sale de la A a la Z gracias a **Merge Sort**.
5. **Nuevo cliente** → el sistema genera el ID automático (CLI-0005) y aparece en su lugar alfabético.
6. **Agregar vehículo** a su garaje virtual (**lista enlazada**).
7. **Registrar ingreso**: kilometraje, combustible, sistemas, testigos, clic en el **diagrama del auto**
   (arreglo de 17 zonas), estado de llantas y falla → la orden entra **al final de la cola**.
8. Salir y entrar como **mecanico2** → «Siguiente en la fila» (frente de la cola) → **Tomar siguiente orden**.
9. Revisar la orden (solo lectura y sin datos personales del cliente) con su historial anterior
   → **Marcar como terminada** escribiendo el trabajo realizado.
10. Volver como recepción y abrir el expediente del vehículo: el trabajo ya aparece en el historial.

## 9. Pruebas unitarias

26 pruebas que comprueban que la pila sea LIFO, que la cola sea FIFO, que la lista funcione, que
Merge Sort ordene bien, que la búsqueda binaria encuentre a cada cliente y que el flujo del taller
respete sus reglas.

- En IntelliJ: clic derecho sobre `src/test/java` → *Run 'All Tests'*.
- En una terminal dentro de `SGCHV`: `mvnw.cmd test`
