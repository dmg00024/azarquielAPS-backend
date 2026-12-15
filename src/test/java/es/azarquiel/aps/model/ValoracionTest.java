package es.azarquiel.aps.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValoracionTest {

    private final LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 10, 0);
    private final Usuario usuario = new Usuario("Ana", "ana@example.invalid", "hash-ficticio",
            fecha, Usuario.Rol.CLIENTE, true, new Plan("Basico", BigDecimal.TEN, false));
    private final Contenido contenido = new Contenido("Viaje", Contenido.Tipo.PELICULA,
            true, new Categoria("Aventura", null));

    @ParameterizedTest
    @ValueSource(bytes = {1, 2, 3, 4, 5})
    void aceptaPuntuacionesValidas(byte puntuacion) {
        Valoracion valoracion = new Valoracion(usuario, contenido, puntuacion, fecha);

        assertNull(valoracion.getId());
        assertSame(usuario, valoracion.getUsuario());
        assertSame(contenido, valoracion.getContenido());
        assertEquals(puntuacion, valoracion.getPuntuacion());
        assertEquals(fecha, valoracion.getFechaValoracion());
    }

    @ParameterizedTest
    @ValueSource(bytes = {-1, 0, 6, 127})
    void rechazaPuntuacionesInvalidas(byte puntuacion) {
        Valoracion valoracion = new Valoracion(usuario, contenido, (byte) 3, fecha);

        assertThrows(IllegalArgumentException.class, () ->
                new Valoracion(usuario, contenido, puntuacion, fecha));
        assertThrows(IllegalArgumentException.class, () ->
                valoracion.actualizarPuntuacion(puntuacion, fecha.plusDays(1)));
        assertEquals((byte) 3, valoracion.getPuntuacion());
        assertEquals(fecha, valoracion.getFechaValoracion());
    }

    @Test
    void actualizaPuntuacionYFechaJuntas() {
        Valoracion valoracion = new Valoracion(usuario, contenido, (byte) 3, fecha);
        valoracion.actualizarPuntuacion((byte) 5, fecha.plusDays(1));

        assertEquals((byte) 5, valoracion.getPuntuacion());
        assertEquals(fecha.plusDays(1), valoracion.getFechaValoracion());
    }

    @Test
    void rechazaAtributosObligatoriosNulos() {
        Valoracion valoracion = new Valoracion(usuario, contenido, (byte) 3, fecha);
        assertThrows(NullPointerException.class, () -> new Valoracion(null, contenido, (byte) 3, fecha));
        assertThrows(NullPointerException.class, () -> new Valoracion(usuario, null, (byte) 3, fecha));
        assertThrows(NullPointerException.class, () -> new Valoracion(usuario, contenido, (byte) 3, null));
        assertThrows(NullPointerException.class, () -> valoracion.actualizarPuntuacion((byte) 5, null));
        assertEquals((byte) 3, valoracion.getPuntuacion());
        assertEquals(fecha, valoracion.getFechaValoracion());
    }
}
