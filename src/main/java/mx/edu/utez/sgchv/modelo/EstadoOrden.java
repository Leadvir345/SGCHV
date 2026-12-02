package mx.edu.utez.sgchv.modelo;

// Estados de una orden de trabajo
public enum EstadoOrden {

    PENDIENTE("En cola", "pendiente"),    // esperando en la cola
    EN_PROCESO("En proceso", "proceso"),  // un mecánico la está atendiendo
    TERMINADA("Terminada", "terminada");  // ya tiene el trabajo realizado

    private final String etiqueta; // texto que se muestra en pantalla
    private final String claseCss; // clase CSS para el color de la etiqueta

    EstadoOrden(String etiqueta, String claseCss) {
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseCss() {
        return claseCss;
    }
}
