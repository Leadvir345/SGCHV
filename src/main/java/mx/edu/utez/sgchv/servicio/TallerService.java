package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.estructuras.ListaEnlazada;
import mx.edu.utez.sgchv.estructuras.Pila;
import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.persistencia.ArchivoDatos;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;

// Lógica del taller: aquí se usan las estructuras de datos y los algoritmos.
// Los métodos son synchronized para que dos usuarios no cambien los datos al mismo tiempo.
public class TallerService {

    private final DatosTaller datos; // listas, cola y contadores del taller
    private final File archivo;      // archivo donde se guarda todo (null = no guardar, se usa en las pruebas)

    public TallerService(DatosTaller datos, File archivo) {
        this.datos = datos;
        this.archivo = archivo;
    }

    // ===================== USUARIOS (arreglo) =====================

    // Búsqueda lineal en el arreglo de usuarios: regresa el usuario si coinciden usuario y contraseña (si no, null)
    public Usuario autenticar(String usuario, String contrasena) {
        for (Usuario u : UsuariosDelSistema.LISTA) {
            if (u.getUsuario().equalsIgnoreCase(Texto.limpiar(usuario)) && u.getContrasena().equals(contrasena)) {
                return u;
            }
        }
        return null;
    }

    // ===================== CLIENTES (lista enlazada, búsqueda binaria y Merge Sort) =====================

    // Registra un cliente nuevo y le genera su ID (CLI-0001, CLI-0002, ...)
    public synchronized Cliente registrarCliente(String nombre, String direccion, String codigoPostal,
                                                 String celular, String emergencia, LocalDate fechaRegistro) {
        celular = Texto.soloDigitos(celular);       // "777 123 4567" -> "7771234567"
        emergencia = Texto.soloDigitos(emergencia);
        validarCliente(nombre, direccion, codigoPostal, celular, emergencia);

        datos.ultimoNumeroCliente++;
        String id = String.format("CLI-%04d", datos.ultimoNumeroCliente); // número con 4 dígitos: CLI-0005
        Cliente cliente = new Cliente(id, nombre, direccion, codigoPostal, celular, emergencia, fechaRegistro);
        datos.clientes.agregar(cliente); // LISTA: se agrega al final, por eso la lista queda ordenada por ID
        guardar();
        return cliente;
    }

    // Cambia los datos de contacto de un cliente (el ID no cambia)
    public synchronized Cliente actualizarCliente(String id, String nombre, String direccion, String codigoPostal,
                                                  String celular, String emergencia) {
        Cliente cliente = buscarClientePorId(id);
        if (cliente == null) {
            throw new ValidacionException("No existe el cliente indicado.");
        }
        celular = Texto.soloDigitos(celular);
        emergencia = Texto.soloDigitos(emergencia);
        validarCliente(nombre, direccion, codigoPostal, celular, emergencia);

        cliente.actualizarDatos(nombre, direccion, codigoPostal, celular, emergencia);
        guardar();
        return cliente;
    }

    // Busca un cliente por su ID con BÚSQUEDA BINARIA (acepta "CLI-0007", "cli-7" o "7")
    public synchronized Cliente buscarClientePorId(String texto) {
        String id = normalizarIdCliente(texto);
        if (id == null) {
            return null;
        }
        // El arreglo ya está ordenado por ID: cada cliente nuevo se agrega al final con el número siguiente
        Cliente[] clientes = aArregloDeClientes(datos.clientes);
        return Algoritmos.busquedaBinariaPorId(clientes, id);
    }

    // Clientes cuyo nombre, ID o celular contienen el texto (vacío = todos), ordenados de la A a la Z con MERGE SORT
    public synchronized Cliente[] buscarClientes(String texto) {
        String filtro = Texto.sinAcentos(texto);
        ListaEnlazada<Cliente> encontrados = new ListaEnlazada<>();
        for (Cliente cliente : datos.clientes) { // LISTA: búsqueda lineal
            boolean coincide = Texto.sinAcentos(cliente.getNombreCompleto()).contains(filtro)
                    || cliente.getId().toLowerCase().contains(filtro)
                    || cliente.getTelefonoCelular().contains(filtro);
            if (coincide) {
                encontrados.agregar(cliente);
            }
        }
        Cliente[] resultado = aArregloDeClientes(encontrados);
        Algoritmos.mergeSort(resultado); // ORDENAMIENTO: de la A a la Z por nombre
        return resultado;
    }

    // Cantidad de clientes
    public synchronized int contarClientes() {
        return datos.clientes.tamanio();
    }

    // Convierte "cli-7", "CLI0007" o "7" en "CLI-0007" (null si no es un ID)
    private static String normalizarIdCliente(String texto) {
        String soloNumero = Texto.normalizarClave(texto).replace("CLI", ""); // "cli-7" -> "7"
        int numero = Texto.entero(soloNumero, 0);
        if (numero <= 0) {
            return null;
        }
        return String.format("CLI-%04d", numero);
    }

    // Revisa los datos del cliente; si hay errores lanza ValidacionException con todos los mensajes
    private void validarCliente(String nombre, String direccion, String codigoPostal,
                                String celular, String emergencia) {
        ListaEnlazada<String> errores = new ListaEnlazada<>(); // LISTA con los mensajes de error
        if (!nombre.contains(" ")) {
            errores.agregar("Escribe el nombre completo (nombre y apellidos).");
        }
        if (direccion.length() < 5) {
            errores.agregar("La dirección es obligatoria.");
        }
        if (!codigoPostal.matches("[0-9]{5}")) { // exactamente 5 dígitos
            errores.agregar("El código postal debe tener exactamente 5 dígitos.");
        }
        if (celular.length() != 10) {
            errores.agregar("El teléfono celular debe tener 10 dígitos.");
        }
        if (emergencia.length() != 10) {
            errores.agregar("El número de contacto para emergencias debe tener 10 dígitos.");
        } else if (emergencia.equals(celular)) {
            errores.agregar("El número de emergencias debe ser distinto al celular del cliente.");
        }
        if (!errores.estaVacia()) {
            throw new ValidacionException(errores);
        }
    }

    // ===================== VEHÍCULOS (lista enlazada dentro de cada cliente) =====================

    // Registra un vehículo en el garaje virtual de su dueño
    public synchronized Vehiculo registrarVehiculo(String idCliente, String marca, String modelo, String anioTexto,
                                                   String transmision, String vin, String placas,
                                                   String color, String tipoMotor) {
        Cliente dueno = buscarClientePorId(idCliente);
        int anio = Texto.entero(anioTexto, 0);
        int anioMaximo = Year.now().getValue() + 1;
        int posicionTransmision = Catalogos.posicionDe(Catalogos.TRANSMISIONES, transmision); // búsqueda en el ARREGLO
        vin = Texto.normalizarClave(vin);
        placas = placas.toUpperCase().replace(" ", ""); // se guardan con guiones, por ejemplo PRM-123-A

        ListaEnlazada<String> errores = new ListaEnlazada<>();
        if (dueno == null) {
            errores.agregar("El cliente indicado no existe.");
        }
        if (marca.isEmpty() || modelo.isEmpty() || color.isEmpty() || tipoMotor.isEmpty()) {
            errores.agregar("Marca, modelo, color y tipo de motor son obligatorios.");
        }
        if (anio < 1950 || anio > anioMaximo) {
            errores.agregar("El año de fabricación debe estar entre 1950 y " + anioMaximo + ".");
        }
        if (posicionTransmision == -1) {
            errores.agregar("Selecciona un tipo de transmisión de la lista.");
        }
        // VIN: 17 letras o números, sin I, O ni Q (para no confundirlas con 1 y 0)
        if (!vin.matches("[A-Z0-9]{17}") || vin.contains("I") || vin.contains("O") || vin.contains("Q")) {
            errores.agregar("El número de serie (VIN) debe tener 17 caracteres: letras y números, sin I, O ni Q.");
        }
        // Placas: de 5 a 8 letras o números (sin contar los guiones)
        if (!Texto.normalizarClave(placas).matches("[A-Z0-9]{5,8}")) {
            errores.agregar("Las placas deben tener de 5 a 8 letras o números (los guiones son opcionales).");
        }
        // Las placas y el VIN no se pueden repetir en todo el taller
        if (errores.estaVacia()) {
            if (buscarVehiculoPorPlacas(placas) != null) {
                errores.agregar("Ya existe un vehículo registrado con las placas " + placas + ".");
            }
            if (buscarVehiculoPorVin(vin) != null) {
                errores.agregar("Ya existe un vehículo registrado con el VIN " + vin + ".");
            }
        }
        if (!errores.estaVacia()) {
            throw new ValidacionException(errores);
        }

        Vehiculo vehiculo = new Vehiculo(placas, vin, marca, modelo, anio,
                Catalogos.TRANSMISIONES[posicionTransmision], color, tipoMotor, dueno.getId());
        dueno.getVehiculos().agregar(vehiculo); // LISTA: garaje virtual del cliente
        guardar();
        return vehiculo;
    }

    // Busca un vehículo por placas en el garaje de todos los clientes (búsqueda lineal en una lista de listas)
    public synchronized Vehiculo buscarVehiculoPorPlacas(String placas) {
        String buscadas = Texto.normalizarClave(placas); // "prm 123-a" -> "PRM123A"
        for (Cliente cliente : datos.clientes) {
            for (Vehiculo vehiculo : cliente.getVehiculos()) {
                if (Texto.normalizarClave(vehiculo.getPlacas()).equals(buscadas)) {
                    return vehiculo;
                }
            }
        }
        return null;
    }

    // Busca un vehículo por VIN (para no registrar dos veces el mismo auto)
    private Vehiculo buscarVehiculoPorVin(String vin) {
        for (Cliente cliente : datos.clientes) {
            for (Vehiculo vehiculo : cliente.getVehiculos()) {
                if (vehiculo.getVin().equals(vin)) {
                    return vehiculo;
                }
            }
        }
        return null;
    }

    // Cantidad total de vehículos
    public synchronized int contarVehiculos() {
        int total = 0;
        for (Cliente cliente : datos.clientes) {
            total += cliente.getCantidadVehiculos();
        }
        return total;
    }

    // ===================== CHECK-IN (arreglos, pila, cola y lista) =====================

    // Registra la llegada del vehículo: crea la orden, la apila en su historial y la forma en la cola
    public synchronized OrdenTrabajo registrarIngreso(String placas, String fallaReportada, HojaIngreso hoja) {
        Vehiculo vehiculo = buscarVehiculoPorPlacas(placas);
        if (vehiculo == null) {
            throw new ValidacionException("No existe un vehículo con las placas indicadas.");
        }

        // PILA: se revisa el tope (la última visita) para no recibir dos veces el mismo auto
        OrdenTrabajo ultimaVisita = vehiculo.getHistorial().verTope();
        if (ultimaVisita != null && !ultimaVisita.isTerminada()) {
            throw new ValidacionException("Este vehículo ya está en el taller con la orden " + ultimaVisita.getFolio()
                    + " (" + ultimaVisita.getEstado().getEtiqueta().toLowerCase()
                    + "). Debe terminarse antes de registrar un nuevo ingreso.");
        }

        ListaEnlazada<String> errores = new ListaEnlazada<>();
        if (hoja.getKilometraje() < 0 || hoja.getKilometraje() > 2_000_000) {
            errores.agregar("Escribe el kilometraje actual del odómetro (solo números).");
        }
        if (!Catalogos.posicionValida(Catalogos.NIVELES_COMBUSTIBLE, hoja.getNivelCombustible())) {
            errores.agregar("Selecciona el nivel de combustible.");
        }
        if (fallaReportada.length() < 5) {
            errores.agregar("Describe la falla o el servicio que solicita el cliente (mínimo 5 caracteres).");
        }
        if (!errores.estaVacia()) {
            throw new ValidacionException(errores);
        }

        datos.ultimoFolio++;
        String folio = String.format("OT-%04d", datos.ultimoFolio);
        OrdenTrabajo orden = new OrdenTrabajo(folio, vehiculo, fallaReportada, hoja);

        // La MISMA orden queda en tres estructuras (no son copias, las tres apuntan al mismo objeto)
        vehiculo.getHistorial().apilar(orden); // PILA: la visita nueva queda en el tope del historial
        datos.colaPendientes.encolar(orden);   // COLA: la orden se forma al final de la fila
        datos.ordenes.agregar(orden);          // LISTA: registro general para buscar por folio
        guardar();
        return orden;
    }

    // Busca una orden por folio con búsqueda lineal en la lista (acepta "OT-0007", "ot7" o "7")
    public synchronized OrdenTrabajo buscarOrdenPorFolio(String texto) {
        String folio = normalizarFolio(texto);
        for (OrdenTrabajo orden : datos.ordenes) {
            if (orden.getFolio().equals(folio)) {
                return orden;
            }
        }
        return null;
    }

    // Convierte "ot-7", "OT0007" o "7" en "OT-0007" (null si no es un folio)
    private static String normalizarFolio(String texto) {
        String soloNumero = Texto.normalizarClave(texto).replace("OT", ""); // "ot-7" -> "7"
        int numero = Texto.entero(soloNumero, 0);
        if (numero <= 0) {
            return null;
        }
        return String.format("OT-%04d", numero);
    }

    // ===================== MECÁNICO (cola) =====================

    // El mecánico toma la orden del frente de la cola (la del auto que llegó primero)
    public synchronized OrdenTrabajo tomarSiguienteOrden(Usuario mecanico, LocalDateTime fecha) {
        OrdenTrabajo actual = ordenEnProcesoDe(mecanico.getUsuario());
        if (actual != null) {
            throw new ValidacionException("Ya tienes la orden " + actual.getFolio()
                    + " en proceso. Termínala antes de tomar otra.");
        }
        if (datos.colaPendientes.estaVacia()) {
            throw new ValidacionException("No hay órdenes en espera por ahora.");
        }
        OrdenTrabajo orden = datos.colaPendientes.desencolar(); // COLA: sale la orden del frente
        orden.iniciar(mecanico.getUsuario(), mecanico.getNombre(), fecha);
        guardar();
        return orden;
    }

    // El mecánico termina su orden escribiendo el trabajo realizado (queda en el historial del vehículo)
    public synchronized OrdenTrabajo terminarOrden(String folio, Usuario mecanico, String trabajoRealizado,
                                                   LocalDateTime fecha) {
        OrdenTrabajo orden = buscarOrdenPorFolio(folio);
        if (orden == null) {
            throw new ValidacionException("No existe la orden indicada.");
        }
        if (!orden.isEnProceso()) {
            throw new ValidacionException("La orden " + orden.getFolio() + " no está en proceso.");
        }
        if (!orden.getUsuarioMecanico().equals(mecanico.getUsuario())) {
            throw new ValidacionException("Solo el mecánico que tomó la orden " + orden.getFolio()
                    + " puede terminarla.");
        }
        if (trabajoRealizado.length() < 10) {
            throw new ValidacionException("Describe el trabajo realizado (mínimo 10 caracteres).");
        }
        // La orden ya está dentro de la PILA del vehículo, así que el trabajo queda en su historial
        orden.terminar(trabajoRealizado, fecha);
        guardar();
        return orden;
    }

    // Orden que el mecánico está atendiendo (null si no tiene)
    public synchronized OrdenTrabajo ordenEnProcesoDe(String usuarioMecanico) {
        for (OrdenTrabajo orden : datos.ordenes) {
            if (orden.isEnProceso() && orden.getUsuarioMecanico().equals(usuarioMecanico)) {
                return orden;
            }
        }
        return null;
    }

    // ===================== CONSULTAS PARA LAS PANTALLAS =====================

    // Órdenes en espera, del frente al final de la cola
    public synchronized Object[] ordenesEnCola() {
        return datos.colaPendientes.aArreglo();
    }

    // Siguiente orden de la fila, sin sacarla (verFrente)
    public synchronized OrdenTrabajo siguienteEnCola() {
        return datos.colaPendientes.verFrente();
    }

    // Cantidad de órdenes en espera
    public synchronized int tamanioCola() {
        return datos.colaPendientes.tamanio();
    }

    // Lugar de una orden en la fila (1 = la siguiente; -1 si no está en la cola)
    public synchronized int posicionEnCola(OrdenTrabajo orden) {
        int posicion = 1;
        for (OrdenTrabajo enEspera : datos.colaPendientes) {
            if (enEspera == orden) {
                return posicion;
            }
            posicion++;
        }
        return -1;
    }

    // Órdenes que algún mecánico está atendiendo
    public synchronized Object[] ordenesEnProceso() {
        ListaEnlazada<OrdenTrabajo> enProceso = new ListaEnlazada<>();
        for (OrdenTrabajo orden : datos.ordenes) {
            if (orden.isEnProceso()) {
                enProceso.agregar(orden);
            }
        }
        return enProceso.aArreglo();
    }

    // Órdenes terminadas, de la más reciente a la más antigua (usuarioMecanico = null para ver las de todos)
    public synchronized Object[] ordenesTerminadas(String usuarioMecanico) {
        Pila<OrdenTrabajo> pila = new Pila<>(); // PILA auxiliar: la última que se apila queda arriba
        for (OrdenTrabajo orden : datos.ordenes) {
            boolean delMecanico = usuarioMecanico == null || usuarioMecanico.equals(orden.getUsuarioMecanico());
            if (orden.isTerminada() && delMecanico) {
                pila.apilar(orden);
            }
        }
        return pila.aArreglo(); // del tope al fondo = de la más reciente a la más antigua
    }

    // Últimos ingresos: se apilan todas las órdenes y se desapilan las que se piden (las más recientes)
    public synchronized Object[] ultimasOrdenes(int cantidad) {
        Pila<OrdenTrabajo> pila = new Pila<>();
        for (OrdenTrabajo orden : datos.ordenes) {
            pila.apilar(orden);
        }
        int total = Math.min(cantidad, pila.tamanio());
        Object[] resultado = new Object[total];
        for (int i = 0; i < total; i++) {
            resultado[i] = pila.desapilar();
        }
        return resultado;
    }

    // Visitas anteriores a una orden: lo que está debajo de ella en la pila del historial
    public synchronized Object[] historialAnterior(OrdenTrabajo orden) {
        ListaEnlazada<OrdenTrabajo> anteriores = new ListaEnlazada<>();
        boolean encontrada = false;
        for (OrdenTrabajo visita : orden.getVehiculo().getHistorial()) { // PILA: del tope al fondo
            if (encontrada) {
                anteriores.agregar(visita);
            }
            if (visita == orden) {
                encontrada = true; // a partir de aquí todas son visitas anteriores
            }
        }
        return anteriores.aArreglo();
    }

    // ===================== AYUDANTES =====================

    // Copia una lista de clientes a un arreglo (para ordenarla o buscar con búsqueda binaria)
    private static Cliente[] aArregloDeClientes(ListaEnlazada<Cliente> lista) {
        Cliente[] arreglo = new Cliente[lista.tamanio()];
        int i = 0;
        for (Cliente cliente : lista) {
            arreglo[i] = cliente;
            i++;
        }
        return arreglo;
    }

    // Guarda todos los datos en el archivo después de cada cambio
    private void guardar() {
        if (archivo == null) {
            return; // en las pruebas no se guarda nada
        }
        try {
            ArchivoDatos.guardar(datos, archivo);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron guardar los datos en " + archivo + ": " + e.getMessage(), e);
        }
    }
}
