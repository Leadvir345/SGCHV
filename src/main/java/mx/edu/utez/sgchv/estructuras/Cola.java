package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;
import java.util.Iterator;

// TAD Cola (FIFO: el primero en llegar es el primero en salir): órdenes de trabajo que esperan a un mecánico
public class Cola<T> implements Iterable<T>, Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private Nodo<T> frente; // primero de la fila (el siguiente en salir)
    private Nodo<T> fin;    // último de la fila (el último en llegar)
    private int tamanio;    // cantidad de elementos

    // Forma un elemento al final de la fila (enqueue)
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            frente = nuevo;        // la fila estaba vacía: también es el primero
        } else {
            fin.siguiente = nuevo; // el último de antes apunta al nuevo
        }
        fin = nuevo;
        tamanio++;
    }

    // Saca y regresa el elemento del frente (dequeue)
    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("No se puede desencolar: la cola está vacía.");
        }
        T dato = frente.dato;
        frente = frente.siguiente; // el segundo de la fila pasa al frente
        if (frente == null) {
            fin = null;            // la fila se quedó vacía
        }
        tamanio--;
        return dato;
    }

    // Regresa el elemento del frente sin sacarlo (null si está vacía)
    public T verFrente() {
        if (estaVacia()) {
            return null;
        }
        return frente.dato;
    }

    // Cantidad de elementos
    public int tamanio() {
        return tamanio;
    }

    // Indica si la cola está vacía
    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Copia los elementos a un arreglo, del frente al final
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamanio];
        Nodo<T> actual = frente;
        for (int i = 0; i < tamanio; i++) {
            arreglo[i] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }

    // Permite recorrer la cola con for-each, del frente al final, sin sacar a nadie
    @Override
    public Iterator<T> iterator() {
        return new Iterador<>(frente);
    }
}
