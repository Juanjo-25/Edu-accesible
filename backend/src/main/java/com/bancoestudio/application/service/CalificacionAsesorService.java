package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.CalificacionAsesor;
import com.bancoestudio.domain.model.CalificacionDetalle;
import com.bancoestudio.domain.model.CalificacionesAsesor;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.CalificacionAsesorUseCase;
import com.bancoestudio.domain.port.out.CalificacionAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CalificacionAsesorService implements CalificacionAsesorUseCase {

    private static final Logger log = LoggerFactory.getLogger(CalificacionAsesorService.class);

    private final CalificacionAsesorRepositoryPort calificaciones;
    private final PerfilAsesorRepositoryPort perfiles;
    private final UsuarioRepositoryPort usuarios;

    public CalificacionAsesorService(CalificacionAsesorRepositoryPort calificaciones,
                                     PerfilAsesorRepositoryPort perfiles, UsuarioRepositoryPort usuarios) {
        this.calificaciones = calificaciones;
        this.perfiles = perfiles;
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public CalificacionesAsesor listar(Long asesorId) {
        if (!perfiles.existePorUsuarioId(asesorId)) {
            throw RecursoNoEncontradoException.de("Asesor", asesorId);
        }
        List<CalificacionAsesor> lista = calificaciones.listarPorAsesor(asesorId);
        Map<Long, Usuario> autores = usuarios.buscarPorIds(
                        lista.stream().map(CalificacionAsesor::getEstudianteId).distinct().toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        return CalificacionesAsesor.de(lista.stream()
                .map(c -> CalificacionDetalle.de(c, nombreDe(autores.get(c.getEstudianteId()))))
                .toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CalificacionDetalle> obtenerMia(Long asesorId, Long estudianteId) {
        Usuario estudiante = buscarUsuario(estudianteId);
        return calificaciones.buscarPorAsesorYEstudiante(asesorId, estudianteId)
                .map(c -> CalificacionDetalle.de(c, estudiante.getNombre()));
    }

    @Override
    @Transactional
    public CalificacionDetalle calificar(CalificarCommand command) {
        Usuario estudiante = buscarUsuario(command.estudianteId());
        PerfilAsesor perfil = perfiles.buscarPorUsuarioId(command.asesorId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Asesor", command.asesorId()));
        if (!perfil.esVisiblePara(usuarios.buscarPorId(command.asesorId()).orElse(null))) {
            throw new ReglaNegocioException("Este asesor no está recibiendo calificaciones en este momento");
        }
        CalificacionAsesor calificacion = calificaciones
                .buscarPorAsesorYEstudiante(command.asesorId(), estudiante.getId())
                .map(existente -> {
                    existente.actualizar(command.puntuacion(), command.comentario());
                    return existente;
                })
                .orElseGet(() -> CalificacionAsesor.nueva(command.asesorId(), estudiante.getId(),
                        command.puntuacion(), command.comentario()));
        CalificacionAsesor guardada = calificaciones.guardar(calificacion);
        return CalificacionDetalle.de(guardada, estudiante.getNombre());
    }

    @Override
    @Transactional
    public void eliminarMia(Long asesorId, Long estudianteId) {
        CalificacionAsesor calificacion = calificaciones.buscarPorAsesorYEstudiante(asesorId, estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No has calificado a este asesor"));
        calificaciones.eliminar(calificacion.getId());
    }

    @Override
    @Transactional
    public void eliminarComoModerador(Long calificacionId, Long moderadorId) {
        CalificacionAsesor calificacion = calificaciones.buscarPorId(calificacionId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Calificación", calificacionId));
        calificaciones.eliminar(calificacion.getId());
        log.info("Calificación {} del asesor {} eliminada por el moderador {}", calificacionId,
                calificacion.getAsesorId(), moderadorId);
    }

    private static String nombreDe(Usuario usuario) {
        return usuario == null ? null : usuario.getNombre();
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", usuarioId));
    }
}
