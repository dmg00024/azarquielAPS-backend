package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ContenidoRepository extends JpaRepository<Contenido, Long> {

    // JPQL: catálogo disponible de una categoría.
    @Query("""
            SELECT c
            FROM Contenido c
            JOIN FETCH c.categoria
            WHERE c.categoria.id = :categoriaId
              AND c.disponible = true
            ORDER BY c.titulo, c.id
            """)
    List<Contenido> buscarDisponiblesPorCategoria(@Param("categoriaId") Long categoriaId);

    // HQL: ILIKE es una extensión de Hibernate.
    @Query("""
            SELECT c
            FROM Contenido c
            JOIN FETCH c.categoria
            WHERE c.disponible = true
              AND (c.titulo ILIKE :patron OR c.sinopsis ILIKE :patron)
            ORDER BY c.titulo, c.id
            """)
    List<Contenido> buscarDisponiblesPorTexto(@Param("patron") String patron);

    // JPQL: selección por media y número mínimo de valoraciones.
    @Query("""
            SELECT c
            FROM Contenido c
            WHERE c.disponible = true
              AND c.id IN (
                  SELECT v.contenido.id
                  FROM Valoracion v
                  GROUP BY v.contenido.id
                  HAVING AVG(v.puntuacion) >= :mediaMinima
                     AND COUNT(v) >= :minimoValoraciones
              )
            ORDER BY c.titulo, c.id
            """)
    List<Contenido> buscarBienValorados(@Param("mediaMinima") double mediaMinima,
                                        @Param("minimoValoraciones") long minimoValoraciones);

    // SQL nativo: estrenos recientes del catálogo.
    @Query(value = """
            SELECT c.*
            FROM contenido c
            WHERE c.disponible = TRUE
              AND c.fecha_estreno BETWEEN
                  DATE_SUB(CURRENT_DATE, INTERVAL :dias DAY)
                  AND CURRENT_DATE
            ORDER BY c.fecha_estreno DESC, c.id DESC
            """, nativeQuery = true)
    List<Contenido> buscarEstrenosRecientes(@Param("dias") int dias);
}
