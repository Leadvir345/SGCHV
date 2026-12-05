package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
        // Paso 1: Buscar al dueño por su ID (búsqueda binaria sobre la LISTA ENLAZADA de clientes)
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("cliente"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }

        // Paso 2: Mostrar el formulario
        mostrarFormulario(request, response, cliente);
    }

    // Guarda el vehículo
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Buscar al dueño y validar que exista
        Cliente cliente = Taller.buscarClientePorId(request.getParameter("cliente"));
        if (cliente == null) {
            response.sendError(404, "No existe ese cliente.");
            return;
        }

        // Paso 2: Leer los datos del formulario, uno por uno
        String marca = request.getParameter("marca").trim();
        String modelo = request.getParameter("modelo").trim();
        int anio = Integer.parseInt(request.getParameter("anio"));
        String transmision = request.getParameter("transmision");

        // El VIN se guarda sin espacios a los lados y en mayúsculas
        String vin = request.getParameter("vin").trim().toUpperCase();

        // Las placas se guardan en mayúsculas y sin espacios
        String placas = request.getParameter("placas").trim().toUpperCase().replace(" ", "");

        String color = request.getParameter("color").trim();
        String tipoMotor = request.getParameter("tipoMotor").trim();

        // Paso 3: Validar el formato del VIN y de las placas, y que no se repitan en todo el taller
        // (para revisar que no se repitan se recorre la LISTA de clientes y la LISTA de vehículos de cada uno)
        String error = null;
        if (!esVinValido(vin)) {
            error = "El número de serie (VIN) debe tener 17 letras o números.";
        } else if (!sonPlacasValidas(placas)) {
            error = "Las placas solo pueden tener letras, números y guiones.";
        } else if (Taller.buscarVehiculoPorPlacas(placas) != null) {
            error = "Ya existe un vehículo registrado con las placas " + placas + ".";
        } else if (Taller.buscarVehiculoPorVin(vin) != null) {
            error = "Ya existe un vehículo registrado con el VIN " + vin + ".";
        }

        // Si hay error, se regresa al formulario (lo que escribió se vuelve a mostrar con ${param.campo})
        if (error != null) {
            request.setAttribute("error", error);
            mostrarFormulario(request, response, cliente);
            return;
        }

        // Paso 4: Registrar el vehículo.
        // LISTA ENLAZADA: se agrega al final del garaje virtual (lista de vehículos) del cliente.
        // Su historial empieza como una PILA LIFO vacía.
        Vehiculo vehiculo = Taller.registrarVehiculo(cliente, marca, modelo, anio, transmision, vin, placas,
                color, tipoMotor);

        // Paso 5: Mensaje de éxito y redirigir al expediente del cliente
        HttpSession sesion = request.getSession();
        sesion.setAttribute("aviso", "Se agregó el " + vehiculo.getDescripcion() + " (" + vehiculo.getPlacas()
                + ") al garaje virtual de " + cliente.getNombreCompleto() + ".");
        sesion.setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/clientes/ver?id=" + cliente.getId());
    }

    // El VIN es válido si tiene exactamente 17 caracteres y todos son letras mayúsculas (A-Z) o números (0-9)
    private boolean esVinValido(String vin) {
        if (vin.length() != 17) {
            return false;
        }
        for (int i = 0; i < vin.length(); i++) {
            char c = vin.charAt(i);
            boolean esLetra = c >= 'A' && c <= 'Z';
            boolean esNumero = c >= '0' && c <= '9';
            if (!esLetra && !esNumero) {
                return false; // encontramos un carácter que no se permite
            }
        }
        return true;
    }

    // Las placas son válidas si tienen de 5 a 12 caracteres y todos son letras mayúsculas, números o guiones
    private boolean sonPlacasValidas(String placas) {
        if (placas.length() < 5 || placas.length() > 12) {
            return false; // muy cortas o muy largas
        }
        for (int i = 0; i < placas.length(); i++) {
            char c = placas.charAt(i);
            boolean esLetra = c >= 'A' && c <= 'Z';
            boolean esNumero = c >= '0' && c <= '9';
            boolean esGuion = c == '-';
            if (!esLetra && !esNumero && !esGuion) {
                return false; // encontramos un carácter que no se permite
            }
        }
        return true;
    }

    // Envía a vehiculo-form.jsp el dueño y el año máximo permitido (se aceptan autos del próximo año)
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Cliente cliente)
            throws ServletException, IOException {
        request.setAttribute("cliente", cliente);
        request.setAttribute("anioMaximo", Year.now().getValue() + 1);
        request.getRequestDispatcher("/WEB-INF/vistas/admin/vehiculo-form.jsp").forward(request, response);
    }
}
