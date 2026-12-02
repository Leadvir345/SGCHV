package mx.edu.utez.sgchv.modelo;

import mx.edu.utez.sgchv.estructuras.ListaEnlazada;

import java.io.Serializable;
import java.time.LocalDate;

// Cliente del taller con su garaje virtual (lista enlazada de vehículos)
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private final String id; // ID único: CLI-0001, CLI-0002, ...
    private String nombreCompleto;
    private String direccion;
    private String codigoPostal;
    private String telefonoCelular;
    private String telefonoEmergencia;
    private final LocalDate fechaRegistro;
    private final ListaEnlazada<Vehiculo> vehiculos = new ListaEnlazada<>(); // garaje virtual

    public Cliente(String id, String nombreCompleto, String direccion, String codigoPostal,
                   String telefonoCelular, String telefonoEmergencia, LocalDate fechaRegistro) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.codigoPostal = codigoPostal;
        this.telefonoCelular = telefonoCelular;
        this.telefonoEmergencia = telefonoEmergencia;
        this.fechaRegistro = fechaRegistro;
    }

    // Cambia los datos de contacto (el ID no cambia)
    public void actualizarDatos(String nombreCompleto, String direccion, String codigoPostal,
                                String telefonoCelular, String telefonoEmergencia) {
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.codigoPostal = codigoPostal;
        this.telefonoCelular = telefonoCelular;
        this.telefonoEmergencia = telefonoEmergencia;
    }

    public String getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public String getTelefonoCelular() {
        return telefonoCelular;
    }

    public String getTelefonoEmergencia() {
        return telefonoEmergencia;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public ListaEnlazada<Vehiculo> getVehiculos() {
        return vehiculos;
    }

    // Cantidad de vehículos en su garaje
    public int getCantidadVehiculos() {
        return vehiculos.tamanio();
    }

    // Celular con formato "777 123 4567"
    public String getTelefonoCelularTexto() {
        return Formato.telefono(telefonoCelular);
    }

    // Teléfono de emergencia con formato "777 123 4567"
    public String getTelefonoEmergenciaTexto() {
        return Formato.telefono(telefonoEmergencia);
    }

    // Fecha de registro con formato "dd/MM/yyyy"
    public String getFechaRegistroTexto() {
        return Formato.fecha(fechaRegistro);
    }
}
