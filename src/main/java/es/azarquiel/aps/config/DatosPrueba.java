package es.azarquiel.aps.config;

import es.azarquiel.aps.model.Categoria;
import es.azarquiel.aps.model.Contenido;
import es.azarquiel.aps.model.Favorito;
import es.azarquiel.aps.model.Plan;
import es.azarquiel.aps.model.Usuario;
import es.azarquiel.aps.model.Valoracion;
import es.azarquiel.aps.repository.CategoriaRepository;
import es.azarquiel.aps.repository.ContenidoRepository;
import es.azarquiel.aps.repository.FavoritoRepository;
import es.azarquiel.aps.repository.PlanRepository;
import es.azarquiel.aps.repository.UsuarioRepository;
import es.azarquiel.aps.repository.ValoracionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DatosPrueba {

    private final PlanRepository planes;
    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ContenidoRepository contenidos;
    private final FavoritoRepository favoritos;
    private final ValoracionRepository valoraciones;
    private final Environment environment;

    public DatosPrueba(PlanRepository planes, UsuarioRepository usuarios,
                       CategoriaRepository categorias, ContenidoRepository contenidos,
                       FavoritoRepository favoritos, ValoracionRepository valoraciones,
                       Environment environment) {
        this.planes = planes;
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.contenidos = contenidos;
        this.favoritos = favoritos;
        this.valoraciones = valoraciones;
        this.environment = environment;
    }

    @PostConstruct
    public void inicializar() {
        // En modo debug, main llama a cargar() después de arrancar Spring.
        if (!environment.matchesProfiles("debug")) {
            cargar();
        }
    }

    public void cargar() {
        // Solo se permite cargar datos ficticios sobre el esquema vacío de laboratorio.
        if (planes.count() != 0 || usuarios.count() != 0 || categorias.count() != 0
                || contenidos.count() != 0 || favoritos.count() != 0 || valoraciones.count() != 0) {
            throw new IllegalStateException("La carga de prueba requiere una base de datos vacía");
        }

        LocalDate hoy = LocalDate.now();
        LocalDateTime ahora = LocalDateTime.now();

        // 3 planes.
        Plan basico = planes.save(new Plan("Basico", new BigDecimal("7.99"), false));
        Plan estandar = planes.save(new Plan("Estandar", new BigDecimal("12.99"), false));
        Plan premium = planes.save(new Plan("Premium", new BigDecimal("19.99"), true));

        // 6 usuarios ficticios. El valor de passwordHash no sirve para autenticarse.
        String hashPrueba = "NO_UTILIZABLE_DATOS_PRUEBA";
        Usuario ana = usuarios.save(new Usuario("Ana", "ana@example.invalid", hashPrueba,
                ahora.minusMonths(3), Usuario.Rol.CLIENTE, true, premium));
        Usuario luis = usuarios.save(new Usuario("Luis", "luis@example.invalid", hashPrueba,
                ahora.minusMonths(3), Usuario.Rol.CLIENTE, true, basico));
        Usuario marta = usuarios.save(new Usuario("Marta", "marta@example.invalid", hashPrueba,
                ahora.minusMonths(2), Usuario.Rol.CLIENTE, true, premium));
        Usuario pablo = usuarios.save(new Usuario("Pablo", "pablo@example.invalid", hashPrueba,
                ahora.minusMonths(2), Usuario.Rol.CLIENTE, true, estandar));
        Usuario laura = usuarios.save(new Usuario("Laura", "laura@example.invalid", hashPrueba,
                ahora.minusMonths(2), Usuario.Rol.CLIENTE, false, premium));
        usuarios.save(new Usuario("Administrador", "admin@example.invalid", hashPrueba,
                ahora.minusMonths(4), Usuario.Rol.ADMINISTRADOR, true, null));

        // 4 categorías.
        Categoria deportes = categorias.save(new Categoria("Deportes", "Competición y deporte"));
        Categoria aventura = categorias.save(new Categoria("Aventura", "Historias de aventuras"));
        Categoria ciencia = categorias.save(new Categoria("Ciencia", "Naturaleza y divulgación"));
        Categoria musica = categorias.save(new Categoria("Musica", "Conciertos y eventos musicales"));

        // 8 contenidos. Las fechas relativas permiten repetir las consultas en cualquier clase.
        Contenido futbol = new Contenido("Fútbol de primera", Contenido.Tipo.DOCUMENTAL, true, deportes);
        futbol.setFechaEstreno(hoy.minusDays(5));
        futbol.setDuracionMinutos(90);
        futbol = contenidos.save(futbol);

        Contenido partido = new Contenido("Partido de la jornada", Contenido.Tipo.DEPORTE, true, deportes);
        partido.setSinopsis("Un encuentro de fútbol.");
        partido.setFechaEstreno(hoy.minusDays(15));
        partido.setFechaEmision(ahora.minusDays(15));
        partido.setDuracionMinutos(90);
        contenidos.save(partido);

        Contenido clasico = new Contenido("Fútbol clásico", Contenido.Tipo.DEPORTE, false, deportes);
        clasico.setFechaEstreno(hoy.minusDays(1));
        contenidos.save(clasico);

        Contenido viaje = new Contenido("Viaje al sur", Contenido.Tipo.PELICULA, true, aventura);
        viaje.setFechaEstreno(hoy.minusDays(2));
        viaje.setDuracionMinutos(110);
        viaje = contenidos.save(viaje);

        Contenido montana = new Contenido("La montaña perdida", Contenido.Tipo.PELICULA, true, aventura);
        montana.setFechaEstreno(hoy.minusDays(90));
        contenidos.save(montana);

        Contenido espacio = new Contenido("Exploradores del espacio", Contenido.Tipo.SERIE, true, ciencia);
        espacio.setFechaEstreno(hoy.minusDays(365));
        contenidos.save(espacio);

        Contenido festival = new Contenido("Festival de invierno", Contenido.Tipo.EVENTO, true, musica);
        festival.setFechaEstreno(hoy.plusDays(7));
        festival.setFechaEmision(ahora.plusDays(7));
        contenidos.save(festival);

        Contenido concierto = new Contenido("Noche de jazz", Contenido.Tipo.CONCIERTO, true, musica);
        concierto.setDuracionMinutos(75);
        contenidos.save(concierto);

        // 3 favoritos.
        favoritos.save(new Favorito(ana, futbol, ahora.minusDays(3)));
        favoritos.save(new Favorito(ana, viaje, ahora.minusDays(1)));
        favoritos.save(new Favorito(marta, futbol, ahora.minusDays(2)));

        // 6 valoraciones. Fútbol de primera tiene cinco notas y media de 4.
        // Laura conserva una valoración histórica aunque su cuenta está inactiva.
        valoraciones.save(new Valoracion(ana, futbol, (byte) 5, ahora.minusDays(4)));
        valoraciones.save(new Valoracion(luis, futbol, (byte) 4, ahora.minusDays(4)));
        valoraciones.save(new Valoracion(marta, futbol, (byte) 4, ahora.minusDays(3)));
        valoraciones.save(new Valoracion(pablo, futbol, (byte) 4, ahora.minusDays(2)));
        valoraciones.save(new Valoracion(laura, futbol, (byte) 3, ahora.minusDays(2)));
        valoraciones.save(new Valoracion(ana, viaje, (byte) 5, ahora.minusDays(1)));

        System.out.println("Datos de prueba: 30 registros insertados.");
    }
}
