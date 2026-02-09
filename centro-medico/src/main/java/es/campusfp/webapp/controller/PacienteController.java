package es.campusfp.webapp.controller;

import es.campusfp.webapp.model.Paciente;
import es.campusfp.webapp.model.Usuario;
import es.campusfp.webapp.service.CustomUserDetailsService;
import es.campusfp.webapp.service.PacienteService;
import es.campusfp.webapp.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador para gestión de pacientes
 * Implementa CRUD con restricciones por rol
 */
@Controller
@RequestMapping("/pacientes")
@RequiredArgsConstructor
@Slf4j
public class PacienteController {

    private final PacienteService pacienteService;
    private final UsuarioService usuarioService;
    private final CustomUserDetailsService userDetailsService;

    /**
     * Lista de pacientes
     * ADMIN y RECEPCION ven todos
     * MEDICO solo ve sus pacientes
     */
    @GetMapping({"", "/", "/lista"})
    public String listarPacientes(Model model, Authentication authentication) {
        log.debug("Listando pacientes para usuario: {}", authentication.getName());

        Usuario usuario = userDetailsService.getUsuario(authentication.getName());
        List<Paciente> pacientes;

        if (usuario.isMedico()) {
            // Médico solo ve sus pacientes
            pacientes = pacienteService.obtenerActivosPorMedico(usuario.getId());
            model.addAttribute("titulo", "Mis Pacientes");
        } else {
            // Admin y Recepción ven todos
            pacientes = pacienteService.obtenerActivos();
            model.addAttribute("titulo", "Todos los Pacientes");
        }

        model.addAttribute("pacientes", pacientes);
        model.addAttribute("usuario", usuario);

        return "productos/lista";
    }

    /**
     * Ver detalle de un paciente
     */
    @GetMapping("/ver/{id}")
    public String verPaciente(@PathVariable Long id, Model model, Authentication authentication, 
                              RedirectAttributes redirectAttributes) {
        log.debug("Viendo paciente ID: {}", id);

        Usuario usuario = userDetailsService.getUsuario(authentication.getName());
        Paciente paciente = pacienteService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        // Verificar permisos
        if (!pacienteService.puedeAcceder(paciente, usuario)) {
            log.warn("Usuario {} intentó acceder a paciente sin permisos", usuario.getUsername());
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para ver este paciente");
            return "redirect:/pacientes";
        }

        model.addAttribute("paciente", paciente);
        model.addAttribute("usuario", usuario);

        return "productos/detalle";
    }

    /**
     * Formulario para crear nuevo paciente
     * ADMIN y MEDICO
     */
    @GetMapping("/nuevo")
    public String nuevoPacienteForm(Model model, Authentication authentication) {
        log.debug("Mostrando formulario de nuevo paciente");

        Usuario usuario = userDetailsService.getUsuario(authentication.getName());
        Paciente paciente = new Paciente();

        // Si es médico, pre-asignar el paciente a él mismo
        if (usuario.isMedico()) {
            paciente.setMedico(usuario);
        }

        model.addAttribute("paciente", paciente);
        model.addAttribute("usuario", usuario);
        model.addAttribute("medicos", usuarioService.obtenerMedicos());

        return "productos/formulario";
    }

    /**
     * Crear nuevo paciente
     * ADMIN y MEDICO
     */
    @PostMapping("/crear")
    public String crearPaciente(@ModelAttribute Paciente paciente, 
                                BindingResult result,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        log.info("Creando nuevo paciente: {} {}", paciente.getNombre(), paciente.getApellidos());

        if (result.hasErrors()) {
            return "productos/formulario";
        }

        try {
            Usuario usuario = userDetailsService.getUsuario(authentication.getName());

            // Si es médico y no tiene médico asignado, asignarse a sí mismo
            if (usuario.isMedico() && paciente.getMedico() == null) {
                paciente.setMedico(usuario);
            }

            pacienteService.crearPaciente(paciente);
            redirectAttributes.addFlashAttribute("success", "Paciente creado exitosamente");
            return "redirect:/pacientes";
        } catch (Exception e) {
            log.error("Error al crear paciente", e);
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/pacientes/nuevo";
        }
    }

    /**
     * Formulario para editar paciente
     * ADMIN y MEDICO (solo sus pacientes)
     */
    @GetMapping("/editar/{id}")
    public String editarPacienteForm(@PathVariable Long id, Model model, 
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        log.debug("Mostrando formulario de edición para paciente ID: {}", id);

        Usuario usuario = userDetailsService.getUsuario(authentication.getName());
        Paciente paciente = pacienteService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        // Verificar permisos de edición
        if (usuario.isMedico()) {
            if (paciente.getMedico() == null || !paciente.getMedico().getId().equals(usuario.getId())) {
                log.warn("Médico {} intentó editar paciente que no es suyo", usuario.getUsername());
                redirectAttributes.addFlashAttribute("error", "No tiene permisos para editar este paciente");
                return "redirect:/pacientes";
            }
        }

        model.addAttribute("paciente", paciente);
        model.addAttribute("usuario", usuario);
        model.addAttribute("medicos", usuarioService.obtenerMedicos());

        return "productos/formulario";
    }

    /**
     * Actualizar paciente
     * ADMIN y MEDICO (solo sus pacientes)
     */
    @PostMapping("/actualizar/{id}")
    public String actualizarPaciente(@PathVariable Long id,
                                      @ModelAttribute Paciente paciente,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        log.info("Actualizando paciente ID: {}", id);

        try {
            Usuario usuario = userDetailsService.getUsuario(authentication.getName());
            pacienteService.actualizarPaciente(id, paciente, usuario);
            redirectAttributes.addFlashAttribute("success", "Paciente actualizado exitosamente");
            return "redirect:/pacientes";
        } catch (SecurityException e) {
            log.error("Error de permisos al actualizar paciente", e);
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para modificar este paciente");
            return "redirect:/pacientes";
        } catch (Exception e) {
            log.error("Error al actualizar paciente", e);
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/pacientes/editar/" + id;
        }
    }

    /**
     * Eliminar paciente (solo ADMIN)
     */
    @PostMapping("/eliminar/{id}")
    public String eliminarPaciente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Eliminando paciente ID: {}", id);

        try {
            pacienteService.eliminarPaciente(id);
            redirectAttributes.addFlashAttribute("success", "Paciente eliminado exitosamente");
        } catch (Exception e) {
            log.error("Error al eliminar paciente", e);
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }

        return "redirect:/pacientes";
    }
}
