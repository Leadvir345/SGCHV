package mx.edu.utez.sgchv.modelo;

import mx.edu.utez.sgchv.estructuras.Pila;

import java.io.Serializable;

// Vehículo con sus datos técnicos. Su historial de visitas es una PILA de órdenes de trabajo.
public class Vehiculo implements Serializable {

    private String placas;
    private String vin;
    private String marca;
    private String modelo;
    private int anio;
    private String transmision;
    private String color;
    private String tipoMotor;
    private String idCliente;                                  // ID del dueño
    private Pila<OrdenTrabajo> historial = new Pila<>();       // tope = visita más reciente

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

    // Cuántas veces ha venido al taller
    public int getCantidadVisitas() {
        return historial.tamanio();
    }

    // Última visita: la que está en el tope de la pila
    public OrdenTrabajo getUltimaOrden() {
        return historial.verTope();
    }

    // El auto sigue en el taller si su última visita no ha terminado
    public boolean isEnTaller() {
        OrdenTrabajo visitaMasReciente = historial.verTope();
        boolean tieneVisitas = visitaMasReciente != null;
        return tieneVisitas && !visitaMasReciente.isTerminada();
    }
}
