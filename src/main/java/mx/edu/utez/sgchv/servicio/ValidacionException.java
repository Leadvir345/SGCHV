package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.estructuras.ListaEnlazada;

// Error de captura (dato inválido): guarda los mensajes que el servlet muestra en el formulario
public class ValidacionException extends RuntimeException {

    private final ListaEnlazada<String> errores; // mensajes de error

    // Un solo error
    public ValidacionException(String error) {
        super(error);
        errores = new ListaEnlazada<>();
        errores.agregar(error);
    }

    // Varios errores juntos (el primero queda como mensaje principal)
    public ValidacionException(ListaEnlazada<String> errores) {
        super(errores.obtener(0));
        this.errores = errores;
    }

    // Mensajes como arreglo para recorrerlos en la vista
    public Object[] getErrores() {
        return errores.aArreglo();
    }
}
