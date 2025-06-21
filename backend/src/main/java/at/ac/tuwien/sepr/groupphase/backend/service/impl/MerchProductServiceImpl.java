package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleMerchProductDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.MerchProductValidator;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class MerchProductServiceImpl implements MerchProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final MerchProductRepository merchProductReposity;
    private final ArtistRepository artistRepository;
    private final ApplicationUserRepository applicationUserRepository;
    private final MerchProductMapper merchProductMapper;
    private final MerchProductValidator merchProductValidator;
    private final OrderRepository orderRepository;
    private final TicketValidator ticketValidator;
    private final TicketRepository ticketRepository;
    private final EmailServiceImpl emailService;

    @Autowired
    public MerchProductServiceImpl(MerchProductRepository merchProductRepository,
                                   ArtistRepository artistRepository,
                                   TicketRepository ticketRepository,
                                   TicketValidator ticketValidator,
                                   ApplicationUserRepository applicationUserRepository,
                                   MerchProductMapper merchProductMapper,
                                   MerchProductValidator merchProductValidator,
                                   OrderRepository orderRepository,
                                   EmailServiceImpl emailService) {
        this.ticketRepository = ticketRepository;
        this.ticketValidator = ticketValidator;
        this.merchProductReposity = merchProductRepository;
        this.artistRepository = artistRepository;
        this.applicationUserRepository = applicationUserRepository;
        this.merchProductMapper = merchProductMapper;
        this.merchProductValidator = merchProductValidator;
        this.orderRepository = orderRepository;
        this.emailService = emailService;
    }

    public Stream<MerchInfoDto> getMerchProductsByFilters(SearchForMerchDto dto, String userEmail) throws ValidationException {
        LOGGER.info("getMerchProductsByFilters{}", dto);
        merchProductValidator.validateForFilter(dto);


        Integer userPoints = 0; // thus, if anonymus user, he has 0 points and any comparison with "only affordable with loyalty points" will return nothing
        if (userEmail != null) {
            var user = applicationUserRepository.findUserByEmail(userEmail);
            if (user != null && dto.isReward()) {
                userPoints = user.getLoyaltyPoints();
            }
        }

        MerchCategory category = null;
        if (dto.category() != null) {
            category = MerchCategory.valueOf(dto.category());
        }

        List<MerchProduct> merchProducts = merchProductReposity.findMerchProductByFilter(
            dto.productName(),
            dto.artistName(),
            dto.maxPrice(),
            category,
            Long.valueOf(userPoints) * 10,
            dto.isReward()
        );

        LOGGER.info("Got {}", merchProducts);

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

    @Override
    @Transactional
    public Image findOneImageLinkedToMerchProductByItsId(Long id) {
        MerchProduct curr = merchProductReposity.findById(id).orElseThrow(() -> new NotFoundException("Cannot find merchProduct with id " + id));

        if (curr.getImages() != null && !curr.getImages().isEmpty()) {
            return curr.getImages().get(0);
        }
        return null;
    }

    @Override
    @Transactional
    public void buyMerchProductWithPaymentCard(PurchaseMerchandiseDto purchaseMerchandiseDto) throws ValidationException, MessagingException {
        if (merchProductValidator.validatePurchaseMerchandiseDto(purchaseMerchandiseDto)) {
            List<MerchProduct> merchList = new ArrayList<>();
            purchaseMerchandiseDto.idList().forEach(id -> {
                merchList.add(
                    merchProductReposity.findById(id)
                        .orElseThrow(() -> new NotFoundException("MerchProduct with id " + id + " not found"))
                );
            });

            List<Long> merchIds = merchList.stream()
                .map(MerchProduct::getId)
                .toList();

            LOGGER.info("Got Ids {}", merchList);

            List<Long> notFoundIds = purchaseMerchandiseDto.idList()
                .stream()
                .filter(id -> !merchIds.contains(id))
                .toList();

            if (!notFoundIds.isEmpty()) {
                throw new NotFoundException("Could not find MerchProducts with id" + notFoundIds);
            }

            Long price = 0L;

            for (MerchProduct merch : merchList) {
                price += merch.getPrice();
            }

            String email = SecurityContextHolder.getContext().getAuthentication().getName();

            ApplicationUser user = applicationUserRepository.findUserByEmail(email);

            if (user == null) {
                throw new UsernameNotFoundException("Could not find user with email" + email);
            }

            Order o = Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(price)
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .withCity(purchaseMerchandiseDto.city())
                .withCountry(purchaseMerchandiseDto.country())
                .withFirstName(purchaseMerchandiseDto.firstname())
                .withLastName(purchaseMerchandiseDto.lastname())
                .withHouseNr(purchaseMerchandiseDto.houseNr())
                .withStreet(purchaseMerchandiseDto.street())
                .withZipCode(purchaseMerchandiseDto.zipCode())
                .build();

            o = orderRepository.save(o);

            for (MerchProduct merch : merchList) {
                LOGGER.info(merch.getId().toString());
                if (merch.getItemsLeft() <= 0) {
                    orderRepository.deleteOrder(o.getId());
                    throw new ValidationException(
                        "Error Validating!",
                        List.of("Product with Id " + merch.getId() + " is sold out")
                    );
                }

                merch.addToOrders(o);

                merch.setItemsLeft(merch.getItemsLeft() - 1);
            }
            this.emailService.sendPurchaseEmailForMerchandiseAsHtml(email, "Merch Purchase Confirmed", user.getFirstName() + " " + user.getLastName(), merchList);
        }
    }

    @Override
    @Transactional
    public void buyMerchProductWithLoyaltyPoints(PurchaseMerchandiseWithLoyaltyPointsDto purchaseMerchandiseWithLoyaltyPointsDto) throws ValidationException, MessagingException {
        if (merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(purchaseMerchandiseWithLoyaltyPointsDto)) {
            List<MerchProduct> merchList = new ArrayList<>();
            purchaseMerchandiseWithLoyaltyPointsDto.idList().forEach(id -> {
                merchList.add(
                    merchProductReposity.findById(id)
                        .orElseThrow(() -> new NotFoundException("MerchProduct with id " + id + " not found"))
                );
            });

            List<Long> merchIds = merchList.stream()
                .map(MerchProduct::getId)
                .toList();

            LOGGER.info("Got Ids {}", merchList);

            List<Long> notFoundIds = purchaseMerchandiseWithLoyaltyPointsDto.idList()
                .stream()
                .filter(id -> !merchIds.contains(id))
                .toList();

            if (!notFoundIds.isEmpty()) {
                throw new NotFoundException("Could not find MerchProducts with id" + notFoundIds);
            }

            Long price = 0L;

            List<String> errors = new ArrayList<>();

            for (MerchProduct merch : merchList) {
                price += merch.getPrice();
                if (!merch.isReward()) {
                    errors.add("merchProduct with id " + merch.getId() + " cannot be bought with loyalty points");
                }
            }

            String email = SecurityContextHolder.getContext().getAuthentication().getName();

            ApplicationUser user = applicationUserRepository.findUserByEmail(email);

            if (user == null) {
                throw new UsernameNotFoundException("Could not find user with email" + email);
            }

            if ((user.getLoyaltyPoints() * 10L) < price) {
                errors.add("Cannot afford products with loyalty points" + user.getLoyaltyPoints());
            }

            if (!errors.isEmpty()) {
                throw new ValidationException("Cannot Validate", errors);
            }

            Order o = Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(0L)
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .withCity(purchaseMerchandiseWithLoyaltyPointsDto.city())
                .withCountry(purchaseMerchandiseWithLoyaltyPointsDto.country())
                .withFirstName(purchaseMerchandiseWithLoyaltyPointsDto.firstname())
                .withLastName(purchaseMerchandiseWithLoyaltyPointsDto.lastname())
                .withHouseNr(purchaseMerchandiseWithLoyaltyPointsDto.houseNr())
                .withStreet(purchaseMerchandiseWithLoyaltyPointsDto.street())
                .withZipCode(purchaseMerchandiseWithLoyaltyPointsDto.zipCode())
                .build();

            o = orderRepository.save(o);

            for (MerchProduct merch : merchList) {
                if (merch.getItemsLeft() <= 0) {
                    orderRepository.deleteOrder(o.getId());
                    throw new ValidationException(
                        "Error Validating!",
                        List.of("Product with Id " + merch.getId() + " is sold out")
                    );
                }

                merch.addToOrders(o);

                merch.setItemsLeft(merch.getItemsLeft() - 1);
            }

            user.setLoyaltyPoints((int) (user.getLoyaltyPoints() - (price / 10)));
            applicationUserRepository.save(user);

            this.emailService.sendPurchaseEmailForMerchandiseAsHtml(email, "Merch Purchase Confirmed", user.getFirstName() + " " + user.getLastName(), merchList);
        }
    }

    @Override
    @Transactional
    public void buyMerchProductsWithLoyaltyPointsAndPaymentCard(PurchaseMerchandiseMixedDto purchaseMerchandiseMixedDto) throws ValidationException, MessagingException {
        this.merchProductValidator.validatePurchaseMerchandiseMixedDto(purchaseMerchandiseMixedDto);
        List<MerchProduct> cardList = new ArrayList<>();
        purchaseMerchandiseMixedDto.idListCard().forEach(id -> {
            cardList.add(
                merchProductReposity.findById(id)
                    .orElseThrow(() -> new NotFoundException("MerchProduct with id " + id + " not found"))
            );
        });

        List<MerchProduct> pointList = new ArrayList<>();
        purchaseMerchandiseMixedDto.idListPoints().forEach(id -> {
            pointList.add(
                merchProductReposity.findById(id)
                    .orElseThrow(() -> new NotFoundException("MerchProduct with id " + id + " not found"))
            );
        });

        List<MerchProduct> totalList = new ArrayList<>(cardList);
        totalList.addAll(pointList);

        List<Long> merchIds = totalList.stream()
            .map(MerchProduct::getId)
            .toList();

        LOGGER.info("Got Ids {}", totalList);

        List<Long> notFound = new ArrayList<>(purchaseMerchandiseMixedDto.idListCard());

        notFound.addAll(purchaseMerchandiseMixedDto.idListPoints());

        List<Long> notFoundIds = notFound
            .stream()
            .filter(id -> !merchIds.contains(id))
            .toList();

        if (!notFoundIds.isEmpty()) {
            throw new NotFoundException("Could not find MerchProducts with id" + notFoundIds);
        }

        Long totalPrice = 0L;

        for (MerchProduct merch : cardList) {
            totalPrice += merch.getPrice();
        }

        Long totalLoyaltyPointPrice = 0L;

        for (MerchProduct merch : pointList) {
            totalLoyaltyPointPrice += merch.getPrice();
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        ApplicationUser user = applicationUserRepository.findUserByEmail(email);

        if (user == null) {
            throw new UsernameNotFoundException("Could not find user with email" + email);
        }

        List<String> errors = new ArrayList<>();

        if ((user.getLoyaltyPoints() * 10L) < totalLoyaltyPointPrice) {
            System.out.println(user.getLoyaltyPoints());
            errors.add("Cannot afford products with loyalty points" + user.getLoyaltyPoints());
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Cannot Validate", errors);
        }

        Order o = Order.OrderBuilder.anOrder()
            .withUser(user)
            .withPrice(totalPrice)
            .withOrderDate(LocalDateTime.now())
            .withOrderType(OrderType.MERCH)
            .withCity(purchaseMerchandiseMixedDto.city())
            .withCountry(purchaseMerchandiseMixedDto.country())
            .withFirstName(purchaseMerchandiseMixedDto.firstname())
            .withLastName(purchaseMerchandiseMixedDto.lastname())
            .withHouseNr(purchaseMerchandiseMixedDto.houseNr())
            .withStreet(purchaseMerchandiseMixedDto.street())
            .withZipCode(purchaseMerchandiseMixedDto.zipCode())
            .build();

        o = orderRepository.save(o);

        for (MerchProduct merch : totalList) {
            if (merch.getItemsLeft() <= 0) {
                orderRepository.deleteOrder(o.getId());
                throw new ValidationException(
                    "Error Validating!",
                    List.of("Product with Id " + merch.getId() + " is sold out")
                );
            }

            merch.addToOrders(o);

            merch.setItemsLeft(merch.getItemsLeft() - 1);
            user.setLoyaltyPoints((int) (user.getLoyaltyPoints() - (totalLoyaltyPointPrice / 10)));
            applicationUserRepository.save(user);
            this.emailService.sendPurchaseEmailForMerchandiseAsHtml(email, "Merch Purchase Confirmed", user.getFirstName() + " " + user.getLastName(), totalList);
        }
    }

    @Override
    public Stream<MerchInfoDto> getAllMerchProducts() {
        LOGGER.trace("GET /api/v1/merch/all");
        List<MerchProduct> merchList = merchProductReposity.findAll();

        return merchList.stream()
            .map(merchProductMapper::entityToInfoDto);


    }

    public List<MyMerchandiseDto> getMyMerchandise(SearchMyTicketsDto searchForMerchandiseDto) throws ValidationException {
        this.ticketValidator.validateForSearch(searchForMerchandiseDto);

        List<MyMerchandiseDto> listOfMyMerchandiseDtos = new ArrayList<>();
        List<Order> orders = this.merchProductReposity.findMerchOrderIdsAndDatesByUserEmailAndOptionalInput(
            searchForMerchandiseDto.email(), searchForMerchandiseDto.input()
        );



        List<Long> orderIds = orders.stream()
            .map(Order::getId)
            .collect(Collectors.toList());
        if (orderIds != null && !orderIds.isEmpty()) {
            LOGGER.info("Found merch order IDs: " + orderIds);

            for (Long orderId : orderIds) {
                List<MerchProduct> merchProducts = this.merchProductReposity.findMerchProductsByOrderId(orderId);
                LOGGER.info("Products for order " + orderId + ": " + merchProducts);

                if (merchProducts != null && !merchProducts.isEmpty()) {
                    List<SimpleMerchProductDto> merchDtos = merchProductMapper.merchProductsToSimpleDtos(merchProducts);
                    Long totalPrice = this.merchProductReposity.findTotalPriceByOrderId(orderId);

                    LocalDateTime orderDate = this.merchProductReposity.getDateOfOrder(orderId);
                    listOfMyMerchandiseDtos.add(new MyMerchandiseDto(orderId, merchDtos, totalPrice, orderDate));
                }
            }
        }
        return listOfMyMerchandiseDtos;

    }
}
