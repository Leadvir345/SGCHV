package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Expediente del cliente: sus datos y su garaje virtual
@WebServlet("/admin/clientes/ver")
public class VerClienteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("id")); // búsqueda binaria
        if (cliente == null) {
            response.sendError(404, "No existe un cliente con ese ID.");
            return;
        }
        request.setAttribute("cliente", cliente);
        request.setAttribute("vehiculos", cliente.getVehiculos().aArreglo()); // LISTA del garaje virtual
        request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-detalle.jsp").forward(request, response);
    }
}
