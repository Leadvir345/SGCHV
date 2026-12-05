package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Hoja de ingreso (check-in): muestra el formulario y crea la orden de trabajo
@WebServlet("/admin/checkin")
public class CheckInServlet extends HttpServlet {

    // Muestra el formulario de inspección
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Vehiculo vehiculo = Taller.buscarVehiculoPorPlacas(request.getParameter("placas"));
        if (vehiculo == null) {
            response.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }
        // PILA: si la visita del tope no ha terminado, el auto sigue en el taller
        if (vehiculo.isEnTaller()) {
            request.getSession().setAttribute("aviso", "El vehículo " + vehiculo.getPlacas()
                    + " ya está en el taller con la orden " + vehiculo.getUltimaOrden().getFolio()
                    + ". Debe terminarse antes de registrar otro ingreso.");
            request.getSession().setAttribute("avisoTipo", "error");
            response.sendRedirect(request.getContextPath() + "/admin/vehiculos/ver?placas=" + vehiculo.getPlacas());
            return;
        }
        mostrarFormulario(request, response, vehiculo, HojaIngreso.enBlanco());
    }

    // Registra el ingreso
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Vehiculo vehiculo = Taller.buscarVehiculoPorPlacas(request.getParameter("placas"));
        if (vehiculo == null) {
            response.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }

        // Se pasan las respuestas del formulario a ARREGLOS PARALELOS a los catálogos
        boolean[] sistemas = new boolean[Catalogos.SISTEMAS.length];
        for (int i = 0; i < sistemas.length; i++) {
            sistemas[i] = request.getParameter("sistema_" + i).equals("si"); // "si" = funciona
        }
        boolean[] testigos = new boolean[Catalogos.TESTIGOS.length];
        for (int i = 0; i < testigos.length; i++) {
            testigos[i] = request.getParameter("testigo_" + i) != null; // la casilla solo llega si está marcada
        }
        int[] danos = new int[Catalogos.ZONAS_CARROCERIA.length];
        for (int i = 0; i < danos.length; i++) {
            danos[i] = Integer.parseInt(request.getParameter("dano_" + i));
        }
        int[] neumaticos = new int[Catalogos.NEUMATICOS.length];
        for (int i = 0; i < neumaticos.length; i++) {
            neumaticos[i] = Integer.parseInt(request.getParameter("neumatico_" + i));
        }
        int kilometraje = Integer.parseInt(request.getParameter("kilometraje"));
        int combustible = Integer.parseInt(request.getParameter("combustible"));
        String observaciones = request.getParameter("observaciones").trim();
        String falla = request.getParameter("fallaReportada").trim();
        Usuario recepcionista = (Usuario) request.getSession().getAttribute("usuario");

        HojaIngreso hoja = new HojaIngreso(kilometraje, combustible, sistemas, testigos, danos, neumaticos,
                observaciones, Taller.fechaYHora(), recepcionista.getNombre());

        // Revisiones antes de crear la orden
        String error = null;
        if (vehiculo.isEnTaller()) {
            error = "Este vehículo ya está en el taller con la orden " + vehiculo.getUltimaOrden().getFolio() + ".";
        } else if (falla.length() < 5) {
            error = "Describe la falla o el servicio que solicita el cliente (mínimo 5 caracteres).";
        }
        if (error != null) {
            request.setAttribute("error", error);
            mostrarFormulario(request, response, vehiculo, hoja); // se vuelve a mostrar con lo que ya se había marcado
            return;
        }

        OrdenTrabajo orden = Taller.registrarIngreso(vehiculo, falla, hoja);
        request.getSession().setAttribute("aviso", "Ingreso registrado. Se creó la orden " + orden.getFolio()
                + " y quedó en la posición " + Taller.posicionEnCola(orden) + " de la cola de espera.");
        request.getSession().setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/ordenes/ver?folio=" + orden.getFolio());
    }

    // Muestra checkin.jsp
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Vehiculo vehiculo,
                                   HojaIngreso hoja) throws ServletException, IOException {
        request.setAttribute("vehiculo", vehiculo);
        request.setAttribute("dueno", Taller.buscarClientePorId(vehiculo.getIdCliente()));
        request.setAttribute("ultima", vehiculo.getUltimaOrden()); // PILA: el tope es la visita anterior
        request.setAttribute("hoja", hoja);
        request.getRequestDispatcher("/WEB-INF/vistas/admin/checkin.jsp").forward(request, response);
    }
}
