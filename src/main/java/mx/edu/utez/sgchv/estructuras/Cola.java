package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;

// Cola (FIFO): el primero que llega es el primero que sale.
// Guarda las órdenes de trabajo que esperan a un mecánico.
public class Cola<T> implements Serializable {

    private Nodo<T> frente; // el primero de la fila
    private Nodo<T> fin;    // el último de la fila
    private int tamanio;    // cuántos elementos hay

    // Forma un elemento al final de la fila
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (frente == null) {
            frente = nuevo;          // la fila estaba vacía
        } else {
            fin.setSiguiente(nuevo); // el último de antes apunta al nuevo
        }
        fin = nuevo;
        tamanio++;
    }

    // Saca y regresa el primero de la fila (null si la cola está vacía)
    public T desencolar() {
        if (frente == null) {
            return null;
        }
        T datoQueSale = frente.getDato();
        frente = frente.getSiguiente(); // el segundo pasa a ser el primero
        boolean laFilaQuedoVacia = frente == null;
        if (laFilaQuedoVacia) {
            fin = null;
        }
        tamanio--;
        return datoQueSale;
    }

    // Regresa el primero de la fila sin sacarlo (null si la cola está vacía)
    public T verFrente() {
        if (frente == null) {
            return null;
        }
        return frente.getDato();
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Primer nodo de la fila: desde aquí se recorre la cola sin sacar a nadie
    public Nodo<T> getFrente() {
        return frente;
    }

    // Copia los elementos a un arreglo, del frente al final
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamanio];
        Nodo<T> aux = frente;
        int i = 0;
        while (aux != null) {
            arreglo[i] = aux.getDato();
            aux = aux.getSiguiente();
            i++;
        }
        return arreglo;
    }
}
