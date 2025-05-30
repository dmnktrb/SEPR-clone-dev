package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.stream.Stream;

public interface MerchProductService {

    /**
     * Gets a list of all merchProducts.
     *
     * @return a stream of all merch products
     */
    Stream<MerchInfoDto> getAllMerchProducts();

    Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) throws ValidationException;

    Image findOneImageLinkedToMerchProductByItsId(Long id);
}
