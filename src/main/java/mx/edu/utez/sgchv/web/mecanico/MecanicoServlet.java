package mx.edu.utez.sgchv.web.mecanico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.ValidacionException;
import mx.edu.utez.sgchv.web.ServletBase;

import java.io.IOException;
import java.time.LocalDateTime;

// Mecánico: su tablero, tomar la siguiente orden de la cola y terminar su orden
@WebServlet(urlPatterns = {"/mecanico/inicio", "/mecanico/orden", "/mecanico/tomar"})
public class MecanicoServlet extends ServletBase {

    // Según la ruta, muestra la pantalla que corresponde
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/mecanico/orden" -> verOrden(req, resp);
            case "/mecanico/tomar" -> redirigir(req, resp, "/mecanico/inicio"); // tomar solo se permite con el botón
            default -> tablero(req, resp);
        }
    }

    // Botones del mecánico: "Tomar siguiente orden" y "Marcar como terminada"
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/mecanico/tomar" -> tomarSiguiente(req, resp);
            case "/mecanico/orden" -> terminarOrden(req, resp);
            default -> redirigir(req, resp, "/mecanico/inicio");
        }
    }

    // Tablero: su orden en proceso, la siguiente de la fila, la cola completa y sus órdenes terminadas
    private void tablero(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario mecanico = usuarioActual(req);
        req.setAttribute("ordenActual", taller().ordenEnProcesoDe(mecanico.getUsuario()));
        req.setAttribute("siguiente", taller().siguienteEnCola()); // COLA: verFrente
        req.setAttribute("cola", taller().ordenesEnCola());
        req.setAttribute("terminadas", taller().ordenesTerminadas(mecanico.getUsuario()));
        mostrar(req, resp, "mecanico/inicio");
    }

    // Orden en modo consulta (solo lectura)
    private void verOrden(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        OrdenTrabajo orden = taller().buscarOrdenPorFolio(parametro(req, "folio"));
        if (orden == null) {
            resp.sendError(404, "No existe una orden con ese folio.");
            return;
        }
        mostrarOrden(req, resp, orden);
    }

    // Saca la orden del frente de la cola y se la asigna al mecánico
    private void tomarSiguiente(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            OrdenTrabajo orden = taller().tomarSiguienteOrden(usuarioActual(req), LocalDateTime.now());
            aviso(req, "exito", "Tomaste la orden " + orden.getFolio()
                    + " (era la primera de la fila). Revisa la falla y el estado de llegada.");
            redirigir(req, resp, "/mecanico/orden?folio=" + orden.getFolio());
        } catch (ValidacionException e) {
            aviso(req, "error", e.getMessage());
            redirigir(req, resp, "/mecanico/inicio");
        }
    }

    // Termina la orden con el trabajo realizado; si hay errores regresa a la orden con lo que escribió
    private void terminarOrden(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String folio = parametro(req, "folio");
        String trabajo = parametro(req, "trabajoRealizado");
        try {
            OrdenTrabajo orden = taller().terminarOrden(folio, usuarioActual(req), trabajo, LocalDateTime.now());
            aviso(req, "exito", "Orden " + orden.getFolio() + " terminada. El trabajo quedó guardado en el historial "
                    + "del vehículo " + orden.getVehiculo().getPlacas() + ".");
            redirigir(req, resp, "/mecanico/inicio");
        } catch (ValidacionException e) {
            OrdenTrabajo orden = taller().buscarOrdenPorFolio(folio);
            if (orden == null) {
                aviso(req, "error", e.getMessage());
                redirigir(req, resp, "/mecanico/inicio");
                return;
            }
            req.setAttribute("errores", e.getErrores());
            req.setAttribute("trabajoEscrito", trabajo);
            mostrarOrden(req, resp, orden);
        }
    }

    // Prepara la vista de la orden: datos, visitas anteriores y si el mecánico la puede terminar
    private void mostrarOrden(HttpServletRequest req, HttpServletResponse resp, OrdenTrabajo orden)
            throws ServletException, IOException {
        Usuario mecanico = usuarioActual(req);
        req.setAttribute("orden", orden);
        req.setAttribute("historial", taller().historialAnterior(orden)); // PILA: lo que está debajo de esta orden
        req.setAttribute("esSuya", orden.isEnProceso() && mecanico.getUsuario().equals(orden.getUsuarioMecanico()));
        mostrar(req, resp, "mecanico/orden");
    }
}
