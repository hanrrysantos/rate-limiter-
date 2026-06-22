package br.com.hanrry.rate_limiting.dto;

public record ClientResponseDTO (
        Long id,
        String nameEnterprise,
        String apiKey,
        String planName
){
}
