package mx.edu.utez.sgchv.modelo;

import mx.edu.utez.sgchv.estructuras.ListaEnlazada;

import java.io.Serializable;
import java.time.LocalDateTime;

// Hoja de ingreso (check-in): cómo llega el vehículo al taller.
// La inspección se guarda en ARREGLOS PARALELOS a los catálogos: la posición i corresponde a la posición i del catálogo.
public class HojaIngreso implements Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private final int kilometraje;
    private final int nivelCombustible;         // posición en NIVELES_COMBUSTIBLE
    private final boolean[] sistemasFuncionan;  // paralelo a SISTEMAS (true = funciona)
    private final boolean[] testigosEncendidos; // paralelo a TESTIGOS (true = encendido)
    private final int[] danosCarroceria;        // paralelo a ZONAS_CARROCERIA (valor = posición en TIPOS_DANO)
    private final int[] estadoNeumaticos;       // paralelo a NEUMATICOS (valor = posición en ESTADOS_NEUMATICO)
    private final String observaciones;
    private final LocalDateTime fechaIngreso;
    private final String registradoPor;         // quién recibió el vehículo

    public HojaIngreso(int kilometraje, int nivelCombustible, boolean[] sistemasFuncionan,
                       boolean[] testigosEncendidos, int[] danosCarroceria, int[] estadoNeumaticos,
                       String observaciones, LocalDateTime fechaIngreso, String registradoPor) {
        this.kilometraje = kilometraje;
        this.nivelCombustible = nivelCombustible;
        this.sistemasFuncionan = sistemasFuncionan;
        this.testigosEncendidos = testigosEncendidos;
        this.danosCarroceria = danosCarroceria;
        this.estadoNeumaticos = estadoNeumaticos;
        this.observaciones = observaciones;
        this.fechaIngreso = fechaIngreso;
        this.registradoPor = registradoPor;
    }

    // Hoja vacía para iniciar el formulario: todos los sistemas funcionan, sin testigos ni daños
    public static HojaIngreso enBlanco() {
        boolean[] sistemas = new boolean[Catalogos.SISTEMAS.length];
        for (int i = 0; i < sistemas.length; i++) {
            sistemas[i] = true;
        }
        return new HojaIngreso(0, -1, sistemas,
                new boolean[Catalogos.TESTIGOS.length],
                new int[Catalogos.ZONAS_CARROCERIA.length],
                new int[Catalogos.NEUMATICOS.length],
                "", null, "");
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public int getNivelCombustible() {
        return nivelCombustible;
    }

    public boolean[] getSistemasFuncionan() {
        return sistemasFuncionan;
    }

    public boolean[] getTestigosEncendidos() {
        return testigosEncendidos;
    }

    public int[] getDanosCarroceria() {
        return danosCarroceria;
    }

    public int[] getEstadoNeumaticos() {
        return estadoNeumaticos;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public String getRegistradoPor() {
        return registradoPor;
    }

    // Kilometraje con formato "52,340 km"
    public String getKilometrajeTexto() {
        return Formato.kilometros(kilometraje);
    }

    // Fecha de ingreso con formato "dd/MM/yyyy HH:mm"
    public String getFechaIngresoTexto() {
        return Formato.fechaHora(fechaIngreso);
    }

    // Nivel de combustible como texto ("1/2", "Lleno", ...)
    public String getNivelCombustibleTexto() {
        if (Catalogos.posicionValida(Catalogos.NIVELES_COMBUSTIBLE, nivelCombustible)) {
            return Catalogos.NIVELES_COMBUSTIBLE[nivelCombustible];
        }
        return "";
    }

    // Cuántas zonas de la carrocería tienen daño (recorre el arreglo)
    public int getCantidadDanos() {
        int total = 0;
        for (int codigo : danosCarroceria) {
            if (codigo != 0) {
                total++;
            }
        }
        return total;
    }

    // Cuántos testigos están encendidos (recorre el arreglo)
    public int getCantidadTestigosEncendidos() {
        int total = 0;
        for (boolean encendido : testigosEncendidos) {
            if (encendido) {
                total++;
            }
        }
        return total;
    }

    // Textos "Zona: tipo de daño" de las zonas dañadas, por ejemplo "Cofre: Rayón"
    public Object[] getDanosTexto() {
        ListaEnlazada<String> textos = new ListaEnlazada<>();
        for (int i = 0; i < danosCarroceria.length; i++) {
            int codigo = danosCarroceria[i];
            if (codigo != 0 && Catalogos.posicionValida(Catalogos.TIPOS_DANO, codigo)) {
                textos.agregar(Catalogos.ZONAS_CARROCERIA[i] + ": " + Catalogos.TIPOS_DANO[codigo]);
            }
        }
        return textos.aArreglo();
    }
}
