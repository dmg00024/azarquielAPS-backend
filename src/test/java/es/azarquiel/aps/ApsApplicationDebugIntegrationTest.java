package es.azarquiel.aps;

import es.azarquiel.aps.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS, properties = {
        "spring.main.keep-alive=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("debug")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ApsApplicationDebugIntegrationTest {

    // MySQL temporal, sin utilizar el contenedor ni el volumen de clase.
    @Container
    static final MySQLContainer mysql = new MySQLContainer("mysql:8.4")
            .withDatabaseName("aps_test")
            .withUsername("aps_test")
            .withPassword("aps_test");

    @DynamicPropertySource
    static void conexionMySql(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired PlanRepository planes;
    @Autowired UsuarioRepository usuarios;
    @Autowired CategoriaRepository categorias;
    @Autowired ContenidoRepository contenidos;
    @Autowired FavoritoRepository favoritos;
    @Autowired ValoracionRepository valoraciones;

    @Test
    void mainCargaLosDatosUnaSolaVezYEjecutaLasConsultas() {
        // Si falla la carga o alguna comprobación del main, falla el arranque del test.
        assertEquals(3L, planes.count());
        assertEquals(6L, usuarios.count());
        assertEquals(4L, categorias.count());
        assertEquals(8L, contenidos.count());
        assertEquals(3L, favoritos.count());
        assertEquals(6L, valoraciones.count());
        assertEquals(1, contenidos.buscarBienValorados(4.0, 5).size());
    }
}
