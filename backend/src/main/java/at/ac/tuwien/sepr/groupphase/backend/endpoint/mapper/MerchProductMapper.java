package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleMerchProductDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface MerchProductMapper {

    @Mapping(target = "merchId", source = "merchProduct.id")
    @Mapping(target = "price", source = "merchProduct.price")
    @Mapping(target = "isReward", source = "merchProduct.reward")
    @Mapping(target = "name", source = "merchProduct.name")
    @Mapping(target = "description", source = "merchProduct.description")
    @Mapping(target = "artistName", source = "merchProduct.artist.artistName")
    MerchInfoDto entityToInfoDto(MerchProduct merchProduct);


    /**
     * Converts a NewsPage entity to a DetailedNewsPageDto after save/update.
     */
    default MerchProductDetailDto entityToDetailDto(MerchProduct merch) {
        return new MerchProductDetailDto(
            merch.getId(),
            merch.getName(),
            merch.getDescription(),
            merch.getPrice(),
            merch.getItemsLeft(),
            merch.isReward(),
            merch.getCategory(),
            merch.isSigned(),
            Optional.ofNullable(merch.getArtist()).map(Artist::getArtistName).orElse(""),
            merch.getImages().stream().map(Image::getId).collect(Collectors.toList()),
            Optional.ofNullable(merch.getSizing()).orElse(Collections.emptyList())
        );
    }

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "signed", source = "signed")
    @Mapping(target = "reward", source = "reward")
    @Mapping(target = "itemsLeft", source = "itemsLeft")
    SimpleMerchProductDto merchProductToSimpleDto(MerchProduct merchProduct);

    List<SimpleMerchProductDto> merchProductsToSimpleDtos(List<MerchProduct> merchProducts);
}
