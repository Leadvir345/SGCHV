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
        // Paso 1: Si ya hay un usuario guardado en la sesión, se va directo a su pantalla de inicio
        Usuario usuarioConSesionIniciada = (Usuario) request.getSession().getAttribute("usuario");
        if (usuarioConSesionIniciada != null) {
            irAInicio(usuarioConSesionIniciada, request, response);
            return;
        }

        // Paso 2: Si no, se muestra el formulario vacío (sin error)
        mostrarFormulario(request, response, null, "");
    }

    // Revisa el usuario y la contraseña; si son correctos guarda al usuario en la sesión
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Leer el usuario (sin espacios a los lados) y buscarlo en el ARREGLO de usuarios del taller
        String nombreDeUsuarioEscrito = request.getParameter("usuario").trim();
        String contrasenaEscrita = request.getParameter("contrasena");
        Usuario usuarioAutenticado = Taller.autenticar(nombreDeUsuarioEscrito, contrasenaEscrita);

        // Paso 2: Si no coincide, se vuelve a mostrar el formulario con el mensaje de error
        if (usuarioAutenticado == null) {
            mostrarFormulario(request, response, "Usuario o contraseña incorrectos.", nombreDeUsuarioEscrito);
            return;
        }

        // Paso 3: Si coincide, se guarda en la sesión y se manda a su pantalla de inicio
        request.getSession().setAttribute("usuario", usuarioAutenticado);
        irAInicio(usuarioAutenticado, request, response);
    }

    // El administrador va a su panel y el mecánico a su tablero
    private void irAInicio(Usuario usuarioConSesionIniciada, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String inicio = request.getContextPath(); // por ejemplo "/sgchv"
        if (usuarioConSesionIniciada.isAdministrador()) {
            response.sendRedirect(inicio + "/admin/inicio");
        } else {
            response.sendRedirect(inicio + "/mecanico/inicio");
        }
    }

    // Muestra login.jsp con un posible mensaje de error y la tabla de usuarios de prueba
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, String mensajeDeError,
                                   String usuarioEscrito) throws ServletException, IOException {
        request.setAttribute("error", mensajeDeError);
        request.setAttribute("usuarioEscrito", usuarioEscrito);
        request.setAttribute("usuariosDemo", Taller.usuarios); // ARREGLO con los usuarios de prueba
        request.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(request, response);
    }
}
