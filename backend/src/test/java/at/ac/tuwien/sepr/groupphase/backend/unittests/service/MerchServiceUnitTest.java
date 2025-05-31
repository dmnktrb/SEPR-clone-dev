package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.MerchProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MerchServiceUnitTest {
    @Mock
    private MerchProductRepository merchProductRepository;

    @Mock
    private MerchProductMapper merchProductMapper;

    @InjectMocks
    private MerchProductServiceImpl merchProductService;

    private MerchProduct mockMerchProduct;
    private MerchProductDetailDto mockDto;

    @BeforeEach
    void setUp() {
        clearRepositories();
        setupTestData();

    }
    private void clearRepositories() {
        merchProductRepository.deleteAll();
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
