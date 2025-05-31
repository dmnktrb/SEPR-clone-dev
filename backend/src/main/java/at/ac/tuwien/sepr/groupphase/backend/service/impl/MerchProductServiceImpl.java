package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.MerchProductValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final MerchProductValidator merchProductValidator;

    @Autowired
    public MerchProductServiceImpl(MerchProductRepository merchProductRepository,
                                   ArtistRepository artistRepository,
                                   ApplicationUserRepository applicationUserRepository,
                                   MerchProductMapper merchProductMapper,
                                   MerchProductValidator merchProductValidator) {
        this.merchProductReposity = merchProductRepository;
        this.artistRepository = artistRepository;
        this.applicationUserRepository = applicationUserRepository;
        this.merchProductMapper = merchProductMapper;
        this.merchProductValidator = merchProductValidator;
    }

    public Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) throws ValidationException {
        LOGGER.info("getMerchProductsByFilters{}", dto);
        merchProductValidator.validateForFilter(dto);

        // Take care of nullable fields of dto
        Long artistId = null;
        if (dto.artistName() != null) {
            var artist = artistRepository.findArtistsByArtistName(dto.artistName());
            if (artist != null) {
                artistId = artist.getId();
            }
        }

        Integer userPoints = 0;
        if (userEmail != null) {
            var user = applicationUserRepository.findUserByEmail(userEmail);
            if (user != null && dto.isReward()) { //when user has enabled "show me awards i can afford"
                userPoints = user.getLoyaltyPoints();
            }
        }

        // Handle null category
        MerchCategory category = null;
        if (dto.category() != null) {
            category = MerchCategory.valueOf(dto.category());
        }

        LOGGER.info(artistId + " " + dto.maxPrice() + " " + category + " " + userPoints);
        List<MerchProduct> merchProducts = merchProductReposity.findMerchProductByFilter(
            artistId,
            dto.maxPrice(),
            category,
            userPoints,
            dto.isReward()
        );

        return merchProducts.stream()
            .map(merchProductMapper::entityToInfoDto);
    }

    @Override
    @Transactional
    public MerchProductDetailDto findById(Long id) throws NotFoundException {
        LOGGER.trace("findById {}", id);
        MerchProduct merch = merchProductReposity.findById(id).orElseThrow(() -> new NotFoundException("Merch Product does not exist"));

        return merchProductMapper.entityToDetailDto(merch);
    }

    public Image findOneImageLinkedToMerchProductByItsId(Long id) {
        MerchProduct curr = merchProductReposity.findById(id).orElseThrow(() -> new NotFoundException("Cannot find merchProduct with id " + id));

        if (curr.getImages() != null && !curr.getImages().isEmpty()) {
            return curr.getImages().get(0);
        }
        return null;
    }

    @Override
    public Stream<MerchInfoDto> getAllMerchProducts() {
        LOGGER.trace("GET /api/v1/merch/all");
        List<MerchProduct> merchList = merchProductReposity.findAll();

        return merchList.stream()
            .map(merchProductMapper::entityToInfoDto);
    }
}
