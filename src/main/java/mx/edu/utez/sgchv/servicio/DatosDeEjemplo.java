package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.modelo.Vehiculo;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Datos de ejemplo (ficticios) que se cargan la primera vez que corre el sistema
public class DatosDeEjemplo {

    // Registra clientes, vehículos y visitas usando los mismos métodos del servicio
    public static void cargar(TallerService taller) {
        Usuario mecanico1 = UsuariosDelSistema.LISTA[2];
        Usuario mecanico2 = UsuariosDelSistema.LISTA[3];
        LocalDate hoy = LocalDate.now();
        LocalDateTime ahora = LocalDateTime.now().withSecond(0).withNano(0);

        // Clientes (CLI-0001 a CLI-0004)
        Cliente maria = taller.registrarCliente("María Fernanda López Hernández",
                "Av. Morelos 214, Col. Centro, Cuernavaca, Mor.", "62000", "7771234567", "7779876543",
                hoy.minusMonths(14));
        Cliente jose = taller.registrarCliente("José Luis Ramírez Torres",
                "Calle Galeana 58, Col. Lomas de la Selva, Cuernavaca, Mor.", "62270", "7772345678", "7773456789",
                hoy.minusMonths(10));
        Cliente ana = taller.registrarCliente("Ana Sofía Castillo Mendoza",
                "Privada Los Pinos 12, Col. Civac, Jiutepec, Mor.", "62578", "7774567890", "7775678901",
                hoy.minusMonths(6));
        Cliente roberto = taller.registrarCliente("Roberto Carlos Jiménez Ortega",
                "Av. Emiliano Zapata 1020, Col. Centro, Temixco, Mor.", "62580", "7776789012", "7777890123",
                hoy.minusMonths(2));

        // Vehículos (garaje virtual de cada cliente)
        Vehiculo versa = taller.registrarVehiculo(maria.getId(), "Nissan", "Versa", "2019", "CVT",
                "3N1CN7AD5KL812345", "PRM-123-A", "Gris plata", "1.6 L, 4 cilindros, gasolina");
        Vehiculo rio = taller.registrarVehiculo(maria.getId(), "Kia", "Rio", "2022", "Automática",
                "3KPA24AD5NE678901", "PRV-987-F", "Rojo", "1.6 L, 4 cilindros, gasolina");
        Vehiculo jetta = taller.registrarVehiculo(jose.getId(), "Volkswagen", "Jetta", "2016", "Automática",
                "3VWDB7AJ8GM234567", "PRN-456-B", "Blanco", "2.0 L, 4 cilindros, gasolina");
        Vehiculo hilux = taller.registrarVehiculo(jose.getId(), "Toyota", "Hilux", "2020", "Manual",
                "MR0EX8CB1L0345678", "PRS-789-C", "Rojo", "2.4 L turbo, diésel");
        Vehiculo aveo = taller.registrarVehiculo(ana.getId(), "Chevrolet", "Aveo", "2018", "Manual",
                "3G1TB5CF2JL456789", "PRT-321-D", "Azul", "1.6 L, 4 cilindros, gasolina");
        Vehiculo crv = taller.registrarVehiculo(roberto.getId(), "Honda", "CR-V", "2021", "CVT",
                "7FARW1H85ME567890", "PRU-654-E", "Negro", "1.5 L turbo, gasolina");

        // Visitas anteriores ya terminadas (OT-0001 a OT-0006, en orden de fecha)
        visitaTerminada(taller, versa, hoy.minusMonths(13).atTime(9, 30), 38_500, 3, sinDanos(),
                "Servicio de mantenimiento de los 40,000 km.",
                "Cambio de aceite y filtro, rotación de llantas y revisión de frenos. Todo en buen estado.",
                mecanico1);

        int[] danosJetta = sinDanos();
        danosJetta[1] = 1; // cofre: rayón
        visitaTerminada(taller, jetta, hoy.minusMonths(9).atTime(10, 15), 92_300, 2, danosJetta,
                "Ruido metálico al frenar en las llantas delanteras.",
                "Se cambiaron las balatas delanteras y se rectificaron los discos. Prueba de manejo correcta.",
                mecanico2);

        visitaTerminada(taller, versa, hoy.minusMonths(7).atTime(8, 45), 45_800, 2, sinDanos(),
                "El aire acondicionado no enfría.",
                "Recarga de gas refrigerante y cambio del filtro de cabina. Se revisó que no hubiera fugas.",
                mecanico1);

        visitaTerminada(taller, aveo, hoy.minusMonths(5).atTime(11, 0), 61_200, 1, sinDanos(),
                "Testigo de check engine encendido.",
                "Escaneo con computadora: falla en el sensor de oxígeno. Se reemplazó el sensor y se borraron "
                        + "los códigos.",
                mecanico2);

        visitaTerminada(taller, hilux, hoy.minusMonths(3).atTime(9, 0), 54_000, 4, sinDanos(),
                "Servicio mayor.",
                "Cambio de aceite y filtros (aire, combustible y aceite), ajuste de frenos y revisión de suspensión.",
                mecanico1);

        visitaTerminada(taller, crv, hoy.minusMonths(1).atTime(12, 30), 18_400, 3, sinDanos(),
                "Vibración en el volante a más de 90 km/h.",
                "Balanceo y alineación de las cuatro ruedas. Se corrigió la vibración.",
                mecanico2);

        // Visitas de hoy
        // OT-0007 Versa: ya lo atiende el Mecánico 1 (en proceso)
        int[] danosVersa = sinDanos();
        danosVersa[12] = 1; // puerta delantera derecha: rayón
        danosVersa[6] = 2;  // defensa trasera: abolladura
        taller.registrarIngreso(versa.getPlacas(), "Golpeteo en la suspensión delantera al pasar topes.",
                hoja(52_340, 2, todosFuncionan(), ningunTestigo(), danosVersa, llantas(1, 1, 0, 0),
                        "El cliente dejó una silla para bebé en el asiento trasero.", ahora.minusMinutes(150)));
        taller.tomarSiguienteOrden(mecanico1, ahora.minusMinutes(120));

        // OT-0008 Jetta: se calienta (testigo de temperatura encendido), queda en la cola
        boolean[] testigosJetta = ningunTestigo();
        testigosJetta[3] = true; // temperatura del motor
        int[] danosJettaHoy = sinDanos();
        danosJettaHoy[1] = 1;    // el rayón del cofre sigue ahí
        taller.registrarIngreso(jetta.getPlacas(),
                "El motor se calienta en el tráfico y la aguja de temperatura sube al rojo.",
                hoja(101_250, 1, todosFuncionan(), testigosJetta, danosJettaHoy, llantas(1, 1, 1, 1),
                        "", ahora.minusMinutes(95)));

        // OT-0009 Rio: servicio de rutina, queda en la cola
        taller.registrarIngreso(rio.getPlacas(), "Servicio de mantenimiento de los 12,000 km.",
                hoja(12_100, 4, todosFuncionan(), ningunTestigo(), sinDanos(), llantas(0, 0, 0, 0),
                        "", ahora.minusMinutes(40)));

        // OT-0010 Aveo: las luces traseras fallan y trae el espejo roto, queda en la cola
        boolean[] sistemasAveo = todosFuncionan();
        sistemasAveo[2] = false; // luces traseras
        int[] danosAveo = sinDanos();
        danosAveo[15] = 3;       // espejo izquierdo: roto / estrellado
        danosAveo[9] = 4;        // puerta trasera izquierda: despintado
        taller.registrarIngreso(aveo.getPlacas(), "Las luces traseras no encienden.",
                hoja(67_900, 2, sistemasAveo, ningunTestigo(), danosAveo, llantas(1, 1, 2, 2),
                        "El espejo izquierdo ya venía roto (el cliente lo confirma).", ahora.minusMinutes(20)));
    }

    // Visita completa del pasado: ingreso, el mecánico la toma y la termina
    private static void visitaTerminada(TallerService taller, Vehiculo vehiculo, LocalDateTime llegada, int km,
                                        int combustible, int[] danos, String falla, String trabajo,
                                        Usuario mecanico) {
        OrdenTrabajo orden = taller.registrarIngreso(vehiculo.getPlacas(), falla,
                hoja(km, combustible, todosFuncionan(), ningunTestigo(), danos, llantas(0, 0, 0, 0), "", llegada));
        taller.tomarSiguienteOrden(mecanico, llegada.plusHours(1));
        taller.terminarOrden(orden.getFolio(), mecanico, trabajo, llegada.plusHours(4));
    }

    // Hoja de ingreso que llena recepción
    private static HojaIngreso hoja(int km, int combustible, boolean[] sistemas, boolean[] testigos, int[] danos,
                                    int[] llantas, String observaciones, LocalDateTime llegada) {
        String recepcion = UsuariosDelSistema.LISTA[0].getNombre();
        return new HojaIngreso(km, combustible, sistemas, testigos, danos, llantas, observaciones, llegada, recepcion);
    }

    // Arreglo de sistemas: todos funcionan
    private static boolean[] todosFuncionan() {
        boolean[] sistemas = new boolean[Catalogos.SISTEMAS.length];
        for (int i = 0; i < sistemas.length; i++) {
            sistemas[i] = true;
        }
        return sistemas;
    }

    // Arreglo de testigos: ninguno encendido
    private static boolean[] ningunTestigo() {
        return new boolean[Catalogos.TESTIGOS.length];
    }

    // Arreglo de zonas: sin daños (todo en 0)
    private static int[] sinDanos() {
        return new int[Catalogos.ZONAS_CARROCERIA.length];
    }

    // Arreglo con el estado de las 4 llantas (0 = bueno, 1 = regular, 2 = malo)
    private static int[] llantas(int delanteraIzq, int delanteraDer, int traseraIzq, int traseraDer) {
        return new int[] {delanteraIzq, delanteraDer, traseraIzq, traseraDer};
    }
}
