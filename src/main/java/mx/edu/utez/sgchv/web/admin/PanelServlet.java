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
        // Se envían al JSP los datos del panel:
        //   - totalClientes:   tamaño de la LISTA ENLAZADA de clientes
        //   - totalVehiculos:  suma de las LISTAS (garajes) de cada cliente
        //   - cola:            COLA FIFO de órdenes que esperan a un mecánico (del frente al final)
        //   - enProceso:       órdenes que algún mecánico está atendiendo
        //   - totalTerminadas: cuántas órdenes se han terminado (null = de todos los mecánicos)
        //   - ultimasOrdenes:  los 5 ingresos más recientes (con una PILA LIFO: lo último que entró sale primero)
        request.setAttribute("totalClientes", Taller.clientes.tamanio());
        request.setAttribute("totalVehiculos", Taller.contarVehiculos());
        request.setAttribute("cola", Taller.colaPendientes.aArreglo());
        request.setAttribute("enProceso", Taller.ordenesEnProceso());
        request.setAttribute("totalTerminadas", Taller.ordenesTerminadas(null).length);
        request.setAttribute("ultimasOrdenes", Taller.ultimasOrdenes(5));
        request.getRequestDispatcher("/WEB-INF/vistas/admin/inicio.jsp").forward(request, response);
    }
}
