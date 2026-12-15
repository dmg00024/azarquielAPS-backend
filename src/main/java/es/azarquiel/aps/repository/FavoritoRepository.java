package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    Optional<Favorito> findByUsuario_IdAndContenido_Id(Long usuarioId, Long contenidoId);

    // JPQL: favoritos del usuario con sus contenidos.
    @Query("""
            SELECT f
            FROM Favorito f
            JOIN FETCH f.contenido
            WHERE f.usuario.id = :usuarioId
            ORDER BY f.fechaIncorporacion DESC, f.id DESC
            """)
    List<Favorito> buscarPorUsuario(@Param("usuarioId") Long usuarioId);
}
