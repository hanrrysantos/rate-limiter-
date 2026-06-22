package br.com.hanrry.rate_limiting.repository;

import br.com.hanrry.rate_limiting.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IClientRepository extends JpaRepository<ClientEntity, Long>{

    Optional<ClientEntity> findByApiKey(UUID apiKey);

}
