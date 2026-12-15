package es.azarquiel.aps.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FavoritoTest {

    private final LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 10, 0);
    private final Usuario usuario = new Usuario("Ana", "ana@example.invalid", "hash-ficticio",
            fecha, Usuario.Rol.CLIENTE, true, new Plan("Basico", BigDecimal.TEN, false));
    private final Contenido contenido = new Contenido("Viaje", Contenido.Tipo.PELICULA,
            true, new Categoria("Aventura", null));

    @Test
    void conservaUsuarioContenidoYFecha() {
        Favorito favorito = new Favorito(usuario, contenido, fecha);

        assertNull(favorito.getId());
        assertSame(usuario, favorito.getUsuario());
        assertSame(contenido, favorito.getContenido());
        assertEquals(fecha, favorito.getFechaIncorporacion());
    }

    @Test
    void rechazaAtributosObligatoriosNulos() {
        assertThrows(NullPointerException.class, () -> new Favorito(null, contenido, fecha));
        assertThrows(NullPointerException.class, () -> new Favorito(usuario, null, fecha));
        assertThrows(NullPointerException.class, () -> new Favorito(usuario, contenido, null));
    }
}
