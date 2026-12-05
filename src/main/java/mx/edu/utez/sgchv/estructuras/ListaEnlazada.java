package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;

// Lista enlazada simple: los nodos van uno tras otro, desde la cabeza hasta el último.
// Guarda los clientes, el garaje virtual de cada cliente y todas las órdenes.
public class ListaEnlazada<T> implements Serializable {

    private Nodo<T> cabeza; // primer nodo
    private Nodo<T> ultimo; // último nodo
    private int tamanio;    // cuántos elementos hay

    // Agrega un elemento al final de la lista
    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;             // la lista estaba vacía
        } else {
            ultimo.setSiguiente(nuevo); // el último de antes apunta al nuevo
        }
        ultimo = nuevo;
        tamanio++;
    }

    // Regresa el elemento de una posición (0 es el primero); null si la posición no existe
    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            return null;
        }
        Nodo<T> aux = cabeza;
        for (int i = 0; i < posicion; i++) {
            aux = aux.getSiguiente();
        }
        return aux.getDato();
    }

    // Quita un elemento de la lista; regresa true si lo encontró
    public boolean eliminar(T dato) {
        Nodo<T> anterior = null;
        Nodo<T> aux = cabeza;
        while (aux != null) {
            if (aux.getDato().equals(dato)) {
                if (anterior == null) {
                    cabeza = aux.getSiguiente();               // era el primero
                } else {
                    anterior.setSiguiente(aux.getSiguiente()); // el anterior se salta este nodo
                }
                if (aux == ultimo) {
                    ultimo = anterior;                         // era el último
                }
                tamanio--;
                return true;
            }
            anterior = aux;
            aux = aux.getSiguiente();
        }
        return false;
    }

    // Indica si el elemento está en la lista (búsqueda lineal)
    public boolean contiene(T dato) {
        Nodo<T> aux = cabeza;
        while (aux != null) {
            if (aux.getDato().equals(dato)) {
                return true;
            }
            aux = aux.getSiguiente();
        }
        return false;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Primer nodo: desde aquí se empieza a recorrer la lista
    public Nodo<T> getCabeza() {
        return cabeza;
    }

    // Copia los elementos a un arreglo (las páginas JSP recorren ese arreglo)
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamanio];
        Nodo<T> aux = cabeza;
        int i = 0;
        while (aux != null) {
            arreglo[i] = aux.getDato();
            aux = aux.getSiguiente();
            i++;
        }
        return arreglo;
    }
}
