package com.bancoestudio.infrastructure.storage;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ServicioExternoException;
import com.bancoestudio.domain.model.UrlDescarga;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.infrastructure.config.StorageProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Adaptador de salida hacia la API REST de Supabase Storage usando la SERVICE_ROLE_KEY
 * (solo en el servidor; nunca se expone al frontend). El bucket es privado: las descargas
 * se hacen con URLs firmadas y temporales.
 */
@Component
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "supabase", matchIfMissing = true)
public class SupabaseStorageAdapter implements AlmacenamientoArchivosPort {

    private static final Logger log = LoggerFactory.getLogger(SupabaseStorageAdapter.class);

    private final RestClient restClient;
    private final String baseUrl;
    private final String bucket;
    private final long expiracionSegundos;

    public SupabaseStorageAdapter(StorageProperties propiedades, RestClient.Builder builder) {
        StorageProperties.Supabase supabase = propiedades.supabase();
        if (supabase == null || esVacio(supabase.url()) || esVacio(supabase.serviceRoleKey())) {
            throw new IllegalStateException("Configura SUPABASE_URL y SUPABASE_SERVICE_ROLE_KEY "
                    + "(o usa STORAGE_PROVIDER=local para desarrollo)");
        }
        this.baseUrl = supabase.url().replaceAll("/+$", "");
        this.bucket = esVacio(supabase.bucket()) ? "materiales" : supabase.bucket();
        this.expiracionSegundos = propiedades.signedUrlExpirationSeconds();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(60));

        this.restClient = builder
                // Buffering: envía Content-Length explícito en vez de transfer-encoding chunked
                .requestFactory(new BufferingClientHttpRequestFactory(requestFactory))
                .defaultHeader("Authorization", "Bearer " + supabase.serviceRoleKey())
                .defaultHeader("apikey", supabase.serviceRoleKey())
                .build();
    }

    @Override
    public void subir(String ruta, String contentType, byte[] contenido) {
        try {
            restClient.post()
                    .uri(URI.create(baseUrl + "/storage/v1/object/" + bucket + "/" + codificarRuta(ruta)))
                    .contentType(MediaType.parseMediaType(contentType))
                    .header("x-upsert", "false")
                    .header("cache-control", "3600")
                    .body(contenido)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            log.error("Supabase Storage rechazó la subida de {}: {} {}", ruta, e.getStatusCode(),
                    e.getResponseBodyAsString());
            throw new ServicioExternoException("No fue posible guardar el archivo en el almacenamiento ("
                    + e.getStatusCode().value() + ")", e);
        } catch (RestClientException e) {
            throw new ServicioExternoException("El almacenamiento de archivos no está disponible", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public UrlDescarga generarUrlTemporal(String ruta, String nombreArchivo, boolean comoAdjunto) {
        try {
            Map<String, Object> respuesta = restClient.post()
                    .uri(URI.create(baseUrl + "/storage/v1/object/sign/" + bucket + "/" + codificarRuta(ruta)))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("expiresIn", expiracionSegundos))
                    .retrieve()
                    .body(Map.class);
            Object firmada = respuesta == null ? null
                    : respuesta.getOrDefault("signedURL", respuesta.get("signedUrl"));
            if (firmada == null) {
                throw new ServicioExternoException("Supabase no devolvió una URL firmada");
            }
            String url = baseUrl + "/storage/v1" + firmada;
            if (comoAdjunto) {
                url += (url.contains("?") ? "&" : "?") + "download="
                        + URLEncoder.encode(nombreArchivo, StandardCharsets.UTF_8);
            }
            return new UrlDescarga(url, Instant.now().plusSeconds(expiracionSegundos));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 400 || e.getStatusCode().value() == 404) {
                throw new RecursoNoEncontradoException("El archivo ya no está disponible en el almacenamiento");
            }
            throw new ServicioExternoException("No fue posible generar el enlace de descarga ("
                    + e.getStatusCode().value() + ")", e);
        } catch (RestClientException e) {
            throw new ServicioExternoException("El almacenamiento de archivos no está disponible", e);
        }
    }

    @Override
    public void eliminar(String ruta) {
        try {
            restClient.method(HttpMethod.DELETE)
                    .uri(URI.create(baseUrl + "/storage/v1/object/" + bucket))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("prefixes", List.of(ruta)))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicioExternoException("No fue posible eliminar el archivo " + ruta, e);
        }
    }

    private static String codificarRuta(String ruta) {
        return Arrays.stream(ruta.split("/"))
                .map(segmento -> URLEncoder.encode(segmento, StandardCharsets.UTF_8).replace("+", "%20"))
                .collect(Collectors.joining("/"));
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
