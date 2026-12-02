package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.UrlDescarga;

/**
 * Puerto de salida hacia el almacenamiento de archivos (Supabase Storage o disco local).
 */
public interface AlmacenamientoArchivosPort {

    void subir(String ruta, String contentType, byte[] contenido);

    /**
     * @param comoAdjunto true fuerza la descarga; false permite la vista previa en el navegador.
     */
    UrlDescarga generarUrlTemporal(String ruta, String nombreArchivo, boolean comoAdjunto);

    void eliminar(String ruta);
}
