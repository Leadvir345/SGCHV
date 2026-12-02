package mx.edu.utez.sgchv.estructuras;

import java.io.Serializable;
import java.util.Iterator;

// TAD Pila (LIFO: el último en entrar es el primero en salir): historial de cada vehículo, el tope es la visita más reciente
public class Pila<T> implements Iterable<T>, Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para el archivo de datos)

    private Nodo<T> tope; // nodo de arriba
    private int tamanio;  // cantidad de elementos

    // Pone un elemento encima de todos (push)
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = tope; // el nuevo apunta al que estaba arriba
        tope = nuevo;
        tamanio++;
    }

    // Quita y regresa el elemento de arriba (pop)
    public T desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("No se puede desapilar: la pila está vacía.");
        }
        T dato = tope.dato;
        tope = tope.siguiente; // el de abajo pasa a ser el tope
        tamanio--;
        return dato;
    }

    // Regresa el elemento de arriba sin quitarlo (null si está vacía)
    public T verTope() {
        if (estaVacia()) {
            return null;
        }
        return tope.dato;
    }

    // Cantidad de elementos
    public int tamanio() {
        return tamanio;
    }

    // Indica si la pila está vacía
    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Copia los elementos a un arreglo, del tope al fondo (de lo más reciente a lo más antiguo)
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamanio];
        Nodo<T> actual = tope;
        for (int i = 0; i < tamanio; i++) {
            arreglo[i] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }

    // Permite recorrer la pila con for-each, del tope al fondo, sin sacar nada
    @Override
    public Iterator<T> iterator() {
        return new Iterador<>(tope);
    }
}
