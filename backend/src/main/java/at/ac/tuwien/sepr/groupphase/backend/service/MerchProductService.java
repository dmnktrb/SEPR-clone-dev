package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import jakarta.mail.MessagingException;

import java.util.List;
import java.util.stream.Stream;

public interface MerchProductService {

    /**
     * Gets a list of all merchProducts.
     *
     * @return a stream of all merch products
     */
    Stream<MerchInfoDto> getAllMerchProducts();

    Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) throws ValidationException;

    /**
     * Gets a MerchProduct by Id.
     *
     * @param id id of the merch product
     * @return an instance of MerchProductDetailDto
     * @throws NotFoundException if the MerchProduct does not exist or is not found
     */
    MerchProductDetailDto findById(Long id) throws NotFoundException;

    /**
     * Gets the primary image of a merchProducts by its id.
     *
     * @param id the id of the merch product
     * @return the primary image of the merchProduct
     */
    Image findOneImageLinkedToMerchProductByItsId(Long id);

    /**
     * Buy merchProducts with a paymentCard.
     *
     * @param purchaseMerchandiseDto the merchProducts + payment details
     * @throws ValidationException if validation fails
     */
    void buyMerchProductWithPaymentCard(PurchaseMerchandiseDto purchaseMerchandiseDto) throws ValidationException, MessagingException;

    /**
     * Buys merchProducts with Loyalty Points.
     *
     * @param purchaseMerchandiseWithLoyaltyPointsDto the merchProducts + adress for order
     * @throws ValidationException if validation fails
     */
    void buyMerchProductWithLoyaltyPoints(PurchaseMerchandiseWithLoyaltyPointsDto purchaseMerchandiseWithLoyaltyPointsDto) throws ValidationException, MessagingException;

    List<MyMerchandiseDto> getMyMerchandise(SearchMyTicketsDto searchForEventsDto) throws ValidationException;

    /**
     * Buy all possible merchProducts with loyalty points and all others with a payment card.
     *
     * @param purchaseMerchandiseMixedDto the merchProducts + payment details
     * @throws ValidationException if validation fails
     */
    void buyMerchProductsWithLoyaltyPointsAndPaymentCard(PurchaseMerchandiseMixedDto purchaseMerchandiseMixedDto) throws ValidationException, MessagingException;
}
