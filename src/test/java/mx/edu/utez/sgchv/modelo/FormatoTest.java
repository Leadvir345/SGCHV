package mx.edu.utez.sgchv.modelo;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatoTest {

    @Test
    void formateaKilometrosTelefonoYFecha() {
        assertEquals("52,340 km", Formato.kilometros(52340));
        assertEquals("777 123 4567", Formato.telefono("7771234567"));
        assertEquals("20/11/2026 14:35", Formato.fechaHora(LocalDateTime.of(2026, 11, 20, 14, 35)));
    }
}
