package br.com.hanrry.rate_limiting.mapper;

import br.com.hanrry.rate_limiting.dto.ClientResponseDTO;
import br.com.hanrry.rate_limiting.entity.ClientEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IClientMapper {

    @Mapping(target = "planName", source = "plan.name")
    ClientResponseDTO toDTO(ClientEntity entity);
}
