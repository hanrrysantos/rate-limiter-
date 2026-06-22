package br.com.hanrry.rate_limiting.repository;

import br.com.hanrry.rate_limiting.entity.PlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPlanRepository extends JpaRepository<PlanEntity, Long> {
}
