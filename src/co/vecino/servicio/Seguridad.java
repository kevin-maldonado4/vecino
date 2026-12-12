package co.vecino.servicio;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Protección de contraseñas (matriz de riesgos: "Problemas de seguridad de datos").
 * Las contraseñas nunca se guardan en texto plano: se almacena un hash PBKDF2 con sal aleatoria.
 */
public final class Seguridad {
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final int ITERACIONES = 60_000;

    private Seguridad() {
    }

    public static String nuevaSal() {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    public static String hash(String clave, String sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), Base64.getDecoder().decode(sal), ITERACIONES, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 no está disponible en esta JVM", e);
        }
    }

    public static boolean verificar(String clave, String sal, String hashGuardado) {
        byte[] calculado = hash(clave, sal).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(calculado, hashGuardado.getBytes(StandardCharsets.US_ASCII));
    }

    /** Identificador aleatorio no adivinable, usado para las sesiones. */
    public static String token() {
        byte[] b = new byte[32];
        ALEATORIO.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
