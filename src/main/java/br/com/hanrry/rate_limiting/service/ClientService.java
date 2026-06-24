package br.com.hanrry.rate_limiting.service;

import br.com.hanrry.rate_limiting.mapper.IClientMapper;
import br.com.hanrry.rate_limiting.dto.ClientRequestDTO;
import br.com.hanrry.rate_limiting.dto.ClientResponseDTO;
import br.com.hanrry.rate_limiting.entity.ClientEntity;
import br.com.hanrry.rate_limiting.entity.PlanEntity;
import br.com.hanrry.rate_limiting.repository.IClientRepository;
import br.com.hanrry.rate_limiting.repository.IPlanRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ClientService {

    private final IClientRepository clientRepository;
    private final IPlanRepository planRepository;
    private final IClientMapper mapper;

    public ClientService(IClientRepository clientRepository, IPlanRepository planRepository, IClientMapper mapper) {
        this.clientRepository = clientRepository;
        this.planRepository = planRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ClientResponseDTO createClient(ClientRequestDTO request) {
        PlanEntity plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new RuntimeException("Plan not found with this id: " + request.planId()));

        ClientEntity client = new ClientEntity();
        client.setNameEnterprise(request.nameEnterprise());
        client.setPlan(plan);

        ClientEntity savedClient = clientRepository.save(client);

        return mapper.toDTO(savedClient);
    }
}
