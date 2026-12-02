package mx.edu.utez.sgchv.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Da formato a fechas, kilómetros y teléfonos para mostrarlos en pantalla
public class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // 2026-11-20 -> "20/11/2026"
    public static String fecha(LocalDate fecha) {
        if (fecha == null) {
            return "";
        }
        return FECHA.format(fecha);
    }

    // 2026-11-20T14:35 -> "20/11/2026 14:35"
    public static String fechaHora(LocalDateTime fecha) {
        if (fecha == null) {
            return "";
        }
        return FECHA_HORA.format(fecha);
    }

    // 52340 -> "52,340 km" (la coma separa los miles)
    public static String kilometros(int km) {
        return String.format(Locale.US, "%,d km", km);
    }

    // "7771234567" -> "777 123 4567"
    public static String telefono(String digitos) {
        if (digitos == null) {
            return "";
        }
        if (digitos.length() != 10) {
            return digitos; // si no tiene 10 dígitos se muestra tal cual
        }
        return digitos.substring(0, 3) + " " + digitos.substring(3, 6) + " " + digitos.substring(6);
    }
}
