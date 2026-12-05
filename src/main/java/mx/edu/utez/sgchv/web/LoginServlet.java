package mx.edu.utez.sgchv.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Inicio de sesión (atiende "/" y "/login")
@WebServlet(urlPatterns = {"", "/login"})
public class LoginServlet extends HttpServlet {

    // Muestra el formulario (si ya inició sesión, lo manda a su pantalla)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = (Usuario) request.getSession().getAttribute("usuario");
        if (usuario != null) {
            irAInicio(usuario, request, response);
            return;
        }
        mostrarFormulario(request, response, null, "");
    }

    // Revisa el usuario y la contraseña; si son correctos guarda al usuario en la sesión
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombreUsuario = request.getParameter("usuario").trim();
        String contrasena = request.getParameter("contrasena");

        Usuario usuario = Taller.autenticar(nombreUsuario, contrasena);
        if (usuario == null) {
            mostrarFormulario(request, response, "Usuario o contraseña incorrectos.", nombreUsuario);
            return;
        }
        request.getSession().setAttribute("usuario", usuario);
        irAInicio(usuario, request, response);
    }

    // El administrador va a su panel y el mecánico a su tablero
    private void irAInicio(Usuario usuario, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (usuario.isAdministrador()) {
            response.sendRedirect(request.getContextPath() + "/admin/inicio");
        } else {
            response.sendRedirect(request.getContextPath() + "/mecanico/inicio");
        }
    }

    // Muestra login.jsp con un posible mensaje de error y la tabla de usuarios de prueba
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, String error,
                                   String usuarioEscrito) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("usuarioEscrito", usuarioEscrito);
        request.setAttribute("usuariosDemo", Taller.usuarios);
        request.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(request, response);
    }
}
