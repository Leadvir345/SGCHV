package mx.edu.utez.sgchv.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

// Orden de trabajo: una visita del vehículo al taller (folio OT-0001, OT-0002, ...)
public class OrdenTrabajo implements Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private final String folio;
    private final Vehiculo vehiculo;
    private final String fallaReportada;
    private final HojaIngreso hojaIngreso;

    private EstadoOrden estado;
    private String usuarioMecanico;  // usuario del mecánico que la tomó (por ejemplo "mecanico1")
    private String nombreMecanico;   // nombre que se muestra (por ejemplo "Mecánico 1")
    private String trabajoRealizado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaTermino;

    public OrdenTrabajo(String folio, Vehiculo vehiculo, String fallaReportada, HojaIngreso hojaIngreso) {
        this.folio = folio;
        this.vehiculo = vehiculo;
        this.fallaReportada = fallaReportada;
        this.hojaIngreso = hojaIngreso;
        this.estado = EstadoOrden.PENDIENTE; // toda orden nueva empieza esperando en la cola
    }

    // El mecánico toma la orden: pasa a EN_PROCESO
    public void iniciar(String usuarioMecanico, String nombreMecanico, LocalDateTime fecha) {
        this.usuarioMecanico = usuarioMecanico;
        this.nombreMecanico = nombreMecanico;
        this.fechaInicio = fecha;
        this.estado = EstadoOrden.EN_PROCESO;
    }

    // El mecánico termina la orden: pasa a TERMINADA
    public void terminar(String trabajoRealizado, LocalDateTime fecha) {
        this.trabajoRealizado = trabajoRealizado;
        this.fechaTermino = fecha;
        this.estado = EstadoOrden.TERMINADA;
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

    public EstadoOrden getEstado() {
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

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public LocalDateTime getFechaTermino() {
        return fechaTermino;
    }

    public boolean isPendiente() {
        return estado == EstadoOrden.PENDIENTE;
    }

    public boolean isEnProceso() {
        return estado == EstadoOrden.EN_PROCESO;
    }

    public boolean isTerminada() {
        return estado == EstadoOrden.TERMINADA;
    }

    // Fecha en que el mecánico tomó la orden ("dd/MM/yyyy HH:mm")
    public String getFechaInicioTexto() {
        return Formato.fechaHora(fechaInicio);
    }

    // Fecha en que el mecánico terminó la orden ("dd/MM/yyyy HH:mm")
    public String getFechaTerminoTexto() {
        return Formato.fechaHora(fechaTermino);
    }
}
