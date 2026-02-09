package es.campusfp.webapp.service;

import es.campusfp.webapp.model.Usuario;
import es.campusfp.webapp.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de autenticación personalizado para Spring Security
 * Carga los usuarios desde la base de datos
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Carga un usuario por su nombre de usuario
     * Método requerido por Spring Security para la autenticación
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("=== DEBUG CustomUserDetailsService ===");
        System.out.println("Buscando usuario en BD: " + username);

        log.debug("Intentando cargar usuario: {}", username);

        // Buscar el usuario en la base de datos
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> {
                    System.out.println("❌ ERROR: Usuario NO encontrado en BD: " + username);
                    log.error("Usuario no encontrado: {}", username);
                    return new UsernameNotFoundException("Usuario no encontrado: " + username);
                });

        // DEBUG: Mostrar información del usuario encontrado
        System.out.println("✅ Usuario encontrado en BD:");
        System.out.println("   - ID: " + usuario.getId());
        System.out.println("   - Username: " + usuario.getUsername());
        System.out.println("   - Email: " + usuario.getEmail());
        System.out.println("   - Hash almacenado: " + usuario.getPasswordHash());
        System.out.println("   - Longitud hash: " + usuario.getPasswordHash().length());
        System.out.println("   - Rol: " + usuario.getRol());
        System.out.println("   - Activo: " + usuario.getActivo());

        // Verificar si el usuario está activo
        if (!usuario.getActivo()) {
            System.out.println("❌ ERROR: Usuario INACTIVO: " + username);
            log.error("Usuario inactivo: {}", username);
            throw new UsernameNotFoundException("Usuario inactivo: " + username);
        }

        log.debug("Usuario encontrado: {} con rol: {}", username, usuario.getRol());

        // Convertir el rol a GrantedAuthority
        List<GrantedAuthority> authorities = new ArrayList<>();
        String authority = "ROLE_" + usuario.getRol().name();
        authorities.add(new SimpleGrantedAuthority(authority));

        System.out.println("   - Authority creada: " + authority);
        System.out.println("=== FIN DEBUG ===");

        // Retornar UserDetails de Spring Security
        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPasswordHash())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!usuario.getActivo())
                .build();
    }

    /**
     * Obtiene el usuario completo por username
     */
    @Transactional(readOnly = true)
    public Usuario getUsuario(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }
}