package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.ConflictoException;
import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.AsesorDisponible;
import com.bancoestudio.domain.model.Contacto;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.SolicitudAsesor;
import com.bancoestudio.domain.model.SolicitudAsesorDetalle;
import com.bancoestudio.domain.model.Tarifa;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.AsesorUseCase;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.SolicitudAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AsesorService implements AsesorUseCase {

    private final UsuarioRepositoryPort usuarios;
    private final SolicitudAsesorRepositoryPort solicitudes;
    private final PerfilAsesorRepositoryPort perfiles;
    private final MateriaRepositoryPort materias;
    private final ResolutorMaterias resolutorMaterias;

    public AsesorService(UsuarioRepositoryPort usuarios, SolicitudAsesorRepositoryPort solicitudes,
                         PerfilAsesorRepositoryPort perfiles, MateriaRepositoryPort materias) {
        this.usuarios = usuarios;
        this.solicitudes = solicitudes;
        this.perfiles = perfiles;
        this.materias = materias;
        this.resolutorMaterias = new ResolutorMaterias(materias);
    }

    @Override
    @Transactional
    public SolicitudAsesorDetalle postularse(PostulacionCommand command) {
        Usuario usuario = buscarUsuario(command.usuarioId());
        if (usuario.getRol() != Rol.ROLE_ESTUDIANTE) {
            throw new ReglaNegocioException("Solo los estudiantes pueden postularse como asesores (tu rol actual: "
                    + usuario.getRol().etiqueta() + ")");
        }
        if (solicitudes.existePendientePorUsuario(usuario.getId())) {
            throw new ConflictoException("Ya tienes una solicitud pendiente de revisión");
        }
        SolicitudAsesor solicitud = SolicitudAsesor.nueva(usuario.getId(), command.descripcion(),
                new Tarifa(command.tarifaHora(), command.moneda()),
                new Contacto(command.tipoContacto(), command.contacto()),
                command.materiaIds());
        List<Materia> materiasSolicitud = resolutorMaterias.resolverExistentes(solicitud.getMateriaIds());
        SolicitudAsesor guardada = solicitudes.guardar(solicitud);
        return new SolicitudAsesorDetalle(guardada, usuario.getNombre(), usuario.getEmail(), materiasSolicitud);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SolicitudAsesorDetalle> obtenerMiUltimaSolicitud(Long usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        return solicitudes.buscarUltimaPorUsuario(usuarioId).map(s -> new SolicitudAsesorDetalle(
                s, usuario.getNombre(), usuario.getEmail(),
                ResolutorMaterias.seleccionar(s.getMateriaIds(), resolutorMaterias.mapa(List.of(s.getMateriaIds())))));
    }

    @Override
    @Transactional(readOnly = true)
    public AsesorDisponible obtenerMiPerfil(Long usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        PerfilAsesor perfil = perfiles.buscarPorUsuarioId(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Aún no tienes un perfil de asesor"));
        return new AsesorDisponible(perfil, usuario.getNombre(),
                resolutorMaterias.resolverExistentes(perfil.getMateriaIds()));
    }

    @Override
    @Transactional
    public AsesorDisponible actualizarMiPerfil(ActualizarPerfilCommand command) {
        Usuario usuario = buscarUsuario(command.usuarioId());
        if (usuario.getRol() != Rol.ROLE_ASESOR) {
            throw new ReglaNegocioException("Solo un asesor verificado puede editar su perfil de tutoría");
        }
        PerfilAsesor perfil = perfiles.buscarPorUsuarioId(usuario.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Aún no tienes un perfil de asesor"));
        perfil.actualizar(command.descripcion(), new Tarifa(command.tarifaHora(), command.moneda()),
                new Contacto(command.tipoContacto(), command.contacto()), command.materiaIds(), command.activo());
        List<Materia> materiasPerfil = resolutorMaterias.resolverExistentes(perfil.getMateriaIds());
        PerfilAsesor guardado = perfiles.guardar(perfil);
        return new AsesorDisponible(guardado, usuario.getNombre(), materiasPerfil);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsesorDisponible> listarAsesoresDeMateria(Long materiaId) {
        if (materias.buscarPorId(materiaId).isEmpty()) {
            throw RecursoNoEncontradoException.de("Materia", materiaId);
        }
        List<PerfilAsesor> perfilesActivos = perfiles.listarActivosPorMateria(materiaId);
        if (perfilesActivos.isEmpty()) {
            return List.of();
        }
        Map<Long, Usuario> asesores = usuarios.buscarPorIds(
                        perfilesActivos.stream().map(PerfilAsesor::getUsuarioId).toList()).stream()
                .filter(u -> u.getRol() == Rol.ROLE_ASESOR && u.isActivo())
                .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        Map<Long, Materia> materiasPorId = resolutorMaterias.mapa(
                perfilesActivos.stream().map(PerfilAsesor::getMateriaIds).toList());
        return perfilesActivos.stream()
                .filter(p -> asesores.containsKey(p.getUsuarioId()))
                .map(p -> new AsesorDisponible(p, asesores.get(p.getUsuarioId()).getNombre(),
                        ResolutorMaterias.seleccionar(p.getMateriaIds(), materiasPorId)))
                .sorted(Comparator.comparing(AsesorDisponible::nombre))
                .toList();
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", usuarioId));
    }
}
