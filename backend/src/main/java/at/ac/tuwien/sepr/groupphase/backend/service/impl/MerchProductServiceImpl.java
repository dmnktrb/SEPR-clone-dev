package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Stream;

@Service
public class MerchProductServiceImpl implements MerchProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final MerchProductRepository merchProductReposity;
    private final ArtistRepository artistRepository;
    private final ApplicationUserRepository applicationUserRepository;
    private final MerchProductMapper merchProductMapper;

    @Autowired
    public MerchProductServiceImpl(MerchProductRepository merchProductRepository, ArtistRepository artistRepository, ApplicationUserRepository applicationUserRepository, MerchProductMapper merchProductMapper) {
        this.merchProductReposity = merchProductRepository;
        this.artistRepository = artistRepository;
        this.applicationUserRepository = applicationUserRepository;
        this.merchProductMapper = merchProductMapper;
    }

    public Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) {
        LOGGER.info("getMerchProductsByFilters{}", dto);

        List<MerchProduct> merchProducts = merchProductReposity.findMerchProductByFilter(
           artistRepository.findArtistsByArtistName().getId(),
            dto.maxPrice(),
            MerchCategory.valueOf(dto.category()),
            applicationUserRepository.findUserByEmail(userEmail).getLoyaltyPoints()
        );

        return merchProducts.stream()
            .map(merchProductMapper::entityToInfoDto);
    }
}
