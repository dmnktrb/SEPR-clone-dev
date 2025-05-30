package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.MerchProductServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.MerchProductValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Transactional
class MerchServiceUnitTest {

    @Mock
    private MerchProductRepository merchProductRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private ApplicationUserRepository applicationUserRepository;

    @Mock
    private MerchProductMapper merchProductMapper;

    @Mock
    private MerchProductValidator merchProductValidator;

    @InjectMocks
    private MerchProductServiceImpl merchProductService;

    private MerchProduct merchProduct;
    private Image image;

    @BeforeEach
    void setup() {
        merchProductRepository.deleteAll();
        artistRepository.deleteAll();
        image = new Image();
        image.setId(1L);
        image.setData(new byte[]{1, 2, 3});

        merchProduct = new MerchProduct();
        merchProduct.setId(100L);
        merchProduct.setImages(List.of(image));
    }

    @Test
    void findOneImageLinkedToMerchProductByItsId_existingId_returnsImage() {
        when(merchProductRepository.findById(100L)).thenReturn(Optional.of(merchProduct));

        Image result = merchProductService.findOneImageLinkedToMerchProductByItsId(100L);

        assertNotNull(result);
        assertEquals(image, result);
    }

    @Test
    void findOneImageLinkedToMerchProductByItsId_nonexistentId_throwsNotFoundException() {
        when(merchProductRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> merchProductService.findOneImageLinkedToMerchProductByItsId(999L));

        assertTrue(ex.getMessage().contains("Cannot find merchProduct with id 999"));
    }

    @Test
    void getAllMerchProducts_returnsAllMappedDtos() {
        MerchProduct merch1 = new MerchProduct();
        merch1.setId(1L);
        MerchProduct merch2 = new MerchProduct();
        merch2.setId(2L);

        MerchInfoDto dto1 = new MerchInfoDto(1L, 1000L, true, "Tshirt", "A tshirt", "Tung Tung Tung Sahur");
        MerchInfoDto dto2 = new MerchInfoDto(2L, 200L, false, "Cap", "a cap", "Bobadiro Crocodilo");

        when(merchProductRepository.findAll()).thenReturn(List.of(merch1, merch2));
        when(merchProductMapper.entityToInfoDto(merch1)).thenReturn(dto1);
        when(merchProductMapper.entityToInfoDto(merch2)).thenReturn(dto2);

        Stream<MerchInfoDto> resultStream = merchProductService.getAllMerchProducts();
        List<MerchInfoDto> resultList = resultStream.toList();

        assertAll(
            () -> assertEquals(2, resultList.size()),
            () -> assertEquals("Tshirt", resultList.get(0).name()),
            () -> assertEquals("Cap", resultList.get(1).name())
        );
    }
}
