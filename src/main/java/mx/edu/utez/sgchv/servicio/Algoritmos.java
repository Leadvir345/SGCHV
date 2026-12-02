package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Cliente;

// Algoritmos que pide la rúbrica: ordenamiento (Merge Sort) y búsqueda binaria
public class Algoritmos {

    // ===================== MERGE SORT (ordenamiento por mezcla) =====================

    // Ordena los clientes por nombre de la A a la Z: divide el arreglo a la mitad, ordena cada mitad y las mezcla
    public static void mergeSort(Cliente[] clientes) {
        // Caso base: un arreglo de 0 o 1 elemento ya está ordenado
        if (clientes.length <= 1) {
            return;
        }

        // 1. DIVIDIR: se copia cada mitad en un arreglo nuevo
        int mitad = clientes.length / 2;
        Cliente[] izquierda = new Cliente[mitad];
        Cliente[] derecha = new Cliente[clientes.length - mitad];
        for (int i = 0; i < izquierda.length; i++) {
            izquierda[i] = clientes[i];
        }
        for (int i = 0; i < derecha.length; i++) {
            derecha[i] = clientes[mitad + i];
        }

        // 2. ORDENAR cada mitad (la función se llama a sí misma: recursividad)
        mergeSort(izquierda);
        mergeSort(derecha);

        // 3. MEZCLAR las dos mitades ya ordenadas en el arreglo original
        mezclar(clientes, izquierda, derecha);
    }

    // Junta dos arreglos ordenados en uno solo: en cada paso copia el menor de los dos
    private static void mezclar(Cliente[] resultado, Cliente[] izquierda, Cliente[] derecha) {
        int i = 0; // posición en izquierda
        int j = 0; // posición en derecha
        int k = 0; // posición en resultado

        // Mientras las dos mitades tengan elementos, se copia el que va primero alfabéticamente
        while (i < izquierda.length && j < derecha.length) {
            if (vaAntes(izquierda[i], derecha[j])) {
                resultado[k] = izquierda[i];
                i++;
            } else {
                resultado[k] = derecha[j];
                j++;
            }
            k++;
        }

        // Lo que sobró de una de las mitades ya está ordenado: se copia al final
        while (i < izquierda.length) {
            resultado[k] = izquierda[i];
            i++;
            k++;
        }
        while (j < derecha.length) {
            resultado[k] = derecha[j];
            j++;
            k++;
        }
    }

    // true si el nombre de a va antes (o es igual) que el de b, sin importar acentos ni mayúsculas
    private static boolean vaAntes(Cliente a, Cliente b) {
        String nombreA = Texto.sinAcentos(a.getNombreCompleto());
        String nombreB = Texto.sinAcentos(b.getNombreCompleto());
        return nombreA.compareTo(nombreB) <= 0;
    }

    // ===================== BÚSQUEDA BINARIA =====================

    // Busca un cliente por ID en un arreglo ORDENADO por ID: en cada vuelta descarta la mitad donde no puede estar
    public static Cliente busquedaBinariaPorId(Cliente[] clientes, String id) {
        int inicio = 0;
        int fin = clientes.length - 1;

        while (inicio <= fin) {
            int mitad = (inicio + fin) / 2;
            // compareTo regresa 0 si son iguales, un negativo si el de en medio es menor y un positivo si es mayor
            int comparacion = clientes[mitad].getId().compareTo(id);

            if (comparacion == 0) {
                return clientes[mitad]; // lo encontramos
            } else if (comparacion < 0) {
                inicio = mitad + 1;     // el de en medio es menor: el buscado está en la mitad derecha
            } else {
                fin = mitad - 1;        // el de en medio es mayor: el buscado está en la mitad izquierda
            }
        }
        return null; // se acabaron los elementos: no está
    }
}
