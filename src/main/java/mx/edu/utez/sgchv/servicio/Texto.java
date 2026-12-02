package mx.edu.utez.sgchv.servicio;

// Funciones sencillas para limpiar lo que se escribe en los formularios
public class Texto {

    // Quita los espacios del inicio y del final (null -> "")
    public static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim();
    }

    // Deja solo los dígitos: "777-123 4567" -> "7771234567"
    public static String soloDigitos(String texto) {
        String digitos = "";
        for (char c : limpiar(texto).toCharArray()) {
            if (c >= '0' && c <= '9') {
                digitos += c;
            }
        }
        return digitos;
    }

    // Mayúsculas sin espacios ni guiones, para comparar placas, VIN, IDs y folios: "prm 123-a" -> "PRM123A"
    public static String normalizarClave(String texto) {
        return limpiar(texto).toUpperCase().replace(" ", "").replace("-", "");
    }

    // Minúsculas y sin acentos, para buscar y ordenar nombres: "Ramírez" -> "ramirez"
    public static String sinAcentos(String texto) {
        return limpiar(texto).toLowerCase()
                .replace('á', 'a').replace('é', 'e').replace('í', 'i')
                .replace('ó', 'o').replace('ú', 'u').replace('ü', 'u').replace('ñ', 'n');
    }

    // Convierte un texto a número entero; si no se puede, regresa el valor por defecto
    public static int entero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(limpiar(texto).replace(",", "").replace(" ", ""));
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
