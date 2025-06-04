import { Component, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import {FormControl, FormGroup, FormsModule, NgForm, ReactiveFormsModule} from "@angular/forms";
import { DatePipe, NgClass, NgForOf, NgIf } from "@angular/common";
import { Router, RouterLink } from "@angular/router";
import { NewsPageService } from "../../services/news-page.service";
import { AuthService } from "../../services/auth.service";
import { PaymentCard, PaymentCardForPaymentDto, SavedPaymentCardForDisplay } from "../../dtos/paymentCard";
import { PaymentCardService } from "../../services/paymentCard.service";
import { mapTicketsToCreateDtos, PurchaseTicketDto, ReserveTicketDto, ticketDto } from "src/app/dtos/ticketDto";
import { TicketService } from "../../services/ticket.service";
import { ModalService } from '../../services/modal.service';
import { ToastrService } from "ngx-toastr";
import { Location } from "@angular/common";
import { ActivatedRoute } from "@angular/router";
import {userDataDto, UserUpdateDto} from "../../dtos/applicationUser";
import {ApplicationuserService} from "../../services/applicationuser.service";
import {HttpClient} from "@angular/common/http";
import {
    MinimalMerchInfoWithPictureDto,
    PurchaseMerchandiseDto,
    PurchaseMerchandiseWithLoyaltyPointsDto
} from "../../dtos/merchProduct";
import {MerchProductService} from "../../services/merchproduct.service";
import {MinimalMerchInfoWithPictureDto} from "../../dtos/merchProduct";

@Component({
    selector: 'app-checkout',
    templateUrl: './checkout.html',
    standalone: true,
    imports: [
        FormsModule,
        NgForOf,
        NgIf,
        NgClass,
        DatePipe,
        CommonModule,
        ReactiveFormsModule
    ]
})
export class Checkout implements OnInit {

    /**
     * Carts of a user that are saved
     */
    paymentCards: SavedPaymentCardForDisplay[] | null = null;

    /**
     * All Merch Articles in the cart
     */
    merchArticles: MinimalMerchInfoWithPictureDto[] = [];

    user = {
        firstName: '',
        lastName: '',
        city: '',
        street: '',
        houseNr: '',
        zipCode: null,
        country: ''
    };

    isDropdownVisible = false;
    isCountryValid = true;
    countries: String[] = [];
    filteredCountries = [...this.countries];


    activeTab: String = "buyWithCard";
    /**
     * if a new card is added, this is used to sa
     */
    paymentDetails: PaymentCardForPaymentDto = new PaymentCardForPaymentDto();
    /**
     * name of Cardholder, used to build paymentDetails
     */
    name: string = "";

    /**
     * Expiry date as a string, used to build paymentDetails
     */
    expiryInput: string = "";

    private selectionTimer: any = null;
    private SELECTION_TIMEOUT_MS = 20 * 60 * 1000;
    countdownSeconds: number = this.SELECTION_TIMEOUT_MS / 1000;
    intervalId: any = null;


    /**
     * hardcoded tickets to display
     */
    tickets: ticketDto[] = []
    /**
     * Card currenctly selected
     */
    selectedCardId: number | null = null;

    /**
     * uuids to display when payment finishes
     */
    uuids: String[] | null = null;
    purchasingReservedTickets: boolean = false;
    orderId: number = 0;


    isCardFlipped = false;

    /**
     * A boolean that shows if there are merch products in the cart
     */
    isMerch: boolean = false;

    /**
     * Total price of cart
     */
    price: number = 0;

    isModalOpen = false;
    isInAddCreditCard = false;

    merchProductMode = "onlyReward"

    constructor(
        private newsPageService: NewsPageService,
        public router: Router,
        private paymentCardService: PaymentCardService,
        private ticketService: TicketService,
        private authService: AuthService,
        public modalService: ModalService,
        public applicationUserService: ApplicationuserService,
        private route: ActivatedRoute,
        public notification: ToastrService,
        private location: Location,
        private toastr: ToastrService,
        private http: HttpClient,
        private merchProductService: MerchProductService
    ) {
    }

    ngOnInit() {
        const isMerchString = sessionStorage.getItem("isMerch");
        const isMerch = isMerchString === 'true';

        if (isMerch) {
            this.loadMerch();
            this.loadCards();
            this.loadUser();
            this.getCountries();
            this.isMerch = true;
            return;
        }


        const raw = sessionStorage.getItem('tickets');
        console.log(raw)
        this.tickets = raw ? JSON.parse(raw) : [];
        sessionStorage.removeItem('tickets');
        this.startSelectionTimer();

        this.updatePrice();

        const type = sessionStorage.getItem('type');
        if (type === "reserve") {
            sessionStorage.removeItem('type');
            this.onReserve()
        }

        sessionStorage.removeItem('type');

        this.loadCards()

        this.loadUser()

        this.getCountries();

        this.route.queryParams.subscribe({
            next: params => {
                this.orderId = params['orderId'];
                if (this.orderId) {
                    this.ticketService
                        .getAlLReservedTicketsOfOrderByOrderId(this.orderId)
                        .subscribe({
                            next: tickets => {
                                this.tickets = tickets;
                                this.purchasingReservedTickets = true;
                                this.updatePrice();
                            },
                            error: err => {
                                console.error("Failed to load reserved tickets", err);
                                this.toastr.error("Failed to load reserved tickets");
                            }
                        });
                }
            },
            error: err => {
                console.error("Failed to read route params", err);
                this.toastr.error("Routing error");
            }
        });
    }

    /**
     * Submit card to save
     */
    submitCard() {
        if (!this.name || !this.expiryInput) {
            console.error("Missing required fields");
            this.notification.error("Missing required fields");
            return;
        }

        const cardHolder = this.name;

        const expiryDate = new Date(this.expiryInput);

        this.paymentDetails = {
            cardHolderName: cardHolder,
            cardNumber: Number(this.cardNumber),
            cvvNumber: this.paymentDetails.cvvNumber,
            expiryDate: expiryDate
        };

        this.paymentCardService.saveCard(this.paymentDetails).subscribe({
            next: () => {
                console.log("Card saved successfully");
                this.notification.success("Payment saved successfully");
                this.loadCards();
                this.name = "";
                this.expiryInput = "";
                this.activeTab = "hasCards";
            },
            error: (err) => {
                console.error("Failed to save card", err);
            }
        });

        this.paymentDetails = new PaymentCardForPaymentDto();
        this.isInAddCreditCard = false;
    }

    /**
     * Decides wheter cardNumber is valid
     */
    isCardNumberValid(): boolean {
        // Prüfe hier die reine Ziffernzahl, z.B. 16 Stellen
        if (this.cardNumber.length !== 16) return false;

        // Luhn Check erwartet number, also parseInt
        return this.luhnCheck(Number(this.cardNumber));
    }


    /**
     * Decides wheter cvv is valid
     */
    isCvvValid(): boolean {
        return this.paymentDetails.cvvNumber?.toString().length === 3;
    }

    onCvvFocus(): void {
        this.isCardFlipped = true;
    }

    onCvvBlur(): void {
        this.isCardFlipped = false;
    }

    /**
     * Algorithm that is used to decide if cardnumber is valid
     *
     * @param cardNumber cardnumber that should be checked
     */
    luhnCheck(cardNumber: number): boolean {
        if (cardNumber == null) {
            return false;
        }
        const numberStr = Math.abs(cardNumber).toString();
        const digits = numberStr.split('').map(d => parseInt(d, 10));

        let sum = 0;
        const length = digits.length;

        for (let i = 0; i < length; i++) {
            let digit = digits[length - i - 1];
            if (i % 2 === 1) {
                digit *= 2;
            }

            sum += digit > 9 ? digit - 9 : digit;
        }
        console.log(sum)
        return sum % 10 === 0;
    }


    onKeyDown(event: KeyboardEvent) {
        const allowedKeys = ['Backspace', 'ArrowLeft', 'ArrowRight', 'Tab', 'Delete'];

        if (
            !allowedKeys.includes(event.key) &&
            !/^\d$/.test(event.key)
        ) {
            event.preventDefault();
        }
    }

    onPaste(event: ClipboardEvent) {
        const pastedText = event.clipboardData?.getData('text') ?? '';
        if (!/^\d+$/.test(pastedText)) {
            event.preventDefault();
        }
    }

    async confirmDelete(card: SavedPaymentCardForDisplay) {
        this.isModalOpen = true;
        const confirmed = await this.modalService.confirm({
            message: `Are you sure you want to delete the credit card ending with ${card.lastFourDigits}? This action cannot be undone.`,
            title: 'Please Confirm',
            confirmText: 'Delete',
            cancelText: 'Cancel',
            confirmColor: 'bg-red-600 hover:bg-red-700'
        });

        if (confirmed) {
            this.deleteCard(card)
        }
        this.isModalOpen = false;
    }

    submitSelectedCard(): void {
        if (!this.selectedCardId) {
            this.toastr.error('Please choose a card first');
            return;
        }

        this.paymentCardService.getCard(this.selectedCardId).subscribe({
            next: card => {
                const ticketsForPayment = mapTicketsToCreateDtos(
                    this.tickets,
                    false
                );

                if (this.purchasingReservedTickets) {
                    this.ticketService.buyReservedTicket(this.orderId).subscribe({
                        next: (response) => {
                            this.uuids = response.uuids;
                            this.toastr.success(
                                'Reserved tickets purchased successfully'
                            );
                            this.router.navigate(['/tickets']);
                        },
                        error: err => {
                            console.error("Failed to purchase reserved tickets", err);
                            this.toastr.error('Failed to purchase reserved tickets');
                        }
                    });
                } else {
                    const purchaseTicketsDto: PurchaseTicketDto = {
                        createTicketDtos: ticketsForPayment,
                        paymentCardForPaymentDto: card,
                        saveCard: false,
                        street: this.user.street,
                        city: this.user.city,
                        firstname: this.user.firstName,
                        lastname: this.user.lastName,
                        houseNr: this.user.houseNr,
                        zipCode: this.user.zipCode,
                        country: this.user.country
                    };
                    // if buyTickets were implemented:
                    // this.ticketService.buyTickets(purchaseTicketsDto).subscribe({
                    //   next: response => {
                    //     this.uuids = response.uuids;
                    //     this.toastr.success('Tickets purchased successfully');
                    //   },
                    //   error: err => {
                    //     console.error('Failed to purchase tickets', err);
                    //     this.toastr.error('Failed to purchase tickets');
                    //   }
                    // });
                    this.toastr.info(
                        'Purchase flow not yet implemented (see console)'
                    );
                }
            },
            error: err => {
                console.error('Failed to retrieve card', err);
                this.toastr.error('Failed to retrieve card details');
            }
        });
    }


    isBuying: boolean = false;

    /**
     * Used to buy tickets, not yet fully implemented
     */
    buyTickets(): void {
        console.log(this.user)
        if (!this.selectedCardId) {
            this.toastr.error('Please choose a card first');
            return;
        }

        if (!this.isUserDataComplete()) {
            this.toastr.error('Please fill out the billing adress');
            return;
        }

        this.isBuying = true;

        this.paymentCardService.getCard(this.selectedCardId).subscribe({
            next: (card) => {
                console.log(card);
                const ticketsForPayment = mapTicketsToCreateDtos(this.tickets, false);
                console.log(ticketsForPayment);

                if (this.purchasingReservedTickets) {
                    this.ticketService.buyReservedTicket(this.orderId).subscribe({
                        next: (response) => {
                            this.uuids = response.uuids;
                            this.toastr.success(
                                'Reserved tickets purchased successfully'
                            );
                            setTimeout(() => {
                                this.activeTab = "paymentSuccess";
                                this.isBuying = false;
                            }, 1000);
                        },
                        error: (err) => {
                            if (err.error?.message) {
                                this.notification.error(err.error.message, "Payment failed");
                            } else {
                                this.notification.error("Reservation failed. Please try again.", "Error");
                            }
                            this.isBuying = false;
                        }
                    });
                } else {
                    const purchaseTicketsDto: PurchaseTicketDto = {
                        createTicketDtos: ticketsForPayment,
                        paymentCardForPaymentDto: card,
                        saveCard: false,
                        street: this.user.street,
                        city: this.user.city,
                        firstname: this.user.firstName,
                        lastname: this.user.lastName,
                        houseNr: this.user.houseNr,
                        zipCode: this.user.zipCode,
                        country: this.user.country
                    };
                    this.ticketService.buyTickets(purchaseTicketsDto).subscribe({
                        next: (response) => {
                            this.uuids = response.uuids;
                            setTimeout(() => {
                                this.activeTab = "paymentSuccess";
                                this.isBuying = false;
                            }, 1000);
                        },
                        error: (err) => {
                            if (err.error?.message) {
                                this.notification.error(err.error.message, "Payment failed");
                            } else {
                                this.notification.error("Payment failed. Please try again.", "Error");
                            }
                            this.isBuying = false;
                        }
                    });
                }
            },
            error: (err) => {
                console.error("Failed to retrieve payment card:", err);
                this.toastr.error('Failed to retrieve payment card');
                this.isBuying = false;
            }
        });
    }


    /**
     * Load crads of a user
     */
    loadCards(): void {
        this.paymentCardService.getPaymentCardsOfUser().subscribe({
            next: cards => {
                this.paymentCards = cards;
                if (cards.length > 0) {
                    this.activeTab = "hasCards";
                    this.selectCard(this.paymentCards[0]);
                }
            },
            error: err => {
                console.error("Failed to load cards", err);
                this.toastr.error("Failed to load saved cards");
                this.paymentCards = [];
            }
        });
    }


    onReserve() {
        console.log("clicked")
        const ticketsForReservation = mapTicketsToCreateDtos(this.tickets, true)
        console.log(ticketsForReservation)
        const reserveTicketDto: ReserveTicketDto = {
            createTicketDtos: ticketsForReservation,
        }
        this.ticketService.reserveTickets(reserveTicketDto).subscribe({
            next: (response) => {
                this.uuids = response.uuids;
                this.activeTab = "reservationSuccess"
            }, error: (err) => {
                if (err.error?.message) {
                    this.notification.error(err.error.message, "Reservation failed");
                } else {
                    this.notification.error("Reservation failed. Please try again.", "Error");
                }
            }
        });
    }

    /**
     * Selects a card
     *
     * @param card the card that is sleceted
     */
    selectCard(card: SavedPaymentCardForDisplay): void {
        this.selectedCardId = this.isSelected(card) ? null : card.id;
    }

    isSelected(card: SavedPaymentCardForDisplay): boolean {
        return this.selectedCardId === card.id;
    }

    /**
     * Deletes a card
     *
     * @param card the cart that will be deleted
     */
    deleteCard(card: SavedPaymentCardForDisplay) {
        this.paymentCardService.deleteCard(card.id).subscribe({
            next: () => {
                this.toastr.success('Card deleted successfully');
                this.loadCards();
                this.updatePrice();
            },
            error: err => {
                console.error('Failed to delete card', err);
                this.toastr.error('Failed to delete card');
            }
        });
    }

    /**
     * Changes tab to form to add card
     */
    addCard() {
        this.activeTab = "addNewCard";
        this.isInAddCreditCard = true;
    }

    cancelCardForm() {
        this.activeTab = 'hasCards';
        this.name = '';
        this.cardNumber = '';
        this.expiryInput = '';
        this.isInAddCreditCard = false;
    }

    async deleteTicket(ticket: ticketDto) {
        const confirmed = await this.modalService.confirm({
            message:
                'Do you really want to delete this ticket? There will be no more chance to reverse your decision',
            title: 'Please Confirm',
            confirmText: 'Delete',
            cancelText: 'Cancel',
            confirmColor: 'bg-blue-600 hover:bg-blue-700'
        });

        if (!confirmed) {
            this.toastr.info('Ticket deletion cancelled');
            return;
        }

        if (confirmed) {
            if (this.purchasingReservedTickets) {
                this.ticketService.removeTicketsFromOrderBasedOnTicketIds([ticket.id], this.orderId).subscribe({
                    next: () => {
                        this.tickets = this.tickets.filter(t => t.id !== ticket.id);
                    },
                    error: err => {
                        console.error('Failed to remove reserved ticket', err);
                    }
                });
            } else {
                this.tickets = this.tickets.filter(t =>
                    t.performanceId !== ticket.performanceId ||
                    t.seatRowNumber !== ticket.seatRowNumber ||
                    t.seatColNumber !== ticket.seatColNumber
                );
                this.updatePrice();
                if (this.tickets.length <= 0) {
                    this.router.navigate(['/'])
                }
            }
        }
    }

    private startSelectionTimer(): void {
        this.clearSelectionTimer();

        this.countdownSeconds = this.SELECTION_TIMEOUT_MS / 1000;

        this.intervalId = setInterval(() => {
            this.countdownSeconds--;
            if (this.countdownSeconds <= 0) {
                this.clearSelectionTimer();
                this.openTimeoutModal();
            }
        }, 1000);

    }

    timeoutModalOpen = false;

    openTimeoutModal(): void {
        this.timeoutModalOpen = true;
    }

    closeTimeoutModal(): void {
        this.timeoutModalOpen = false;
    }

    onTimeoutModalClose(): void {
        this.closeTimeoutModal();
        this.router.navigate(['/events']);
    }

    backToPerformance(): void {
        this.closeTimeoutModal();
    }

    get countdownMinutes(): string {
        const minutes = Math.floor(this.countdownSeconds / 60);
        return minutes.toString().padStart(2, '0');
    }

    get countdownDisplaySeconds(): string {
        const seconds = this.countdownSeconds % 60;
        return seconds.toString().padStart(2, '0');
    }


    private clearSelectionTimer(): void {
        if (this.selectionTimer) {
            clearTimeout(this.selectionTimer);
            this.selectionTimer = null;
        }
        if (this.intervalId) {
            clearInterval(this.intervalId);
            this.intervalId = null;
        }
    }


    cardNumber: string = '';

    formatCardNumber(raw: string): string {
        const digitsOnly = raw.replace(/\D/g, '');
        // Füge alle 4 Ziffern ein '-'
        return digitsOnly.replace(/(.{4})/g, '$1-').replace(/-$/, '');
    }

    onCardNumberInput(value: string): void {
        this.cardNumber = value.replace(/\D/g, '');
        console.log(this.cardNumber);
        console.log(this.isCardNumberValid());
    }

    private updatePrice() {
        this.price = 0;
        this.tickets.forEach(ticket => {
            this.price += ticket.price;
        });
    }

    goBack(): void {
        this.location.back();
    }


    private loadUser() {
        this.authService.getUserProfile().subscribe({
            next: (data: userDataDto) => {
                console.log('Received user data:', data);
                this.user.firstName = data.firstName;
                this.user.lastName = data.lastName;
                this.user.city = data.city ?? '';
                this.user.street = data.street ?? '';
                this.user.houseNr = data.houseNr ?? '';
                this.user.country = data.country ?? '';
                this.user.zipCode = data.zipCode ?? null;

            },
            error: (error) => {
                console.error('Error loading user data', error);
                this.router.navigate(['/']);
            }
        });
    }



    getCountries(): void {
        this.http.get('https://restcountries.com/v3.1/all').subscribe((data: any) => {
            this.countries = data.map((country: any) => country.name.common);
        });
    }

    searchCountry(event: any): void {
        const query = event.target.value.toLowerCase();
        this.filteredCountries = this.countries.filter(country =>
            country.toLowerCase().includes(query)
        );
        this.isDropdownVisible = this.filteredCountries.length > 0;
    }

    selectCountry(country: string): void {
        this.user.country = country;
        this.filteredCountries = [];
        this.isDropdownVisible = false;
        this.isCountryValid = true;
    }

    validateCountry(): void {
        this.isCountryValid = this.countries.includes(this.user.country);
    }

    onCountryBlur() {
        setTimeout(() => {
            this.isDropdownVisible = false;
            this.isCountryValid = this.countries.includes(this.user.country);
        }, 150);
    }

    isUserDataComplete(): boolean {
        const requiredFields = [
            this.user.firstName,
            this.user.lastName,
            this.user.city,
            this.user.street,
            this.user.houseNr,
            this.user.country,
            this.user.zipCode
        ];

        return requiredFields.every(value =>
            value !== null &&
            value !== undefined &&
            !(typeof value === 'string' && value.trim() === '')
        );
    }

    loadMerch() {
        const raw = sessionStorage.getItem('merch');
        console.log(raw)
        this.merchArticles = raw ? JSON.parse(raw) : [];
        this.calculateMerchPrice();
        this.checkLoyaltyPointAvailable()
    }

    calculateMerchPrice() {
        this.merchArticles.forEach((article: MinimalMerchInfoWithPictureDto) => {
            this.price += article.price
        })
    }

    async deleteMerchProduct(article: MinimalMerchInfoWithPictureDto) {
        const confirmed = await this.modalService.confirm({
            message:
                'Do you really want to delete this article? There will be no more chance to reverse your decision',
            title: 'Please Confirm',
            confirmText: 'Delete',
            cancelText: 'Cancel',
            confirmColor: 'bg-blue-600 hover:bg-blue-700'
        });

        if (!confirmed) {
            this.toastr.info('Article deletion cancelled');
            return;
        }

        // Debug: Log before filtering
        console.log('Before deletion - merchArticles:', this.merchArticles);
        console.log('Article to delete:', article);
        console.log('Article merchId:', article.merchId);

        // Remove the article from the local array
        const originalLength = this.merchArticles.length;
        this.merchArticles = this.merchArticles.filter(t => {
            console.log('Comparing:', t.merchId, '!==', article.merchId, '=', t.merchId !== article.merchId);
            return t.merchId !== article.merchId;
        });

        // Debug: Log after filtering
        console.log('After deletion - merchArticles:', this.merchArticles);
        console.log('Items removed:', originalLength - this.merchArticles.length);

        // Update sessionStorage with the modified array
        sessionStorage.setItem('merch', JSON.stringify(this.merchArticles));
        console.log('Updated sessionStorage:', sessionStorage.getItem('merch'));

        this.price = 0;
        this.calculateMerchPrice();
        this.checkLoyaltyPointAvailable()

        // Navigate to home if no articles left
        if (this.merchArticles.length <= 0) {
            sessionStorage.removeItem('merch'); // Clean up empty cart
            this.router.navigate(['/']);
        }

        this.toastr.success('Article removed from cart');
    }

    onBuyMerchArticles() {
        console.log(this.user)
        if (!this.selectedCardId) {
            this.toastr.error('Please choose a card first');
            return;
        }

        if (!this.isUserDataComplete()) {
            this.toastr.error('Please fill out the billing adress');
            return;
        }

        this.isBuying = true;

        this.paymentCardService.getCard(this.selectedCardId).subscribe({
            next: (card) => {
                console.log(card);
                const merchIdForPayment = this.merchArticles.map(merch => merch.merchId);
                console.log(merchIdForPayment);
                const purchaseMerchandiseDto: PurchaseMerchandiseDto = {
                    idList: merchIdForPayment,
                    paymentCardForPaymentDto: card,
                    saveCard: false,
                    street: this.user.street,
                    city: this.user.city,
                    firstname: this.user.firstName,
                    lastname: this.user.lastName,
                    houseNr: this.user.houseNr,
                    zipCode: this.user.zipCode,
                    country: this.user.country
                };
                this.merchProductService.buyWithPaymentCard(purchaseMerchandiseDto).subscribe({
                    next: (response) => {
                        setTimeout(() => {
                            sessionStorage.deleteItem('merch');
                            this.activeTab = "paymentSuccess";
                            this.isBuying = false;
                        }, 1000);
                    },
                    error: (err) => {
                        if (err.error?.message) {
                            this.notification.error(err.error.message, "Payment failed");
                        } else {
                            this.notification.error("Payment failed. Please try again.", "Error");
                        }
                        this.isBuying = false;
                    }
                });
            },
            error: (err) => {
                console.error("Failed to retrieve payment card:", err);
                this.toastr.error('Failed to retrieve payment card');
                this.isBuying = false;
            }
        });
    }

    onBuyMerchArticlesWithLoyaltyPoints() {
        const merchIdForPayment = this.merchArticles.map(merch => merch.merchId);
        console.log(merchIdForPayment);
        const PurchaseMerchandiseWithLoyaltyPointsDto: PurchaseMerchandiseWithLoyaltyPointsDto = {
            idList: merchIdForPayment,
            street: this.user.street,
            city: this.user.city,
            firstname: this.user.firstName,
            lastname: this.user.lastName,
            houseNr: this.user.houseNr,
            zipCode: this.user.zipCode,
            country: this.user.country
        };
        this.merchProductService.buyWithLoyaltyPoints(PurchaseMerchandiseWithLoyaltyPointsDto).subscribe({
            next: (response) => {
                setTimeout(() => {
                    sessionStorage.deleteItem('merch');
                    this.activeTab = "paymentSuccess";
                    this.isBuying = false;
                }, 1000);
            },
            error: (err) => {
                if (err.error?.message) {
                    this.notification.error(err.error.message, "Payment failed");
                } else {
                    this.notification.error("Payment failed. Please try again.", "Error");
                }
                this.isBuying = false;
            }
        })
    }

    checkLoyaltyPointAvailable() {
        const boolList = this.merchArticles.map(merch => merch.isReward);
        console.log(boolList)
        if (boolList.includes(false)){
            this.merchProductMode = "hasRewards"
            if (!boolList.includes(true)){
                this.merchProductMode = "noRewards"
            }
        } else {
            this.merchProductMode = "onlyRewards"
        }
        console.log(this.merchProductMode);
    }
}