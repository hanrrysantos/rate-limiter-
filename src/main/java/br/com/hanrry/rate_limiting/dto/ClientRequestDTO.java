package br.com.hanrry.rate_limiting.dto;

public record ClientRequestDTO(
        String nameEnterprise,
        Long planId
){
}
