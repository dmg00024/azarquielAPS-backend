package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
