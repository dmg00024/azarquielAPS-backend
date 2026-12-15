package es.azarquiel.aps.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    private final Plan plan = new Plan("Premium", BigDecimal.TEN, true);
    private final LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 10, 0);

    private Usuario cliente() {
        return new Usuario("Ana", "ana@example.invalid", "hash-ficticio", fecha,
                Usuario.Rol.CLIENTE, true, plan);
    }

    @Test
    void creaClienteConPlan() {
        Usuario usuario = cliente();

        assertNull(usuario.getId());
        assertEquals("Ana", usuario.getNombre());
        assertEquals("ana@example.invalid", usuario.getEmail());
        assertEquals("hash-ficticio", usuario.getPasswordHash());
        assertEquals(fecha, usuario.getFechaRegistro());
        assertSame(plan, usuario.getPlan());
        assertEquals(Usuario.Rol.CLIENTE, usuario.getRol());
        assertTrue(usuario.isActivo());
    }

    @Test
    void admiteAdministradorConYSinPlan() {
        Usuario usuario = new Usuario("Admin", "admin@example.invalid", "hash-ficticio", fecha,
                Usuario.Rol.ADMINISTRADOR, true, null);

        assertNull(usuario.getPlan());
        usuario.cambiarRolYPlan(Usuario.Rol.ADMINISTRADOR, plan);
        assertSame(plan, usuario.getPlan());
        usuario.cambiarRolYPlan(Usuario.Rol.CLIENTE, plan);
        assertEquals(Usuario.Rol.CLIENTE, usuario.getRol());
    }

    @Test
    void rechazaClienteSinPlanYConservaElEstadoAnterior() {
        Usuario usuario = cliente();

        assertThrows(IllegalArgumentException.class, () ->
                new Usuario("Ana", "ana@example.invalid", "hash-ficticio", fecha,
                        Usuario.Rol.CLIENTE, true, null));
        assertThrows(IllegalArgumentException.class, () ->
                usuario.cambiarRolYPlan(Usuario.Rol.CLIENTE, null));

        assertSame(plan, usuario.getPlan());
        assertEquals(Usuario.Rol.CLIENTE, usuario.getRol());
    }

    @Test
    void permiteModificarDatosYDesactivarCuenta() {
        Usuario usuario = cliente();
        usuario.setNombre("Marta");
        usuario.setEmail("marta@example.invalid");
        usuario.setPasswordHash("otro-hash-ficticio");
        usuario.setActivo(false);

        assertEquals("Marta", usuario.getNombre());
        assertEquals("marta@example.invalid", usuario.getEmail());
        assertEquals("otro-hash-ficticio", usuario.getPasswordHash());
        assertFalse(usuario.isActivo());
    }

    @Test
    void rechazaAtributosObligatoriosNulos() {
        Usuario usuario = cliente();

        assertThrows(NullPointerException.class, () -> usuario.setNombre(null));
        assertThrows(NullPointerException.class, () -> usuario.setEmail(null));
        assertThrows(NullPointerException.class, () -> usuario.setPasswordHash(null));
        assertThrows(NullPointerException.class, () -> usuario.cambiarRolYPlan(null, plan));
        assertThrows(NullPointerException.class, () ->
                new Usuario("Ana", "ana@example.invalid", "hash-ficticio", null,
                        Usuario.Rol.CLIENTE, true, plan));
    }
}
