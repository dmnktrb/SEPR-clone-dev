package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.MerchProductServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.MerchProductValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@Transactional
class MerchServiceUnitTest {
    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private ApplicationUserRepository applicationUserRepository;

    @Mock
    private MerchProductMapper merchProductMapper;

    @Mock
    private MerchProductRepository merchProductRepository;

    @Mock
    private MerchProductValidator merchProductValidator;

    @InjectMocks
    private MerchProductServiceImpl merchProductService;

    private MerchProduct merchProduct;
    private Image image;

    private MerchProduct mockMerchProduct;
    private MerchProductDetailDto mockDto;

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

        setupTestData();
    }

    private void setupTestData() {
        mockMerchProduct = new MerchProduct();
        mockMerchProduct.setId(1L);
        mockMerchProduct.setName("Test Product");
        mockMerchProduct.setDescription("Test Description");
        mockMerchProduct.setPrice(999L);
        mockMerchProduct.setItemsLeft(10);
        mockMerchProduct.setReward(false);
        mockMerchProduct.setCategory(MerchCategory.CLOTHING);
        mockMerchProduct.setSigned(true);

        Artist mockArtist = new Artist();
        mockArtist.setArtistName("Test Artist");
        mockMerchProduct.setArtist(mockArtist);

        Image image1 = new Image();
        image1.setId(1L);
        Image image2 = new Image();
        image2.setId(2L);
        mockMerchProduct.setImages(List.of(image1, image2));

        // Setup the expected DTO
        mockDto = new MerchProductDetailDto(
            1L,
            "Test Product",
            "Test Description",
            999L,
            10,
            false,
            MerchCategory.CLOTHING,
            true,
            "Test Artist",
            List.of(1L, 2L)
        );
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

    @Test
    public void givenValidId_whenFindById_thenReturnMerchProductDetailDto() {
        // Given
        when(merchProductRepository.findById(1L))
            .thenReturn(Optional.of(mockMerchProduct));
        when(merchProductMapper.entityToDetailDto(mockMerchProduct))
            .thenReturn(mockDto);

        // When
        MerchProductDetailDto result = merchProductService.findById(1L);

        // Then
        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(1L, result.id()),
            () -> assertEquals("Test Product", result.name()),
            () -> assertEquals(List.of(1L, 2L), result.imageIds())
        );

        verify(merchProductRepository).findById(1L);
        verify(merchProductMapper).entityToDetailDto(mockMerchProduct);
    }

    @Test
    public void givenInvalidId_whenFindById_thenThrowNotFoundException() {
        // Given
        when(merchProductRepository.findById(99L))
            .thenReturn(Optional.empty());

        // When / Then
        assertThrows(NotFoundException.class, () -> {
            merchProductService.findById(99L);
        });

        verify(merchProductRepository).findById(99L);
        verify(merchProductMapper, never()).entityToDetailDto(any());
    }

    @Test
    public void givenNullId_whenFindById_thenThrowIllegalArgumentException() {
        assertThrows(NotFoundException.class, () -> {
            merchProductService.findById(null);
        });
    }
}

