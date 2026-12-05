package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;

// Pila (LIFO): el último que entra es el primero que sale.
// Guarda el historial de cada vehículo: hasta arriba (tope) queda la visita más reciente.
public class Pila<T> implements Serializable {

    private Nodo<T> tope; // el de hasta arriba
    private int tamanio;  // cuántos elementos hay

    // Pone un elemento hasta arriba
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(tope); // el nuevo queda encima del que estaba arriba
        tope = nuevo;
        tamanio++;
    }

    // Quita y regresa el de hasta arriba (null si la pila está vacía)
    public T desapilar() {
        if (tope == null) {
            return null;
        }
        T dato = tope.getDato();
        tope = tope.getSiguiente(); // el de abajo pasa a ser el tope
        tamanio--;
        return dato;
    }

    // Regresa el de hasta arriba sin quitarlo (null si la pila está vacía)
    public T verTope() {
        if (tope == null) {
            return null;
        }
        return tope.getDato();
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Nodo de hasta arriba: desde aquí se recorre la pila sin sacar nada
    public Nodo<T> getTope() {
        return tope;
    }

    // Copia los elementos a un arreglo, del tope al fondo (de lo más reciente a lo más antiguo)
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamanio];
        Nodo<T> aux = tope;
        int i = 0;
        while (aux != null) {
            arreglo[i] = aux.getDato();
            aux = aux.getSiguiente();
            i++;
        }
        return arreglo;
    }
}
