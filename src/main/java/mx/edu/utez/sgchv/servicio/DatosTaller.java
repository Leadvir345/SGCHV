package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.estructuras.Cola;
import mx.edu.utez.sgchv.estructuras.ListaEnlazada;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;

import java.io.Serializable;

// Todos los datos del taller en memoria; este objeto completo es el que se guarda en el archivo
public class DatosTaller implements Serializable {

    private static final long serialVersionUID = 2L; // versión 2: los archivos de la versión anterior ya no se leen

    final ListaEnlazada<Cliente> clientes = new ListaEnlazada<>();     // clientes (en orden de ID)
    final ListaEnlazada<OrdenTrabajo> ordenes = new ListaEnlazada<>(); // todas las órdenes (en orden de folio)
    final Cola<OrdenTrabajo> colaPendientes = new Cola<>();            // órdenes que esperan a un mecánico

    int ultimoNumeroCliente; // para generar CLI-0001, CLI-0002, ...
    int ultimoFolio;         // para generar OT-0001, OT-0002, ...
}
