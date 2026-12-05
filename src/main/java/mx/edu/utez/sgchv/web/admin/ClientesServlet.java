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
        // Paso 1: Leer el filtro del buscador
        String filtro = request.getParameter("q");
        if (filtro == null) {
            filtro = ""; // sin filtro se muestran todos
        }

        // Paso 2: Enviar al JSP los clientes que coinciden.
        // Se recorre la LISTA ENLAZADA de clientes y el resultado se ordena con Merge Sort
        request.setAttribute("q", filtro);
        request.setAttribute("clientes", Taller.listarClientes(filtro));
        request.getRequestDispatcher("/WEB-INF/vistas/admin/clientes.jsp").forward(request, response);
    }
}
