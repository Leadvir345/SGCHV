package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;

// Nodo: una "cajita" que guarda un dato y apunta al siguiente nodo
public class Nodo<T> implements Serializable {

    private T dato;            // información que guarda
    private Nodo<T> siguiente; // el nodo que sigue (null si es el último)

    public Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public T getDato() {
        return dato;
    }

    public Nodo<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(Nodo<T> siguiente) {
        this.siguiente = siguiente;
    }
}
