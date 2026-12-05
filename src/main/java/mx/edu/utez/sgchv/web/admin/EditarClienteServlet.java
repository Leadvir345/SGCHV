package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Editar los datos de contacto de un cliente (el ID no cambia)
@WebServlet("/admin/clientes/editar")
public class EditarClienteServlet extends HttpServlet {

    // Muestra el formulario con los datos actuales del cliente
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("id"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }
        request.setAttribute("cliente", cliente);
        request.setAttribute("esEdicion", true);
        request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-form.jsp").forward(request, response);
    }

    // Guarda los cambios
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("id"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }
        String nombre = request.getParameter("nombreCompleto").trim();
        String direccion = request.getParameter("direccion").trim();
        String codigoPostal = request.getParameter("codigoPostal").trim();
        String celular = request.getParameter("telefonoCelular").trim();
        String emergencia = request.getParameter("telefonoEmergencia").trim();

        // Si algo está mal se regresa al formulario con lo que escribió y el mensaje de error
        String error = Taller.validarCliente(nombre, celular, emergencia);
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("cliente", new Cliente(cliente.getId(), nombre, direccion, codigoPostal, celular,
                    emergencia, ""));
            request.setAttribute("esEdicion", true);
            request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-form.jsp").forward(request, response);
            return;
        }

        Taller.actualizarCliente(cliente, nombre, direccion, codigoPostal, celular, emergencia);
        request.getSession().setAttribute("aviso", "Se actualizaron los datos del cliente " + cliente.getId() + ".");
        request.getSession().setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/clientes/ver?id=" + cliente.getId());
    }
}
