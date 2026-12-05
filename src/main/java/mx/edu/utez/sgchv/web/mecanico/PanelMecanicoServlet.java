package mx.edu.utez.sgchv.web.mecanico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.servicio.Taller;

import java.io.IOException;

// Tablero del mecánico: su orden actual, la siguiente de la fila, la cola y sus órdenes terminadas
@WebServlet("/mecanico/inicio")
public class PanelMecanicoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Paso 1: Saber qué mecánico inició sesión
        Usuario mecanico = (Usuario) request.getSession().getAttribute("usuario");

        // Paso 2: Enviar los datos al JSP:
        //   - ordenActual: la orden que está atendiendo ahora (null si no tiene ninguna)
        //   - siguiente:   COLA FIFO: la orden del frente (la del auto que llegó primero)
        //   - cola:        todas las órdenes que esperan, del frente al final
        //   - terminadas:  sus órdenes terminadas, de la más reciente a la más antigua (con una PILA LIFO auxiliar)
        request.setAttribute("ordenActual", Taller.ordenEnProcesoDe(mecanico.getUsuario()));
        request.setAttribute("siguiente", Taller.colaPendientes.verFrente());
        request.setAttribute("cola", Taller.colaPendientes.aArreglo());
        request.setAttribute("terminadas", Taller.ordenesTerminadas(mecanico.getUsuario()));
        request.getRequestDispatcher("/WEB-INF/vistas/mecanico/inicio.jsp").forward(request, response);
    }
}
