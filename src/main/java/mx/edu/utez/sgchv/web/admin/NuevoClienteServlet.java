package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Registrar un cliente nuevo
@WebServlet("/admin/clientes/nuevo")
public class NuevoClienteServlet extends HttpServlet {

    // Muestra el formulario vacío
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("esEdicion", false);
        request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-form.jsp").forward(request, response);
    }

    // Guarda el cliente nuevo
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombre = request.getParameter("nombreCompleto").trim();
        String direccion = request.getParameter("direccion").trim();
        String codigoPostal = request.getParameter("codigoPostal").trim();
        String celular = request.getParameter("telefonoCelular").trim();
        String emergencia = request.getParameter("telefonoEmergencia").trim();

        // Si algo está mal se regresa al formulario con lo que escribió y el mensaje de error
        String error = Taller.validarCliente(nombre, celular, emergencia);
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("cliente", new Cliente("", nombre, direccion, codigoPostal, celular, emergencia, ""));
            request.setAttribute("esEdicion", false);
            request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-form.jsp").forward(request, response);
            return;
        }

        Cliente cliente = Taller.registrarCliente(nombre, direccion, codigoPostal, celular, emergencia,
                Taller.fechaDeHoy());

        // Mensaje verde que se muestra una vez en la siguiente pantalla
        request.getSession().setAttribute("aviso", "Cliente registrado con el ID " + cliente.getId()
                + ". Ahora agrega sus vehículos a su garaje virtual.");
        request.getSession().setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/clientes/ver?id=" + cliente.getId());
    }
}
