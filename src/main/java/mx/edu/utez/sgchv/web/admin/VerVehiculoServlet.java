package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Expediente del vehículo: datos técnicos, dueño e historial de servicios
@WebServlet("/admin/vehiculos/ver")
public class VerVehiculoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Buscar el vehículo por sus placas
        // (se recorre la LISTA de clientes y la LISTA de vehículos de cada uno)
        Vehiculo vehiculo = Taller.buscarVehiculoPorPlacas(request.getParameter("placas"));
        if (vehiculo == null) {
            response.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }

        // Paso 2: Enviar al JSP el vehículo, su dueño y su historial de servicios.
        // El historial es una PILA LIFO: se copia del tope (visita más reciente) al fondo (visita más antigua)
        request.setAttribute("vehiculo", vehiculo);
        request.setAttribute("dueno", Taller.buscarClientePorId(vehiculo.getIdCliente()));
        request.setAttribute("historial", vehiculo.getHistorial().aArreglo());
        request.getRequestDispatcher("/WEB-INF/vistas/admin/vehiculo-detalle.jsp").forward(request, response);
    }
}
