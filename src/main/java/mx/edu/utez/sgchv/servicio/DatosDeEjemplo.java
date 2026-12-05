package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Catalogos;
import mx.edu.utez.sgchv.modelo.Cliente;
import mx.edu.utez.sgchv.modelo.HojaIngreso;
import mx.edu.utez.sgchv.modelo.OrdenTrabajo;
import mx.edu.utez.sgchv.modelo.Usuario;
import mx.edu.utez.sgchv.modelo.Vehiculo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Datos de ejemplo (ficticios) que se cargan la primera vez que corre el sistema
public class DatosDeEjemplo {

    public static void cargar() {
        Usuario mecanico1 = Taller.usuarios[2];
        Usuario mecanico2 = Taller.usuarios[3];

        // ---------- Clientes (CLI-0001 a CLI-0004) ----------
        Cliente maria = Taller.registrarCliente("María Fernanda López Hernández",
                "Av. Morelos 214, Col. Centro, Cuernavaca, Mor.", "62000", "777 123 4567", "777 987 6543",
                "04/10/2025");
        Cliente jose = Taller.registrarCliente("José Luis Ramírez Torres",
                "Calle Galeana 58, Col. Lomas de la Selva, Cuernavaca, Mor.", "62270", "777 234 5678",
                "777 345 6789", "04/02/2026");
        Cliente ana = Taller.registrarCliente("Ana Sofía Castillo Mendoza",
                "Privada Los Pinos 12, Col. Civac, Jiutepec, Mor.", "62578", "777 456 7890", "777 567 8901",
                "04/06/2026");
        Cliente roberto = Taller.registrarCliente("Roberto Carlos Jiménez Ortega",
                "Av. Emiliano Zapata 1020, Col. Centro, Temixco, Mor.", "62580", "777 678 9012", "777 789 0123",
                "04/10/2026");

        // ---------- Vehículos (garaje virtual de cada cliente) ----------
        Vehiculo versa = Taller.registrarVehiculo(maria, "Nissan", "Versa", 2019, "CVT",
                "3N1CN7AD5KL812345", "PRM-123-A", "Gris plata", "1.6 L, 4 cilindros, gasolina");
        Vehiculo rio = Taller.registrarVehiculo(maria, "Kia", "Rio", 2022, "Automática",
                "3KPA24AD5NE678901", "PRV-987-F", "Rojo", "1.6 L, 4 cilindros, gasolina");
        Vehiculo jetta = Taller.registrarVehiculo(jose, "Volkswagen", "Jetta", 2016, "Automática",
                "3VWDB7AJ8GM234567", "PRN-456-B", "Blanco", "2.0 L, 4 cilindros, gasolina");
        Vehiculo hilux = Taller.registrarVehiculo(jose, "Toyota", "Hilux", 2020, "Manual",
                "MR0EX8CB1L0345678", "PRS-789-C", "Rojo", "2.4 L turbo, diésel");
        Vehiculo aveo = Taller.registrarVehiculo(ana, "Chevrolet", "Aveo", 2018, "Manual",
                "3G1TB5CF2JL456789", "PRT-321-D", "Azul", "1.6 L, 4 cilindros, gasolina");
        Vehiculo crv = Taller.registrarVehiculo(roberto, "Honda", "CR-V", 2021, "CVT",
                "7FARW1H85ME567890", "PRU-654-E", "Negro", "1.5 L turbo, gasolina");

        // ---------- Visitas anteriores ya terminadas (OT-0001 a OT-0006) ----------
        visitaTerminada(versa, "04/11/2025", 38500, 3, sinDanos(),
                "Servicio de mantenimiento de los 40,000 km.",
                "Cambio de aceite y filtro, rotación de llantas y revisión de frenos. Todo en buen estado.",
                mecanico1);

        int[] danosJetta = sinDanos();
        danosJetta[1] = 1; // cofre: rayón
        visitaTerminada(jetta, "04/03/2026", 92300, 2, danosJetta,
                "Ruido metálico al frenar en las llantas delanteras.",
                "Se cambiaron las balatas delanteras y se rectificaron los discos. Prueba de manejo correcta.",
                mecanico2);

        visitaTerminada(versa, "04/05/2026", 45800, 2, sinDanos(),
                "El aire acondicionado no enfría.",
                "Recarga de gas refrigerante y cambio del filtro de cabina. Se revisó que no hubiera fugas.",
                mecanico1);

        visitaTerminada(aveo, "04/07/2026", 61200, 1, sinDanos(),
                "Testigo de check engine encendido.",
                "Escaneo con computadora: falla en el sensor de oxígeno. Se reemplazó el sensor y se borraron los códigos.",
                mecanico2);

        visitaTerminada(hilux, "04/09/2026", 54000, 4, sinDanos(),
                "Servicio mayor.",
                "Cambio de aceite y filtros (aire, combustible y aceite), ajuste de frenos y revisión de suspensión.",
                mecanico1);

        visitaTerminada(crv, "04/11/2026", 18400, 3, sinDanos(),
                "Vibración en el volante a más de 90 km/h.",
                "Balanceo y alineación de las cuatro ruedas. Se corrigió la vibración.",
                mecanico2);

        // ---------- Visitas de hoy ----------
        // OT-0007 Versa: ya lo atiende el Mecánico 1 (en proceso)
        int[] danosVersa = sinDanos();
        danosVersa[12] = 1; // puerta delantera derecha: rayón
        danosVersa[6] = 2;  // defensa trasera: abolladura
        HojaIngreso hojaVersa = new HojaIngreso(52340, 2, todosFuncionan(), ningunTestigo(), danosVersa,
                llantas(1, 1, 0, 0), "El cliente dejó una silla para bebé en el asiento trasero.",
                haceMinutos(150), "Recepción");
        Taller.registrarIngreso(versa, "Golpeteo en la suspensión delantera al pasar topes.", hojaVersa);
        Taller.tomarSiguienteOrden(mecanico1, haceMinutos(120));

        // OT-0008 Jetta: se calienta (testigo de temperatura encendido), queda en la cola
        boolean[] testigosJetta = ningunTestigo();
        testigosJetta[3] = true; // temperatura del motor
        int[] danosJettaHoy = sinDanos();
        danosJettaHoy[1] = 1;    // el rayón del cofre sigue ahí
        HojaIngreso hojaJetta = new HojaIngreso(101250, 1, todosFuncionan(), testigosJetta, danosJettaHoy,
                llantas(1, 1, 1, 1), "", haceMinutos(95), "Recepción");
        Taller.registrarIngreso(jetta, "El motor se calienta en el tráfico y la aguja de temperatura sube al rojo.",
                hojaJetta);

        // OT-0009 Rio: servicio de rutina, queda en la cola
        HojaIngreso hojaRio = new HojaIngreso(12100, 4, todosFuncionan(), ningunTestigo(), sinDanos(),
                llantas(0, 0, 0, 0), "", haceMinutos(40), "Recepción");
        Taller.registrarIngreso(rio, "Servicio de mantenimiento de los 12,000 km.", hojaRio);

        // OT-0010 Aveo: las luces traseras fallan y trae el espejo roto, queda en la cola
        boolean[] sistemasAveo = todosFuncionan();
        sistemasAveo[2] = false; // luces traseras
        int[] danosAveo = sinDanos();
        danosAveo[15] = 3;       // espejo izquierdo: roto / estrellado
        danosAveo[9] = 4;        // puerta trasera izquierda: despintado
        HojaIngreso hojaAveo = new HojaIngreso(67900, 2, sistemasAveo, ningunTestigo(), danosAveo,
                llantas(1, 1, 2, 2), "El espejo izquierdo ya venía roto (el cliente lo confirma).",
                haceMinutos(20), "Recepción");
        Taller.registrarIngreso(aveo, "Las luces traseras no encienden.", hojaAveo);
    }

    // Visita completa del pasado: llega a las 09:00, el mecánico la toma a las 10:00 y la termina a las 13:00
    private static void visitaTerminada(Vehiculo vehiculo, String dia, int km, int combustible, int[] danos,
                                        String falla, String trabajo, Usuario mecanico) {
        HojaIngreso hoja = new HojaIngreso(km, combustible, todosFuncionan(), ningunTestigo(), danos,
                llantas(0, 0, 0, 0), "", dia + " 09:00", "Recepción");
        OrdenTrabajo orden = Taller.registrarIngreso(vehiculo, falla, hoja);
        Taller.tomarSiguienteOrden(mecanico, dia + " 10:00");
        Taller.terminarOrden(orden, trabajo, dia + " 13:00");
    }

    // Fecha y hora de hace algunos minutos, para que las visitas de hoy se vean en orden de llegada
    private static String haceMinutos(int minutos) {
        return LocalDateTime.now().minusMinutes(minutos).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    // Arreglo de sistemas: todos funcionan
    private static boolean[] todosFuncionan() {
        boolean[] sistemas = new boolean[Catalogos.SISTEMAS.length];
        for (int i = 0; i < sistemas.length; i++) {
            sistemas[i] = true;
        }
        return sistemas;
    }

    // Arreglo de testigos: ninguno encendido (todos en false)
    private static boolean[] ningunTestigo() {
        return new boolean[Catalogos.TESTIGOS.length];
    }

    // Arreglo de zonas: sin daños (todo en 0)
    private static int[] sinDanos() {
        return new int[Catalogos.ZONAS_CARROCERIA.length];
    }

    // Arreglo con el estado de las 4 llantas (0 = bueno, 1 = regular, 2 = malo)
    private static int[] llantas(int delanteraIzq, int delanteraDer, int traseraIzq, int traseraDer) {
        int[] estados = {delanteraIzq, delanteraDer, traseraIzq, traseraDer};
        return estados;
    }
}
