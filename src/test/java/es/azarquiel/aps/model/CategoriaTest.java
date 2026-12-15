package es.azarquiel.aps.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaTest {

    @Test
    void permiteCategoriaSinDescripcion() {
        Categoria categoria = new Categoria("Ciencia", null);

        assertNull(categoria.getId());
        assertEquals("Ciencia", categoria.getNombre());
        assertNull(categoria.getDescripcion());

        categoria.setNombre("Naturaleza");
        categoria.setDescripcion("Documentales");
        assertEquals("Naturaleza", categoria.getNombre());
        assertEquals("Documentales", categoria.getDescripcion());
        categoria.setDescripcion(null);
        assertNull(categoria.getDescripcion());
    }

    @Test
    void rechazaNombreNulo() {
        Categoria categoria = new Categoria("Ciencia", null);

        assertThrows(NullPointerException.class, () -> new Categoria(null, null));
        assertThrows(NullPointerException.class, () -> categoria.setNombre(null));
    }
}
