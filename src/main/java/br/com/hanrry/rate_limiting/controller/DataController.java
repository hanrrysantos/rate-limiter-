package br.com.hanrry.rate_limiting.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public")
public class DataController {

    @GetMapping("/data")
    public ResponseEntity<Map<String, String>> getPublicData() {
        return ResponseEntity.ok(Map.of(
                "status", "Sucesso",
                "message", "Dados confidenciais acessados com sucesso!",
                "timestamp", java.time.Instant.now().toString()
        ));
    }
}