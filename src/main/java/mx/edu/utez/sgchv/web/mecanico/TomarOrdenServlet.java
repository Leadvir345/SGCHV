package mx.edu.utez.sgchv.web.mecanico;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// El mecánico toma la siguiente orden de la cola (botón "Tomar siguiente orden")
@WebServlet("/mecanico/tomar")
public class TomarOrdenServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario mecanico = (Usuario) request.getSession().getAttribute("usuario");
        String inicio = request.getContextPath();

        // Un mecánico solo puede tener una orden a la vez
        OrdenTrabajo actual = Taller.ordenEnProcesoDe(mecanico.getUsuario());
        if (actual != null) {
            request.getSession().setAttribute("aviso", "Ya tienes la orden " + actual.getFolio()
                    + " en proceso. Termínala antes de tomar otra.");
            request.getSession().setAttribute("avisoTipo", "error");
            response.sendRedirect(inicio + "/mecanico/inicio");
            return;
        }
        if (Taller.colaPendientes.estaVacia()) {
            request.getSession().setAttribute("aviso", "No hay órdenes en espera por ahora.");
            request.getSession().setAttribute("avisoTipo", "error");
            response.sendRedirect(inicio + "/mecanico/inicio");
            return;
        }

        OrdenTrabajo orden = Taller.tomarSiguienteOrden(mecanico, Taller.fechaYHora()); // COLA: desencolar
        request.getSession().setAttribute("aviso", "Tomaste la orden " + orden.getFolio()
                + " (era la primera de la fila). Revisa la falla y el estado de llegada.");
        request.getSession().setAttribute("avisoTipo", "exito");
        response.sendRedirect(inicio + "/mecanico/orden?folio=" + orden.getFolio());
    }

    // Si alguien abre esta dirección en el navegador, solo regresa a su tablero
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/mecanico/inicio");
    }
}
