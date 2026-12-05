package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
        // Paso 1: Buscar el vehículo por sus placas y validar que exista
        Vehiculo vehiculoQueLlega = Taller.buscarVehiculoPorPlacas(request.getParameter("placas"));
        if (vehiculoQueLlega == null) {
            response.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }

        // Paso 2: Validar que el auto no esté ya en el taller.
        // PILA LIFO: si la visita del tope (la más reciente) no ha terminado, el auto sigue en el taller
        if (vehiculoQueLlega.isEnTaller()) {
            HttpSession sesion = request.getSession();
            sesion.setAttribute("aviso", "El vehículo " + vehiculoQueLlega.getPlacas()
                    + " ya está en el taller con la orden " + vehiculoQueLlega.getUltimaOrden().getFolio()
                    + ". Debe terminarse antes de registrar otro ingreso.");
            sesion.setAttribute("avisoTipo", "error");
            response.sendRedirect(request.getContextPath() + "/admin/vehiculos/ver?placas=" + vehiculoQueLlega.getPlacas());
            return;
        }

        // Paso 3: Mostrar el formulario con una hoja de inspección en blanco
        mostrarFormulario(request, response, vehiculoQueLlega, HojaIngreso.enBlanco());
    }

    // Registra el ingreso
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Buscar el vehículo y validar que exista
        Vehiculo vehiculoQueLlega = Taller.buscarVehiculoPorPlacas(request.getParameter("placas"));
        if (vehiculoQueLlega == null) {
            response.sendError(404, "No existe un vehículo con esas placas.");
            return;
        }

        // Paso 2: Pasar las respuestas del formulario a los ARREGLOS DE INSPECCIÓN (tamaño fijo).
        // Son arreglos paralelos a los catálogos: la posición i de la respuesta es la posición i del catálogo.

        // 2.1 Sistemas (A/C, luces, direccionales): "si" = funciona
        boolean[] sistemaFuncionaPorIndice = new boolean[Catalogos.SISTEMAS.length];
        for (int indiceDeSistema = 0; indiceDeSistema < sistemaFuncionaPorIndice.length; indiceDeSistema++) {
            sistemaFuncionaPorIndice[indiceDeSistema] = request.getParameter("sistema_" + indiceDeSistema).equals("si");
        }

        // 2.2 Testigos del tablero: la casilla solo llega al servidor si está marcada
        // (si llega es true, si no llega es null y queda false)
        boolean[] testigoEncendidoPorIndice = new boolean[Catalogos.TESTIGOS.length];
        for (int indiceDeTestigo = 0; indiceDeTestigo < testigoEncendidoPorIndice.length; indiceDeTestigo++) {
            testigoEncendidoPorIndice[indiceDeTestigo] = request.getParameter("testigo_" + indiceDeTestigo) != null;
        }

        // 2.3 Zonas de carrocería: el valor es el tipo de daño (0 = sin daño)
        int[] tipoDeDanoPorZona = new int[Catalogos.ZONAS_CARROCERIA.length];
        for (int indiceDeZona = 0; indiceDeZona < tipoDeDanoPorZona.length; indiceDeZona++) {
            tipoDeDanoPorZona[indiceDeZona] = Integer.parseInt(request.getParameter("dano_" + indiceDeZona));
        }

        // 2.4 Neumáticos: el valor es el estado de la llanta (0 = bueno)
        int[] estadoDeLlantaPorIndice = new int[Catalogos.NEUMATICOS.length];
        for (int indiceDeLlanta = 0; indiceDeLlanta < estadoDeLlantaPorIndice.length; indiceDeLlanta++) {
            estadoDeLlantaPorIndice[indiceDeLlanta] = Integer.parseInt(request.getParameter("neumatico_" + indiceDeLlanta));
        }

        // Paso 3: Leer el resto de los datos y armar la hoja de ingreso con los arreglos de inspección
        String fallaReportadaPorCliente = request.getParameter("fallaReportada").trim();
        HttpSession sesion = request.getSession();
        Usuario recepcionistaQueRegistra = (Usuario) sesion.getAttribute("usuario");

        HojaIngreso hojaDeInspeccion = new HojaIngreso(
                Integer.parseInt(request.getParameter("kilometraje")),
                Integer.parseInt(request.getParameter("combustible")),
                sistemaFuncionaPorIndice, testigoEncendidoPorIndice, tipoDeDanoPorZona, estadoDeLlantaPorIndice,
                request.getParameter("observaciones").trim(),
                Taller.fechaYHora(),
                recepcionistaQueRegistra.getNombre());

        // Paso 4: Validar antes de crear la orden
        String mensajeDeError = null;
        if (vehiculoQueLlega.isEnTaller()) {
            // PILA LIFO: la orden del tope todavía no termina
            mensajeDeError = "Este vehículo ya está en el taller con la orden " + vehiculoQueLlega.getUltimaOrden().getFolio() + ".";
        } else if (fallaReportadaPorCliente.length() < 5) {
            mensajeDeError = "Describe la falla o el servicio que solicita el cliente (mínimo 5 caracteres).";
        }

        // Si hay error, se vuelve a mostrar el formulario con lo que ya se había marcado
        if (mensajeDeError != null) {
            request.setAttribute("error", mensajeDeError);
            mostrarFormulario(request, response, vehiculoQueLlega, hojaDeInspeccion);
            return;
        }

        // Paso 5: Crear la orden. Taller.registrarIngreso la guarda en TRES estructuras:
        //   - PILA LIFO del vehículo: queda hasta arriba de su historial
        //   - COLA FIFO de pendientes: se forma al final de la fila para los mecánicos
        //   - LISTA ENLAZADA de órdenes: registro de todas las órdenes
        OrdenTrabajo ordenCreada = Taller.registrarIngreso(vehiculoQueLlega, fallaReportadaPorCliente, hojaDeInspeccion);

        // Paso 6: Avisar en qué lugar de la COLA quedó y redirigir al detalle de la orden
        sesion.setAttribute("aviso", "Ingreso registrado. Se creó la orden " + ordenCreada.getFolio()
                + " y quedó en la posición " + Taller.posicionEnCola(ordenCreada) + " de la cola de espera.");
        sesion.setAttribute("avisoTipo", "exito");
        response.sendRedirect(request.getContextPath() + "/admin/ordenes/ver?folio=" + ordenCreada.getFolio());
    }

    // Envía a checkin.jsp el vehículo, su dueño, su última visita y la hoja de inspección
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Vehiculo vehiculoQueLlega,
                                   HojaIngreso hojaDeInspeccion) throws ServletException, IOException {
        request.setAttribute("vehiculo", vehiculoQueLlega);
        request.setAttribute("dueno", Taller.buscarClientePorId(vehiculoQueLlega.getIdCliente()));
        request.setAttribute("ultima", vehiculoQueLlega.getUltimaOrden()); // PILA LIFO: el tope es la visita más reciente
        request.setAttribute("hoja", hojaDeInspeccion);
        request.getRequestDispatcher("/WEB-INF/vistas/admin/checkin.jsp").forward(request, response);
    }
}
