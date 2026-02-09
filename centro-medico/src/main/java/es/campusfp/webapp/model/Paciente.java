package es.campusfp.webapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad Paciente - Representa un paciente del centro médico
 * Cada paciente está asignado a un médico (Usuario con rol MEDICO)
 */
@Entity
@Table(name = "pacientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "medico")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 15)
    private String dni;

    @Column(length = 20)
    private String telefono;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(columnDefinition = "TEXT")
    private String historial;

    // Relación ManyToOne con Usuario (médico asignado)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id", referencedColumnName = "id")
    private Usuario medico;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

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
     * Obtiene el nombre completo del paciente
     */
    public String getNombreCompleto() {
        return this.nombre + " " + this.apellidos;
    }

    /**
     * Obtiene el nombre del médico asignado de forma segura.
     * Evita LazyInitializationException comprobando si la asociación está inicializada.
     */
    public String getNombreMedico() {
        if (this.medico == null) {
            return "Sin asignar";
        }
        // Si la asociación lazy no está inicializada, devolvemos un valor por defecto
        if (!Hibernate.isInitialized(this.medico)) {
            return "Sin asignar";
        }
        return this.medico.getNombre();
    }

    /**
     * Calcula la edad del paciente
     */
    public Integer getEdad() {
        if (this.fechaNacimiento == null) {
            return null;
        }
        return LocalDate.now().getYear() - this.fechaNacimiento.getYear();
    }
}