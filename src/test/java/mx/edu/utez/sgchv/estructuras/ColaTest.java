package mx.edu.utez.sgchv.estructuras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColaTest {

    @Test
    void elPrimeroEnLlegarEsElPrimeroEnSalir() {
        Cola<String> cola = new Cola<>();
        cola.encolar("A");
        cola.encolar("B");
        cola.encolar("C");

        assertEquals("A", cola.verFrente());
        assertEquals("A", cola.desencolar());
        assertEquals("B", cola.desencolar());
        assertEquals(1, cola.tamanio());
        assertArrayEquals(new Object[] {"C"}, cola.aArreglo());
    }

    @Test
    void sePuedeVaciarYVolverAUsar() {
        Cola<Integer> cola = new Cola<>();
        cola.encolar(1);
        assertEquals(1, cola.desencolar());
        assertTrue(cola.estaVacia());
        assertNull(cola.verFrente());
        assertThrows(IllegalStateException.class, cola::desencolar);

        cola.encolar(2);   // la referencia "fin" se reinició correctamente
        cola.encolar(3);
        assertArrayEquals(new Object[] {2, 3}, cola.aArreglo());
    }
}
