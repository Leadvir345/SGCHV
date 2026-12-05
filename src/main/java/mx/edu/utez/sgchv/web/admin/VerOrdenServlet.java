package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Detalle de una orden (hoja de ingreso que se puede imprimir)
@WebServlet("/admin/ordenes/ver")
public class VerOrdenServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Buscar la orden por su folio (se recorre la LISTA ENLAZADA de órdenes)
        OrdenTrabajo orden = Taller.buscarOrdenPorFolio(request.getParameter("folio"));
        if (orden == null) {
            response.sendError(404, "No existe una orden con ese folio.");
            return;
        }

        // Paso 2: Enviar al JSP la orden, el dueño del vehículo y el lugar de la orden en la COLA FIFO
        // (posicionEnCola: 1 = la siguiente en salir; -1 si ya no está en la cola)
        request.setAttribute("orden", orden);
        request.setAttribute("dueno", Taller.buscarClientePorId(orden.getVehiculo().getIdCliente()));
        request.setAttribute("posicionEnCola", Taller.posicionEnCola(orden));
        request.setAttribute("tamanioCola", Taller.colaPendientes.tamanio());
        request.getRequestDispatcher("/WEB-INF/vistas/admin/orden-detalle.jsp").forward(request, response);
    }
}
