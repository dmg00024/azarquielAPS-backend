package es.azarquiel.aps.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PlanTest {

    @Test
    void creaUnPlanSinIdentificadorHastaPersistirlo() {
        Plan plan = new Plan("Premium", new BigDecimal("19.99"), true);

        assertNull(plan.getId());
        assertEquals("Premium", plan.getNombre());
        assertEquals(new BigDecimal("19.99"), plan.getPrecioMensual());
        assertTrue(plan.isIncluyeDeportes());
    }

    @Test
    void permitePrecioCeroYModificarElPlan() {
        Plan plan = new Plan("Basico", BigDecimal.ZERO, false);
        plan.setNombre("Premium");
        plan.setPrecioMensual(new BigDecimal("15.00"));
        plan.setIncluyeDeportes(true);

        assertEquals("Premium", plan.getNombre());
        assertEquals(new BigDecimal("15.00"), plan.getPrecioMensual());
        assertTrue(plan.isIncluyeDeportes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1", "-9999.99"})
    void rechazaPreciosNegativos(String precio) {
        Plan plan = new Plan("Basico", BigDecimal.ONE, false);
        BigDecimal invalido = new BigDecimal(precio);

        assertThrows(IllegalArgumentException.class, () -> new Plan("Basico", invalido, false));
        assertThrows(IllegalArgumentException.class, () -> plan.setPrecioMensual(invalido));
        assertEquals(BigDecimal.ONE, plan.getPrecioMensual());
    }

    @Test
    void rechazaNombreYPrecioNulos() {
        Plan plan = new Plan("Basico", BigDecimal.ZERO, false);

        assertThrows(NullPointerException.class, () -> new Plan(null, BigDecimal.ZERO, false));
        assertThrows(NullPointerException.class, () -> new Plan("Basico", null, false));
        assertThrows(NullPointerException.class, () -> plan.setNombre(null));
        assertThrows(NullPointerException.class, () -> plan.setPrecioMensual(null));
    }
}
