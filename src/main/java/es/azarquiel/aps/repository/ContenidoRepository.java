package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContenidoRepository extends JpaRepository<Contenido, Long> {
}
