package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.ValidacionException;
import mx.edu.utez.sgchv.web.ServletBase;

import java.io.IOException;
import java.time.Year;

// Vehículos: alta en el garaje virtual de un cliente y expediente con su historial (pila)
@WebServlet(urlPatterns = {"/admin/vehiculos/nuevo", "/admin/vehiculos/ver"})
public class VehiculoServlet extends ServletBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/admin/vehiculos/ver")) {
            verExpediente(req, resp);
            return;
        }
        Cliente cliente = taller().buscarClientePorId(parametro(req, "cliente"));
        if (cliente == null) {
            resp.sendError(404, "No existe ese cliente.");
            return;
        }
        mostrarFormulario(req, resp, cliente);
    }

    // Guarda el vehículo nuevo; si hay errores regresa al formulario (lo escrito se muestra con ${param.campo})
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idCliente = parametro(req, "cliente");
        try {
            Vehiculo vehiculo = taller().registrarVehiculo(idCliente,
                    parametro(req, "marca"), parametro(req, "modelo"), parametro(req, "anio"),
                    parametro(req, "transmision"), parametro(req, "vin"), parametro(req, "placas"),
                    parametro(req, "color"), parametro(req, "tipoMotor"));
            Cliente dueno = taller().buscarClientePorId(vehiculo.getIdCliente());
            aviso(req, "exito", "Se agregó el " + vehiculo.getDescripcion() + " (" + vehiculo.getPlacas()
                    + ") al garaje virtual de " + dueno.getNombreCompleto() + ".");
            redirigir(req, resp, "/admin/clientes/ver?id=" + dueno.getId());
        } catch (ValidacionException e) {
            Cliente cliente = taller().buscarClientePorId(idCliente);
            if (cliente == null) {
                resp.sendError(404, "No existe ese cliente.");
                return;
            }
            req.setAttribute("errores", e.getErrores());
            mostrarFormulario(req, resp, cliente);
        }
    }

    // Expediente del vehículo: datos técnicos, dueño e historial de servicios
    private void verExpediente(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Vehiculo vehiculo = taller().buscarVehiculoPorPlacas(parametro(req, "placas"));
        if (vehiculo == null) {
            resp.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }
        req.setAttribute("vehiculo", vehiculo);
        req.setAttribute("dueno", taller().buscarClientePorId(vehiculo.getIdCliente()));
        req.setAttribute("historial", vehiculo.getHistorial().aArreglo()); // PILA: del tope (más reciente) al fondo
        mostrar(req, resp, "admin/vehiculo-detalle");
    }

    // Formulario para registrar un vehículo
    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Cliente cliente)
            throws ServletException, IOException {
        req.setAttribute("cliente", cliente);
        req.setAttribute("anioMaximo", Year.now().getValue() + 1);
        mostrar(req, resp, "admin/vehiculo-form");
    }
}
