package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalificacionAsesorTest {

    @Test
    void creaUnaResenaConComentarioLimpio() {
        CalificacionAsesor c = CalificacionAsesor.nueva(1L, 2L, 5, "  Explica muy claro  ");

        assertThat(c.getPuntuacion()).isEqualTo(5);
        assertThat(c.getComentario()).isEqualTo("Explica muy claro");
        assertThat(c.getCreadoEn()).isEqualTo(c.getActualizadoEn());
    }

    @Test
    void elComentarioEsOpcional() {
        assertThat(CalificacionAsesor.nueva(1L, 2L, 3, "   ").getComentario()).isNull();
    }

    @Test
    void rechazaPuntuacionesFueraDeRango() {
        for (Integer invalida : new Integer[]{null, 0, 6, -1}) {
            assertThatThrownBy(() -> CalificacionAsesor.nueva(1L, 2L, invalida, null))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("entre 1 y 5");
        }
    }

    @Test
    void nadiePuedeCalificarseASiMismo() {
        assertThatThrownBy(() -> CalificacionAsesor.nueva(7L, 7L, 5, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("propio perfil");
    }

    @Test
    void rechazaComentariosDemasiadoLargos() {
        assertThatThrownBy(() -> CalificacionAsesor.nueva(1L, 2L, 4, "a".repeat(1001)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("1000");
    }

    @Test
    void actualizarReemplazaEstrellasYComentario() {
        CalificacionAsesor c = CalificacionAsesor.nueva(1L, 2L, 2, "Regular");
        c.actualizar(4, null);

        assertThat(c.getPuntuacion()).isEqualTo(4);
        assertThat(c.getComentario()).isNull();
        assertThat(c.getActualizadoEn()).isAfterOrEqualTo(c.getCreadoEn());
    }

    @Test
    void elResumenRedondeaElPromedioAUnDecimal() {
        assertThat(ResumenCalificaciones.de(List.of(5, 4, 4))).isEqualTo(new ResumenCalificaciones(3, 4.3));
        assertThat(ResumenCalificaciones.de(List.of())).isEqualTo(ResumenCalificaciones.VACIO);
        assertThat(ResumenCalificaciones.VACIO.promedio()).isNull();
    }

    @Test
    void laDistribucionVaDeCincoAUnaEstrellaConCeros() {
        CalificacionesAsesor todas = CalificacionesAsesor.de(List.of(
                CalificacionDetalle.de(CalificacionAsesor.nueva(1L, 2L, 5, null), "Ana Pérez"),
                CalificacionDetalle.de(CalificacionAsesor.nueva(1L, 3L, 5, null), "Luis Gómez"),
                CalificacionDetalle.de(CalificacionAsesor.nueva(1L, 4L, 2, null), "Eva Ruiz")));

        assertThat(todas.distribucion()).containsExactly(
                entry(5, 2L), entry(4, 0L), entry(3, 0L), entry(2, 1L), entry(1, 0L));
        assertThat(todas.resumen()).isEqualTo(new ResumenCalificaciones(3, 4.0));
    }

    @Test
    void elAutorSeMuestraConNombreEInicialDelApellido() {
        assertThat(CalificacionDetalle.nombrePublico("Ana María Estudiante López")).isEqualTo("Ana L.");
        assertThat(CalificacionDetalle.nombrePublico("  ana   ñúñez ")).isEqualTo("ana Ñ.");
        assertThat(CalificacionDetalle.nombrePublico("Carlos")).isEqualTo("Carlos");
        assertThat(CalificacionDetalle.nombrePublico(null)).isEqualTo("Estudiante");
    }

    private static java.util.Map.Entry<Integer, Long> entry(int estrellas, long cantidad) {
        return java.util.Map.entry(estrellas, cantidad);
    }
}
