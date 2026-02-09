package es.campusfp.webapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Usuario - Representa un usuario del sistema
 * Roles: ADMIN, MEDICO, RECEPCION
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "pacientes")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolUsuario rol;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Relación OneToMany con Paciente
    @OneToMany(mappedBy = "medico", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<Paciente> pacientes = new ArrayList<>();

    /**
     * Verifica si la contraseña proporcionada coincide con el hash almacenado
     */
    public boolean verificarPassword(String passwordPlano) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(passwordPlano, this.passwordHash);
    }

    /**
     * Establece la contraseña cifrándola con BCrypt
     */
    public void setPassword(String passwordPlano) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        this.passwordHash = encoder.encode(passwordPlano);
    }

    /**
     * Método de ciclo de vida - se ejecuta antes de persistir
     */
    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.activo == null) {
            this.activo = true;
        }
    }

    /**
     * Verifica si el usuario es administrador
     */
    public boolean isAdmin() {
        return this.rol == RolUsuario.ADMIN;
    }

    /**
     * Verifica si el usuario es médico
     */
    public boolean isMedico() {
        return this.rol == RolUsuario.MEDICO;
    }

    /**
     * Verifica si el usuario es personal de recepción
     */
    public boolean isRecepcion() {
        return this.rol == RolUsuario.RECEPCION;
    }
}
