package mx.edu.utez.sgchv.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Usuario;

import java.io.IOException;

// Se ejecuta ANTES de cualquier página de /admin o /mecanico: revisa que haya sesión y que el perfil sea el correcto
@WebFilter(urlPatterns = {"/admin/*", "/mecanico/*"})
public class FiltroSeguridad extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        Usuario usuario = (Usuario) request.getSession().getAttribute("usuario");

        // No ha iniciado sesión: se manda al login
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Un mecánico no puede entrar a /admin y un administrador no puede entrar a /mecanico
        String ruta = request.getServletPath();
        boolean sinPermiso = (ruta.startsWith("/admin") && !usuario.isAdministrador())
                || (ruta.startsWith("/mecanico") && !usuario.isMecanico());
        if (sinPermiso) {
            response.sendError(403, "Tu perfil (" + usuario.getPuesto() + ") no tiene permiso para entrar a esta sección.");
            return;
        }

        response.setHeader("Cache-Control", "no-store"); // el navegador no guarda copias de estas páginas
        chain.doFilter(request, response);               // todo bien: continúa al servlet
    }
}
