package com.clinica.servicio;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Usuario;
import com.clinica.persistencia.UsuarioRepositorio;
import com.clinica.util.Seguridad;

/**
 * Regla de negocio del inicio de sesión. Compara el usuario y el hash de la
 * contraseña contra {@code usuarios.json}; el controlador solo le entrega lo
 * que el usuario escribió.
 */
public class AutenticacionServicio {

    private final UsuarioRepositorio repositorio;

    public AutenticacionServicio(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** @return el usuario si las credenciales son correctas; si no, lanza {@link NegocioException} */
    public Usuario autenticar(String usuario, String contrasena) {
        String nombre = usuario == null ? "" : usuario.trim();
        String clave = contrasena == null ? "" : contrasena;

        for (Usuario u : repositorio.cargar()) {
            if (u.getUsuario().equalsIgnoreCase(nombre)
                    && u.getHashContrasena().equals(Seguridad.calcularHash(clave, u.getSal()))) {
                return u;
            }
        }
        throw new NegocioException("Datos incorrectos", "Verifica tu usuario y contraseña.");
    }
}
