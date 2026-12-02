package mx.edu.utez.sgchv.modelo;

// Catálogos fijos del sistema guardados en ARREGLOS.
// En la hoja de ingreso se usan arreglos paralelos: la posición i del resultado corresponde a la posición i del catálogo.
public class Catalogos {

    // Tipos de transmisión
    public static final String[] TRANSMISIONES = {
        "Manual", "Automática", "CVT", "Semiautomática", "Doble embrague (DCT)"
    };

    // Niveles de combustible (0 = reserva, 4 = lleno)
    public static final String[] NIVELES_COMBUSTIBLE = {
        "Reserva", "1/4", "1/2", "3/4", "Lleno"
    };

    // Sistemas que se revisan en el check-in
    public static final String[] SISTEMAS = {
        "Aire acondicionado", "Luces delanteras", "Luces traseras", "Luces de freno", "Direccionales"
    };

    // Testigos (luces de advertencia) del tablero
    public static final String[] TESTIGOS = {
        "Check engine (motor)", "Presión de aceite", "Batería / carga", "Temperatura del motor",
        "Frenos", "ABS", "Bolsa de aire (airbag)"
    };

    // Zonas del diagrama de carrocería
    public static final String[] ZONAS_CARROCERIA = {
        "Defensa delantera",                 // 0
        "Cofre",                             // 1
        "Parabrisas",                        // 2
        "Toldo",                             // 3
        "Medallón (vidrio trasero)",         // 4
        "Cajuela",                           // 5
        "Defensa trasera",                   // 6
        "Salpicadera delantera izquierda",   // 7
        "Puerta delantera izquierda",        // 8
        "Puerta trasera izquierda",          // 9
        "Salpicadera trasera izquierda",     // 10
        "Salpicadera delantera derecha",     // 11
        "Puerta delantera derecha",          // 12
        "Puerta trasera derecha",            // 13
        "Salpicadera trasera derecha",       // 14
        "Espejo izquierdo",                  // 15
        "Espejo derecho"                     // 16
    };

    // Tipos de daño (0 = sin daño)
    public static final String[] TIPOS_DANO = {
        "Sin daño", "Rayón", "Abolladura", "Roto / estrellado", "Despintado"
    };

    // Las 4 llantas
    public static final String[] NEUMATICOS = {
        "Delantero izquierdo", "Delantero derecho", "Trasero izquierdo", "Trasero derecho"
    };

    // Estados de cada llanta
    public static final String[] ESTADOS_NEUMATICO = {
        "Bueno", "Regular", "Malo / desgastado"
    };

    // Búsqueda lineal: regresa la posición del texto en el catálogo (-1 si no está)
    public static int posicionDe(String[] catalogo, String valor) {
        for (int i = 0; i < catalogo.length; i++) {
            if (catalogo[i].equalsIgnoreCase(valor)) {
                return i;
            }
        }
        return -1;
    }

    // Indica si la posición existe en el catálogo
    public static boolean posicionValida(String[] catalogo, int posicion) {
        return posicion >= 0 && posicion < catalogo.length;
    }
}
