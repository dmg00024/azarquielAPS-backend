package es.azarquiel.aps.repository;

import es.azarquiel.aps.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan, Long> {
}
