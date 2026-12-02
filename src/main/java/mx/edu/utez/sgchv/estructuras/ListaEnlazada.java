package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;
import java.util.Iterator;

// TAD Lista enlazada simple: guarda los clientes, el garaje virtual de cada cliente y todas las órdenes
public class ListaEnlazada<T> implements Iterable<T>, Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private Nodo<T> cabeza; // primer nodo
    private Nodo<T> ultimo; // último nodo
    private int tamanio;    // cantidad de elementos

    // Agrega un elemento al final
    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            cabeza = nuevo;           // es el primer elemento
        } else {
            ultimo.siguiente = nuevo; // el último de antes apunta al nuevo
        }
        ultimo = nuevo;
        tamanio++;
    }

    // Regresa el elemento de una posición (0 = el primero)
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("La posición " + indice + " no existe en la lista.");
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    // Quita la primera aparición del elemento; regresa true si lo encontró
    public boolean eliminar(T dato) {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                if (anterior == null) {
                    cabeza = actual.siguiente;             // se borra el primero
                } else {
                    anterior.siguiente = actual.siguiente; // el anterior se salta al nodo borrado
                }
                if (actual == ultimo) {
                    ultimo = anterior;                     // se borró el último
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    // Indica si el elemento está en la lista (búsqueda lineal)
    public boolean contiene(T dato) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    // Cantidad de elementos
    public int tamanio() {
        return tamanio;
    }

    // Indica si la lista está vacía
    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Copia los elementos a un arreglo, del primero al último (las vistas JSP recorren ese arreglo)
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamanio];
        Nodo<T> actual = cabeza;
        for (int i = 0; i < tamanio; i++) {
            arreglo[i] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }

    // Permite recorrer la lista con for-each, desde la cabeza
    @Override
    public Iterator<T> iterator() {
        return new Iterador<>(cabeza);
    }
}
