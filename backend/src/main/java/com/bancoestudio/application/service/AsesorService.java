package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.ConflictoException;
import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.AsesorDisponible;
import com.bancoestudio.domain.model.Contacto;
import com.bancoestudio.domain.model.CvAsesor;
import com.bancoestudio.domain.model.FormatoArchivo;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.ResumenCalificaciones;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.SolicitudAsesor;
import com.bancoestudio.domain.model.SolicitudAsesorDetalle;
import com.bancoestudio.domain.model.Tarifa;
import com.bancoestudio.domain.model.UrlDescarga;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.AsesorUseCase;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.domain.port.out.CalificacionAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.SolicitudAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AsesorService implements AsesorUseCase {

    private static final Logger log = LoggerFactory.getLogger(AsesorService.class);

    private final UsuarioRepositoryPort usuarios;
    private final SolicitudAsesorRepositoryPort solicitudes;
    private final PerfilAsesorRepositoryPort perfiles;
    private final MateriaRepositoryPort materias;
    private final CalificacionAsesorRepositoryPort calificaciones;
    private final AlmacenamientoArchivosPort almacenamiento;
    private final ResolutorMaterias resolutorMaterias;

    public AsesorService(UsuarioRepositoryPort usuarios, SolicitudAsesorRepositoryPort solicitudes,
                         PerfilAsesorRepositoryPort perfiles, MateriaRepositoryPort materias,
                         CalificacionAsesorRepositoryPort calificaciones, AlmacenamientoArchivosPort almacenamiento) {
        this.usuarios = usuarios;
        this.solicitudes = solicitudes;
        this.perfiles = perfiles;
        this.materias = materias;
        this.calificaciones = calificaciones;
        this.almacenamiento = almacenamiento;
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
        return detalle(buscarMiPerfil(usuarioId), usuario);
    }

    @Override
    @Transactional
    public AsesorDisponible actualizarMiPerfil(ActualizarPerfilCommand command) {
        Usuario usuario = buscarAsesor(command.usuarioId());
        PerfilAsesor perfil = buscarMiPerfil(usuario.getId());
        perfil.actualizar(command.descripcion(), new Tarifa(command.tarifaHora(), command.moneda()),
                new Contacto(command.tipoContacto(), command.contacto()), command.materiaIds(), command.activo());
        resolutorMaterias.resolverExistentes(perfil.getMateriaIds());
        return detalle(perfiles.guardar(perfil), usuario);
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
        List<Long> ids = perfilesActivos.stream().map(PerfilAsesor::getUsuarioId).toList();
        Map<Long, Usuario> asesores = usuarios.buscarPorIds(ids).stream()
                .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        Map<Long, Materia> materiasPorId = resolutorMaterias.mapa(
                perfilesActivos.stream().map(PerfilAsesor::getMateriaIds).toList());
        Map<Long, ResumenCalificaciones> resumenes = calificaciones.resumirPorAsesores(ids);
        return perfilesActivos.stream()
                .filter(p -> p.esVisiblePara(asesores.get(p.getUsuarioId())))
                .map(p -> new AsesorDisponible(p, asesores.get(p.getUsuarioId()).getNombre(),
                        ResolutorMaterias.seleccionar(p.getMateriaIds(), materiasPorId),
                        resumenes.getOrDefault(p.getUsuarioId(), ResumenCalificaciones.VACIO)))
                .sorted(Comparator.comparing(AsesorDisponible::nombre))
                .toList();
    }

    /**
     * Sin @Transactional a propósito (igual que la subida de materiales): la subida a Storage no debe retener
     * una conexión de base de datos. Si falla el guardado se borra el archivo nuevo; si todo sale bien se
     * borra el anterior.
     */
    @Override
    public AsesorDisponible subirMiCv(Long usuarioId, ArchivoEntrante archivo) {
        Usuario usuario = buscarAsesor(usuarioId);
        PerfilAsesor perfil = buscarMiPerfil(usuarioId);
        FormatoArchivo formato = CvAsesor.validarArchivo(archivo);

        String nombreArchivo = archivo.nombreSeguro(formato);
        String ruta = "asesores/" + usuarioId + "/cv/" + UUID.randomUUID() + "-" + nombreArchivo;
        CvAsesor nuevo = new CvAsesor(ruta, nombreArchivo, archivo.tamanoBytes(), Instant.now());

        almacenamiento.subir(ruta, formato.contentType(), archivo.contenido());
        Optional<CvAsesor> anterior;
        PerfilAsesor guardado;
        try {
            anterior = perfil.reemplazarCv(nuevo);
            guardado = perfiles.guardar(perfil);
        } catch (RuntimeException e) {
            eliminarSinFallar(ruta);
            throw e;
        }
        anterior.ifPresent(cv -> eliminarSinFallar(cv.storagePath()));
        log.info("Asesor {} publicó su hoja de vida ({} bytes)", usuarioId, archivo.tamanoBytes());
        return detalle(guardado, usuario);
    }

    @Override
    public AsesorDisponible eliminarMiCv(Long usuarioId) {
        Usuario usuario = buscarAsesor(usuarioId);
        PerfilAsesor perfil = buscarMiPerfil(usuarioId);
        Optional<CvAsesor> retirado = perfil.quitarCv();
        if (retirado.isEmpty()) {
            return detalle(perfil, usuario);
        }
        PerfilAsesor guardado = perfiles.guardar(perfil);
        eliminarSinFallar(retirado.get().storagePath());
        log.info("Asesor {} retiró su hoja de vida", usuarioId);
        return detalle(guardado, usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public UrlDescarga obtenerUrlCv(Long asesorId, Long solicitanteId, boolean comoAdjunto) {
        PerfilAsesor perfil = perfiles.buscarPorUsuarioId(asesorId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Asesor", asesorId));
        boolean esPropio = Objects.equals(asesorId, solicitanteId);
        if (!esPropio && !perfil.esVisiblePara(usuarios.buscarPorId(asesorId).orElse(null))) {
            throw RecursoNoEncontradoException.de("Asesor", asesorId);
        }
        CvAsesor cv = perfil.getCv()
                .orElseThrow(() -> new RecursoNoEncontradoException("Este asesor aún no ha publicado su hoja de vida"));
        return almacenamiento.generarUrlTemporal(cv.storagePath(), cv.nombreArchivo(), comoAdjunto);
    }

    private AsesorDisponible detalle(PerfilAsesor perfil, Usuario usuario) {
        ResumenCalificaciones resumen = calificaciones.resumirPorAsesores(List.of(perfil.getUsuarioId()))
                .getOrDefault(perfil.getUsuarioId(), ResumenCalificaciones.VACIO);
        return new AsesorDisponible(perfil, usuario.getNombre(),
                resolutorMaterias.resolverExistentes(perfil.getMateriaIds()), resumen);
    }

    private PerfilAsesor buscarMiPerfil(Long usuarioId) {
        return perfiles.buscarPorUsuarioId(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Aún no tienes un perfil de asesor"));
    }

    private Usuario buscarAsesor(Long usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        if (usuario.getRol() != Rol.ROLE_ASESOR) {
            throw new ReglaNegocioException("Solo un asesor verificado puede editar su perfil de tutoría");
        }
        return usuario;
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", usuarioId));
    }

    private void eliminarSinFallar(String ruta) {
        try {
            almacenamiento.eliminar(ruta);
        } catch (RuntimeException e) {
            log.warn("No se pudo eliminar el archivo huérfano {}: {}", ruta, e.getMessage());
        }
    }
}
