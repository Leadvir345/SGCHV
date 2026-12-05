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
        // Paso 1: Buscar al cliente por su ID (búsqueda binaria sobre la LISTA ENLAZADA de clientes)
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("id"));
        if (cliente == null) {
            response.sendError(404, "No existe un cliente con ese ID.");
            return;
        }

        // Paso 2: Enviar los datos al JSP.
        // Su garaje virtual es una LISTA ENLAZADA de vehículos; se copia a un arreglo para el JSP
        request.setAttribute("cliente", cliente);
        request.setAttribute("vehiculos", cliente.getVehiculos().aArreglo());
        request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-detalle.jsp").forward(request, response);
    }
}
