package mx.edu.utez.sgchv.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.TallerService;

import java.io.IOException;

// Clase padre de todos los servlets: tiene los métodos de ayuda que todos usan (herencia)
public abstract class ServletBase extends HttpServlet {

    // Servicio con los datos del taller (lo crea InicioAplicacion al arrancar)
    protected TallerService taller() {
        return (TallerService) getServletContext().getAttribute("taller");
    }

    // Usuario que inició sesión (null si no hay sesión)
    protected Usuario usuarioActual(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        if (sesion == null) {
            return null;
        }
        return (Usuario) sesion.getAttribute("usuario");
    }

    // Lee un campo del formulario sin espacios de más (nunca regresa null)
    protected String parametro(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        if (valor == null) {
            return "";
        }
        return valor.trim();
    }

    // Muestra una vista JSP, por ejemplo mostrar(req, resp, "admin/inicio")
    protected void mostrar(HttpServletRequest req, HttpServletResponse resp, String vista)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(req, resp);
    }

    // Manda al navegador a otra ruta de la aplicación
    protected void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    // Guarda un mensaje que se muestra una sola vez en la siguiente pantalla ("exito" = verde, "error" = rojo)
    protected void aviso(HttpServletRequest req, String tipo, String mensaje) {
        req.getSession().setAttribute("aviso", mensaje);
        req.getSession().setAttribute("avisoTipo", tipo);
    }
}
