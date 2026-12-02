package mx.edu.utez.sgchv.estructuras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PilaTest {

    @Test
    void elUltimoEnEntrarEsElPrimeroEnSalir() {
        Pila<String> pila = new Pila<>();
        pila.apilar("OT-0001");
        pila.apilar("OT-0002");
        pila.apilar("OT-0003");

        assertEquals("OT-0003", pila.verTope());
        assertEquals(3, pila.tamanio());
        assertEquals("OT-0003", pila.desapilar());
        assertEquals("OT-0002", pila.desapilar());
        assertEquals("OT-0001", pila.desapilar());
        assertTrue(pila.estaVacia());
    }

    @Test
    void enPilaVaciaVerTopeRegresaNullYDesapilarLanzaError() {
        Pila<String> pila = new Pila<>();
        assertNull(pila.verTope());
        assertThrows(IllegalStateException.class, pila::desapilar);
    }

    @Test
    void aArregloVaDelTopeAlFondoSinModificarLaPila() {
        Pila<Integer> pila = new Pila<>();
        pila.apilar(1);
        pila.apilar(2);
        pila.apilar(3);

        assertArrayEquals(new Object[] {3, 2, 1}, pila.aArreglo());
        assertEquals(3, pila.tamanio());
    }
}
