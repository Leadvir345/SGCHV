package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.modelo.Vehiculo;
import mx.edu.utez.sgchv.persistencia.ArchivoDatos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Pruebas del flujo del taller (sin Tomcat y sin archivo)
class TallerServiceTest {

    private final Usuario mecanico1 = UsuariosDelSistema.LISTA[2];
    private final Usuario mecanico2 = UsuariosDelSistema.LISTA[3];
    private TallerService taller;

    @BeforeEach
    void prepararTallerVacio() {
        taller = new TallerService(new DatosTaller(), null);
    }

    private Cliente clienteDePrueba() {
        return taller.registrarCliente("Laura Pérez Gómez", "Calle Uno 1, Centro", "62000",
                "777 111 2233", "7774445566", LocalDate.now());
    }

    private Vehiculo vehiculoDePrueba(Cliente dueno, String placas, String vin) {
        return taller.registrarVehiculo(dueno.getId(), "Nissan", "March", "2020", "Manual", vin, placas,
                "Blanco", "1.6 L");
    }

    private OrdenTrabajo ingresoDePrueba(Vehiculo vehiculo, String falla) {
        HojaIngreso hoja = new HojaIngreso(1000, 2,
                new boolean[Catalogos.SISTEMAS.length], new boolean[Catalogos.TESTIGOS.length],
                new int[Catalogos.ZONAS_CARROCERIA.length], new int[Catalogos.NEUMATICOS.length],
                "", LocalDateTime.now(), "Recepción");
        return taller.registrarIngreso(vehiculo.getPlacas(), falla, hoja);
    }

    @Test
    void autenticaSoloConUsuarioYContrasenaCorrectos() {
        Usuario recepcion = UsuariosDelSistema.LISTA[0];
        assertSame(recepcion, taller.autenticar("recepcion", "recepcion123"));
        assertNull(taller.autenticar("recepcion", "otra"));
        assertNull(taller.autenticar("nadie", "recepcion123"));
    }

    @Test
    void generaIdsConsecutivosYEncuentraAlClienteConBusquedaBinaria() {
        Cliente primero = clienteDePrueba();
        Cliente segundo = taller.registrarCliente("Pedro Ruiz Sol", "Calle Dos 2, Centro", "62001",
                "7770000001", "7770000002", LocalDate.now());

        assertEquals("CLI-0001", primero.getId());
        assertEquals("CLI-0002", segundo.getId());
        assertSame(segundo, taller.buscarClientePorId("cli-2"));
        assertSame(segundo, taller.buscarClientePorId("2"));
        assertNull(taller.buscarClientePorId("CLI-0009"));
        assertEquals("7771112233", primero.getTelefonoCelular()); // se guardan solo los dígitos
    }

    @Test
    void rechazaDatosDeClienteInvalidosSinGuardarNada() {
        ValidacionException error = assertThrows(ValidacionException.class,
                () -> taller.registrarCliente("Laura", "x", "620", "123", "123", LocalDate.now()));
        assertTrue(error.getErrores().length >= 4);
        assertEquals(0, taller.contarClientes());
    }

    @Test
    void laListaDeClientesSaleOrdenadaDeLaAALaZ() {
        DatosDeEjemplo.cargar(taller);

        Cliente[] clientes = taller.buscarClientes(""); // Merge Sort por nombre
        assertEquals("Ana Sofía Castillo Mendoza", clientes[0].getNombreCompleto());
        assertEquals("José Luis Ramírez Torres", clientes[1].getNombreCompleto());
        assertEquals("María Fernanda López Hernández", clientes[2].getNombreCompleto());
        assertEquals("Roberto Carlos Jiménez Ortega", clientes[3].getNombreCompleto());
        // El filtro no distingue acentos: "ramirez" encuentra a "Ramírez"
        assertEquals(1, taller.buscarClientes("ramirez").length);
    }

    @Test
    void elGarajeVirtualAceptaVariosVehiculosYNoRepitePlacasNiVin() {
        Cliente dueno = clienteDePrueba();
        vehiculoDePrueba(dueno, "ABC-123-A", "3N1CN7AD5KL000001");
        vehiculoDePrueba(dueno, "ABC-123-B", "3N1CN7AD5KL000002");

        assertEquals(2, dueno.getCantidadVehiculos());
        assertThrows(ValidacionException.class, () -> vehiculoDePrueba(dueno, "abc123a", "3N1CN7AD5KL000003"));
        assertThrows(ValidacionException.class, () -> vehiculoDePrueba(dueno, "XYZ-999-Z", "3N1CN7AD5KL000001"));
        assertNotNull(taller.buscarVehiculoPorPlacas("abc 123 b"));
    }

    @Test
    void elIngresoApilaEnElHistorialYEncolaLaOrden() {
        Vehiculo vehiculo = vehiculoDePrueba(clienteDePrueba(), "ABC-123-A", "3N1CN7AD5KL000001");
        OrdenTrabajo orden = ingresoDePrueba(vehiculo, "Ruido en el motor");

        assertEquals("OT-0001", orden.getFolio());
        assertSame(orden, vehiculo.getHistorial().verTope()); // PILA: quedó en el tope
        assertSame(orden, taller.siguienteEnCola());          // COLA: quedó en el frente
        assertTrue(vehiculo.isEnTaller());
        // No se puede registrar otro ingreso mientras el auto sigue en el taller
        assertThrows(ValidacionException.class, () -> ingresoDePrueba(vehiculo, "Otra falla"));
    }

    @Test
    void losMecanicosAtiendenEnOrdenDeLlegada() {
        Cliente dueno = clienteDePrueba();
        OrdenTrabajo primera = ingresoDePrueba(vehiculoDePrueba(dueno, "AAA-111-A", "3N1CN7AD5KL000001"), "Falla uno");
        OrdenTrabajo segunda = ingresoDePrueba(vehiculoDePrueba(dueno, "BBB-222-B", "3N1CN7AD5KL000002"), "Falla dos");

        assertSame(primera, taller.tomarSiguienteOrden(mecanico1, LocalDateTime.now())); // FIFO
        assertSame(segunda, taller.tomarSiguienteOrden(mecanico2, LocalDateTime.now()));
        assertEquals(0, taller.tamanioCola());
        // Un mecánico no puede tomar otra orden mientras tenga una en proceso
        assertThrows(ValidacionException.class, () -> taller.tomarSiguienteOrden(mecanico1, LocalDateTime.now()));
    }

    @Test
    void soloElMecanicoAsignadoTerminaLaOrdenYQuedaEnElHistorial() {
        Vehiculo vehiculo = vehiculoDePrueba(clienteDePrueba(), "ABC-123-A", "3N1CN7AD5KL000001");
        OrdenTrabajo orden = ingresoDePrueba(vehiculo, "Frenos con ruido");
        taller.tomarSiguienteOrden(mecanico1, LocalDateTime.now());

        assertThrows(ValidacionException.class, () -> taller.terminarOrden(orden.getFolio(), mecanico2,
                "Cambio de balatas delanteras", LocalDateTime.now()));
        taller.terminarOrden("ot-1", mecanico1, "Cambio de balatas delanteras", LocalDateTime.now());
        assertTrue(orden.isTerminada());
        assertFalse(vehiculo.isEnTaller());

        // Ya puede volver a ingresar; la visita nueva queda en el tope y la anterior debajo
        OrdenTrabajo segundaVisita = ingresoDePrueba(vehiculo, "Servicio de afinación");
        assertSame(segundaVisita, vehiculo.getUltimaOrden());
        assertArrayEquals(new Object[] {orden}, taller.historialAnterior(segundaVisita));
    }

    @Test
    void losDatosDeEjemploQuedanConsistentes() {
        DatosDeEjemplo.cargar(taller);

        assertEquals(4, taller.contarClientes());
        assertEquals(6, taller.contarVehiculos());
        assertEquals(3, taller.tamanioCola());
        assertEquals(1, taller.ordenesEnProceso().length);
        assertEquals(6, taller.ordenesTerminadas(null).length);
        assertEquals("OT-0008", taller.siguienteEnCola().getFolio());
    }

    @Test
    void seGuardaEnArchivoYSeRecuperaIgual(@TempDir Path carpeta) {
        File archivo = carpeta.resolve("sgchv.dat").toFile();
        DatosDeEjemplo.cargar(new TallerService(new DatosTaller(), archivo));

        TallerService recuperado = new TallerService((DatosTaller) ArchivoDatos.cargar(archivo), archivo);
        assertEquals(4, recuperado.contarClientes());
        assertEquals(3, recuperado.tamanioCola());

        Vehiculo versa = recuperado.buscarVehiculoPorPlacas("PRM-123-A");
        assertEquals(3, versa.getCantidadVisitas());
        assertTrue(versa.getUltimaOrden().isEnProceso()); // el tope sigue siendo la visita de hoy

        // La orden del frente de la cola y la del tope del historial siguen siendo EL MISMO objeto
        OrdenTrabajo frente = recuperado.siguienteEnCola();
        assertSame(frente, frente.getVehiculo().getUltimaOrden());
    }
}
