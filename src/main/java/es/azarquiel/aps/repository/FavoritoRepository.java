package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
}
