package mx.edu.utez.sgchv.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sgchv.modelo.Usuario;

import java.io.IOException;

// Se ejecuta ANTES de cualquier página de /admin/* o /mecanico/*: revisa la sesión y el perfil
@WebFilter(urlPatterns = {"/admin/*", "/mecanico/*"})
public class FiltroSeguridad extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        resp.setHeader("Cache-Control", "no-store"); // el navegador no guarda copias de las páginas privadas

        // Sin sesión: se manda al login
        HttpSession sesion = req.getSession(false);
        Usuario usuario = null;
        if (sesion != null) {
            usuario = (Usuario) sesion.getAttribute("usuario");
        }
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Perfil equivocado (por ejemplo un mecánico en /admin): error 403
        String ruta = req.getServletPath();
        boolean permitido = (ruta.startsWith("/admin") && usuario.isAdministrador())
                || (ruta.startsWith("/mecanico") && usuario.isMecanico());
        if (!permitido) {
            resp.sendError(403, "Tu perfil (" + usuario.getPuesto() + ") no tiene permiso para entrar a esta sección.");
            return;
        }

        cadena.doFilter(req, resp); // todo bien: continúa hacia el servlet
    }
}
