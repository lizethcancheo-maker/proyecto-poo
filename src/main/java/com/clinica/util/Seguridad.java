package com.clinica.util;

import com.clinica.modelo.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Utilidades de seguridad para contraseñas. Está aparte para que tanto la
 * persistencia (al crear el usuario inicial) como el servicio de autenticación
 * (al comparar) usen exactamente el mismo cálculo, sin depender uno del otro.
 */
public final class Seguridad {

    private Seguridad() {
    }

    /** Crea un usuario con una sal aleatoria y la contraseña ya convertida en hash. */
    public static Usuario crearUsuario(String usuario, String nombre, String rol, String contrasena) {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        String sal = HexFormat.of().formatHex(bytes);
        return new Usuario(usuario, nombre, rol, sal, calcularHash(contrasena, sal));
    }

    /** SHA-256 de (sal + contraseña) en hexadecimal. */
    public static String calcularHash(String contrasena, String sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] resultado = digest.digest((sal + contrasena).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
