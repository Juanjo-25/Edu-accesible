package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.AsesorDisponible;
import com.bancoestudio.domain.model.Moneda;
import com.bancoestudio.domain.model.SolicitudAsesorDetalle;
import com.bancoestudio.domain.model.TipoContacto;
import com.bancoestudio.domain.model.UrlDescarga;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface AsesorUseCase {

    /** Un ESTUDIANTE se postula para ser ASESOR. */
    SolicitudAsesorDetalle postularse(PostulacionCommand command);

    Optional<SolicitudAsesorDetalle> obtenerMiUltimaSolicitud(Long usuarioId);

    AsesorDisponible obtenerMiPerfil(Long usuarioId);

    AsesorDisponible actualizarMiPerfil(ActualizarPerfilCommand command);

    /** Tarjetas públicas de asesores verificados que dictan una materia. */
    List<AsesorDisponible> listarAsesoresDeMateria(Long materiaId);

    /** ASESOR: publica o reemplaza su hoja de vida (PDF de máximo 5 MB). */
    AsesorDisponible subirMiCv(Long usuarioId, ArchivoEntrante archivo);

    /** ASESOR: retira su hoja de vida. No falla si no tenía una. */
    AsesorDisponible eliminarMiCv(Long usuarioId);

    /**
     * URL firmada y temporal de la hoja de vida de un asesor visible (o la propia, aunque el perfil esté oculto).
     */
    UrlDescarga obtenerUrlCv(Long asesorId, Long solicitanteId, boolean comoAdjunto);

    record PostulacionCommand(Long usuarioId, String descripcion, BigDecimal tarifaHora, Moneda moneda,
                              TipoContacto tipoContacto, String contacto, Set<Long> materiaIds) {
    }

    record ActualizarPerfilCommand(Long usuarioId, String descripcion, BigDecimal tarifaHora, Moneda moneda,
                                   TipoContacto tipoContacto, String contacto, Set<Long> materiaIds,
                                   boolean activo) {
    }
}
