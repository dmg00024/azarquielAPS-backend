package es.azarquiel.aps;

import es.azarquiel.aps.config.DatosPrueba;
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
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;
import java.util.Optional;

@SpringBootApplication
public class ApsApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext contexto = SpringApplication.run(ApsApplication.class, args);

        // Activar con --spring.profiles.active=debug.
        if (contexto.getEnvironment().matchesProfiles("debug")) {
            // Colocar un punto de interrupción aquí para entrar en las inserciones.
            contexto.getBean(DatosPrueba.class).cargar();

            PlanRepository planes = contexto.getBean(PlanRepository.class);
            UsuarioRepository usuarios = contexto.getBean(UsuarioRepository.class);
            CategoriaRepository categorias = contexto.getBean(CategoriaRepository.class);
            ContenidoRepository contenidos = contexto.getBean(ContenidoRepository.class);
            FavoritoRepository favoritos = contexto.getBean(FavoritoRepository.class);
            ValoracionRepository valoraciones = contexto.getBean(ValoracionRepository.class);

            // Consultas derivadas por nombre y correo.
            Optional<Plan> premium = planes.findByNombre("Premium");
            Optional<Categoria> deportes = categorias.findByNombre("Deportes");
            Optional<Usuario> ana = usuarios.findByEmail("ana@example.invalid");

            Long categoriaId = deportes.orElseThrow().getId();
            Long usuarioId = ana.orElseThrow().getId();

            // JPQL, HQL y SQL nativo. Inspeccionar las listas en el depurador.
            List<Contenido> catalogo = contenidos.buscarDisponiblesPorCategoria(categoriaId);
            List<Contenido> busqueda = contenidos.buscarDisponiblesPorTexto("%FÚTBOL%");
            List<Contenido> destacados = contenidos.buscarBienValorados(4.0, 5);
            List<Contenido> estrenos = contenidos.buscarEstrenosRecientes(30);

            Long contenidoId = catalogo.getFirst().getId();

            // Consultas de favoritos y valoraciones.
            Optional<Favorito> favorito = favoritos.findByUsuario_IdAndContenido_Id(usuarioId, contenidoId);
            List<Favorito> favoritosAna = favoritos.buscarPorUsuario(usuarioId);
            Optional<Valoracion> valoracion = valoraciones.findByUsuario_IdAndContenido_Id(usuarioId, contenidoId);
            long numeroValoraciones = valoraciones.countByContenido_Id(contenidoId);
            Optional<Double> media = valoraciones.calcularMedia(contenidoId);

            // Comprobación sencilla de los resultados esperados con estos datos de laboratorio.
            if (premium.isEmpty() || catalogo.size() != 2 || busqueda.size() != 2
                    || destacados.size() != 1 || estrenos.size() != 3
                    || favorito.isEmpty() || favoritosAna.size() != 2
                    || valoracion.orElseThrow().getPuntuacion() != 5
                    || numeroValoraciones != 5 || media.orElseThrow() != 4.0) {
                throw new IllegalStateException("Alguna consulta no devuelve el resultado esperado");
            }

            // Punto de interrupción final para inspeccionar todas las variables.
            System.out.println("Las doce consultas devuelven los resultados esperados.");
        }
    }
}
