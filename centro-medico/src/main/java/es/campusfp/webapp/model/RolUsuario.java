package es.campusfp.webapp.model;

/**
 * Enum RolUsuario - Define los roles del sistema
 * ADMIN: Acceso total al sistema
 * MEDICO: Gestiona sus propios pacientes
 * RECEPCION: Solo consulta pacientes
 */
public enum RolUsuario {
    ADMIN("Administrador"),
    MEDICO("Médico"),
    RECEPCION("Recepción");

    private final String displayName;

    RolUsuario(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Obtiene el rol con el prefijo ROLE_ para Spring Security
     */
    public String getRoleWithPrefix() {
        return "ROLE_" + this.name();
    }
}
