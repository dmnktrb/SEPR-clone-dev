package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MerchProductMapper {

    @Mapping(target = "merchId", source = "merchProduct.id")
    @Mapping(target = "price", source = "merchProduct.price")
    @Mapping(target = "isReward", source = "merchProduct.reward")
    @Mapping(target = "name", source = "merchProduct.name")
    @Mapping(target = "description", source = "merchProduct.description")
    @Mapping(target = "artistName", source = "merchProduct.artist.artistName")
    MerchInfoDto entityToInfoDto(MerchProduct merchProduct);
}
