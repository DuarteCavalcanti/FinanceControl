package service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordService {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;

    public static String createHash(String password) {
        // Cada senha recebe um valor aleatório (salt). Senhas iguais geram resultados diferentes.
        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        byte[] hash = calculateHash(password, salt, ITERATIONS);

        // Base64 permite guardar os bytes como texto. Os dois pontos separam os três campos.
        return ITERATIONS + ":"
            + Base64.getEncoder().encodeToString(salt) + ":"
            + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean checkPassword(String password, String savedHash) {
        if (password == null || savedHash == null) {
            return false;
        }

        try {
            String[] parts = savedHash.split(":");

            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);

            if (iterations < ITERATIONS || iterations > 2000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

            if (salt.length != 16 || expectedHash.length != 32) {
                return false;
            }

            // Repetimos o cálculo com o salt salvo e comparamos os resultados.
            byte[] actualHash = calculateHash(password, salt, iterations);

            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] calculateHash(String password, byte[] salt, int iterations) {
        // O Java aplica PBKDF2 várias vezes. O banco guarda o resultado, sem a senha original.
        PBEKeySpec specification =
            new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to protect the password.", e);
        } finally {
            specification.clearPassword();
        }
    }
}

