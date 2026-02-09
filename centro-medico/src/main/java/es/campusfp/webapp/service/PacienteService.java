package es.campusfp.webapp.service;

import es.campusfp.webapp.model.Paciente;
import es.campusfp.webapp.model.Usuario;
import es.campusfp.webapp.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestión de pacientes
 * Implementa lógica de negocio y restricciones por rol
 *
 * Cambios realizados:
 * - Ahora usamos los métodos del repositorio que cargan también la relación "medico"
 *   (consultas con JOIN FETCH) cuando los datos se van a enviar a las vistas.
 *   Esto evita LazyInitializationException al renderizar plantillas Thymeleaf.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    /**
     * CREATE - Crear un nuevo paciente
     * ADMIN y MEDICO pueden crear
     */
    @Transactional
    public Paciente crearPaciente(Paciente paciente) {
        log.info("Creando nuevo paciente: {} {}", paciente.getNombre(), paciente.getApellidos());

        // Verificar que el DNI no existe
        if (pacienteRepository.existsByDni(paciente.getDni())) {
            throw new IllegalArgumentException("Ya existe un paciente con DNI: " + paciente.getDni());
        }

        paciente.setFechaCreacion(LocalDateTime.now());
        paciente.setActivo(true);

        return pacienteRepository.save(paciente);
    }

    /**
     * READ - Obtener todos los pacientes
     * ADMIN y RECEPCION pueden ver todos
     * Usamos findAllWithMedico() para cargar también la relación medico.
     */
    @Transactional(readOnly = true)
    public List<Paciente> obtenerTodos() {
        log.debug("Obteniendo todos los pacientes (con médico)");
        return pacienteRepository.findAllWithMedico();
    }

    /**
     * READ - Obtener pacientes activos
     */
    @Transactional(readOnly = true)
    public List<Paciente> obtenerActivos() {
        log.debug("Obteniendo pacientes activos (con médico)");
        return pacienteRepository.findByActivoTrueWithMedico();
    }

    /**
     * READ - Obtener pacientes por médico
     * MEDICO solo ve sus propios pacientes
     */
    @Transactional(readOnly = true)
    public List<Paciente> obtenerPorMedico(Long medicoId) {
        log.debug("Obteniendo pacientes del médico ID: {}", medicoId);
        return pacienteRepository.findByMedicoIdWithMedico(medicoId);
    }

    /**
     * READ - Obtener pacientes activos por médico
     */
    @Transactional(readOnly = true)
    public List<Paciente> obtenerActivosPorMedico(Long medicoId) {
        log.debug("Obteniendo pacientes activos del médico ID: {}", medicoId);
        return pacienteRepository.findByMedicoIdAndActivoTrueWithMedico(medicoId);
    }

    /**
     * READ - Obtener paciente por ID
     */
    @Transactional(readOnly = true)
    public Optional<Paciente> obtenerPorId(Long id) {
        log.debug("Obteniendo paciente por ID: {}", id);
        // cargar también el médico si existe
        return pacienteRepository.findByIdWithMedico(id);
    }

    /**
     * READ - Obtener paciente por DNI
     */
    @Transactional(readOnly = true)
    public Optional<Paciente> obtenerPorDni(String dni) {
        log.debug("Obteniendo paciente por DNI: {}", dni);
        return pacienteRepository.findByDni(dni);
    }

    /**
     * READ - Buscar pacientes por nombre o apellidos
     */
    @Transactional(readOnly = true)
    public List<Paciente> buscarPorNombre(String termino) {
        log.debug("Buscando pacientes por: {}", termino);
        return pacienteRepository.buscarPorNombreOApellidosWithMedico(termino);
    }

    /**
     * UPDATE - Actualizar paciente existente
     * ADMIN puede actualizar cualquiera
     * MEDICO solo puede actualizar sus propios pacientes
     */
    @Transactional
    public Paciente actualizarPaciente(Long id, Paciente pacienteActualizado, Usuario usuarioActual) {
        log.info("Actualizando paciente ID: {}", id);

        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado: " + id));

        // Verificar permisos si es médico
        if (usuarioActual.isMedico()) {
            if (paciente.getMedico() == null || !paciente.getMedico().getId().equals(usuarioActual.getId())) {
                throw new SecurityException("No tiene permisos para modificar este paciente");
            }
        }

        // Actualizar campos
        if (pacienteActualizado.getNombre() != null) {
            paciente.setNombre(pacienteActualizado.getNombre());
        }
        if (pacienteActualizado.getApellidos() != null) {
            paciente.setApellidos(pacienteActualizado.getApellidos());
        }
        if (pacienteActualizado.getDni() != null && !pacienteActualizado.getDni().equals(paciente.getDni())) {
            if (pacienteRepository.existsByDni(pacienteActualizado.getDni())) {
                throw new IllegalArgumentException("El DNI ya existe");
            }
            paciente.setDni(pacienteActualizado.getDni());
        }
        if (pacienteActualizado.getTelefono() != null) {
            paciente.setTelefono(pacienteActualizado.getTelefono());
        }
        if (pacienteActualizado.getFechaNacimiento() != null) {
            paciente.setFechaNacimiento(pacienteActualizado.getFechaNacimiento());
        }
        if (pacienteActualizado.getHistorial() != null) {
            paciente.setHistorial(pacienteActualizado.getHistorial());
        }
        if (pacienteActualizado.getMedico() != null) {
            paciente.setMedico(pacienteActualizado.getMedico());
        }
        if (pacienteActualizado.getActivo() != null) {
            paciente.setActivo(pacienteActualizado.getActivo());
        }

        return pacienteRepository.save(paciente);
    }

    /**
     * DELETE - Eliminar paciente (desactivar)
     * Solo ADMIN
     */
    @Transactional
    public void eliminarPaciente(Long id) {
        log.info("Desactivando paciente ID: {}", id);

        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado: " + id));

        // No eliminar físicamente, solo desactivar
        paciente.setActivo(false);
        pacienteRepository.save(paciente);
    }

    /**
     * DELETE - Eliminar permanentemente
     * Solo ADMIN (usar con precaución)
     */
    @Transactional
    public void eliminarPermanentemente(Long id) {
        log.warn("Eliminando permanentemente paciente ID: {}", id);
        pacienteRepository.deleteById(id);
    }

    /**
     * Contar pacientes por médico
     */
    @Transactional(readOnly = true)
    public long contarPorMedico(Long medicoId) {
        return pacienteRepository.countByMedicoId(medicoId);
    }

    /**
     * Verificar si un usuario puede acceder a un paciente
     */
    public boolean puedeAcceder(Paciente paciente, Usuario usuario) {
        // ADMIN y RECEPCION pueden acceder a todos
        if (usuario.isAdmin() || usuario.isRecepcion()) {
            return true;
        }

        // MEDICO solo puede acceder a sus pacientes
        if (usuario.isMedico()) {
            return paciente.getMedico() != null &&
                    paciente.getMedico().getId().equals(usuario.getId());
        }

        return false;
    }
}