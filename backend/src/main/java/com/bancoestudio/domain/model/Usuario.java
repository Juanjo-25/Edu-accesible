package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Usuario de la plataforma. Contiene las reglas de transición de roles.
 */
public class Usuario {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final Long id;
    private final String nombre;
    private final String email;
    private final String passwordHash;
    private Rol rol;
    private final Long universidadId;
    private final boolean activo;
    private final Instant creadoEn;

    public Usuario(Long id, String nombre, String email, String passwordHash, Rol rol,
                   Long universidadId, boolean activo, Instant creadoEn) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.universidadId = universidadId;
        this.activo = activo;
        this.creadoEn = creadoEn;
    }

    /** Todo registro público nace como ESTUDIANTE. */
    public static Usuario nuevoEstudiante(String nombre, String email, String passwordHash, Long universidadId) {
        String nombreValido = Validaciones.textoObligatorio(nombre, "nombre", 150);
        String emailValido = normalizarEmail(email);
        Validaciones.textoObligatorio(passwordHash, "passwordHash", 100);
        return new Usuario(null, nombreValido, emailValido, passwordHash, Rol.ROLE_ESTUDIANTE,
                universidadId, true, Instant.now());
    }

    public static String normalizarEmail(String email) {
        String limpio = Validaciones.textoObligatorio(email, "email", 180).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(limpio).matches()) {
            throw new ReglaNegocioException("El correo electrónico no tiene un formato válido");
        }
        return limpio;
    }

    /** El ADMIN_JEFE aprueba la postulación: solo un ESTUDIANTE puede convertirse en ASESOR. */
    public void convertirEnAsesor() {
        if (rol != Rol.ROLE_ESTUDIANTE) {
            throw new ReglaNegocioException("Solo un estudiante puede convertirse en asesor (rol actual: "
                    + rol.etiqueta() + ")");
        }
        this.rol = Rol.ROLE_ASESOR;
    }

    public void promoverASubAdmin() {
        if (rol == Rol.ROLE_ADMIN_JEFE) {
            throw new ReglaNegocioException("No se puede modificar el rol del Administrador Jefe");
        }
        if (rol == Rol.ROLE_SUB_ADMIN) {
            throw new ReglaNegocioException("El usuario ya es Sub-Administrador");
        }
        this.rol = Rol.ROLE_SUB_ADMIN;
    }

    /** Al revocar, vuelve a ASESOR si tiene perfil de tutoría; si no, a ESTUDIANTE. */
    public void revocarSubAdmin(boolean tienePerfilAsesor) {
        if (rol != Rol.ROLE_SUB_ADMIN) {
            throw new ReglaNegocioException("El usuario no es Sub-Administrador");
        }
        this.rol = tienePerfilAsesor ? Rol.ROLE_ASESOR : Rol.ROLE_ESTUDIANTE;
    }

    public boolean puedeModerar() {
        return rol.puedeModerarContenido();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    public Long getUniversidadId() {
        return universidadId;
    }

    public boolean isActivo() {
        return activo;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario otro)) {
            return false;
        }
        return id != null && Objects.equals(id, otro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
