package mx.edu.utez.sgchv.modelo;

import mx.edu.utez.sgchv.estructuras.ListaEnlazada;

import java.io.Serializable;

// Hoja de ingreso (check-in): cómo llegó el vehículo al taller.
// Usa ARREGLOS PARALELOS: la posición i de cada arreglo corresponde a la posición i de su catálogo.
// Ejemplo: si danosCarroceria[1] = 1, el "Cofre" (zona 1) tiene un "Rayón" (daño 1).
public class HojaIngreso implements Serializable {

    private int kilometraje;
    private int nivelCombustible;         // posición en NIVELES_COMBUSTIBLE (0 = reserva ... 4 = lleno)
    private boolean[] sistemasFuncionan;  // paralelo a SISTEMAS (true = funciona)
    private boolean[] testigosEncendidos; // paralelo a TESTIGOS (true = encendido)
    private int[] danosCarroceria;        // paralelo a ZONAS_CARROCERIA (el valor es la posición en TIPOS_DANO)
    private int[] estadoNeumaticos;       // paralelo a NEUMATICOS (el valor es la posición en ESTADOS_NEUMATICO)
    private String observaciones;
    private String fechaIngreso;          // por ejemplo "20/11/2026 14:35"
    private String registradoPor;         // quién recibió el vehículo

    public HojaIngreso(int kilometraje, int nivelCombustible, boolean[] sistemasFuncionan,
                       boolean[] testigosEncendidos, int[] danosCarroceria, int[] estadoNeumaticos,
                       String observaciones, String fechaIngreso, String registradoPor) {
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

    // Hoja vacía para el formulario: todos los sistemas funcionan, sin testigos ni daños
    public static HojaIngreso enBlanco() {
        boolean[] sistemas = new boolean[Catalogos.SISTEMAS.length];
        for (int i = 0; i < sistemas.length; i++) {
            sistemas[i] = true;
        }
        boolean[] testigos = new boolean[Catalogos.TESTIGOS.length];         // todos en false
        int[] danos = new int[Catalogos.ZONAS_CARROCERIA.length];            // todos en 0 (sin daño)
        int[] neumaticos = new int[Catalogos.NEUMATICOS.length];             // todos en 0 (bueno)
        return new HojaIngreso(0, -1, sistemas, testigos, danos, neumaticos, "", "", "");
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

    public String getFechaIngreso() {
        return fechaIngreso;
    }

    public String getRegistradoPor() {
        return registradoPor;
    }

    // Kilometraje con separador de miles: 52340 -> "52,340 km"
    public String getKilometrajeTexto() {
        return String.format("%,d km", kilometraje);
    }

    // Nivel de combustible como texto, por ejemplo "1/2"
    public String getNivelCombustibleTexto() {
        if (nivelCombustible < 0 || nivelCombustible >= Catalogos.NIVELES_COMBUSTIBLE.length) {
            return "";
        }
        return Catalogos.NIVELES_COMBUSTIBLE[nivelCombustible];
    }

    // Cuántas zonas de la carrocería tienen daño (recorre el arreglo)
    public int getCantidadDanos() {
        int total = 0;
        for (int i = 0; i < danosCarroceria.length; i++) {
            if (danosCarroceria[i] != 0) {
                total++;
            }
        }
        return total;
    }

    // Cuántos testigos están encendidos (recorre el arreglo)
    public int getCantidadTestigosEncendidos() {
        int total = 0;
        for (int i = 0; i < testigosEncendidos.length; i++) {
            if (testigosEncendidos[i]) {
                total++;
            }
        }
        return total;
    }

    // Textos de las zonas dañadas, por ejemplo "Cofre: Rayón"
    public Object[] getDanosTexto() {
        ListaEnlazada<String> textos = new ListaEnlazada<>();
        for (int i = 0; i < danosCarroceria.length; i++) {
            int tipo = danosCarroceria[i];
            if (tipo > 0 && tipo < Catalogos.TIPOS_DANO.length) {
                textos.agregar(Catalogos.ZONAS_CARROCERIA[i] + ": " + Catalogos.TIPOS_DANO[tipo]);
            }
        }
        return textos.aArreglo();
    }
}
