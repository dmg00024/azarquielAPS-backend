package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {
}
