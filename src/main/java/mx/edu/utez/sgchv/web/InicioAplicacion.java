package mx.edu.utez.sgchv.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.persistencia.ArchivoDatos;
import mx.edu.utez.sgchv.servicio.DatosDeEjemplo;
import mx.edu.utez.sgchv.servicio.DatosTaller;
import mx.edu.utez.sgchv.servicio.TallerService;

import java.io.File;

// Se ejecuta una sola vez al arrancar Tomcat: carga los datos del archivo (o los de ejemplo)
// y deja el servicio y los catálogos disponibles para los servlets y las vistas
@WebListener
public class InicioAplicacion implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();
        File archivo = new File(System.getProperty("user.home"), "sgchv-datos/sgchv.dat");

        // Si el archivo existe y se puede leer, se usan sus datos; si no, se cargan los datos de ejemplo
        DatosTaller datos = (DatosTaller) ArchivoDatos.cargar(archivo);
        TallerService taller;
        if (datos != null) {
            taller = new TallerService(datos, archivo);
            contexto.log("[SGCHV] Datos cargados desde " + archivo);
        } else {
            taller = new TallerService(new DatosTaller(), archivo);
            DatosDeEjemplo.cargar(taller);
            contexto.log("[SGCHV] Se cargaron los datos de ejemplo y se guardaron en " + archivo);
        }
        contexto.setAttribute("taller", taller);

        // Catálogos (arreglos) para las vistas: ${TRANSMISIONES}, ${ZONAS_CARROCERIA}, ...
        contexto.setAttribute("TRANSMISIONES", Catalogos.TRANSMISIONES);
        contexto.setAttribute("NIVELES_COMBUSTIBLE", Catalogos.NIVELES_COMBUSTIBLE);
        contexto.setAttribute("SISTEMAS", Catalogos.SISTEMAS);
        contexto.setAttribute("TESTIGOS", Catalogos.TESTIGOS);
        contexto.setAttribute("ZONAS_CARROCERIA", Catalogos.ZONAS_CARROCERIA);
        contexto.setAttribute("TIPOS_DANO", Catalogos.TIPOS_DANO);
        contexto.setAttribute("NEUMATICOS", Catalogos.NEUMATICOS);
        contexto.setAttribute("ESTADOS_NEUMATICO", Catalogos.ESTADOS_NEUMATICO);
    }
}
