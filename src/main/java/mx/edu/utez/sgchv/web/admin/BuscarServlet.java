package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// Buscador de expedientes: prueba con folio, ID de cliente, placas y al final con el nombre
@WebServlet("/admin/buscar")
public class BuscarServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Paso 1: Leer lo que se escribió en el buscador
        String texto = request.getParameter("q");
        String inicio = request.getContextPath();

        // Paso 2: Si no escribió nada, se manda a la lista de clientes
        if (texto == null) {
            response.sendRedirect(inicio + "/admin/clientes");
            return;
        }
        texto = texto.trim(); // se quitan los espacios de los lados
        if (texto.isEmpty()) {
            response.sendRedirect(inicio + "/admin/clientes");
            return;
        }

        // Paso 3: ¿Es un folio de orden? (solo si empieza con "OT")
        // Se busca en la LISTA ENLAZADA de órdenes
        if (texto.toUpperCase().startsWith("OT")) {
            OrdenTrabajo orden = Taller.buscarOrdenPorFolio(texto);
            if (orden != null) {
                response.sendRedirect(inicio + "/admin/ordenes/ver?folio=" + orden.getFolio());
                return;
            }
        }

        // Paso 4: ¿Es un ID de cliente? (búsqueda binaria sobre la LISTA ENLAZADA de clientes)
        Cliente cliente = Taller.buscarClientePorId(texto);
        if (cliente != null) {
            response.sendRedirect(inicio + "/admin/clientes/ver?id=" + cliente.getId());
            return;
        }

        // Paso 5: ¿Son placas? (se recorre la LISTA de clientes y la LISTA de vehículos de cada uno)
        Vehiculo vehiculo = Taller.buscarVehiculoPorPlacas(texto);
        if (vehiculo != null) {
            response.sendRedirect(inicio + "/admin/vehiculos/ver?placas=" + vehiculo.getPlacas());
            return;
        }

        // Paso 6: Si no fue nada de lo anterior, se busca por nombre en la lista de clientes.
        // URLEncoder convierte espacios y acentos a un formato que se puede poner en la dirección web.
        response.sendRedirect(inicio + "/admin/clientes?q=" + URLEncoder.encode(texto, StandardCharsets.UTF_8));
    }
}
