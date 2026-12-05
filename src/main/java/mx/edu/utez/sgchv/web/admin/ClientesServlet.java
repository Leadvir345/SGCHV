package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Lista de clientes ordenada de la A a la Z (Merge Sort), con filtro por nombre, ID o celular
@WebServlet("/admin/clientes")
public class ClientesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filtro = request.getParameter("q");
        if (filtro == null) {
            filtro = ""; // sin filtro se muestran todos
        }
        request.setAttribute("q", filtro);
        request.setAttribute("clientes", Taller.listarClientes(filtro));
        request.getRequestDispatcher("/WEB-INF/vistas/admin/clientes.jsp").forward(request, response);
    }
}
