package mx.edu.utez.sgchv.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// Cierra la sesión y regresa al login
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Se borra la sesión (y con ella el usuario) y se regresa al login con el aviso de que salió
        request.getSession().invalidate();
        response.sendRedirect(request.getContextPath() + "/login?salio=1");
    }
}
