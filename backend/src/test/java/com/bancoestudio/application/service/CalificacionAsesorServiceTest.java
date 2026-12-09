package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.model.CalificacionAsesor;
import com.bancoestudio.domain.model.CalificacionDetalle;
import com.bancoestudio.domain.model.Contacto;
import com.bancoestudio.domain.model.Moneda;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.Tarifa;
import com.bancoestudio.domain.model.TipoContacto;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.CalificacionAsesorUseCase.CalificarCommand;
import com.bancoestudio.domain.port.out.CalificacionAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CalificacionAsesorServiceTest {

    static final long ASESOR = 10L;
    static final long ESTUDIANTE = 20L;

    CalificacionAsesorRepositoryPort calificaciones = mock(CalificacionAsesorRepositoryPort.class);
    PerfilAsesorRepositoryPort perfiles = mock(PerfilAsesorRepositoryPort.class);
    UsuarioRepositoryPort usuarios = mock(UsuarioRepositoryPort.class);
    CalificacionAsesorService servicio = new CalificacionAsesorService(calificaciones, perfiles, usuarios);

    @BeforeEach
    void datos() {
        when(usuarios.buscarPorId(ESTUDIANTE)).thenReturn(Optional.of(usuario(ESTUDIANTE, "Ana Estudiante", Rol.ROLE_ESTUDIANTE)));
        when(usuarios.buscarPorId(ASESOR)).thenReturn(Optional.of(usuario(ASESOR, "Carlos Asesor", Rol.ROLE_ASESOR)));
        when(perfiles.buscarPorUsuarioId(ASESOR)).thenReturn(Optional.of(perfil(true)));
        when(calificaciones.guardar(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void laPrimeraVezCreaLaResenaConElNombrePublicoDelAutor() {
        when(calificaciones.buscarPorAsesorYEstudiante(ASESOR, ESTUDIANTE)).thenReturn(Optional.empty());

        CalificacionDetalle detalle = servicio.calificar(new CalificarCommand(ASESOR, ESTUDIANTE, 5, "Muy claro"));

        assertThat(detalle.autorNombre()).isEqualTo("Ana E.");
        assertThat(detalle.calificacion().getPuntuacion()).isEqualTo(5);
        assertThat(detalle.calificacion().getAsesorId()).isEqualTo(ASESOR);
    }

    @Test
    void siYaHabiaCalificadoActualizaLaMismaResenaEnLugarDeCrearOtra() {
        CalificacionAsesor existente = new CalificacionAsesor(99L, ASESOR, ESTUDIANTE, 2, "Regular",
                Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z"));
        when(calificaciones.buscarPorAsesorYEstudiante(ASESOR, ESTUDIANTE)).thenReturn(Optional.of(existente));

        servicio.calificar(new CalificarCommand(ASESOR, ESTUDIANTE, 4, "Mejoró mucho"));

        ArgumentCaptor<CalificacionAsesor> guardada = ArgumentCaptor.forClass(CalificacionAsesor.class);
        verify(calificaciones).guardar(guardada.capture());
        assertThat(guardada.getValue().getId()).isEqualTo(99L);
        assertThat(guardada.getValue().getPuntuacion()).isEqualTo(4);
        assertThat(guardada.getValue().getComentario()).isEqualTo("Mejoró mucho");
    }

    @Test
    void noSePuedeCalificarAUnAsesorOculto() {
        when(perfiles.buscarPorUsuarioId(ASESOR)).thenReturn(Optional.of(perfil(false)));

        assertThatThrownBy(() -> servicio.calificar(new CalificarCommand(ASESOR, ESTUDIANTE, 5, null)))
                .isInstanceOf(ReglaNegocioException.class);
        verify(calificaciones, never()).guardar(any());
    }

    @Test
    void elAsesorNoPuedeCalificarse() {
        when(calificaciones.buscarPorAsesorYEstudiante(ASESOR, ASESOR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.calificar(new CalificarCommand(ASESOR, ASESOR, 5, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("propio perfil");
        verify(calificaciones, never()).guardar(any());
    }

    @Test
    void calificarAQuienNoEsAsesorResponde404() {
        when(perfiles.buscarPorUsuarioId(ESTUDIANTE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.calificar(new CalificarCommand(ESTUDIANTE, ASESOR, 5, null)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void borrarUnaResenaQueNoExisteResponde404() {
        when(calificaciones.buscarPorAsesorYEstudiante(ASESOR, ESTUDIANTE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.eliminarMia(ASESOR, ESTUDIANTE))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(calificaciones, never()).eliminar(any());
    }

    static Usuario usuario(long id, String nombre, Rol rol) {
        return new Usuario(id, nombre, "u" + id + "@bancoestudio.co", "hash", rol, 1L, true, Instant.now());
    }

    static PerfilAsesor perfil(boolean activo) {
        return new PerfilAsesor(ASESOR, "Monitor de Cálculo Diferencial durante cuatro semestres.",
                new Tarifa(new BigDecimal("35000"), Moneda.COP), new Contacto(TipoContacto.WHATSAPP, "573001234567"),
                Set.of(1L), activo, Instant.now(), Instant.now(), null);
    }
}
