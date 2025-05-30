package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.stream.Stream;

public interface MerchProductService {

    Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) throws ValidationException;

    /**
     * Gets a MerchProduct by Id.
     *
     * @param id id of the merch product
     * @return an instance of MerchProductDetailDto
     * @throws NotFoundException if the MerchProduct does not exist or is not found
     */
    MerchProductDetailDto findById(Long id) throws NotFoundException;
}
