package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.AccesoDenegadoException;
import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.FormatoArchivo;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.MaterialDetalle;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.TipoMaterial;
import com.bancoestudio.domain.model.UrlDescarga;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.MaterialUseCase;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.domain.port.out.ExtractorTextoPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class MaterialService implements MaterialUseCase {

    private static final Logger log = LoggerFactory.getLogger(MaterialService.class);

    private final MateriaRepositoryPort materias;
    private final MaterialRepositoryPort materiales;
    private final UsuarioRepositoryPort usuarios;
    private final AlmacenamientoArchivosPort almacenamiento;
    private final ExtractorTextoPort extractorTexto;
    private final EnriquecedorMateriales enriquecedor;
    private final long tamanoMaximoBytes;
    private final int maximoCaracteresTexto;

    public MaterialService(MateriaRepositoryPort materias, MaterialRepositoryPort materiales,
                           UsuarioRepositoryPort usuarios, AlmacenamientoArchivosPort almacenamiento,
                           ExtractorTextoPort extractorTexto, long tamanoMaximoBytes, int maximoCaracteresTexto) {
        this.materias = materias;
        this.materiales = materiales;
        this.usuarios = usuarios;
        this.almacenamiento = almacenamiento;
        this.extractorTexto = extractorTexto;
        this.enriquecedor = new EnriquecedorMateriales(usuarios, materias);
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

        ArchivoEntrante archivo = command.archivo();
        FormatoArchivo formato = Material.validarArchivo(command.tipo(), archivo, tamanoMaximoBytes);

        String texto = null;
        if (formato.esPdf()) {
            texto = extractorTexto.extraerTexto(archivo.contenido(), formato.contentType())
                    .map(this::recortarTexto)
                    .orElse(null);
        }

        String nombreArchivo = archivo.nombreSeguro(formato);
        String ruta = "materias/" + materia.id() + "/" + UUID.randomUUID() + "-" + nombreArchivo;

        Material nuevo = Material.nuevoAporte(materia.id(), autor.getId(), command.titulo(), command.descripcion(),
                command.tipo(), ruta, nombreArchivo, formato, archivo.tamanoBytes(), texto != null);

        almacenamiento.subir(ruta, formato.contentType(), archivo.contenido());
        try {
            Material guardado = materiales.guardarConTexto(nuevo, texto);
            log.info("Material {} subido por usuario {} a materia {} (texto extraído: {})",
                    guardado.getId(), autor.getId(), materia.id(), texto != null);
            return new MaterialDetalle(guardado, autor.getNombre(), materia.nombre(), materia.codigo());
        } catch (RuntimeException e) {
            eliminarSinFallar(ruta);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDetalle> listarAprobados(Long materiaId, TipoMaterial tipo) {
        if (materias.buscarPorId(materiaId).isEmpty()) {
            throw RecursoNoEncontradoException.de("Materia", materiaId);
        }
        return enriquecedor.enriquecer(materiales.listarPorMateriaYEstado(materiaId, EstadoMaterial.APROBADO, tipo));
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
