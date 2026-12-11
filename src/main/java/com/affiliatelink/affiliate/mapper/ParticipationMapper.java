package com.affiliatelink.affiliate.mapper;

import com.affiliatelink.affiliate.dto.partcipation.CreatePartRes;
import com.affiliatelink.affiliate.model.Participation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParticipationMapper {

    @Mapping(source = "id" , target = "participationId")
    @Mapping(source = "affiliateLink" , target = "urlAffiliation")
    public CreatePartRes toDto(Participation participation);
}
