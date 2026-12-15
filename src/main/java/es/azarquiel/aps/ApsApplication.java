package es.azarquiel.aps;

import es.azarquiel.aps.config.DatosPrueba;
import es.azarquiel.aps.repository.CategoriaRepository;
import es.azarquiel.aps.repository.ContenidoRepository;
import es.azarquiel.aps.repository.FavoritoRepository;
import es.azarquiel.aps.repository.PlanRepository;
import es.azarquiel.aps.repository.UsuarioRepository;
import es.azarquiel.aps.repository.ValoracionRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApsApplication {

    public static void main(String[] args) {
        var contexto = SpringApplication.run(ApsApplication.class, args);

        // Activar con --spring.profiles.active=debug.
        if (contexto.getEnvironment().matchesProfiles("debug")) {
            // Colocar un punto de interrupción aquí para entrar en las inserciones.
            contexto.getBean(DatosPrueba.class).cargar();

            var planes = contexto.getBean(PlanRepository.class);
            var usuarios = contexto.getBean(UsuarioRepository.class);
            var categorias = contexto.getBean(CategoriaRepository.class);
            var contenidos = contexto.getBean(ContenidoRepository.class);
            var favoritos = contexto.getBean(FavoritoRepository.class);
            var valoraciones = contexto.getBean(ValoracionRepository.class);

            // Consultas derivadas por nombre y correo.
            var premium = planes.findByNombre("Premium");
            var deportes = categorias.findByNombre("Deportes");
            var ana = usuarios.findByEmail("ana@example.invalid");

            Long categoriaId = deportes.orElseThrow().getId();
            Long usuarioId = ana.orElseThrow().getId();

            // JPQL, HQL y SQL nativo. Inspeccionar las listas en el depurador.
            var catalogo = contenidos.buscarDisponiblesPorCategoria(categoriaId);
            var busqueda = contenidos.buscarDisponiblesPorTexto("%FÚTBOL%");
            var destacados = contenidos.buscarBienValorados(4.0, 5);
            var estrenos = contenidos.buscarEstrenosRecientes(30);

            Long contenidoId = catalogo.getFirst().getId();

            // Consultas de favoritos y valoraciones.
            var favorito = favoritos.findByUsuario_IdAndContenido_Id(usuarioId, contenidoId);
            var favoritosAna = favoritos.buscarPorUsuario(usuarioId);
            var valoracion = valoraciones.findByUsuario_IdAndContenido_Id(usuarioId, contenidoId);
            long numeroValoraciones = valoraciones.countByContenido_Id(contenidoId);
            var media = valoraciones.calcularMedia(contenidoId);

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
