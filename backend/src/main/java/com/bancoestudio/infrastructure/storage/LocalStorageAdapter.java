package com.bancoestudio.infrastructure.storage;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ServicioExternoException;
import com.bancoestudio.domain.model.UrlDescarga;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.infrastructure.config.JwtProperties;
import com.bancoestudio.infrastructure.config.StorageProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

/**
 * Adaptador alternativo para desarrollo: guarda los archivos en disco y genera URLs firmadas con HMAC.
 * Demuestra el valor de la arquitectura hexagonal: se cambia STORAGE_PROVIDER sin tocar dominio ni casos de uso.
 * No usar en Render/Railway (su disco es efímero).
 */
@Component
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local")
public class LocalStorageAdapter implements AlmacenamientoArchivosPort {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageAdapter.class);

    private final Path directorioBase;
    private final String urlPublicaBase;
    private final long expiracionSegundos;
    private final FirmaUrlLocal firma;

    public LocalStorageAdapter(StorageProperties propiedades, JwtProperties jwtProperties,
                               @Value("${app.public-base-url}") String urlPublicaBase) throws IOException {
        String directorio = propiedades.local() == null ? "./uploads" : propiedades.local().directory();
        this.directorioBase = Path.of(directorio).toAbsolutePath().normalize();
        Files.createDirectories(directorioBase);
        this.urlPublicaBase = urlPublicaBase.replaceAll("/+$", "");
        this.expiracionSegundos = propiedades.signedUrlExpirationSeconds();
        this.firma = new FirmaUrlLocal(jwtProperties.secret() + "|almacenamiento-local");
        log.warn("Almacenamiento LOCAL activo en {} (solo para desarrollo)", directorioBase);
    }

    @Override
    public void subir(String ruta, String contentType, byte[] contenido) {
        Path destino = resolver(ruta);
        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new ServicioExternoException("No fue posible guardar el archivo en disco", e);
        }
    }

    @Override
    public UrlDescarga generarUrlTemporal(String ruta, String nombreArchivo, boolean comoAdjunto) {
        if (!Files.exists(resolver(ruta))) {
            throw new RecursoNoEncontradoException("El archivo ya no está disponible en el almacenamiento");
        }
        long expira = Instant.now().plusSeconds(expiracionSegundos).getEpochSecond();
        String url = urlPublicaBase + "/api/archivos/local"
                + "?ruta=" + URLEncoder.encode(ruta, StandardCharsets.UTF_8)
                + "&expira=" + expira
                + "&adjunto=" + comoAdjunto
                + "&nombre=" + URLEncoder.encode(nombreArchivo, StandardCharsets.UTF_8)
                + "&firma=" + firma.firmar(ruta, expira, comoAdjunto);
        return new UrlDescarga(url, Instant.ofEpochSecond(expira));
    }

    @Override
    public void eliminar(String ruta) {
        try {
            Files.deleteIfExists(resolver(ruta));
        } catch (IOException e) {
            throw new ServicioExternoException("No fue posible eliminar el archivo " + ruta, e);
        }
    }

    /** Valida firma y expiración; devuelve el archivo listo para servir. */
    Path obtenerArchivoFirmado(String ruta, long expira, boolean adjunto, String firmaRecibida) {
        if (Instant.now().getEpochSecond() > expira || !firma.esValida(ruta, expira, adjunto, firmaRecibida)) {
            throw new RecursoNoEncontradoException("El enlace de descarga expiró o no es válido");
        }
        Path archivo = resolver(ruta);
        if (!Files.isRegularFile(archivo)) {
            throw new RecursoNoEncontradoException("El archivo ya no está disponible en el almacenamiento");
        }
        return archivo;
    }

    /** Evita path traversal: la ruta resuelta debe quedar dentro del directorio base. */
    private Path resolver(String ruta) {
        Path destino = directorioBase.resolve(ruta).normalize();
        if (!destino.startsWith(directorioBase)) {
            throw new RecursoNoEncontradoException("Ruta de archivo inválida");
        }
        return destino;
    }
}
