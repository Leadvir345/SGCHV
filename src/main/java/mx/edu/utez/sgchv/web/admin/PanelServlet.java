package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.TallerService;
import mx.edu.utez.sgchv.web.ServletBase;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// Panel de recepción (/admin/inicio) y buscador de expedientes (/admin/buscar)
@WebServlet(urlPatterns = {"/admin/inicio", "/admin/buscar"})
public class PanelServlet extends ServletBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/admin/buscar")) {
            buscar(req, resp);
        } else {
            panel(req, resp);
        }
    }

    // Panel: indicadores, cola de espera, órdenes en proceso y últimos ingresos
    private void panel(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TallerService taller = taller();
        req.setAttribute("totalClientes", taller.contarClientes());
        req.setAttribute("totalVehiculos", taller.contarVehiculos());
        req.setAttribute("cola", taller.ordenesEnCola());
        req.setAttribute("enProceso", taller.ordenesEnProceso());
        req.setAttribute("totalTerminadas", taller.ordenesTerminadas(null).length);
        req.setAttribute("ultimasOrdenes", taller.ultimasOrdenes(5)); // PILA auxiliar
        mostrar(req, resp, "admin/inicio");
    }

    // Búsqueda rápida: prueba folio, ID de cliente, placas y por último el nombre (en ese orden)
    private void buscar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String texto = parametro(req, "q");
        if (texto.isEmpty()) {
            redirigir(req, resp, "/admin/clientes");
            return;
        }
        TallerService taller = taller();

        // 1) Folio de orden (solo si empieza con "OT", porque "7" se toma como ID de cliente)
        if (texto.toUpperCase().startsWith("OT")) {
            OrdenTrabajo orden = taller.buscarOrdenPorFolio(texto);
            if (orden != null) {
                redirigir(req, resp, "/admin/ordenes/ver?folio=" + orden.getFolio());
                return;
            }
        }
        // 2) ID de cliente (búsqueda binaria)
        Cliente cliente = taller.buscarClientePorId(texto);
        if (cliente != null) {
            redirigir(req, resp, "/admin/clientes/ver?id=" + cliente.getId());
            return;
        }
        // 3) Placas (búsqueda lineal en el garaje de cada cliente)
        Vehiculo vehiculo = taller.buscarVehiculoPorPlacas(texto);
        if (vehiculo != null) {
            redirigir(req, resp, "/admin/vehiculos/ver?placas=" + vehiculo.getPlacas());
            return;
        }
        // 4) Si no fue nada de lo anterior, se filtra la lista de clientes por nombre
        redirigir(req, resp, "/admin/clientes?q=" + URLEncoder.encode(texto, StandardCharsets.UTF_8));
    }
}
