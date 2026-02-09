package es.campusfp.webapp.repository;

import es.campusfp.webapp.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Paciente
 * Proporciona métodos de acceso a datos para pacientes
 *
 * He añadido consultas con JOIN FETCH para cargar también la relación "medico"
 * cuando se necesitan los datos del médico en la vista, evitando LazyInitializationException.
 */
@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    /**
     * Busca todos los pacientes asignados a un médico específico
     * Usado por médicos para ver solo sus pacientes
     */
    List<Paciente> findByMedicoId(Long medicoId);

    /**
     * Busca un paciente por su DNI
     */
    Optional<Paciente> findByDni(String dni);

    /**
     * Busca todos los pacientes activos
     */
    List<Paciente> findByActivoTrue();

    /**
     * Busca pacientes activos por médico
     */
    List<Paciente> findByMedicoIdAndActivoTrue(Long medicoId);

    /**
     * Busca pacientes por nombre o apellidos (búsqueda parcial)
     */
    @Query("SELECT p FROM Paciente p WHERE " +
            "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "LOWER(p.apellidos) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Paciente> buscarPorNombreOApellidos(@Param("termino") String termino);

    /**
     * Cuenta pacientes por médico
     */
    long countByMedicoId(Long medicoId);

    /**
     * Verifica si existe un paciente con el DNI dado
     */
    boolean existsByDni(String dni);

    /**
     * Obtiene pacientes con historial médico registrado
     */
    @Query("SELECT p FROM Paciente p WHERE p.historial IS NOT NULL AND p.historial != ''")
    List<Paciente> findPacientesConHistorial();

    /* =========================
       MÉTODOS ADICIONALES (FETCH JOIN)
       =========================
       Estas consultas cargan también la asociación p.medico (LEFT JOIN FETCH p.medico),
       de modo que al renderizar las vistas que acceden a paciente.nombreMedico no se
       provoque LazyInitializationException cuando la session de Hibernate ya esté cerrada.
    */

    /**
     * Obtener todos los pacientes y cargar el médico (si tiene)
     */
    @Query("SELECT p FROM Paciente p LEFT JOIN FETCH p.medico")
    List<Paciente> findAllWithMedico();

    /**
     * Obtener todos los pacientes activos y cargar el médico
     */
    @Query("SELECT p FROM Paciente p LEFT JOIN FETCH p.medico WHERE p.activo = true")
    List<Paciente> findByActivoTrueWithMedico();

    /**
     * Obtener pacientes de un médico concreto y cargar el médico (útil para vistas de médico)
     */
    @Query("SELECT p FROM Paciente p LEFT JOIN FETCH p.medico WHERE p.medico.id = :medicoId")
    List<Paciente> findByMedicoIdWithMedico(@Param("medicoId") Long medicoId);

    /**
     * Obtener pacientes activos de un médico concreto y cargar el médico
     */
    @Query("SELECT p FROM Paciente p LEFT JOIN FETCH p.medico WHERE p.medico.id = :medicoId AND p.activo = true")
    List<Paciente> findByMedicoIdAndActivoTrueWithMedico(@Param("medicoId") Long medicoId);

    /**
     * Buscar por nombre o apellidos y cargar el médico
     */
    @Query("SELECT p FROM Paciente p LEFT JOIN FETCH p.medico WHERE " +
            "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "LOWER(p.apellidos) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Paciente> buscarPorNombreOApellidosWithMedico(@Param("termino") String termino);

    /**
     * Obtener un paciente concreto cargando también el médico
     */
    @Query("SELECT p FROM Paciente p LEFT JOIN FETCH p.medico WHERE p.id = :id")
    Optional<Paciente> findByIdWithMedico(@Param("id") Long id);
}