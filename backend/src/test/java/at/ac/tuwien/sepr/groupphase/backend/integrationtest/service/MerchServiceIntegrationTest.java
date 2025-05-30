package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class MerchServiceIntegrationTest {

    @Autowired
    private MerchProductService merchProductService;

    @Autowired
    private MerchProductRepository merchProductRepository;

    @Autowired
    private MerchProductMapper merchProductMapper;

    @BeforeEach
    public void setup() {
        merchProductRepository.deleteAll();

        MerchProduct product1 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("Shirt")
            .withDescription("Shirt Description")
            .withPrice(25L)
            .withReward(false)
            .build();

        MerchProduct product2 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("Poster")
            .withDescription("Poster Description")
            .withPrice(100L)
            .withReward(true)
            .build();

        merchProductRepository.saveAll(List.of(product1, product2));
    }

    @Test
    public void getAllMerchProducts_withProducts_returnsAllMappedDtos() {

        List<MerchInfoDto> result = merchProductService.getAllMerchProducts().toList();

        assertAll(
            () -> assertEquals(2, result.size()),
            () -> assertTrue(result.stream().anyMatch(p -> p.name().equals("Shirt"))),
            () -> assertTrue(result.stream().anyMatch(p -> p.name().equals("Poster")))
        );
    }

    @Test
    public void getAllMerchProducts_withNoProducts_returnsEmptyList() {
        merchProductRepository.deleteAll();

        List<MerchInfoDto> result = merchProductService.getAllMerchProducts().toList();

        assertTrue(result.isEmpty());
    }

    @Test
    public void findOneImageLinkedToMerchProductByItsId_withImage_returnsImage() {
        merchProductRepository.deleteAll();

        Image image = Image.ImageBuilder.anImage()
            .withData(new byte[]{1, 2, 3})
            .withFiletype("image/png")
            .build();

        MerchProduct product = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("Shirt")
            .withPrice(250L)
            .withDescription("Shirt Description")
            .withImages(List.of(image))
            .withReward(false)
            .build();

        MerchProduct saved = merchProductRepository.save(product);

        Image result = merchProductService.findOneImageLinkedToMerchProductByItsId(saved.getId());

        assertAll(
            () -> assertNotNull(result)
        );
    }

    @Test
    public void findOneImageLinkedToMerchProductByItsId_withNoImage_returnsNull() {
        merchProductRepository.deleteAll();

        MerchProduct product = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("NoImage")
            .withPrice(150L)
            .withImages(List.of())
            .withDescription("Shirt Description")
            .withReward(false)
            .build();

        MerchProduct saved = merchProductRepository.save(product);

        Image result = merchProductService.findOneImageLinkedToMerchProductByItsId(saved.getId());

        assertNull(result);
    }

    @Test
    public void findOneImageLinkedToMerchProductByItsId_withInvalidId_throwsNotFoundException() {
        long nonExistentId = -999L;

        assertThrows(NotFoundException.class, () ->
            merchProductService.findOneImageLinkedToMerchProductByItsId(nonExistentId)
        );
    }
}
