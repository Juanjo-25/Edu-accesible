package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.TipoMaterial;
import com.bancoestudio.domain.port.in.MaterialUseCase;
import com.bancoestudio.domain.port.in.MaterialUseCase.SubirMaterialCommand;
import com.bancoestudio.infrastructure.security.UsuarioAutenticado;
import com.bancoestudio.infrastructure.web.dto.MaterialDto.MaterialResponse;
import com.bancoestudio.infrastructure.web.dto.MaterialDto.UrlDescargaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
public class MaterialController {

    private final MaterialUseCase materiales;

    public MaterialController(MaterialUseCase materiales) {
        this.materiales = materiales;
    }

    /** Público: materiales APROBADOS de una materia, filtrables por tipo. */
    @GetMapping("/api/materias/{materiaId}/materiales")
    public List<MaterialResponse> aprobados(@PathVariable Long materiaId,
                                            @RequestParam(required = false) TipoMaterial tipo) {
        return materiales.listarAprobados(materiaId, tipo).stream().map(MaterialResponse::from).toList();
    }

    /** Cualquier usuario autenticado sube un aporte; queda PENDIENTE de moderación. */
    @PostMapping(value = "/api/materias/{materiaId}/materiales", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResponse subir(@PathVariable Long materiaId,
                                  @RequestPart("archivo") MultipartFile archivo,
                                  @RequestParam("titulo") String titulo,
                                  @RequestParam(value = "descripcion", required = false) String descripcion,
                                  @RequestParam("tipo") TipoMaterial tipo,
                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        ArchivoEntrante entrante;
        try {
            entrante = new ArchivoEntrante(archivo.getOriginalFilename(), archivo.getContentType(), archivo.getBytes());
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo enviado");
        }
        return MaterialResponse.from(materiales.subirMaterial(
                new SubirMaterialCommand(materiaId, usuario.id(), titulo, descripcion, tipo, entrante)));
    }

    @GetMapping("/api/materiales/mis-aportes")
    public List<MaterialResponse> misAportes(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return materiales.listarMisAportes(usuario.id()).stream().map(MaterialResponse::from).toList();
    }

    /**
     * URL firmada y temporal de Supabase Storage. vista=true permite previsualizar (moderación);
     * por defecto fuerza la descarga.
     */
    @GetMapping("/api/materiales/{materialId}/descarga")
    public UrlDescargaResponse descarga(@PathVariable Long materialId,
                                        @RequestParam(defaultValue = "false") boolean vista,
                                        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UrlDescargaResponse.from(materiales.obtenerUrlDescarga(materialId, usuario.id(), usuario.rol(), !vista));
    }
}
