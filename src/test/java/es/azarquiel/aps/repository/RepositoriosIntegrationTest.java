package es.azarquiel.aps.repository;

import es.azarquiel.aps.config.DatosPrueba;
import es.azarquiel.aps.model.*;
import org.hibernate.Hibernate;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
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

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(properties = {
        "spring.main.keep-alive=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RepositoriosIntegrationTest {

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
    @Autowired DatosPrueba datos;
    @Autowired JdbcTemplate jdbc;

    private Long anaId() {
        return usuarios.findByEmail("ana@example.invalid").orElseThrow().getId();
    }

    private Long deportesId() {
        return categorias.findByNombre("Deportes").orElseThrow().getId();
    }

    private Long futbolId() {
        return contenidos.buscarDisponiblesPorCategoria(deportesId()).stream()
                .filter(c -> c.getTitulo().equals("Fútbol de primera"))
                .findFirst().orElseThrow().getId();
    }

    private List<String> titulos(List<Contenido> resultados) {
        return resultados.stream().map(Contenido::getTitulo).toList();
    }

    // Los métodos que escriben restauran los datos en su propio bloque finally.
    private void restaurarDatos() {
        valoraciones.deleteAllInBatch();
        favoritos.deleteAllInBatch();
        contenidos.deleteAllInBatch();
        usuarios.deleteAllInBatch();
        categorias.deleteAllInBatch();
        planes.deleteAllInBatch();
        datos.cargar();
    }

    @Test
    void postConstructCargaLosTreintaRegistrosAlArrancar() {
        assertEquals(3L, planes.count());
        assertEquals(6L, usuarios.count());
        assertEquals(4L, categorias.count());
        assertEquals(8L, contenidos.count());
        assertEquals(3L, favoritos.count());
        assertEquals(6L, valoraciones.count());
        assertThrows(IllegalStateException.class, datos::cargar);
        assertEquals(30L, planes.count() + usuarios.count() + categorias.count()
                + contenidos.count() + favoritos.count() + valoraciones.count());
    }

    @Test
    void encuentraPlanPorNombre() {
        Plan plan = planes.findByNombre("Premium").orElseThrow();
        assertTrue(plan.isIncluyeDeportes());
        assertEquals(new BigDecimal("19.99"), plan.getPrecioMensual());
        assertTrue(planes.findByNombre("No existe").isEmpty());
    }

    @Test
    void encuentraCategoriaPorNombre() {
        assertEquals("Deportes", categorias.findByNombre("Deportes").orElseThrow().getNombre());
        assertTrue(categorias.findByNombre("No existe").isEmpty());
    }

    @Test
    void encuentraUsuarioPorEmail() {
        Usuario ana = usuarios.findByEmail("ana@example.invalid").orElseThrow();
        assertEquals("Ana", ana.getNombre());
        assertEquals(Usuario.Rol.CLIENTE, ana.getRol());
        assertTrue(usuarios.findByEmail("nadie@example.invalid").isEmpty());
    }

    @Test
    void jpqlFiltraPorCategoriaYDisponibilidadYCargaLaCategoria() {
        List<Contenido> resultado = contenidos.buscarDisponiblesPorCategoria(deportesId());
        assertEquals(List.of("Fútbol de primera", "Partido de la jornada"), titulos(resultado));
        assertTrue(resultado.stream().allMatch(c -> Hibernate.isInitialized(c.getCategoria())));
        assertTrue(resultado.stream().allMatch(c -> c.getCategoria().getNombre().equals("Deportes")));
        assertTrue(contenidos.buscarDisponiblesPorCategoria(-1L).isEmpty());
    }

    @Test
    void hqlBuscaPorTituloOSinopsisSinDistinguirMayusculas() {
        assertEquals(List.of("Fútbol de primera", "Partido de la jornada"),
                titulos(contenidos.buscarDisponiblesPorTexto("%FÚTBOL%")));
        assertEquals(List.of("Fútbol de primera", "Partido de la jornada"),
                titulos(contenidos.buscarDisponiblesPorTexto("%fútbol%")));
        assertTrue(contenidos.buscarDisponiblesPorTexto("%texto inexistente%").isEmpty());
    }

    @Test
    void jpqlCombinaSubconsultaAgrupacionYHaving() {
        assertEquals(List.of("Fútbol de primera"), titulos(contenidos.buscarBienValorados(4.0, 5)));
        assertEquals(List.of("Fútbol de primera", "Viaje al sur"),
                titulos(contenidos.buscarBienValorados(4.0, 1)));
        assertTrue(contenidos.buscarBienValorados(4.1, 5).isEmpty());
        assertTrue(contenidos.buscarBienValorados(4.0, 6).isEmpty());
    }

    @Test
    void sqlNativoRecuperaEstrenosRecientesEnOrden() {
        assertEquals(List.of("Viaje al sur", "Fútbol de primera", "Partido de la jornada"),
                titulos(contenidos.buscarEstrenosRecientes(30)));
        assertTrue(contenidos.buscarEstrenosRecientes(0).isEmpty());
    }

    @Test
    void sqlNativoIncluyeLosLimitesDeFechaYExcluyeElDiaAnterior() {
        Categoria categoria = categorias.findByNombre("Aventura").orElseThrow();
        LocalDate hoy = jdbc.queryForObject("SELECT CURRENT_DATE", java.sql.Date.class).toLocalDate();
        try {
            Contenido limite = new Contenido("Límite incluido", Contenido.Tipo.PELICULA, true, categoria);
            limite.setFechaEstreno(hoy.minusDays(30));
            contenidos.save(limite);

            Contenido anterior = new Contenido("Fuera del límite", Contenido.Tipo.PELICULA, true, categoria);
            anterior.setFechaEstreno(hoy.minusDays(31));
            contenidos.save(anterior);

            Contenido estrenoHoy = new Contenido("Estreno de hoy", Contenido.Tipo.PELICULA, true, categoria);
            estrenoHoy.setFechaEstreno(hoy);
            contenidos.save(estrenoHoy);

            List<String> resultado = titulos(contenidos.buscarEstrenosRecientes(30));
            assertTrue(resultado.contains("Límite incluido"));
            assertFalse(resultado.contains("Fuera del límite"));
            assertEquals("Estreno de hoy", resultado.getFirst());
            assertEquals(List.of("Estreno de hoy"), titulos(contenidos.buscarEstrenosRecientes(0)));
        } finally {
            restaurarDatos();
        }
    }

    @Test
    void encuentraFavoritoPorUsuarioYContenido() {
        assertTrue(favoritos.findByUsuario_IdAndContenido_Id(anaId(), futbolId()).isPresent());
        assertTrue(favoritos.findByUsuario_IdAndContenido_Id(-1L, futbolId()).isEmpty());
    }

    @Test
    void jpqlRecuperaFavoritosEnOrdenYCargaElContenido() {
        List<Favorito> resultado = favoritos.buscarPorUsuario(anaId());
        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(f -> Hibernate.isInitialized(f.getContenido())));
        assertEquals(List.of("Viaje al sur", "Fútbol de primera"),
                resultado.stream().map(f -> f.getContenido().getTitulo()).toList());
        assertTrue(favoritos.buscarPorUsuario(-1L).isEmpty());
    }

    @Test
    void encuentraValoracionPorUsuarioYContenido() {
        assertEquals((byte) 5, valoraciones.findByUsuario_IdAndContenido_Id(anaId(), futbolId())
                .orElseThrow().getPuntuacion());
        assertTrue(valoraciones.findByUsuario_IdAndContenido_Id(-1L, futbolId()).isEmpty());
    }

    @Test
    void cuentaValoracionesDeUnContenido() {
        assertEquals(5L, valoraciones.countByContenido_Id(futbolId()));
        assertEquals(0L, valoraciones.countByContenido_Id(-1L));
    }

    @Test
    void jpqlCalculaMediaYDevuelveOptionalVacioSinValoraciones() {
        assertEquals(4.0, valoraciones.calcularMedia(futbolId()).orElseThrow(), 0.0001);
        assertTrue(valoraciones.calcularMedia(-1L).isEmpty());
    }

    @Test
    void crudRealDeLasSeisEntidades() {
        try {
            Plan plan = planes.save(new Plan("Plan CRUD", BigDecimal.TEN, false));
            Categoria categoria = categorias.save(new Categoria("Categoria CRUD", null));
            Usuario usuario = usuarios.save(new Usuario("Usuario CRUD", "crud@example.invalid",
                    "hash-ficticio", LocalDateTime.now(), Usuario.Rol.CLIENTE, true, plan));
            Contenido contenido = contenidos.save(new Contenido("Contenido CRUD",
                    Contenido.Tipo.PELICULA, true, categoria));
            Favorito favorito = favoritos.save(new Favorito(usuario, contenido, LocalDateTime.now()));
            Valoracion valoracion = valoraciones.save(new Valoracion(usuario, contenido, (byte) 2,
                    LocalDateTime.now()));

            assertNotNull(plan.getId());
            assertNotNull(categoria.getId());
            assertNotNull(usuario.getId());
            assertNotNull(contenido.getId());
            assertNotNull(favorito.getId());
            assertNotNull(valoracion.getId());

            plan.setPrecioMensual(new BigDecimal("11.50"));
            planes.save(plan);
            categoria.setDescripcion("Actualizada");
            categorias.save(categoria);
            usuario.setActivo(false);
            usuarios.save(usuario);
            contenido.setDisponible(false);
            contenidos.save(contenido);
            valoracion.actualizarPuntuacion((byte) 4, LocalDateTime.now());
            valoraciones.save(valoracion);

            assertEquals(new BigDecimal("11.50"), planes.findById(plan.getId()).orElseThrow().getPrecioMensual());
            assertEquals("Actualizada", categorias.findById(categoria.getId()).orElseThrow().getDescripcion());
            assertFalse(usuarios.findById(usuario.getId()).orElseThrow().isActivo());
            assertFalse(contenidos.findById(contenido.getId()).orElseThrow().isDisponible());
            assertTrue(favoritos.findById(favorito.getId()).isPresent());
            assertEquals((byte) 4, valoraciones.findById(valoracion.getId()).orElseThrow().getPuntuacion());

            favoritos.deleteById(favorito.getId());
            valoraciones.deleteById(valoracion.getId());
            contenidos.deleteById(contenido.getId());
            usuarios.deleteById(usuario.getId());
            categorias.deleteById(categoria.getId());
            planes.deleteById(plan.getId());

            assertFalse(favoritos.existsById(favorito.getId()));
            assertFalse(valoraciones.existsById(valoracion.getId()));
            assertFalse(contenidos.existsById(contenido.getId()));
            assertFalse(usuarios.existsById(usuario.getId()));
            assertFalse(categorias.existsById(categoria.getId()));
            assertFalse(planes.existsById(plan.getId()));
        } finally {
            restaurarDatos();
        }
    }

    // SQL directo: evita las validaciones Java para comprobar las restricciones reales de MySQL.
    private void comprobarErrorSql(int codigo, String sql, Object... parametros) {
        DataAccessException error = assertThrows(DataAccessException.class,
                () -> jdbc.update(sql, parametros));
        SQLException causa = assertInstanceOf(SQLException.class, error.getMostSpecificCause());
        assertEquals(codigo, causa.getErrorCode());
    }

    @Test
    void mysqlImpideDuplicadosEnLasCincoClavesAlternativas() {
        comprobarErrorSql(1062, "INSERT INTO plan (nombre, precio_mensual, incluye_deportes) VALUES (?, ?, ?)",
                "Premium", BigDecimal.ONE, false);
        comprobarErrorSql(1062, "INSERT INTO categoria (nombre) VALUES (?)", "Deportes");
        comprobarErrorSql(1062, """
                INSERT INTO usuario (nombre, email, password_hash, fecha_registro, rol, activo)
                VALUES ('Duplicado', ?, 'hash-ficticio', NOW(), 'ADMINISTRADOR', TRUE)
                """, "ana@example.invalid");
        comprobarErrorSql(1062, """
                INSERT INTO favorito (usuario_id, contenido_id, fecha_incorporacion)
                VALUES (?, ?, NOW())
                """, anaId(), futbolId());
        comprobarErrorSql(1062, """
                INSERT INTO valoracion (usuario_id, contenido_id, puntuacion, fecha_valoracion)
                VALUES (?, ?, 3, NOW())
                """, anaId(), futbolId());
    }

    @Test
    void mysqlImpideViolarLasRestriccionesCheck() {
        comprobarErrorSql(3819, "INSERT INTO plan (nombre, precio_mensual, incluye_deportes) VALUES (?, ?, ?)",
                "Precio invalido", new BigDecimal("-0.01"), false);
        comprobarErrorSql(3819, """
                INSERT INTO contenido (titulo, tipo, disponible, categoria_id, duracion_minutos)
                VALUES ('Duracion invalida', 'PELICULA', TRUE, ?, 0)
                """, deportesId());
        comprobarErrorSql(3819, """
                INSERT INTO usuario (nombre, email, password_hash, fecha_registro, rol, activo)
                VALUES ('Sin plan', 'sin-plan@example.invalid', 'hash-ficticio', NOW(), 'CLIENTE', TRUE)
                """);
        Long usuarioId = usuarios.findByEmail("admin@example.invalid").orElseThrow().getId();
        comprobarErrorSql(3819, """
                INSERT INTO valoracion (usuario_id, contenido_id, puntuacion, fecha_valoracion)
                VALUES (?, ?, 0, NOW())
                """, usuarioId, futbolId());
        comprobarErrorSql(3819, """
                INSERT INTO valoracion (usuario_id, contenido_id, puntuacion, fecha_valoracion)
                VALUES (?, ?, 6, NOW())
                """, usuarioId, futbolId());
        comprobarErrorSql(3819, """
                INSERT INTO contenido (titulo, tipo, disponible, categoria_id)
                VALUES ('Tipo invalido', 'NO_EXISTE', TRUE, ?)
                """, deportesId());
        comprobarErrorSql(3819, """
                INSERT INTO usuario (nombre, email, password_hash, fecha_registro, rol, activo, plan_id)
                VALUES ('Rol invalido', 'rol-invalido@example.invalid', 'hash-ficticio', NOW(), 'NO_EXISTE', TRUE, ?)
                """, planes.findByNombre("Premium").orElseThrow().getId());
    }

    @Test
    void mysqlImpideClavesForaneasInexistentes() {
        comprobarErrorSql(1452, """
                INSERT INTO usuario (nombre, email, password_hash, fecha_registro, rol, activo, plan_id)
                VALUES ('Sin plan valido', 'fk@example.invalid', 'hash-ficticio', NOW(), 'CLIENTE', TRUE, -1)
                """);
        comprobarErrorSql(1452, """
                INSERT INTO contenido (titulo, tipo, disponible, categoria_id)
                VALUES ('Sin categoria valida', 'PELICULA', TRUE, -1)
                """);
        comprobarErrorSql(1452, """
                INSERT INTO favorito (usuario_id, contenido_id, fecha_incorporacion)
                VALUES (-1, ?, NOW())
                """, futbolId());
        comprobarErrorSql(1452, """
                INSERT INTO favorito (usuario_id, contenido_id, fecha_incorporacion)
                VALUES (?, -1, NOW())
                """, anaId());
        comprobarErrorSql(1452, """
                INSERT INTO valoracion (usuario_id, contenido_id, puntuacion, fecha_valoracion)
                VALUES (-1, ?, 3, NOW())
                """, futbolId());
        comprobarErrorSql(1452, """
                INSERT INTO valoracion (usuario_id, contenido_id, puntuacion, fecha_valoracion)
                VALUES (?, -1, 3, NOW())
                """, anaId());
    }

    @Test
    void mysqlProtegeLosRegistrosReferenciados() {
        comprobarErrorSql(1451, "DELETE FROM plan WHERE id = ?",
                planes.findByNombre("Premium").orElseThrow().getId());
        comprobarErrorSql(1451, "DELETE FROM categoria WHERE id = ?", deportesId());
        comprobarErrorSql(1451, "DELETE FROM usuario WHERE id = ?", anaId());
    }

    @Test
    void borrarContenidoEliminaFavoritosYValoracionesPeroNoUsuarios() {
        try {
            Long id = futbolId();
            contenidos.deleteById(id);

            assertFalse(contenidos.existsById(id));
            assertTrue(favoritos.findByUsuario_IdAndContenido_Id(anaId(), id).isEmpty());
            assertEquals(0L, valoraciones.countByContenido_Id(id));
            assertEquals(1L, favoritos.count());
            assertEquals(1L, valoraciones.count());
            assertEquals(6L, usuarios.count());
            assertEquals(4L, categorias.count());
            assertEquals(3L, planes.count());
        } finally {
            restaurarDatos();
        }
    }
}
