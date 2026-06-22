package br.com.hanrry.rate_limiting.controller;

import br.com.hanrry.rate_limiting.dto.ClientRequestDTO;
import br.com.hanrry.rate_limiting.dto.ClientResponseDTO;
import br.com.hanrry.rate_limiting.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<ClientResponseDTO> createClient(@RequestBody ClientRequestDTO request) {
        ClientResponseDTO client = clientService.createClient(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(client);
    }
}
