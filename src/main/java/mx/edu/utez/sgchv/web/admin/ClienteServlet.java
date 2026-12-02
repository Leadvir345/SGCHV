package mx.edu.utez.sgchv.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.servicio.ValidacionException;
import mx.edu.utez.sgchv.web.ServletBase;

import java.io.IOException;
import java.time.LocalDate;

// Clientes: lista, alta, edición y expediente (datos y garaje virtual)
@WebServlet(urlPatterns = {"/admin/clientes", "/admin/clientes/nuevo", "/admin/clientes/editar", "/admin/clientes/ver"})
public class ClienteServlet extends ServletBase {

    // Según la ruta, muestra la pantalla que corresponde
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/admin/clientes/nuevo" -> mostrarFormulario(req, resp, null);
            case "/admin/clientes/editar" -> editar(req, resp);
            case "/admin/clientes/ver" -> verExpediente(req, resp);
            default -> listaDeClientes(req, resp);
        }
    }

    // El formulario (nuevo o editar) se envía por POST
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        guardar(req, resp);
    }

    // Lista de clientes ordenada de la A a la Z (Merge Sort), con filtro opcional
    private void listaDeClientes(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String filtro = parametro(req, "q");
        req.setAttribute("q", filtro);
        req.setAttribute("clientes", taller().buscarClientes(filtro));
        mostrar(req, resp, "admin/clientes");
    }

    // Formulario con los datos del cliente que se va a editar
    private void editar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cliente cliente = taller().buscarClientePorId(parametro(req, "id"));
        if (cliente == null) {
            resp.sendError(404, "No existe ese cliente.");
            return;
        }
        mostrarFormulario(req, resp, cliente);
    }

    // Expediente del cliente: sus datos y su garaje virtual
    private void verExpediente(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cliente cliente = taller().buscarClientePorId(parametro(req, "id")); // búsqueda binaria
        if (cliente == null) {
            resp.sendError(404, "No existe un cliente con ese ID.");
            return;
        }
        req.setAttribute("cliente", cliente);
        req.setAttribute("vehiculos", cliente.getVehiculos().aArreglo()); // LISTA del garaje virtual
        mostrar(req, resp, "admin/cliente-detalle");
    }

    // Registra un cliente nuevo o guarda los cambios; si hay errores regresa al formulario con lo escrito
    private void guardar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean esEdicion = req.getServletPath().endsWith("/editar");
        String id = parametro(req, "id");
        String nombre = parametro(req, "nombreCompleto");
        String direccion = parametro(req, "direccion");
        String codigoPostal = parametro(req, "codigoPostal");
        String celular = parametro(req, "telefonoCelular");
        String emergencia = parametro(req, "telefonoEmergencia");
        try {
            Cliente cliente;
            if (esEdicion) {
                cliente = taller().actualizarCliente(id, nombre, direccion, codigoPostal, celular, emergencia);
                aviso(req, "exito", "Se actualizaron los datos del cliente " + cliente.getId() + ".");
            } else {
                cliente = taller().registrarCliente(nombre, direccion, codigoPostal, celular, emergencia,
                        LocalDate.now());
                aviso(req, "exito", "Cliente registrado con el ID " + cliente.getId()
                        + ". Ahora agrega sus vehículos a su garaje virtual.");
            }
            redirigir(req, resp, "/admin/clientes/ver?id=" + cliente.getId());
        } catch (ValidacionException e) {
            req.setAttribute("errores", e.getErrores());
            req.setAttribute("cliente", new Cliente(id, nombre, direccion, codigoPostal, celular, emergencia, null));
            req.setAttribute("esEdicion", esEdicion);
            mostrar(req, resp, "admin/cliente-form");
        }
    }

    // Muestra el formulario vacío (cliente = null) o con los datos del cliente
    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Cliente cliente)
            throws ServletException, IOException {
        req.setAttribute("cliente", cliente);
        req.setAttribute("esEdicion", cliente != null);
        mostrar(req, resp, "admin/cliente-form");
    }
}
