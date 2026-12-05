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
        Vehiculo vehiculo = Taller.buscarVehiculoPorPlacas(request.getParameter("placas"));
        if (vehiculo == null) {
            response.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }
        request.setAttribute("vehiculo", vehiculo);
        request.setAttribute("dueno", Taller.buscarClientePorId(vehiculo.getIdCliente()));
        request.setAttribute("historial", vehiculo.getHistorial().aArreglo()); // PILA: del tope al fondo
        request.getRequestDispatcher("/WEB-INF/vistas/admin/vehiculo-detalle.jsp").forward(request, response);
    }
}
