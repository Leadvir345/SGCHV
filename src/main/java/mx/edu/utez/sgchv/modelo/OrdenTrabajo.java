package mx.edu.utez.sgchv.modelo;

import java.io.Serializable;

// Orden de trabajo: una visita del vehículo al taller (OT-0001, OT-0002, ...)
public class OrdenTrabajo implements Serializable {

    private String folio;
    private Vehiculo vehiculo;
    private String fallaReportada;
    private HojaIngreso hojaIngreso;

    private String estado;            // "En cola", "En proceso" o "Terminada"
    private String usuarioMecanico;   // usuario del mecánico que la tomó (por ejemplo "mecanico1")
    private String nombreMecanico;    // nombre que se muestra (por ejemplo "Mecánico 1")
    private String trabajoRealizado;
    private String fechaInicio;       // cuándo la tomó el mecánico
    private String fechaTermino;      // cuándo la terminó

    public OrdenTrabajo(String folio, Vehiculo vehiculo, String fallaReportada, HojaIngreso hojaIngreso) {
        this.folio = folio;
        this.vehiculo = vehiculo;
        this.fallaReportada = fallaReportada;
        this.hojaIngreso = hojaIngreso;
        this.estado = "En cola"; // toda orden nueva empieza esperando en la cola
    }

    // El mecánico toma la orden
    public void iniciar(String usuarioMecanico, String nombreMecanico, String fecha) {
        this.usuarioMecanico = usuarioMecanico;
        this.nombreMecanico = nombreMecanico;
        this.fechaInicio = fecha;
        this.estado = "En proceso";
    }

    // El mecánico termina la orden
    public void terminar(String trabajoRealizado, String fecha) {
        this.trabajoRealizado = trabajoRealizado;
        this.fechaTermino = fecha;
        this.estado = "Terminada";
    }

    public String getFolio() {
        return folio;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public String getFallaReportada() {
        return fallaReportada;
    }

    public HojaIngreso getHojaIngreso() {
        return hojaIngreso;
    }

    public String getEstado() {
        return estado;
    }

    public String getUsuarioMecanico() {
        return usuarioMecanico;
    }

    public String getNombreMecanico() {
        return nombreMecanico;
    }

    public String getTrabajoRealizado() {
        return trabajoRealizado;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public String getFechaTermino() {
        return fechaTermino;
    }

    public boolean isPendiente() {
        return estado.equals("En cola");
    }

    public boolean isEnProceso() {
        return estado.equals("En proceso");
    }

    public boolean isTerminada() {
        return estado.equals("Terminada");
    }

    // Clase CSS que le da color a la etiqueta del estado
    public String getClaseEstado() {
        if (isPendiente()) {
            return "pendiente";
        }
        if (isEnProceso()) {
            return "proceso";
        }
        return "terminada";
    }
}
