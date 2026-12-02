package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Cliente;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

// Pruebas del Merge Sort y de la búsqueda binaria
class AlgoritmosTest {

    private static Cliente cliente(String id, String nombre) {
        return new Cliente(id, nombre, "Calle 1, Centro", "62000", "7770000000", "7770000001", LocalDate.now());
    }

    @Test
    void mergeSortOrdenaPorNombreSinImportarAcentosNiMayusculas() {
        Cliente[] clientes = {
            cliente("CLI-0001", "Óscar Díaz"),
            cliente("CLI-0002", "beatriz Luna"),
            cliente("CLI-0003", "Ángel Ruiz"),
            cliente("CLI-0004", "Carlos Peña"),
            cliente("CLI-0005", "Alma Soto")
        };

        Algoritmos.mergeSort(clientes);

        String[] esperado = {"Alma Soto", "Ángel Ruiz", "beatriz Luna", "Carlos Peña", "Óscar Díaz"};
        for (int i = 0; i < esperado.length; i++) {
            assertEquals(esperado[i], clientes[i].getNombreCompleto());
        }
    }

    @Test
    void mergeSortAceptaArreglosVaciosYDeUnSoloElemento() {
        Cliente[] vacio = {};
        Algoritmos.mergeSort(vacio);
        assertEquals(0, vacio.length);

        Cliente[] uno = {cliente("CLI-0001", "Ana López")};
        Algoritmos.mergeSort(uno);
        assertEquals("Ana López", uno[0].getNombreCompleto());
    }

    @Test
    void busquedaBinariaEncuentraCadaClienteYRegresaNullSiNoEsta() {
        Cliente[] clientes = new Cliente[7]; // ordenados por ID: CLI-0001 ... CLI-0007
        for (int i = 0; i < clientes.length; i++) {
            clientes[i] = cliente(String.format("CLI-%04d", i + 1), "Cliente Número " + (i + 1));
        }

        for (Cliente buscado : clientes) {
            assertSame(buscado, Algoritmos.busquedaBinariaPorId(clientes, buscado.getId()));
        }
        assertNull(Algoritmos.busquedaBinariaPorId(clientes, "CLI-0008"));
        assertNull(Algoritmos.busquedaBinariaPorId(clientes, "CLI-0000"));
        assertNull(Algoritmos.busquedaBinariaPorId(new Cliente[0], "CLI-0001"));
    }
}
