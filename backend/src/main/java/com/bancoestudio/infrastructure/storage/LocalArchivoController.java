package com.bancoestudio.infrastructure.storage;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Sirve los archivos del almacenamiento local mediante URLs firmadas (solo con STORAGE_PROVIDER=local).
 */
@RestController
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local")
public class LocalArchivoController {

    private final LocalStorageAdapter almacenamiento;

    public LocalArchivoController(LocalStorageAdapter almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    @GetMapping("/api/archivos/local")
    public ResponseEntity<Resource> descargar(@RequestParam String ruta,
                                              @RequestParam long expira,
                                              @RequestParam(defaultValue = "true") boolean adjunto,
                                              @RequestParam(defaultValue = "archivo") String nombre,
                                              @RequestParam String firma) {
        Path archivo = almacenamiento.obtenerArchivoFirmado(ruta, expira, adjunto, firma);
        MediaType tipo = MediaTypeFactory.getMediaType(nombre).orElse(MediaType.APPLICATION_OCTET_STREAM);
        ContentDisposition disposicion = (adjunto ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(nombre, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .body(new FileSystemResource(archivo));
    }
}
