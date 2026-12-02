package mx.edu.utez.sgchv.estructuras;

import java.util.Iterator;

// Recorre los nodos uno por uno; gracias a él se puede usar for-each con la lista, la pila y la cola
class Iterador<T> implements Iterator<T> {

    private Nodo<T> actual; // nodo en el que va el recorrido

    Iterador(Nodo<T> primero) {
        this.actual = primero;
    }

    // ¿Todavía quedan nodos por visitar?
    @Override
    public boolean hasNext() {
        return actual != null;
    }

    // Regresa el dato del nodo actual y avanza al siguiente nodo
    @Override
    public T next() {
        T dato = actual.dato;
        actual = actual.siguiente;
        return dato;
    }
}
