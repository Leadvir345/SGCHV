package mx.edu.utez.sgchv.web.mecanico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
        // Paso 1: Buscar la orden por su folio (se recorre la LISTA ENLAZADA de órdenes)
        OrdenTrabajo ordenConsultada = Taller.buscarOrdenPorFolio(request.getParameter("folio"));
        if (ordenConsultada == null) {
            response.sendError(404, "No existe una orden con ese folio.");
            return;
        }

        // Paso 2: Mostrar la orden con su historial
        mostrarOrden(request, response, ordenConsultada);
    }

    // Termina la orden con el trabajo realizado (botón "Marcar como terminada")
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Buscar la orden y validar que exista
        OrdenTrabajo ordenATerminar = Taller.buscarOrdenPorFolio(request.getParameter("folio"));
        if (ordenATerminar == null) {
            response.sendError(404, "No existe una orden con ese folio.");
            return;
        }

        // Paso 2: Leer quién es el mecánico y qué trabajo escribió
        HttpSession sesion = request.getSession();
        Usuario mecanicoConSesion = (Usuario) sesion.getAttribute("usuario");
        String descripcionDelTrabajoRealizado = request.getParameter("trabajoRealizado").trim();

        // Paso 3: Validar. Solo el mecánico que la tomó puede terminarla, y debe escribir lo que hizo
        String mensajeDeError = null;
        if (!laOrdenPerteneceAlMecanico(ordenATerminar, mecanicoConSesion)) {
            mensajeDeError = "Solo el mecánico que tomó la orden " + ordenATerminar.getFolio() + " puede terminarla.";
        } else if (descripcionDelTrabajoRealizado.length() < 10) {
            mensajeDeError = "Describe el trabajo realizado (mínimo 10 caracteres).";
        }

        if (mensajeDeError != null) {
            request.setAttribute("error", mensajeDeError);
            request.setAttribute("trabajoEscrito", descripcionDelTrabajoRealizado);
            mostrarOrden(request, response, ordenATerminar);
            return;
        }

        // Paso 4: Terminar la orden.
        // PILA LIFO: la orden ya estaba en la pila del vehículo desde el check-in,
        // así que al terminarla queda guardada en su historial (no hay que apilarla otra vez).
        Taller.terminarOrden(ordenATerminar, descripcionDelTrabajoRealizado, Taller.fechaYHora());

        // Paso 5: Mensaje de éxito y regresar al tablero
        sesion.setAttribute("aviso", "Orden " + ordenATerminar.getFolio()
                + " terminada. El trabajo quedó guardado en el historial del vehículo "
                + ordenATerminar.getVehiculo().getPlacas() + ".");
        sesion.setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/mecanico/inicio");
    }

    // Una orden es "del mecánico" si está en proceso y fue él quien la tomó
    private boolean laOrdenPerteneceAlMecanico(OrdenTrabajo orden, Usuario mecanico) {
        boolean estaEnProceso = orden.isEnProceso();
        boolean laTomoEsteMecanico = mecanico.getUsuario().equals(orden.getUsuarioMecanico());
        return estaEnProceso && laTomoEsteMecanico;
    }

    // Muestra mecanico/orden.jsp con las visitas anteriores del vehículo
    private void mostrarOrden(HttpServletRequest request, HttpServletResponse response, OrdenTrabajo ordenAMostrar)
            throws ServletException, IOException {
        Usuario mecanicoConSesion = (Usuario) request.getSession().getAttribute("usuario");

        // - historial: PILA LIFO: las visitas anteriores son las que están DEBAJO de esta orden
        // - esSuya:    solo si la orden es suya se muestra el formulario para terminarla
        request.setAttribute("orden", ordenAMostrar);
        request.setAttribute("historial", Taller.historialAnterior(ordenAMostrar));
        request.setAttribute("esSuya", laOrdenPerteneceAlMecanico(ordenAMostrar, mecanicoConSesion));
        request.getRequestDispatcher("/WEB-INF/vistas/mecanico/orden.jsp").forward(request, response);
    }
}
