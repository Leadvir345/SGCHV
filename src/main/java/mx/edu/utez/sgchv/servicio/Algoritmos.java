package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Cliente;

// Algoritmos que pide la rúbrica: ordenamiento MERGE SORT y BÚSQUEDA BINARIA
public class Algoritmos {

    // ===================== MERGE SORT =====================
    // Ordena los clientes por nombre de la A a la Z.
    // Idea: partir el arreglo a la mitad, ordenar cada mitad y luego juntarlas (mezclarlas) en orden.
    public static void mergeSort(Cliente[] arreglo) {
        // Si tiene 0 o 1 elemento ya está ordenado (aquí se detiene la recursividad)
        if (arreglo.length <= 1) {
            return;
        }

        // 1. PARTIR: se copia cada mitad en un arreglo nuevo
        int mitad = arreglo.length / 2;
        Cliente[] izquierda = new Cliente[mitad];
        Cliente[] derecha = new Cliente[arreglo.length - mitad];
        for (int i = 0; i < mitad; i++) {
            izquierda[i] = arreglo[i];
        }
        for (int i = mitad; i < arreglo.length; i++) {
            derecha[i - mitad] = arreglo[i];
        }

        // 2. ORDENAR cada mitad (el método se llama a sí mismo: recursividad)
        mergeSort(izquierda);
        mergeSort(derecha);

        // 3. MEZCLAR las dos mitades ya ordenadas
        mezclar(arreglo, izquierda, derecha);
    }

    // Junta dos arreglos ordenados en uno solo: en cada paso copia el nombre que va primero
    private static void mezclar(Cliente[] arreglo, Cliente[] izquierda, Cliente[] derecha) {
        int i = 0; // posición en izquierda
        int j = 0; // posición en derecha
        int k = 0; // posición en el arreglo final

        // Mientras las dos mitades tengan elementos, se copia el que va primero alfabéticamente
        while (i < izquierda.length && j < derecha.length) {
            String nombreIzquierda = quitarAcentos(izquierda[i].getNombreCompleto());
            String nombreDerecha = quitarAcentos(derecha[j].getNombreCompleto());
            if (nombreIzquierda.compareTo(nombreDerecha) <= 0) {
                arreglo[k] = izquierda[i];
                i++;
            } else {
                arreglo[k] = derecha[j];
                j++;
            }
            k++;
        }

        // Lo que sobró de una de las dos mitades ya está ordenado: se copia al final
        while (i < izquierda.length) {
            arreglo[k] = izquierda[i];
            i++;
            k++;
        }
        while (j < derecha.length) {
            arreglo[k] = derecha[j];
            j++;
            k++;
        }
    }

    // ===================== BÚSQUEDA BINARIA =====================
    // Busca un cliente por su ID en un arreglo ORDENADO por ID.
    // Idea: revisar el de en medio; si no es, descartar la mitad donde no puede estar y repetir.
    public static Cliente busquedaBinaria(Cliente[] arreglo, String id) {
        int inicio = 0;
        int fin = arreglo.length - 1;

        while (inicio <= fin) {
            int mitad = (inicio + fin) / 2;
            // compareTo regresa 0 si son iguales, un número negativo si el de en medio es menor y positivo si es mayor
            int comparacion = arreglo[mitad].getId().compareTo(id);

            if (comparacion == 0) {
                return arreglo[mitad]; // ¡lo encontramos!
            } else if (comparacion < 0) {
                inicio = mitad + 1;    // el de en medio es menor: el buscado está en la mitad derecha
            } else {
                fin = mitad - 1;       // el de en medio es mayor: el buscado está en la mitad izquierda
            }
        }
        return null; // ya no quedan elementos: no está
    }

    // Pasa a minúsculas y quita los acentos, para comparar nombres: "Ángel" -> "angel"
    public static String quitarAcentos(String texto) {
        String resultado = texto.toLowerCase(); // primero todo a minúsculas
        resultado = resultado.replace("á", "a");
        resultado = resultado.replace("é", "e");
        resultado = resultado.replace("í", "i");
        resultado = resultado.replace("ó", "o");
        resultado = resultado.replace("ú", "u");
        resultado = resultado.replace("ü", "u");
        resultado = resultado.replace("ñ", "n");
        return resultado;
    }
}
