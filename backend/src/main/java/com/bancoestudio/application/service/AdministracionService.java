package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.SolicitudAsesor;
import com.bancoestudio.domain.model.SolicitudAsesorDetalle;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.AdministracionUseCase;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.SolicitudAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AdministracionService implements AdministracionUseCase {

    private static final Logger log = LoggerFactory.getLogger(AdministracionService.class);
    private static final int LIMITE_USUARIOS = 50;

    private final UsuarioRepositoryPort usuarios;
    private final SolicitudAsesorRepositoryPort solicitudes;
    private final PerfilAsesorRepositoryPort perfiles;
    private final ResolutorMaterias resolutorMaterias;

    public AdministracionService(UsuarioRepositoryPort usuarios, SolicitudAsesorRepositoryPort solicitudes,
                                 PerfilAsesorRepositoryPort perfiles, MateriaRepositoryPort materias) {
        this.usuarios = usuarios;
        this.solicitudes = solicitudes;
        this.perfiles = perfiles;
        this.resolutorMaterias = new ResolutorMaterias(materias);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudAsesorDetalle> listarSolicitudes(EstadoSolicitud estado) {
        List<SolicitudAsesor> lista = solicitudes.listarPorEstado(estado == null ? EstadoSolicitud.PENDIENTE : estado);
        if (lista.isEmpty()) {
            return List.of();
        }
        Map<Long, Usuario> usuariosPorId = usuarios.buscarPorIds(
                        lista.stream().map(SolicitudAsesor::getUsuarioId).toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        Map<Long, Materia> materiasPorId = resolutorMaterias.mapa(
                lista.stream().map(SolicitudAsesor::getMateriaIds).toList());
        return lista.stream().map(s -> {
            Usuario u = usuariosPorId.get(s.getUsuarioId());
            return new SolicitudAsesorDetalle(s,
                    u == null ? "Usuario eliminado" : u.getNombre(),
                    u == null ? "" : u.getEmail(),
                    ResolutorMaterias.seleccionar(s.getMateriaIds(), materiasPorId));
        }).toList();
    }

    /**
     * Aprobación atómica: la solicitud pasa a APROBADA, el usuario a ROLE_ASESOR y se crea/actualiza su perfil.
     */
    @Override
    @Transactional
    public SolicitudAsesorDetalle aprobarSolicitud(Long solicitudId, Long adminId) {
        SolicitudAsesor solicitud = buscarSolicitud(solicitudId);
        Usuario usuario = buscarUsuario(solicitud.getUsuarioId());

        solicitud.aprobar(adminId);
        usuario.convertirEnAsesor();
        PerfilAsesor perfil = perfiles.buscarPorUsuarioId(usuario.getId())
                .map(existente -> {
                    existente.actualizar(solicitud.getDescripcion(), solicitud.getTarifa(), solicitud.getContacto(),
                            solicitud.getMateriaIds(), true);
                    return existente;
                })
                .orElseGet(() -> PerfilAsesor.desdeSolicitud(solicitud));

        SolicitudAsesor guardada = solicitudes.guardar(solicitud);
        usuarios.guardar(usuario);
        perfiles.guardar(perfil);
        log.info("Solicitud {} aprobada por admin {}: usuario {} ahora es ASESOR", solicitudId, adminId, usuario.getId());
        return detalle(guardada, usuario);
    }

    @Override
    @Transactional
    public SolicitudAsesorDetalle rechazarSolicitud(Long solicitudId, Long adminId, String motivo) {
        SolicitudAsesor solicitud = buscarSolicitud(solicitudId);
        Usuario usuario = buscarUsuario(solicitud.getUsuarioId());
        solicitud.rechazar(adminId, motivo);
        return detalle(solicitudes.guardar(solicitud), usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> buscarUsuarios(String texto, Rol rol) {
        String filtro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return usuarios.buscar(filtro, rol, LIMITE_USUARIOS);
    }

    @Override
    @Transactional
    public Usuario promoverASubAdmin(Long usuarioId, Long adminId) {
        verificarNoEsElMismo(usuarioId, adminId);
        Usuario usuario = buscarUsuario(usuarioId);
        usuario.promoverASubAdmin();
        log.info("Usuario {} promovido a SUB_ADMIN por admin {}", usuarioId, adminId);
        return usuarios.guardar(usuario);
    }

    @Override
    @Transactional
    public Usuario revocarSubAdmin(Long usuarioId, Long adminId) {
        verificarNoEsElMismo(usuarioId, adminId);
        Usuario usuario = buscarUsuario(usuarioId);
        usuario.revocarSubAdmin(perfiles.existePorUsuarioId(usuarioId));
        log.info("Permisos SUB_ADMIN revocados al usuario {} por admin {}", usuarioId, adminId);
        return usuarios.guardar(usuario);
    }

    private void verificarNoEsElMismo(Long usuarioId, Long adminId) {
        if (Objects.equals(usuarioId, adminId)) {
            throw new ReglaNegocioException("No puedes modificar tu propio rol");
        }
    }

    private SolicitudAsesorDetalle detalle(SolicitudAsesor solicitud, Usuario usuario) {
        return new SolicitudAsesorDetalle(solicitud, usuario.getNombre(), usuario.getEmail(),
                ResolutorMaterias.seleccionar(solicitud.getMateriaIds(),
                        resolutorMaterias.mapa(List.of(solicitud.getMateriaIds()))));
    }

    private SolicitudAsesor buscarSolicitud(Long solicitudId) {
        return solicitudes.buscarPorId(solicitudId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Solicitud", solicitudId));
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", usuarioId));
    }
}
