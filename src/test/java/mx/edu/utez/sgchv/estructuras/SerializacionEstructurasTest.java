package mx.edu.utez.sgchv.estructuras;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

// Revisa que las estructuras conserven el orden al guardarse y leerse
class SerializacionEstructurasTest {

    @SuppressWarnings("unchecked")
    private static <T> T guardarYLeer(T objeto) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(objeto);
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) entrada.readObject();
        }
    }

    @Test
    void laListaConservaElOrden() throws Exception {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        lista.agregar("uno");
        lista.agregar("dos");
        lista.agregar("tres");
        assertArrayEquals(new Object[] {"uno", "dos", "tres"}, guardarYLeer(lista).aArreglo());
    }

    @Test
    void laPilaConservaElTope() throws Exception {
        Pila<String> pila = new Pila<>();
        pila.apilar("fondo");
        pila.apilar("medio");
        pila.apilar("tope");
        assertArrayEquals(new Object[] {"tope", "medio", "fondo"}, guardarYLeer(pila).aArreglo());
    }

    @Test
    void laColaConservaElFrente() throws Exception {
        Cola<String> cola = new Cola<>();
        cola.encolar("primero");
        cola.encolar("segundo");
        cola.encolar("tercero");
        assertArrayEquals(new Object[] {"primero", "segundo", "tercero"}, guardarYLeer(cola).aArreglo());
    }
}
