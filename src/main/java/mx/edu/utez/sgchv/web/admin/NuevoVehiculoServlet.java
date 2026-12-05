package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;
import java.time.Year;

// Agregar un vehículo al garaje virtual de un cliente
@WebServlet("/admin/vehiculos/nuevo")
public class NuevoVehiculoServlet extends HttpServlet {

    // Muestra el formulario del vehículo
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("cliente"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }
        mostrarFormulario(request, response, cliente);
    }

    // Guarda el vehículo
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("cliente"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }
        String marca = request.getParameter("marca").trim();
        String modelo = request.getParameter("modelo").trim();
        int anio = Integer.parseInt(request.getParameter("anio"));
        String transmision = request.getParameter("transmision");
        String vin = request.getParameter("vin").trim().toUpperCase();
        String placas = request.getParameter("placas").trim().toUpperCase().replace(" ", "");
        String color = request.getParameter("color").trim();
        String tipoMotor = request.getParameter("tipoMotor").trim();

        // Revisiones: formato del VIN y de las placas, y que no se repitan en todo el taller
        String error = null;
        if (!vin.matches("[A-Z0-9]{17}")) { // exactamente 17 letras o números
            error = "El número de serie (VIN) debe tener 17 letras o números.";
        } else if (!placas.matches("[A-Z0-9-]{5,12}")) { // de 5 a 12 letras, números o guiones
            error = "Las placas solo pueden tener letras, números y guiones.";
        } else if (Taller.buscarVehiculoPorPlacas(placas) != null) {
            error = "Ya existe un vehículo registrado con las placas " + placas + ".";
        } else if (Taller.buscarVehiculoPorVin(vin) != null) {
            error = "Ya existe un vehículo registrado con el VIN " + vin + ".";
        }
        if (error != null) {
            request.setAttribute("error", error); // lo que escribió se vuelve a mostrar con ${param.campo}
            mostrarFormulario(request, response, cliente);
            return;
        }

        Vehiculo vehiculo = Taller.registrarVehiculo(cliente, marca, modelo, anio, transmision, vin, placas,
                color, tipoMotor);
        request.getSession().setAttribute("aviso", "Se agregó el " + vehiculo.getDescripcion() + " ("
                + vehiculo.getPlacas() + ") al garaje virtual de " + cliente.getNombreCompleto() + ".");
        request.getSession().setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/clientes/ver?id=" + cliente.getId());
    }

    // Muestra vehiculo-form.jsp
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Cliente cliente)
            throws ServletException, IOException {
        request.setAttribute("cliente", cliente);
        request.setAttribute("anioMaximo", Year.now().getValue() + 1); // se aceptan autos del próximo año
        request.getRequestDispatcher("/WEB-INF/vistas/admin/vehiculo-form.jsp").forward(request, response);
    }
}
