package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
        // Paso 1: Buscar al cliente por su ID (búsqueda binaria sobre la LISTA ENLAZADA de clientes)
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("id"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }

        // Paso 2: Enviar los datos actuales al formulario
        request.setAttribute("cliente", cliente);
        request.setAttribute("esEdicion", true);
        request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-form.jsp").forward(request, response);
    }

    // Guarda los cambios
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Buscar al cliente y validar que exista
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("id"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }

        // Paso 2: Leer los datos del formulario (quitando los espacios de los lados)
        String nombre = request.getParameter("nombreCompleto").trim();
        String direccion = request.getParameter("direccion").trim();
        String codigoPostal = request.getParameter("codigoPostal").trim();
        String celular = request.getParameter("telefonoCelular").trim();
        String emergencia = request.getParameter("telefonoEmergencia").trim();

        // Paso 3: Validar los datos. Si algo está mal, se regresa al formulario con lo que escribió
        // (se manda un cliente temporal que NO se guarda, solo para volver a llenar el formulario)
        String error = Taller.validarCliente(nombre, celular, emergencia);
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("cliente", new Cliente(cliente.getId(), nombre, direccion, codigoPostal, celular,
                    emergencia, ""));
            request.setAttribute("esEdicion", true);
            request.getRequestDispatcher("/WEB-INF/vistas/admin/cliente-form.jsp").forward(request, response);
            return;
        }

        // Paso 4: Actualizar el cliente. Es el mismo objeto que está en la LISTA ENLAZADA de clientes,
        // por eso no hay que volver a agregarlo: solo se cambian sus datos
        Taller.actualizarCliente(cliente, nombre, direccion, codigoPostal, celular, emergencia);

        // Paso 5: Mensaje de éxito y redirigir al expediente del cliente
        HttpSession sesion = request.getSession();
        sesion.setAttribute("aviso", "Se actualizaron los datos del cliente " + cliente.getId() + ".");
        sesion.setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/clientes/ver?id=" + cliente.getId());
    }
}
