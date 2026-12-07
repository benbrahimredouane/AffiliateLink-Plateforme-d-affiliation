package com.affiliatelink.affiliate.mapper;

import com.affiliatelink.affiliate.dto.CreatePartRes;
import com.affiliatelink.affiliate.model.Participation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ParticipationMapper {
    public CreatePartRes toDto(Participation participation);
}
