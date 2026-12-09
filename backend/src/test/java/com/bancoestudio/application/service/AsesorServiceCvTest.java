package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.AsesorDisponible;
import com.bancoestudio.domain.model.CvAsesor;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.domain.port.out.CalificacionAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.SolicitudAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.bancoestudio.application.service.CalificacionAsesorServiceTest.ASESOR;
import static com.bancoestudio.application.service.CalificacionAsesorServiceTest.ESTUDIANTE;
import static com.bancoestudio.application.service.CalificacionAsesorServiceTest.perfil;
import static com.bancoestudio.application.service.CalificacionAsesorServiceTest.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AsesorServiceCvTest {

    static final byte[] PDF = "%PDF-1.7 hoja de vida de prueba".getBytes(StandardCharsets.US_ASCII);

    UsuarioRepositoryPort usuarios = mock(UsuarioRepositoryPort.class);
    PerfilAsesorRepositoryPort perfiles = mock(PerfilAsesorRepositoryPort.class);
    MateriaRepositoryPort materias = mock(MateriaRepositoryPort.class);
    CalificacionAsesorRepositoryPort calificaciones = mock(CalificacionAsesorRepositoryPort.class);
    AlmacenamientoArchivosPort almacenamiento = mock(AlmacenamientoArchivosPort.class);
    AsesorService servicio = new AsesorService(usuarios, mock(SolicitudAsesorRepositoryPort.class), perfiles,
            materias, calificaciones, almacenamiento);

    PerfilAsesor perfil = perfil(true);

    @BeforeEach
    void datos() {
        when(usuarios.buscarPorId(ASESOR)).thenReturn(Optional.of(usuario(ASESOR, "Carlos Asesor", Rol.ROLE_ASESOR)));
        when(usuarios.buscarPorId(ESTUDIANTE)).thenReturn(Optional.of(usuario(ESTUDIANTE, "Ana Estudiante", Rol.ROLE_ESTUDIANTE)));
        when(perfiles.buscarPorUsuarioId(ASESOR)).thenAnswer(i -> Optional.of(perfil));
        when(perfiles.guardar(any())).thenAnswer(i -> i.getArgument(0));
        when(materias.buscarPorIds(any())).thenReturn(List.of(
                new Materia(1L, 1L, "CBS00379", "Cálculo Diferencial", null, 1, null)));
        when(calificaciones.resumirPorAsesores(any())).thenReturn(Map.of());
    }

    @Test
    void subirGuardaElArchivoEnLaCarpetaDelAsesorYBorraElAnterior() {
        perfil.reemplazarCv(new CvAsesor("asesores/10/cv/viejo.pdf", "viejo.pdf", 5, Instant.now()));

        AsesorDisponible resultado = servicio.subirMiCv(ASESOR,
                new ArchivoEntrante("Hoja de Vida Carlos.pdf", "application/pdf", PDF));

        ArgumentCaptor<String> ruta = ArgumentCaptor.forClass(String.class);
        verify(almacenamiento).subir(ruta.capture(), eq("application/pdf"), eq(PDF));
        assertThat(ruta.getValue()).startsWith("asesores/10/cv/").endsWith("-hoja-de-vida-carlos.pdf");
        assertThat(resultado.perfil().getCv()).get()
                .satisfies(cv -> {
                    assertThat(cv.storagePath()).isEqualTo(ruta.getValue());
                    assertThat(cv.nombreArchivo()).isEqualTo("hoja-de-vida-carlos.pdf");
                    assertThat(cv.tamanoBytes()).isEqualTo(PDF.length);
                });
        verify(almacenamiento).eliminar("asesores/10/cv/viejo.pdf");
    }

    @Test
    void siFallaElGuardadoBorraElArchivoNuevoYConservaElAnterior() {
        perfil.reemplazarCv(new CvAsesor("asesores/10/cv/viejo.pdf", "viejo.pdf", 5, Instant.now()));
        when(perfiles.guardar(any())).thenThrow(new IllegalStateException("BD caída"));

        assertThatThrownBy(() -> servicio.subirMiCv(ASESOR, new ArchivoEntrante("cv.pdf", "application/pdf", PDF)))
                .isInstanceOf(IllegalStateException.class);

        ArgumentCaptor<String> ruta = ArgumentCaptor.forClass(String.class);
        verify(almacenamiento).subir(ruta.capture(), anyString(), any());
        verify(almacenamiento).eliminar(ruta.getValue());
        verify(almacenamiento, never()).eliminar("asesores/10/cv/viejo.pdf");
    }

    @Test
    void unArchivoInvalidoNiSiquieraLlegaAlAlmacenamiento() {
        assertThatThrownBy(() -> servicio.subirMiCv(ASESOR,
                new ArchivoEntrante("cv.pdf", "application/pdf", "texto plano disfrazado".getBytes())))
                .isInstanceOf(ReglaNegocioException.class);
        verify(almacenamiento, never()).subir(anyString(), anyString(), any());
    }

    @Test
    void unEstudianteNoPuedeSubirCv() {
        assertThatThrownBy(() -> servicio.subirMiCv(ESTUDIANTE, new ArchivoEntrante("cv.pdf", "application/pdf", PDF)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void unFalloAlBorrarElArchivoNoImpideRetirarElCv() {
        perfil.reemplazarCv(new CvAsesor("asesores/10/cv/viejo.pdf", "viejo.pdf", 5, Instant.now()));
        doThrow(new IllegalStateException("Storage caído")).when(almacenamiento).eliminar(anyString());

        AsesorDisponible resultado = servicio.eliminarMiCv(ASESOR);

        assertThat(resultado.perfil().getCv()).isEmpty();
        verify(perfiles).guardar(perfil);
    }

    @Test
    void elCvDeUnPerfilOcultoSoloLoVeSuDueno() {
        perfil = perfil(false);
        perfil.reemplazarCv(new CvAsesor("asesores/10/cv/cv.pdf", "cv.pdf", 5, Instant.now()));

        assertThatThrownBy(() -> servicio.obtenerUrlCv(ASESOR, ESTUDIANTE, false))
                .isInstanceOf(RecursoNoEncontradoException.class);
        servicio.obtenerUrlCv(ASESOR, ASESOR, false);
        verify(almacenamiento).generarUrlTemporal("asesores/10/cv/cv.pdf", "cv.pdf", false);
    }

    @Test
    void pedirElCvDeQuienNoLoHaPublicadoResponde404() {
        assertThatThrownBy(() -> servicio.obtenerUrlCv(ASESOR, ESTUDIANTE, true))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("hoja de vida");
    }
}
