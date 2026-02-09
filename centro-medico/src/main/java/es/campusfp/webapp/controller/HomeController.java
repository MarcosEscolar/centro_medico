package es.campusfp.webapp.controller;

import es.campusfp.webapp.model.Usuario;
import es.campusfp.webapp.service.CustomUserDetailsService;
import es.campusfp.webapp.service.PacienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador principal de la aplicación
 * Gestiona login, logout y dashboard
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final CustomUserDetailsService userDetailsService;
    private final PacienteService pacienteService;

    /**
     * Página de inicio - redirige según autenticación
     */
    @GetMapping("/")
    public String index() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/dashboard";
        }
        
        return "redirect:/login";
    }

    /**
     * Página de login personalizada
     */
    @GetMapping("/login")
    public String login() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // Si ya está autenticado, redirigir al dashboard
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/dashboard";
        }
        
        return "login";
    }

    /**
     * Dashboard principal - muestra información según el rol
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        log.debug("Accediendo al dashboard - Usuario: {}", authentication.getName());

        // Obtener el usuario actual
        Usuario usuario = userDetailsService.getUsuario(authentication.getName());
        model.addAttribute("usuario", usuario);

        // Agregar información específica según el rol
        switch (usuario.getRol()) {
            case ADMIN:
                model.addAttribute("totalPacientes", pacienteService.obtenerTodos().size());
                break;
            case MEDICO:
                long numPacientes = pacienteService.contarPorMedico(usuario.getId());
                model.addAttribute("misPacientes", numPacientes);
                break;
            case RECEPCION:
                model.addAttribute("totalPacientes", pacienteService.obtenerActivos().size());
                break;
        }

        return "dashboard";
    }

    /**
     * Página de acceso denegado
     */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado(Model model, Authentication authentication) {
        if (authentication != null) {
            Usuario usuario = userDetailsService.getUsuario(authentication.getName());
            model.addAttribute("usuario", usuario);
        }
        return "acceso-denegado";
    }
}
