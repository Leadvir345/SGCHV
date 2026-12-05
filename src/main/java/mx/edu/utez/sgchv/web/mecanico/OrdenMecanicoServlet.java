package mx.edu.utez.sgchv.web.mecanico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Orden vista por el mecánico (solo consulta) y formulario para terminarla
@WebServlet("/mecanico/orden")
public class OrdenMecanicoServlet extends HttpServlet {

    // Muestra la orden
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        OrdenTrabajo orden = Taller.buscarOrdenPorFolio(request.getParameter("folio"));
        if (orden == null) {
            response.sendError(404, "No existe una orden con ese folio.");
            return;
        }
        mostrarOrden(request, response, orden);
    }

    // Termina la orden con el trabajo realizado (botón "Marcar como terminada")
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        OrdenTrabajo orden = Taller.buscarOrdenPorFolio(request.getParameter("folio"));
        if (orden == null) {
            response.sendError(404, "No existe una orden con ese folio.");
            return;
        }
        Usuario mecanico = (Usuario) request.getSession().getAttribute("usuario");
        String trabajo = request.getParameter("trabajoRealizado").trim();

        // Solo el mecánico que la tomó puede terminarla, y debe escribir lo que hizo
        String error = null;
        if (!orden.isEnProceso() || !mecanico.getUsuario().equals(orden.getUsuarioMecanico())) {
            error = "Solo el mecánico que tomó la orden " + orden.getFolio() + " puede terminarla.";
        } else if (trabajo.length() < 10) {
            error = "Describe el trabajo realizado (mínimo 10 caracteres).";
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("trabajoEscrito", trabajo);
            mostrarOrden(request, response, orden);
            return;
        }

        Taller.terminarOrden(orden, trabajo, Taller.fechaYHora());
        request.getSession().setAttribute("aviso", "Orden " + orden.getFolio()
                + " terminada. El trabajo quedó guardado en el historial del vehículo "
                + orden.getVehiculo().getPlacas() + ".");
        request.getSession().setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/mecanico/inicio");
    }

    // Muestra mecanico/orden.jsp con las visitas anteriores del vehículo
    private void mostrarOrden(HttpServletRequest request, HttpServletResponse response, OrdenTrabajo orden)
            throws ServletException, IOException {
        Usuario mecanico = (Usuario) request.getSession().getAttribute("usuario");
        boolean esSuya = orden.isEnProceso() && mecanico.getUsuario().equals(orden.getUsuarioMecanico());
        request.setAttribute("orden", orden);
        request.setAttribute("historial", Taller.historialAnterior(orden)); // PILA: lo que está debajo de esta orden
        request.setAttribute("esSuya", esSuya); // solo si es suya se muestra el formulario para terminarla
        request.getRequestDispatcher("/WEB-INF/vistas/mecanico/orden.jsp").forward(request, response);
    }
}
