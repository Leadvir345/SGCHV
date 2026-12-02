package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.Texto;
import mx.edu.utez.sgchv.servicio.ValidacionException;
import mx.edu.utez.sgchv.web.ServletBase;

import java.io.IOException;
import java.time.LocalDateTime;

// Órdenes de trabajo: check-in (crea la orden), lista de órdenes y detalle de una orden
@WebServlet(urlPatterns = {"/admin/checkin", "/admin/ordenes", "/admin/ordenes/ver"})
public class OrdenServlet extends ServletBase {

    // Según la ruta, muestra la pantalla que corresponde
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/admin/checkin" -> formularioCheckIn(req, resp);
            case "/admin/ordenes/ver" -> verOrden(req, resp);
            default -> listaDeOrdenes(req, resp);
        }
    }

    // El único formulario de esta sección es el del check-in
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        registrarIngreso(req, resp);
    }

    // Cola de espera, órdenes en proceso y órdenes terminadas
    private void listaDeOrdenes(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("cola", taller().ordenesEnCola());
        req.setAttribute("enProceso", taller().ordenesEnProceso());
        req.setAttribute("terminadas", taller().ordenesTerminadas(null));
        mostrar(req, resp, "admin/ordenes");
    }

    // Detalle de una orden (hoja de ingreso que se puede imprimir)
    private void verOrden(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        OrdenTrabajo orden = taller().buscarOrdenPorFolio(parametro(req, "folio"));
        if (orden == null) {
            resp.sendError(404, "No existe una orden con ese folio.");
            return;
        }
        req.setAttribute("orden", orden);
        req.setAttribute("dueno", taller().buscarClientePorId(orden.getVehiculo().getIdCliente()));
        req.setAttribute("posicionEnCola", taller().posicionEnCola(orden));
        req.setAttribute("tamanioCola", taller().tamanioCola());
        mostrar(req, resp, "admin/orden-detalle");
    }

    // Formulario del check-in (no se permite si el auto ya está en el taller)
    private void formularioCheckIn(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Vehiculo vehiculo = taller().buscarVehiculoPorPlacas(parametro(req, "placas"));
        if (vehiculo == null) {
            resp.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }
        if (vehiculo.isEnTaller()) {
            aviso(req, "error", "El vehículo " + vehiculo.getPlacas() + " ya está en el taller con la orden "
                    + vehiculo.getUltimaOrden().getFolio() + ". Debe terminarse antes de registrar otro ingreso.");
            redirigir(req, resp, "/admin/vehiculos/ver?placas=" + vehiculo.getPlacas());
            return;
        }
        mostrarCheckIn(req, resp, vehiculo, HojaIngreso.enBlanco());
    }

    // Lee la hoja de inspección, crea la orden y la manda al final de la cola
    private void registrarIngreso(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // ARREGLOS paralelos a los catálogos: la posición i del resultado es la posición i del catálogo
        boolean[] sistemas = new boolean[Catalogos.SISTEMAS.length];
        for (int i = 0; i < sistemas.length; i++) {
            sistemas[i] = !"no".equals(req.getParameter("sistema_" + i)); // "si" o "no"
        }
        boolean[] testigos = new boolean[Catalogos.TESTIGOS.length];
        for (int i = 0; i < testigos.length; i++) {
            testigos[i] = req.getParameter("testigo_" + i) != null; // la casilla viene solo si está marcada
        }
        int[] danos = new int[Catalogos.ZONAS_CARROCERIA.length];
        for (int i = 0; i < danos.length; i++) {
            danos[i] = Texto.entero(req.getParameter("dano_" + i), 0);
        }
        int[] neumaticos = new int[Catalogos.NEUMATICOS.length];
        for (int i = 0; i < neumaticos.length; i++) {
            neumaticos[i] = Texto.entero(req.getParameter("neumatico_" + i), 0);
        }
        HojaIngreso hoja = new HojaIngreso(
                Texto.entero(parametro(req, "kilometraje"), -1),
                Texto.entero(parametro(req, "combustible"), -1),
                sistemas, testigos, danos, neumaticos,
                parametro(req, "observaciones"),
                LocalDateTime.now(),
                usuarioActual(req).getNombre());

        String placas = parametro(req, "placas");
        try {
            OrdenTrabajo orden = taller().registrarIngreso(placas, parametro(req, "fallaReportada"), hoja);
            aviso(req, "exito", "Ingreso registrado. Se creó la orden " + orden.getFolio()
                    + " y quedó en la posición " + taller().posicionEnCola(orden) + " de la cola de espera.");
            redirigir(req, resp, "/admin/ordenes/ver?folio=" + orden.getFolio());
        } catch (ValidacionException e) {
            Vehiculo vehiculo = taller().buscarVehiculoPorPlacas(placas);
            if (vehiculo == null) {
                resp.sendError(404, "No existe un vehículo con esas placas.");
                return;
            }
            req.setAttribute("errores", e.getErrores());
            mostrarCheckIn(req, resp, vehiculo, hoja); // se vuelve a mostrar con lo que ya se había marcado
        }
    }

    // Prepara los datos del formulario del check-in
    private void mostrarCheckIn(HttpServletRequest req, HttpServletResponse resp, Vehiculo vehiculo,
                                HojaIngreso hoja) throws ServletException, IOException {
        req.setAttribute("vehiculo", vehiculo);
        req.setAttribute("dueno", taller().buscarClientePorId(vehiculo.getIdCliente()));
        req.setAttribute("ultima", vehiculo.getUltimaOrden()); // PILA: el tope es la visita anterior
        req.setAttribute("hoja", hoja);
        mostrar(req, resp, "admin/checkin");
    }
}
