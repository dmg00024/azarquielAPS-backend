package es.azarquiel.aps.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ContenidoTest {

    private final Categoria categoria = new Categoria("Aventura", null);

    private Contenido pelicula() {
        return new Contenido("Viaje al sur", Contenido.Tipo.PELICULA, true, categoria);
    }

    @Test
    void permiteContenidoConDatosOpcionalesAusentes() {
        Contenido contenido = pelicula();

        assertNull(contenido.getId());
        assertEquals("Viaje al sur", contenido.getTitulo());
        assertEquals(Contenido.Tipo.PELICULA, contenido.getTipo());
        assertSame(categoria, contenido.getCategoria());
        assertTrue(contenido.isDisponible());
        assertNull(contenido.getSinopsis());
        assertNull(contenido.getImagenUrl());
        assertNull(contenido.getFechaEstreno());
        assertNull(contenido.getFechaEmision());
        assertNull(contenido.getDuracionMinutos());
    }

    @Test
    void permiteModificarContenidoYDuracionOpcional() {
        Contenido contenido = pelicula();
        LocalDate estreno = LocalDate.of(2026, 12, 1);
        LocalDateTime emision = estreno.atTime(20, 0);
        Categoria nuevaCategoria = new Categoria("Musica", null);

        contenido.setTitulo("Noche de jazz");
        contenido.setTipo(Contenido.Tipo.CONCIERTO);
        contenido.setCategoria(nuevaCategoria);
        contenido.setDisponible(false);
        contenido.setSinopsis("Un concierto");
        contenido.setImagenUrl("https://example.invalid/jazz.jpg");
        contenido.setFechaEstreno(estreno);
        contenido.setFechaEmision(emision);
        contenido.setDuracionMinutos(75);

        assertEquals("Noche de jazz", contenido.getTitulo());
        assertEquals(Contenido.Tipo.CONCIERTO, contenido.getTipo());
        assertSame(nuevaCategoria, contenido.getCategoria());
        assertFalse(contenido.isDisponible());
        assertEquals("Un concierto", contenido.getSinopsis());
        assertEquals("https://example.invalid/jazz.jpg", contenido.getImagenUrl());
        assertEquals(estreno, contenido.getFechaEstreno());
        assertEquals(emision, contenido.getFechaEmision());
        assertEquals(Integer.valueOf(75), contenido.getDuracionMinutos());
        contenido.setDuracionMinutos(null);
        assertNull(contenido.getDuracionMinutos());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -60})
    void rechazaDuracionNoPositiva(int duracion) {
        Contenido contenido = pelicula();
        contenido.setDuracionMinutos(90);

        assertThrows(IllegalArgumentException.class, () -> contenido.setDuracionMinutos(duracion));
        assertEquals(Integer.valueOf(90), contenido.getDuracionMinutos());
    }

    @Test
    void rechazaAtributosObligatoriosNulos() {
        Contenido contenido = pelicula();

        assertThrows(NullPointerException.class, () ->
                new Contenido(null, Contenido.Tipo.PELICULA, true, categoria));
        assertThrows(NullPointerException.class, () ->
                new Contenido("Viaje", null, true, categoria));
        assertThrows(NullPointerException.class, () ->
                new Contenido("Viaje", Contenido.Tipo.PELICULA, true, null));
        assertThrows(NullPointerException.class, () -> contenido.setTitulo(null));
        assertThrows(NullPointerException.class, () -> contenido.setTipo(null));
        assertThrows(NullPointerException.class, () -> contenido.setCategoria(null));
    }
}
