package mx.edu.utez.sgchv.modelo;

import java.io.Serializable;

// Usuario que inicia sesión. El rol es "ADMIN" (recepción y gerente) o "MECANICO"
public class Usuario implements Serializable {

    private String usuario;
    private String contrasena;
    private String nombre;
    private String puesto;
    private String rol;

    public Usuario(String usuario, String contrasena, String nombre, String puesto, String rol) {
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

    public String getRol() {
        return rol;
    }

    // En las páginas se usa como ${usuario.administrador}
    public boolean isAdministrador() {
        return rol.equals("ADMIN");
    }

    // En las páginas se usa como ${usuario.mecanico}
    public boolean isMecanico() {
        return rol.equals("MECANICO");
    }
}
