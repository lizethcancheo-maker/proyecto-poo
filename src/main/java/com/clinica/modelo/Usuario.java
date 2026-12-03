package com.clinica.modelo;

/**
 * Persona que puede entrar al sistema. La contraseña NUNCA se guarda en texto
 * plano: solo su hash (SHA-256 con "sal"), calculado en {@code AutenticacionServicio}.
 */
public class Usuario {

    private String usuario;
    private String nombre;
    private String rol;
    private String sal;
    private String hashContrasena;

    /** Constructor vacío requerido por Gson. */
    public Usuario() {
    }

    public Usuario(String usuario, String nombre, String rol, String sal, String hashContrasena) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.rol = rol;
        this.sal = sal;
        this.hashContrasena = hashContrasena;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public String getSal() {
        return sal;
    }

    public String getHashContrasena() {
        return hashContrasena;
    }
}
