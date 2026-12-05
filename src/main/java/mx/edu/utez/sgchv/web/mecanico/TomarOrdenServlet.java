package mx.edu.utez.sgchv.web.mecanico;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// El mecánico toma la siguiente orden de la cola (botón "Tomar siguiente orden")
@WebServlet("/mecanico/tomar")
public class TomarOrdenServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Paso 1: Saber qué mecánico inició sesión
        HttpSession sesion = request.getSession();
        Usuario mecanicoConSesion = (Usuario) sesion.getAttribute("usuario");
        String inicio = request.getContextPath();

        // Paso 2: Validar que no tenga ya una orden (un mecánico solo puede tener una a la vez)
        OrdenTrabajo ordenQueYaAtiende = Taller.ordenEnProcesoDe(mecanicoConSesion.getUsuario());
        if (ordenQueYaAtiende != null) {
            sesion.setAttribute("aviso", "Ya tienes la orden " + ordenQueYaAtiende.getFolio()
                    + " en proceso. Termínala antes de tomar otra.");
            sesion.setAttribute("avisoTipo", "error");
            response.sendRedirect(inicio + "/mecanico/inicio");
            return;
        }

        // Paso 3: Validar que haya órdenes esperando en la COLA FIFO
        if (Taller.colaPendientes.estaVacia()) {
            sesion.setAttribute("aviso", "No hay órdenes en espera por ahora.");
            sesion.setAttribute("avisoTipo", "error");
            response.sendRedirect(inicio + "/mecanico/inicio");
            return;
        }

        // Paso 4: Tomar la orden.
        // COLA FIFO: se desencola la orden del frente (la del auto que llegó primero) y pasa a "En proceso"
        OrdenTrabajo ordenAsignada = Taller.tomarSiguienteOrden(mecanicoConSesion, Taller.fechaYHora());

        // Paso 5: Mensaje de éxito y abrir la orden que tomó
        sesion.setAttribute("aviso", "Tomaste la orden " + ordenAsignada.getFolio()
                + " (era la primera de la fila). Revisa la falla y el estado de llegada.");
        sesion.setAttribute("avisoTipo", "exito");
        response.sendRedirect(inicio + "/mecanico/orden?folio=" + ordenAsignada.getFolio());
    }

    // Si alguien abre esta dirección en el navegador, solo regresa a su tablero
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/mecanico/inicio");
    }
}
