package mx.edu.utez.sgchv.modelo;

import mx.edu.utez.sgchv.estructuras.Pila;

import java.io.Serializable;

// Vehículo con sus datos técnicos y su historial (pila de órdenes de trabajo)
public class Vehiculo implements Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private final String placas;
    private final String vin;
    private final String marca;
    private final String modelo;
    private final int anio;
    private final String transmision;
    private final String color;
    private final String tipoMotor;
    private final String idCliente;                            // ID del dueño
    private final Pila<OrdenTrabajo> historial = new Pila<>(); // tope = visita más reciente

    public Vehiculo(String placas, String vin, String marca, String modelo, int anio,
                    String transmision, String color, String tipoMotor, String idCliente) {
        this.placas = placas;
        this.vin = vin;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.transmision = transmision;
        this.color = color;
        this.tipoMotor = tipoMotor;
        this.idCliente = idCliente;
    }

    public String getPlacas() {
        return placas;
    }

    public String getVin() {
        return vin;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAnio() {
        return anio;
    }

    public String getTransmision() {
        return transmision;
    }

    public String getColor() {
        return color;
    }

    public String getTipoMotor() {
        return tipoMotor;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public Pila<OrdenTrabajo> getHistorial() {
        return historial;
    }

    // Texto corto, por ejemplo "Nissan Versa 2019"
    public String getDescripcion() {
        return marca + " " + modelo + " " + anio;
    }

    // Cantidad de visitas registradas
    public int getCantidadVisitas() {
        return historial.tamanio();
    }

    // Última visita: el tope de la pila
    public OrdenTrabajo getUltimaOrden() {
        return historial.verTope();
    }

    // El auto está en el taller si su última visita no ha terminado
    public boolean isEnTaller() {
        OrdenTrabajo ultima = historial.verTope();
        return ultima != null && !ultima.isTerminada();
    }
}
