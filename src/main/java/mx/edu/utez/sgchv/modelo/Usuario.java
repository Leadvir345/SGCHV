package mx.edu.utez.sgchv.modelo;

import java.io.Serializable;

// Usuario que inicia sesión (se guarda en la sesión de Tomcat)
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L; // versión de la clase (para la sesión)

    private final String usuario;
    private final String contrasena;
    private final String nombre;
    private final String puesto;
    private final Rol rol;

    public Usuario(String usuario, String contrasena, String nombre, String puesto, Rol rol) {
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.puesto = puesto;
        this.rol = rol;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPuesto() {
        return puesto;
    }

    public Rol getRol() {
        return rol;
    }

    // En las vistas se usa como ${usuario.administrador}
    public boolean isAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }

    // En las vistas se usa como ${usuario.mecanico}
    public boolean isMecanico() {
        return rol == Rol.MECANICO;
    }
}
