package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;

// Nodo: guarda un dato y la referencia al siguiente nodo (lo usan la lista, la pila y la cola)
class Nodo<T> implements Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    T dato;            // información que guarda el nodo
    Nodo<T> siguiente; // siguiente nodo (null si es el último)

    Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }
}
