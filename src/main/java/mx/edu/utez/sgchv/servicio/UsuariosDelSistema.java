package mx.edu.utez.sgchv.servicio;

import mx.edu.utez.sgchv.modelo.Rol;
import mx.edu.utez.sgchv.modelo.Usuario;

// Usuarios de prueba guardados en un ARREGLO (en un sistema real las contraseñas irían cifradas)
public class UsuariosDelSistema {

    public static final Usuario[] LISTA = {
        new Usuario("recepcion", "recepcion123", "Recepción", "Recepcionista", Rol.ADMINISTRADOR),
        new Usuario("gerente", "gerente123", "Gerencia", "Gerente", Rol.ADMINISTRADOR),
        new Usuario("mecanico1", "mecanico123", "Mecánico 1", "Mecánico", Rol.MECANICO),
        new Usuario("mecanico2", "mecanico123", "Mecánico 2", "Mecánico", Rol.MECANICO)
    };
}
