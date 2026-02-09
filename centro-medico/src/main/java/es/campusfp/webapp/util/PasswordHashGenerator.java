package es.campusfp.webapp.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utilidad para generar hashes de contraseñas BCrypt
 * Ejecutar esta clase para generar hashes de las contraseñas
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "password123";

        System.out.println("=".repeat(60));
        System.out.println("GENERADOR DE HASHES BCRYPT");
        System.out.println("=".repeat(60));
        System.out.println();
        System.out.println("Contraseña: " + password);
        System.out.println();
        System.out.println("Hash BCrypt generado:");
        System.out.println(encoder.encode(password));
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("Copie este hash y úselo en la base de datos");
        System.out.println("=".repeat(60));

        // Generar múltiples hashes para verificar
        System.out.println("\nOtros hashes válidos de la misma contraseña:");
        for (int i = 0; i < 3; i++) {
            System.out.println((i+1) + ". " + encoder.encode(password));
        }

        // Verificar que el hash funciona
        String testHash = "$2a$10$N9qo8uLOickgx2ZMRZoMye1J8HZn6SQqCxGmhPp9lL1fJXlQPRZ.i";
        System.out.println("\n" + "=".repeat(60));
        System.out.println("VERIFICACIÓN");
        System.out.println("=".repeat(60));
        System.out.println("Hash a verificar: " + testHash);
        System.out.println("¿Coincide con 'password123'? " + encoder.matches(password, testHash));
    }
}