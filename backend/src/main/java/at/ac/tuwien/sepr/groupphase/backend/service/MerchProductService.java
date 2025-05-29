package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.stream.Stream;

public interface MerchProductService {

    Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) throws ValidationException;
}
