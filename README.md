# SGCHV · Sistema de Gestión y Control de Historial Vehicular

Aplicación web hecha con **Java 21, Servlets y JSP** para un taller mecánico.
Registra clientes con un ID único, su "garaje virtual" de vehículos, la hoja de ingreso (check-in)
de cada visita, la fila de órdenes de trabajo para los mecánicos y el historial de servicios de cada auto.

> Tarea integradora · Estructuras de Datos · Universidad Tecnológica Emiliano Zapata

---

## 1. Qué necesitas

| Herramienta | Versión |
|---|---|
| Java (JDK) | 21 |
| Apache Tomcat | 11 (también funciona en 10.1) |
| IntelliJ IDEA | Ultimate (trae el soporte para Tomcat) |

## 2. Cómo ejecutarlo en IntelliJ

1. `File > Open…` y elige la carpeta **`SGCHV`** (la que tiene `pom.xml`). Espera a que Maven termine.
2. `Run > Edit Configurations… > +` → **Tomcat Server > Local**. En *Application server* elige tu carpeta de Tomcat.
3. Pestaña **Deployment**: `+ > Artifact… > sgchv:war exploded` y en *Application context* escribe `/sgchv`.
4. Da clic en **Run ▶**. Se abre `http://localhost:8080/sgchv/`.

> Si cambiaste de versión del código y Tomcat marca un error raro al arrancar, usa `Build > Rebuild Project`.

**Sin IntelliJ:** doble clic en `ejecutar.cmd` (compila y arranca una copia de Tomcat). Luego abre
<http://localhost:8080/sgchv/>.

## 3. Usuarios de prueba

| Usuario | Contraseña | Perfil |
|---|---|---|
| `recepcion` | `recepcion123` | Recepcionista (administrador) |
| `gerente` | `gerente123` | Gerente (administrador) |
| `mecanico1` | `mecanico123` | Mecánico |
| `mecanico2` | `mecanico123` | Mecánico |

Están en el arreglo `usuarios` de la clase `Taller`.

## 4. Dónde se guardan los datos

Todo vive en nuestras estructuras (lista, pila y cola) y después de cada cambio se guarda en
`C:\Users\<tu usuario>\sgchv-datos\sgchv.dat`. Si ese archivo no existe (o es de otra versión), se cargan
**datos de ejemplo**: 4 clientes, 6 vehículos, 6 servicios terminados, 1 orden en proceso y 3 en la cola.

**Para empezar de cero:** detén Tomcat, borra ese archivo y vuelve a arrancar.

## 5. Cómo está organizado el código

```
src/main/java/mx/edu/utez/sgchv/
├── estructuras/   ← NUESTRAS estructuras: Nodo, ListaEnlazada, Pila y Cola
├── modelo/        ← Los datos: Cliente, Vehiculo, OrdenTrabajo, HojaIngreso, Usuario y Catalogos
├── servicio/
│   ├── Taller.java          ← TODOS los datos del taller y lo que se puede hacer con ellos
│   ├── Algoritmos.java      ← Merge Sort y búsqueda binaria
│   └── DatosDeEjemplo.java  ← datos ficticios para la primera vez
└── web/           ← Un servlet por pantalla, el filtro de seguridad y el arranque
src/main/webapp/
├── WEB-INF/vistas/  ← páginas JSP
├── css/estilos.css
└── js/checkin.js    ← diagrama del auto interactivo
```

**¿Qué pasa cuando le das clic a un botón?**
Navegador → **FiltroSeguridad** (¿hay sesión y el perfil es correcto?) → **Servlet** (lee el formulario y revisa
los datos) → **Taller** (guarda en las estructuras) → **JSP** (arma la página) → navegador.

## 6. Dónde se usa cada estructura y cada algoritmo

| Qué | Dónde está | Para qué se usa |
|---|---|---|
| **Arreglo** | `Catalogos`, `HojaIngreso`, `Taller.usuarios` | Catálogos fijos (17 zonas del auto, testigos, llantas...), la hoja de ingreso (arreglos paralelos) y los usuarios |
| **Lista enlazada** | `ListaEnlazada` | Clientes, garaje virtual de cada cliente y todas las órdenes |
| **Pila** | `Pila` | Historial de cada vehículo: el tope es la visita más reciente |
| **Cola** | `Cola` | Órdenes que esperan a un mecánico: el primero que llega es el primero que se atiende |
| **Merge Sort** | `Algoritmos.mergeSort` | La pantalla **Clientes** los muestra de la A a la Z |
| **Búsqueda binaria** | `Algoritmos.busquedaBinaria` | Buscar un cliente por su ID (`Taller.buscarClientePorId`) |
| **TAD** | `ListaEnlazada`, `Pila`, `Cola` | Cada una tiene sus datos (nodos y tamaño) y sus operaciones (agregar, apilar, encolar...) |

La búsqueda binaria funciona porque cada cliente nuevo recibe el número siguiente (CLI-0001, CLI-0002...) y se
agrega al final de la lista, así que el arreglo siempre está ordenado por ID.

## 7. Recorrido para la presentación

1. Entrar como **recepcion** → panel con indicadores y la **cola** visual.
2. Buscar `3` → expediente del cliente CLI-0003 (**búsqueda binaria**).
3. Buscar `PRM-123-A` → expediente del Nissan Versa con su **historial (pila)**.
4. **Clientes** → la lista sale de la A a la Z (**Merge Sort**).
5. **Nuevo cliente** (CLI-0005) → **Agregar vehículo** a su garaje virtual (**lista enlazada**).
6. **Registrar ingreso**: kilometraje, combustible, sistemas, testigos, clic en el diagrama del auto (**arreglo de
   17 zonas**) y falla → la orden entra **al final de la cola**.
7. Salir y entrar como **mecanico2** → **Tomar siguiente orden** (sale la del frente de la cola).
8. Escribir el trabajo realizado → **Marcar como terminada** → queda en el historial del vehículo.
