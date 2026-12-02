package mx.edu.utez.sgchv.estructuras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListaEnlazadaTest {

    @Test
    void agregaAlFinalYRespetaElOrden() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        assertTrue(lista.estaVacia());

        lista.agregar("A");
        lista.agregar("B");
        lista.agregar("C");

        assertEquals(3, lista.tamanio());
        assertEquals("A", lista.obtener(0));
        assertEquals("C", lista.obtener(2));
        assertArrayEquals(new Object[] {"A", "B", "C"}, lista.aArreglo());
    }

    @Test
    void eliminaLaCabezaUnoDeEnMedioYElUltimo() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        lista.agregar("A");
        lista.agregar("B");
        lista.agregar("C");
        lista.agregar("D");

        assertTrue(lista.eliminar("A"));    // cabeza
        assertTrue(lista.eliminar("C"));    // en medio
        assertTrue(lista.eliminar("D"));    // último
        assertFalse(lista.eliminar("Z"));   // no existe
        assertArrayEquals(new Object[] {"B"}, lista.aArreglo());

        lista.agregar("E");                 // la referencia "ultimo" quedó bien actualizada
        assertArrayEquals(new Object[] {"B", "E"}, lista.aArreglo());
    }

    @Test
    void obtenerFueraDeRangoLanzaError() {
        ListaEnlazada<Integer> lista = new ListaEnlazada<>();
        lista.agregar(10);
        assertThrows(IndexOutOfBoundsException.class, () -> lista.obtener(1));
        assertThrows(IndexOutOfBoundsException.class, () -> lista.obtener(-1));
    }

    @Test
    void seRecorreConForEachYBuscaElementos() {
        ListaEnlazada<Integer> lista = new ListaEnlazada<>();
        for (int i = 1; i <= 5; i++) {
            lista.agregar(i);
        }
        int suma = 0;
        for (int numero : lista) {
            suma += numero;
        }
        assertEquals(15, suma);
        assertTrue(lista.contiene(3));
        assertFalse(lista.contiene(9));
    }
}
