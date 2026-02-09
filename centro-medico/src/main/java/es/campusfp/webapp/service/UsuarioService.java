package es.campusfp.webapp.service;

import es.campusfp.webapp.model.RolUsuario;
import es.campusfp.webapp.model.Usuario;
import es.campusfp.webapp.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestión de usuarios
 * CRUD completo - Solo accesible por ADMIN
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * CREATE - Crear un nuevo usuario
     * Solo ADMIN
     */
    @Transactional
    public Usuario crearUsuario(Usuario usuario) {
        log.info("Creando nuevo usuario: {}", usuario.getUsername());

        // Verificar que el username no existe
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalArgumentException("El username ya existe: " + usuario.getUsername());
        }

        // Verificar que el email no existe
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("El email ya existe: " + usuario.getEmail());
        }

        // Encriptar la contraseña si viene en texto plano
        if (usuario.getPasswordHash() != null && !usuario.getPasswordHash().startsWith("$2a$")) {
            usuario.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));
        }

        usuario.setFechaCreacion(LocalDateTime.now());
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    /**
     * READ - Obtener todos los usuarios
     * Solo ADMIN
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerTodos() {
        log.debug("Obteniendo todos los usuarios");
        return usuarioRepository.findAll();
    }

    /**
     * READ - Obtener usuarios activos
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerActivos() {
        log.debug("Obteniendo usuarios activos");
        return usuarioRepository.findByActivoTrue();
    }

    /**
     * READ - Obtener usuario por ID
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerPorId(Long id) {
        log.debug("Obteniendo usuario por ID: {}", id);
        return usuarioRepository.findById(id);
    }

    /**
     * READ - Obtener usuario por username
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerPorUsername(String username) {
        log.debug("Obteniendo usuario por username: {}", username);
        return usuarioRepository.findByUsername(username);
    }

    /**
     * READ - Obtener médicos activos
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerMedicos() {
        log.debug("Obteniendo todos los médicos activos");
        return usuarioRepository.findByRolAndActivoTrue(RolUsuario.MEDICO);
    }

    /**
     * READ - Obtener usuarios por rol
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerPorRol(RolUsuario rol) {
        log.debug("Obteniendo usuarios por rol: {}", rol);
        return usuarioRepository.findByRol(rol);
    }

    /**
     * UPDATE - Actualizar usuario existente
     * Solo ADMIN
     */
    @Transactional
    public Usuario actualizarUsuario(Long id, Usuario usuarioActualizado) {
        log.info("Actualizando usuario ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        // Actualizar campos
        if (usuarioActualizado.getNombre() != null) {
            usuario.setNombre(usuarioActualizado.getNombre());
        }
        if (usuarioActualizado.getEmail() != null && !usuarioActualizado.getEmail().equals(usuario.getEmail())) {
            if (usuarioRepository.existsByEmail(usuarioActualizado.getEmail())) {
                throw new IllegalArgumentException("El email ya existe");
            }
            usuario.setEmail(usuarioActualizado.getEmail());
        }
        if (usuarioActualizado.getRol() != null) {
            usuario.setRol(usuarioActualizado.getRol());
        }
        if (usuarioActualizado.getActivo() != null) {
            usuario.setActivo(usuarioActualizado.getActivo());
        }

        // Si se proporciona nueva contraseña
        if (usuarioActualizado.getPasswordHash() != null && 
            !usuarioActualizado.getPasswordHash().isEmpty() &&
            !usuarioActualizado.getPasswordHash().startsWith("$2a$")) {
            usuario.setPasswordHash(passwordEncoder.encode(usuarioActualizado.getPasswordHash()));
        }

        return usuarioRepository.save(usuario);
    }

    /**
     * UPDATE - Cambiar contraseña
     */
    @Transactional
    public void cambiarPassword(Long id, String nuevaPassword) {
        log.info("Cambiando contraseña para usuario ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);
    }

    /**
     * DELETE - Eliminar usuario (desactivar)
     * Solo ADMIN
     */
    @Transactional
    public void eliminarUsuario(Long id) {
        log.info("Desactivando usuario ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        // No eliminar físicamente, solo desactivar
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    /**
     * DELETE - Eliminar permanentemente (usar con precaución)
     * Solo ADMIN
     */
    @Transactional
    public void eliminarPermanentemente(Long id) {
        log.warn("Eliminando permanentemente usuario ID: {}", id);
        usuarioRepository.deleteById(id);
    }
}
