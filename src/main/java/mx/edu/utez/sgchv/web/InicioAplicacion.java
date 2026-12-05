package mx.edu.utez.sgchv.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.servicio.DatosDeEjemplo;
import mx.edu.utez.sgchv.servicio.Taller;

// Se ejecuta una sola vez, cuando arranca Tomcat
@WebListener
public class InicioAplicacion implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent eventoDeArranque) {
        // Se leen los datos del archivo; si no existe (o no se puede leer) se cargan los datos de ejemplo
        boolean seCargaronDatosGuardados = Taller.cargar();
        if (!seCargaronDatosGuardados) {
            DatosDeEjemplo.cargar();
        }

        // Los catálogos (arreglos) quedan disponibles para todas las páginas: ${SISTEMAS}, ${TESTIGOS}, ...
        ServletContext contextoDeLaApp = eventoDeArranque.getServletContext();
        contextoDeLaApp.setAttribute("TRANSMISIONES", Catalogos.TRANSMISIONES);
        contextoDeLaApp.setAttribute("NIVELES_COMBUSTIBLE", Catalogos.NIVELES_COMBUSTIBLE);
        contextoDeLaApp.setAttribute("SISTEMAS", Catalogos.SISTEMAS);
        contextoDeLaApp.setAttribute("TESTIGOS", Catalogos.TESTIGOS);
        contextoDeLaApp.setAttribute("ZONAS_CARROCERIA", Catalogos.ZONAS_CARROCERIA);
        contextoDeLaApp.setAttribute("TIPOS_DANO", Catalogos.TIPOS_DANO);
        contextoDeLaApp.setAttribute("NEUMATICOS", Catalogos.NEUMATICOS);
        contextoDeLaApp.setAttribute("ESTADOS_NEUMATICO", Catalogos.ESTADOS_NEUMATICO);
    }
}
