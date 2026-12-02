package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.SolicitudAsesorDetalle;
import com.bancoestudio.domain.model.Usuario;

import java.util.List;

/**
 * Administración general (exclusivo del ADMIN_JEFE).
 */
public interface AdministracionUseCase {

    List<SolicitudAsesorDetalle> listarSolicitudes(EstadoSolicitud estado);

    SolicitudAsesorDetalle aprobarSolicitud(Long solicitudId, Long adminId);

    SolicitudAsesorDetalle rechazarSolicitud(Long solicitudId, Long adminId, String motivo);

    List<Usuario> buscarUsuarios(String texto, Rol rol);

    Usuario promoverASubAdmin(Long usuarioId, Long adminId);

    Usuario revocarSubAdmin(Long usuarioId, Long adminId);
}
