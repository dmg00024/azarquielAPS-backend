package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {

    Optional<Valoracion> findByUsuario_IdAndContenido_Id(Long usuarioId, Long contenidoId);

    long countByContenido_Id(Long contenidoId);

    // JPQL: media de las puntuaciones de un contenido.
    @Query("""
            SELECT AVG(v.puntuacion)
            FROM Valoracion v
            WHERE v.contenido.id = :contenidoId
            """)
    Optional<Double> calcularMedia(@Param("contenidoId") Long contenidoId);
}
