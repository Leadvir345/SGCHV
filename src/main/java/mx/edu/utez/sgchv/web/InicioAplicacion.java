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
    public void contextInitialized(ServletContextEvent evento) {
        // Se leen los datos del archivo; si no existe (o no se puede leer) se cargan los datos de ejemplo
        boolean seCargo = Taller.cargar();
        if (!seCargo) {
            DatosDeEjemplo.cargar();
        }

        // Los catálogos (arreglos) quedan disponibles para todas las páginas: ${SISTEMAS}, ${TESTIGOS}, ...
        ServletContext aplicacion = evento.getServletContext();
        aplicacion.setAttribute("TRANSMISIONES", Catalogos.TRANSMISIONES);
        aplicacion.setAttribute("NIVELES_COMBUSTIBLE", Catalogos.NIVELES_COMBUSTIBLE);
        aplicacion.setAttribute("SISTEMAS", Catalogos.SISTEMAS);
        aplicacion.setAttribute("TESTIGOS", Catalogos.TESTIGOS);
        aplicacion.setAttribute("ZONAS_CARROCERIA", Catalogos.ZONAS_CARROCERIA);
        aplicacion.setAttribute("TIPOS_DANO", Catalogos.TIPOS_DANO);
        aplicacion.setAttribute("NEUMATICOS", Catalogos.NEUMATICOS);
        aplicacion.setAttribute("ESTADOS_NEUMATICO", Catalogos.ESTADOS_NEUMATICO);
    }
}
