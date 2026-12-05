package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.estructuras.Cola;
import mx.edu.utez.sgchv.estructuras.ListaEnlazada;
import mx.edu.utez.sgchv.estructuras.Nodo;
import mx.edu.utez.sgchv.estructuras.Pila;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.modelo.Vehiculo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Aquí están TODOS los datos del taller y todo lo que se puede hacer con ellos.
// Todo es static porque solo hay un taller y todos los servlets usan los mismos datos.
public class Taller {

    // ===================== DATOS =====================

    public static ListaEnlazada<Cliente> clientes = new ListaEnlazada<>();     // LISTA: todos los clientes (en orden de ID)
    public static ListaEnlazada<OrdenTrabajo> ordenes = new ListaEnlazada<>(); // LISTA: todas las órdenes (en orden de folio)
    public static Cola<OrdenTrabajo> colaPendientes = new Cola<>();            // COLA: órdenes que esperan a un mecánico
    public static int contadorClientes = 0; // para generar CLI-0001, CLI-0002, ...
    public static int contadorOrdenes = 0;  // para generar OT-0001, OT-0002, ...

    // ARREGLO con los usuarios del sistema (en un sistema real las contraseñas irían cifradas)
    public static Usuario[] usuarios = {
        new Usuario("recepcion", "recepcion123", "Recepción", "Recepcionista", "ADMIN"),
        new Usuario("gerente", "gerente123", "Gerencia", "Gerente", "ADMIN"),
        new Usuario("mecanico1", "mecanico123", "Mecánico 1", "Mecánico", "MECANICO"),
        new Usuario("mecanico2", "mecanico123", "Mecánico 2", "Mecánico", "MECANICO")
    };

    // Archivo donde se guardan los datos: C:\Users\<tu usuario>\sgchv-datos\sgchv.dat
    private static File archivo = new File(System.getProperty("user.home"), "sgchv-datos/sgchv.dat");

    // ===================== USUARIOS =====================

    // Busca el usuario en el arreglo (búsqueda lineal); regresa null si el usuario o la contraseña no coinciden
    public static Usuario autenticar(String usuario, String contrasena) {
        for (int i = 0; i < usuarios.length; i++) {
            if (usuarios[i].getUsuario().equals(usuario) && usuarios[i].getContrasena().equals(contrasena)) {
                return usuarios[i];
            }
        }
        return null;
    }

    // ===================== CLIENTES =====================

    // Registra un cliente nuevo con el siguiente ID
    public static Cliente registrarCliente(String nombre, String direccion, String codigoPostal,
                                           String celular, String emergencia, String fecha) {
        contadorClientes++;
        String id = "CLI-" + String.format("%04d", contadorClientes); // %04d = número con 4 dígitos: CLI-0005
        Cliente cliente = new Cliente(id, nombre, direccion, codigoPostal, formatoTelefono(celular),
                formatoTelefono(emergencia), fecha);
        clientes.agregar(cliente); // se agrega al final, por eso la lista queda ordenada por ID
        guardar();
        return cliente;
    }

    // Cambia los datos de contacto de un cliente (el ID no cambia)
    public static void actualizarCliente(Cliente cliente, String nombre, String direccion, String codigoPostal,
                                         String celular, String emergencia) {
        cliente.setNombreCompleto(nombre);
        cliente.setDireccion(direccion);
        cliente.setCodigoPostal(codigoPostal);
        cliente.setTelefonoCelular(formatoTelefono(celular));
        cliente.setTelefonoEmergencia(formatoTelefono(emergencia));
        guardar();
    }

    // Revisa los datos del cliente; regresa el mensaje de error, o null si todo está bien
    public static String validarCliente(String nombre, String celular, String emergencia) {
        if (!nombre.contains(" ")) {
            return "Escribe el nombre completo (nombre y apellidos).";
        }
        if (soloNumeros(celular).length() != 10) {
            return "El teléfono celular debe tener 10 dígitos.";
        }
        if (soloNumeros(emergencia).length() != 10) {
            return "El número de contacto para emergencias debe tener 10 dígitos.";
        }
        if (soloNumeros(emergencia).equals(soloNumeros(celular))) {
            return "El número de emergencias debe ser distinto al celular del cliente.";
        }
        return null;
    }

    // Busca un cliente por su ID con BÚSQUEDA BINARIA (acepta "CLI-0007", "cli-7" o "7")
    public static Cliente buscarClientePorId(String texto) {
        String id = formatoId(texto);
        Cliente[] arreglo = aArreglo(clientes); // el arreglo ya está ordenado por ID
        return Algoritmos.busquedaBinaria(arreglo, id);
    }

    // Clientes que coinciden con el filtro (nombre, ID o celular), ordenados de la A a la Z con MERGE SORT
    public static Cliente[] listarClientes(String filtro) {
        String buscado = Algoritmos.quitarAcentos(filtro.trim());
        ListaEnlazada<Cliente> encontrados = new ListaEnlazada<>();

        // Se recorre la lista de clientes nodo por nodo (búsqueda lineal)
        Nodo<Cliente> aux = clientes.getCabeza();
        while (aux != null) {
            Cliente cliente = aux.getDato();
            boolean coincide = Algoritmos.quitarAcentos(cliente.getNombreCompleto()).contains(buscado)
                    || cliente.getId().toLowerCase().contains(buscado)
                    || soloNumeros(cliente.getTelefonoCelular()).contains(buscado);
            if (coincide) {
                encontrados.agregar(cliente);
            }
            aux = aux.getSiguiente();
        }

        Cliente[] arreglo = aArreglo(encontrados);
        Algoritmos.mergeSort(arreglo); // ORDENAMIENTO: de la A a la Z por nombre
        return arreglo;
    }

    // Convierte lo que escribió el usuario en un ID: "7", "cli-7" o "CLI-0007" -> "CLI-0007"
    public static String formatoId(String texto) {
        if (texto == null) {
            return ""; // no llegó nada
        }
        String numero = texto.toUpperCase().replace("CLI", "").replace("-", "").replace(" ", "");
        try {
            return "CLI-" + String.format("%04d", Integer.parseInt(numero));
        } catch (NumberFormatException e) {
            return ""; // no era un número
        }
    }

    // Pasa una lista de clientes a un arreglo de clientes (para ordenarlo o buscar en él)
    public static Cliente[] aArreglo(ListaEnlazada<Cliente> lista) {
        Cliente[] arreglo = new Cliente[lista.tamanio()];
        Nodo<Cliente> aux = lista.getCabeza();
        int i = 0;
        while (aux != null) {
            arreglo[i] = aux.getDato();
            aux = aux.getSiguiente();
            i++;
        }
        return arreglo;
    }

    // ===================== VEHÍCULOS =====================

    // Agrega un vehículo al garaje virtual (lista) de su dueño
    public static Vehiculo registrarVehiculo(Cliente dueno, String marca, String modelo, int anio,
                                             String transmision, String vin, String placas,
                                             String color, String tipoMotor) {
        Vehiculo vehiculo = new Vehiculo(placas, vin, marca, modelo, anio, transmision, color, tipoMotor,
                dueno.getId());
        dueno.getVehiculos().agregar(vehiculo);
        guardar();
        return vehiculo;
    }

    // Busca un vehículo por placas: recorre la lista de clientes y, dentro de cada uno, su lista de vehículos
    public static Vehiculo buscarVehiculoPorPlacas(String placas) {
        String buscadas = limpiarPlacas(placas);
        Nodo<Cliente> auxCliente = clientes.getCabeza();
        while (auxCliente != null) {
            Nodo<Vehiculo> auxVehiculo = auxCliente.getDato().getVehiculos().getCabeza();
            while (auxVehiculo != null) {
                if (limpiarPlacas(auxVehiculo.getDato().getPlacas()).equals(buscadas)) {
                    return auxVehiculo.getDato();
                }
                auxVehiculo = auxVehiculo.getSiguiente();
            }
            auxCliente = auxCliente.getSiguiente();
        }
        return null;
    }

    // Busca un vehículo por su número de serie (VIN), igual que por placas
    public static Vehiculo buscarVehiculoPorVin(String vin) {
        Nodo<Cliente> auxCliente = clientes.getCabeza();
        while (auxCliente != null) {
            Nodo<Vehiculo> auxVehiculo = auxCliente.getDato().getVehiculos().getCabeza();
            while (auxVehiculo != null) {
                if (auxVehiculo.getDato().getVin().equals(vin)) {
                    return auxVehiculo.getDato();
                }
                auxVehiculo = auxVehiculo.getSiguiente();
            }
            auxCliente = auxCliente.getSiguiente();
        }
        return null;
    }

    // Cuenta todos los vehículos del taller
    public static int contarVehiculos() {
        int total = 0;
        Nodo<Cliente> aux = clientes.getCabeza();
        while (aux != null) {
            total = total + aux.getDato().getCantidadVehiculos();
            aux = aux.getSiguiente();
        }
        return total;
    }

    // Placas en mayúsculas y sin guiones ni espacios, para compararlas: "prm 123-a" -> "PRM123A"
    public static String limpiarPlacas(String placas) {
        if (placas == null) {
            return ""; // no llegó nada
        }
        return placas.toUpperCase().replace("-", "").replace(" ", "");
    }

    // ===================== CHECK-IN Y ÓRDENES =====================

    // Registra la llegada del vehículo: crea la orden y la guarda en TRES estructuras (pila, cola y lista)
    public static OrdenTrabajo registrarIngreso(Vehiculo vehiculo, String falla, HojaIngreso hoja) {
        contadorOrdenes++;
        String folio = "OT-" + String.format("%04d", contadorOrdenes);
        OrdenTrabajo orden = new OrdenTrabajo(folio, vehiculo, falla, hoja);

        vehiculo.getHistorial().apilar(orden); // PILA: la visita nueva queda hasta arriba del historial
        colaPendientes.encolar(orden);         // COLA: la orden se forma al final de la fila
        ordenes.agregar(orden);                // LISTA: registro de todas las órdenes
        guardar();
        return orden;
    }

    // Busca una orden por folio recorriendo la lista (búsqueda lineal); acepta "OT-0007", "ot-7" o "7"
    public static OrdenTrabajo buscarOrdenPorFolio(String texto) {
        String folio = formatoFolio(texto);
        Nodo<OrdenTrabajo> aux = ordenes.getCabeza();
        while (aux != null) {
            if (aux.getDato().getFolio().equals(folio)) {
                return aux.getDato();
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    // Convierte lo que escribió el usuario en un folio: "7", "ot-7" o "OT-0007" -> "OT-0007"
    public static String formatoFolio(String texto) {
        if (texto == null) {
            return ""; // no llegó nada
        }
        String numero = texto.toUpperCase().replace("OT", "").replace("-", "").replace(" ", "");
        try {
            return "OT-" + String.format("%04d", Integer.parseInt(numero));
        } catch (NumberFormatException e) {
            return ""; // no era un número
        }
    }

    // Lugar de una orden en la cola (1 = la siguiente en salir; -1 si no está en la cola)
    public static int posicionEnCola(OrdenTrabajo orden) {
        int posicion = 1;
        Nodo<OrdenTrabajo> aux = colaPendientes.getFrente();
        while (aux != null) {
            if (aux.getDato() == orden) {
                return posicion;
            }
            posicion++;
            aux = aux.getSiguiente();
        }
        return -1;
    }

    // ===================== MECÁNICO =====================

    // El mecánico toma la orden del frente de la cola (la del auto que llegó primero)
    public static OrdenTrabajo tomarSiguienteOrden(Usuario mecanico, String fecha) {
        OrdenTrabajo orden = colaPendientes.desencolar(); // COLA: sale el primero de la fila
        orden.iniciar(mecanico.getUsuario(), mecanico.getNombre(), fecha);
        guardar();
        return orden;
    }

    // El mecánico termina su orden; como la orden ya está en la PILA del vehículo, queda en su historial
    public static void terminarOrden(OrdenTrabajo orden, String trabajoRealizado, String fecha) {
        orden.terminar(trabajoRealizado, fecha);
        guardar();
    }

    // Orden que está atendiendo el mecánico (null si no tiene ninguna)
    public static OrdenTrabajo ordenEnProcesoDe(String usuarioMecanico) {
        Nodo<OrdenTrabajo> aux = ordenes.getCabeza();
        while (aux != null) {
            OrdenTrabajo orden = aux.getDato();
            if (orden.isEnProceso() && orden.getUsuarioMecanico().equals(usuarioMecanico)) {
                return orden;
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    // ===================== CONSULTAS PARA LAS PANTALLAS =====================

    // Órdenes que algún mecánico está atendiendo
    public static Object[] ordenesEnProceso() {
        ListaEnlazada<OrdenTrabajo> enProceso = new ListaEnlazada<>();
        Nodo<OrdenTrabajo> aux = ordenes.getCabeza();
        while (aux != null) {
            if (aux.getDato().isEnProceso()) {
                enProceso.agregar(aux.getDato());
            }
            aux = aux.getSiguiente();
        }
        return enProceso.aArreglo();
    }

    // Órdenes terminadas de la más reciente a la más antigua (si usuarioMecanico es null, las de todos).
    // Se usa una PILA auxiliar: al apilarlas, la última queda hasta arriba.
    public static Object[] ordenesTerminadas(String usuarioMecanico) {
        Pila<OrdenTrabajo> pila = new Pila<>();
        Nodo<OrdenTrabajo> aux = ordenes.getCabeza();
        while (aux != null) {
            OrdenTrabajo orden = aux.getDato();
            boolean esDelMecanico = usuarioMecanico == null || usuarioMecanico.equals(orden.getUsuarioMecanico());
            if (orden.isTerminada() && esDelMecanico) {
                pila.apilar(orden);
            }
            aux = aux.getSiguiente();
        }
        return pila.aArreglo(); // del tope al fondo
    }

    // Últimos ingresos: se apilan todas las órdenes y se desapilan las primeras (las más recientes)
    public static Object[] ultimasOrdenes(int cantidad) {
        Pila<OrdenTrabajo> pila = new Pila<>();
        Nodo<OrdenTrabajo> aux = ordenes.getCabeza();
        while (aux != null) {
            pila.apilar(aux.getDato());
            aux = aux.getSiguiente();
        }
        if (cantidad > pila.tamanio()) {
            cantidad = pila.tamanio();
        }
        Object[] resultado = new Object[cantidad];
        for (int i = 0; i < cantidad; i++) {
            resultado[i] = pila.desapilar();
        }
        return resultado;
    }

    // Visitas anteriores a una orden: las que están DEBAJO de ella en la pila del historial
    public static Object[] historialAnterior(OrdenTrabajo orden) {
        ListaEnlazada<OrdenTrabajo> anteriores = new ListaEnlazada<>();
        Nodo<OrdenTrabajo> aux = orden.getVehiculo().getHistorial().getTope();
        boolean yaPaso = false; // se vuelve true cuando ya pasamos por la orden actual
        while (aux != null) {
            if (yaPaso) {
                anteriores.agregar(aux.getDato());
            }
            if (aux.getDato() == orden) {
                yaPaso = true;
            }
            aux = aux.getSiguiente();
        }
        return anteriores.aArreglo();
    }

    // ===================== AYUDANTES =====================

    // Deja solo los números de un teléfono: "777-123 4567" -> "7771234567"
    public static String soloNumeros(String texto) {
        String numeros = "";
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                numeros = numeros + c;
            }
        }
        return numeros;
    }

    // Deja un teléfono de 10 dígitos con el formato "777 123 4567"
    public static String formatoTelefono(String texto) {
        String n = soloNumeros(texto);
        return n.substring(0, 3) + " " + n.substring(3, 6) + " " + n.substring(6);
    }

    // Fecha de hoy, por ejemplo "20/11/2026"
    public static String fechaDeHoy() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // Fecha y hora de este momento, por ejemplo "20/11/2026 14:35"
    public static String fechaYHora() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    // ===================== ARCHIVO =====================

    // Guarda las estructuras en el archivo (se llama después de cada cambio)
    public static void guardar() {
        archivo.getParentFile().mkdirs(); // crea la carpeta si no existe
        // try con recursos: el archivo se cierra solo al terminar
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(clientes);
            salida.writeObject(ordenes);
            salida.writeObject(colaPendientes);
            salida.writeInt(contadorClientes);
            salida.writeInt(contadorOrdenes);
        } catch (IOException e) {
            System.out.println("No se pudieron guardar los datos: " + e.getMessage());
        }
    }

    // Lee las estructuras del archivo, en el mismo orden en que se guardaron.
    // Regresa false si el archivo no existe o no se pudo leer.
    @SuppressWarnings("unchecked")
    public static boolean cargar() {
        if (!archivo.exists()) {
            return false;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            clientes = (ListaEnlazada<Cliente>) entrada.readObject();
            ordenes = (ListaEnlazada<OrdenTrabajo>) entrada.readObject();
            colaPendientes = (Cola<OrdenTrabajo>) entrada.readObject();
            contadorClientes = entrada.readInt();
            contadorOrdenes = entrada.readInt();
            return true;
        } catch (Exception e) {
            System.out.println("No se pudo leer el archivo de datos: " + e.getMessage());
            return false;
        }
    }
}
