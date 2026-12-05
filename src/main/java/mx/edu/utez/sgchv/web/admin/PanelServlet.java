package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Panel de recepción: indicadores, cola de espera, órdenes en proceso y últimos ingresos
@WebServlet("/admin/inicio")
public class PanelServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("totalClientes", Taller.clientes.tamanio());
        request.setAttribute("totalVehiculos", Taller.contarVehiculos());
        request.setAttribute("cola", Taller.colaPendientes.aArreglo());
        request.setAttribute("enProceso", Taller.ordenesEnProceso());
        request.setAttribute("totalTerminadas", Taller.ordenesTerminadas(null).length);
        request.setAttribute("ultimasOrdenes", Taller.ultimasOrdenes(5));
        request.getRequestDispatcher("/WEB-INF/vistas/admin/inicio.jsp").forward(request, response);
    }
}
