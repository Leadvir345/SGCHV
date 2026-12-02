package mx.edu.utez.sgchv.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.UsuariosDelSistema;

import java.io.IOException;

// Inicio y cierre de sesión: "/" y "/login" muestran el formulario, "/logout" cierra la sesión
@WebServlet(urlPatterns = {"", "/login", "/logout"})
public class LoginServlet extends ServletBase {

    // Muestra el formulario de inicio de sesión (o cierra la sesión si la ruta es /logout)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/logout")) {
            cerrarSesion(req, resp);
            return;
        }
        Usuario usuario = usuarioActual(req);
        if (usuario != null) {
            redirigir(req, resp, paginaDeInicio(usuario)); // ya había iniciado sesión
            return;
        }
        mostrarLogin(req, resp, null, "");
    }

    // Revisa usuario y contraseña y guarda al usuario en la sesión
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nombreUsuario = parametro(req, "usuario");
        Usuario usuario = taller().autenticar(nombreUsuario, req.getParameter("contrasena"));
        if (usuario == null) {
            mostrarLogin(req, resp, "Usuario o contraseña incorrectos.", nombreUsuario);
            return;
        }
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate(); // se descarta la sesión anterior y se crea una nueva
        }
        req.getSession(true).setAttribute("usuario", usuario);
        redirigir(req, resp, paginaDeInicio(usuario));
    }

    // Destruye la sesión y regresa al login con el mensaje "Cerraste sesión correctamente"
    private void cerrarSesion(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        redirigir(req, resp, "/login?salio=1");
    }

    // Pantalla de inicio según el perfil
    private String paginaDeInicio(Usuario usuario) {
        if (usuario.isAdministrador()) {
            return "/admin/inicio";
        }
        return "/mecanico/inicio";
    }

    // Muestra el formulario con un posible error y la tabla de usuarios de prueba
    private void mostrarLogin(HttpServletRequest req, HttpServletResponse resp, String error, String usuarioEscrito)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("usuarioEscrito", usuarioEscrito);
        req.setAttribute("usuariosDemo", UsuariosDelSistema.LISTA);
        mostrar(req, resp, "login");
    }
}
