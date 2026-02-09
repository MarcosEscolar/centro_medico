package es.campusfp.webapp.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordVerifier {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String storedHash = "$2a$10$rO9Y4WmXGzrSRPbRBfNziu5YvhQGkGvG8zqHjJGQDPCCPPCPPCPPu"; // copia desde tu log
        System.out.println("matches password123 ? " + encoder.matches("password123", storedHash));
    }
}