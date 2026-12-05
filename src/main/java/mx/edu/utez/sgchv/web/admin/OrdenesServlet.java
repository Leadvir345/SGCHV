package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Órdenes de trabajo: en la cola, en proceso y terminadas
@WebServlet("/admin/ordenes")
public class OrdenesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Se envían al JSP las tres listas de órdenes:
        //   - cola:       COLA FIFO de pendientes, copiada a un arreglo del frente (la siguiente) al final
        //   - enProceso:  las que algún mecánico está atendiendo (se recorre la LISTA ENLAZADA de órdenes)
        //   - terminadas: las de todos los mecánicos (null = de todos), de la más reciente a la más antigua
        //                 gracias a una PILA LIFO auxiliar
        request.setAttribute("cola", Taller.colaPendientes.aArreglo());
        request.setAttribute("enProceso", Taller.ordenesEnProceso());
        request.setAttribute("terminadas", Taller.ordenesTerminadas(null));
        request.getRequestDispatcher("/WEB-INF/vistas/admin/ordenes.jsp").forward(request, response);
    }
}
