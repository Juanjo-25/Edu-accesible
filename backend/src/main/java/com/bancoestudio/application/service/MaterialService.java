package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.AccesoDenegadoException;
import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.Facultad;
import com.bancoestudio.domain.model.FiltroMateriales;
import com.bancoestudio.domain.model.FormatoArchivo;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.MaterialDetalle;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.UrlDescarga;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.model.Validaciones;
import com.bancoestudio.domain.port.in.MaterialUseCase;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.domain.port.out.DocenteRepositoryPort;
import com.bancoestudio.domain.port.out.ExtractorTextoPort;
import com.bancoestudio.domain.port.out.FacultadRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class MaterialService implements MaterialUseCase {

    private static final Logger log = LoggerFactory.getLogger(MaterialService.class);

    private final MateriaRepositoryPort materias;
    private final FacultadRepositoryPort facultades;
    private final MaterialRepositoryPort materiales;
    private final UsuarioRepositoryPort usuarios;
    private final DocenteRepositoryPort docentes;
    private final AlmacenamientoArchivosPort almacenamiento;
    private final ExtractorTextoPort extractorTexto;
    private final EnriquecedorMateriales enriquecedor;
    private final long tamanoMaximoBytes;
    private final int maximoCaracteresTexto;

    public MaterialService(MateriaRepositoryPort materias, FacultadRepositoryPort facultades,
                           MaterialRepositoryPort materiales, UsuarioRepositoryPort usuarios,
                           DocenteRepositoryPort docentes, AlmacenamientoArchivosPort almacenamiento,
                           ExtractorTextoPort extractorTexto, long tamanoMaximoBytes, int maximoCaracteresTexto) {
        this.materias = materias;
        this.facultades = facultades;
        this.materiales = materiales;
        this.usuarios = usuarios;
        this.docentes = docentes;
        this.almacenamiento = almacenamiento;
        this.extractorTexto = extractorTexto;
        this.enriquecedor = new EnriquecedorMateriales(usuarios, materias, docentes);
        this.tamanoMaximoBytes = tamanoMaximoBytes;
        this.maximoCaracteresTexto = maximoCaracteresTexto;
    }

    /**
     * Sin @Transactional a propósito: la extracción de texto y la subida a Storage son I/O pesado y no deben
     * retener una conexión de base de datos. El guardado (material + texto) es atómico en el adaptador.
     */
    @Override
    public MaterialDetalle subirMaterial(SubirMaterialCommand command) {
        Materia materia = materias.buscarPorId(command.materiaId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Materia", command.materiaId()));
        Usuario autor = usuarios.buscarPorId(command.autorId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", command.autorId()));

        // Validaciones baratas primero, para no crear docentes ni subir archivos de aportes inválidos.
        Validaciones.textoObligatorio(command.titulo(), "titulo", 200);
        Validaciones.textoOpcional(command.descripcion(), "descripcion", 2000);
        ArchivoEntrante archivo = command.archivo();
        FormatoArchivo formato = Material.validarArchivo(command.tipo(), archivo, tamanoMaximoBytes);
        Docente docente = resolverDocente(materia, command.docenteId(), command.docenteNombre());

        String texto = null;
        if (formato.esPdf()) {
            texto = extractorTexto.extraerTexto(archivo.contenido(), formato.contentType())
                    .map(this::recortarTexto)
                    .orElse(null);
        }

        String nombreArchivo = archivo.nombreSeguro(formato);
        String ruta = "materias/" + materia.id() + "/" + UUID.randomUUID() + "-" + nombreArchivo;

        Material nuevo = Material.nuevoAporte(materia.id(), autor.getId(), docente.id(), command.titulo(),
                command.descripcion(), command.tipo(), ruta, nombreArchivo, formato, archivo.tamanoBytes(),
                texto != null);

        almacenamiento.subir(ruta, formato.contentType(), archivo.contenido());
        try {
            Material guardado = materiales.guardarConTexto(nuevo, texto);
            log.info("Material {} subido por usuario {} a materia {} con docente {} (texto extraído: {})",
                    guardado.getId(), autor.getId(), materia.id(), docente.id(), texto != null);
            return new MaterialDetalle(guardado, autor.getNombre(), materia.nombre(), materia.codigo(), docente.nombre());
        } catch (RuntimeException e) {
            eliminarSinFallar(ruta);
            throw e;
        }
    }

    /**
     * El estudiante elige un docente existente (docenteId) o escribe uno nuevo (docenteNombre).
     * Los nombres se comparan normalizados para no duplicar "Juan Pérez" y "juan  perez".
     */
    private Docente resolverDocente(Materia materia, Long docenteId, String docenteNombre) {
        Facultad facultad = facultades.buscarPorId(materia.facultadId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Carrera", materia.facultadId()));
        Long universidadId = facultad.universidadId();

        if (docenteId != null) {
            Docente docente = docentes.buscarPorId(docenteId)
                    .orElseThrow(() -> RecursoNoEncontradoException.de("Docente", docenteId));
            if (!Objects.equals(docente.universidadId(), universidadId)) {
                throw new ReglaNegocioException("El docente elegido no pertenece a la universidad de esta materia");
            }
            return docente;
        }
        if (docenteNombre == null || docenteNombre.isBlank()) {
            throw new ReglaNegocioException("Indica el docente que dictó este material");
        }
        Docente candidato = Docente.nuevo(universidadId, docenteNombre);
        return docentes.buscarPorNombreNormalizado(universidadId, candidato.nombreNormalizado())
                .orElseGet(() -> {
                    Docente creado = docentes.guardar(candidato);
                    log.info("Docente {} ({}) creado en la universidad {}", creado.id(), creado.nombre(), universidadId);
                    return creado;
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDetalle> listarAprobados(Long materiaId, FiltroMateriales filtro) {
        if (materias.buscarPorId(materiaId).isEmpty()) {
            throw RecursoNoEncontradoException.de("Materia", materiaId);
        }
        FiltroMateriales efectivo = filtro == null ? FiltroMateriales.todos() : filtro;
        return enriquecedor.enriquecer(materiales.listarPorMateriaYEstado(materiaId, EstadoMaterial.APROBADO, efectivo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDetalle> listarMisAportes(Long autorId) {
        return enriquecedor.enriquecer(materiales.listarPorAutor(autorId));
    }

    @Override
    @Transactional(readOnly = true)
    public UrlDescarga obtenerUrlDescarga(Long materialId, Long usuarioId, Rol rol, boolean comoAdjunto) {
        Material material = materiales.buscarPorId(materialId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Material", materialId));
        if (!material.esVisiblePara(usuarioId, rol)) {
            throw new AccesoDenegadoException("Este material aún no ha sido aprobado");
        }
        return almacenamiento.generarUrlTemporal(material.getStoragePath(), material.getNombreArchivo(), comoAdjunto);
    }

    private String recortarTexto(String texto) {
        return texto.length() > maximoCaracteresTexto ? texto.substring(0, maximoCaracteresTexto) : texto;
    }

    private void eliminarSinFallar(String ruta) {
        try {
            almacenamiento.eliminar(ruta);
        } catch (RuntimeException e) {
            log.warn("No se pudo eliminar el archivo huérfano {}: {}", ruta, e.getMessage());
        }
    }
}
