import { CommonModule, DatePipe, Location, NgClass, NgForOf, NgIf } from "@angular/common";
import { HttpClient } from "@angular/common/http";
import { Component, OnInit } from "@angular/core";
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { ActivatedRoute, Router } from "@angular/router";
import jsPDF from "jspdf";
import { ToastrService } from "ngx-toastr";
import { firstValueFrom, forkJoin } from "rxjs";
import {
  detailedTicketDto,
  mapTicketsToCreateDtos,
  PurchaseTicketDto,
  ReserveTicketDto,
  ticketDto
} from "src/app/dtos/ticketDto";
import { Globals } from "src/app/global/globals";
import { userDataDto } from "../../dtos/applicationUser";
import {
  MinimalMerchInfoWithPictureDto,
  PurchaseMerchandiseDto, PurchaseMerchandiseMixedDto,
  PurchaseMerchandiseWithLoyaltyPointsDto
} from "../../dtos/merchProduct";
import { PaymentCardForPaymentDto, SavedPaymentCardForDisplay } from "../../dtos/paymentCard";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { AuthService } from "../../services/auth.service";
import { MerchProductService } from "../../services/merchproduct.service";
import { ModalService } from '../../services/modal.service';
import { PaymentCardService } from "../../services/paymentCard.service";
import { PdfGeneratorService } from "../../services/pdfGenerator.service";
import { TicketService } from "../../services/ticket.service";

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
   * Carts of a user that are saved.
   */
  paymentCards: SavedPaymentCardForDisplay[] | null = null;

  /**
   * Sets the active tab to buying with a card as a default.
   */
  activeTab: String = "buyWithCard";

  /**
   * if a new card is added, this is used to save the new card in the backend.
   */
  paymentDetails: PaymentCardForPaymentDto = new PaymentCardForPaymentDto();

  /**
   * name of Cardholder, used to build paymentDetails.
   */
  name: string = "";
    /**
     * All Merch Articles in the cart
     */
    merchArticles: MinimalMerchInfoWithPictureDto[] = [];

    /**
     * All Merch Articles a user can afford with loyalty points in the cart
     */
    merchArticlesRewards: MinimalMerchInfoWithPictureDto[] = [];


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
    countries: String[] = this.globals.validCountries;
    filteredCountries = [...this.countries];

  /**
   * Expiry date as a string, used to build paymentDetails.
   */
  expiryInput: string = "";

  /**
   * Variables used to set a timer for entering payment details. After 20 minutes unpaid tickets are released again.
   */
  private selectionTimer: any = null;
  private SELECTION_TIMEOUT_MS = 20 * 60 * 1000;
  countdownSeconds: number = this.SELECTION_TIMEOUT_MS / 1000;
  intervalId: any = null;


  /**
   * Tickets selected for checkout.
   * Either received from backend or from previous frontend page.
   */
  tickets: ticketDto[] = []

  /**
   * Id of the card currently selected.
   */
  selectedCardId: number | null = null;

  /**
   * Uuids to display when payment finishes.
   */
  uuids: String[] | null = null;

  /**
   * Flag to indicate weather already reserved tickets or new tickets are being bought.
   */
  purchasingReservedTickets: boolean = false;

  /**
   * If purchasing already reserved tickets this id is used to receive them from the backend and save them as paid.
   */
  orderId: number = 0;

  /**
   * Flag to indicate if the credit card displayed is flipped or showing the front.
   */
  isCardFlipped = false;

    /**
     * A boolean that shows if there are merch products in the cart
     */
    isMerch: boolean = false;

    /**
     * boolean that signals if checkbox has been checker
     */
    checked: boolean = false;




    /**
     * Total price of cart
     */
    price: number = 0;

    /**
     * Subtotal of the cart, used to display the price of the merch products
     */
    subtotal: number = 0;


  /**
   * Flag to show if the modal is open, used to make sure that no elements are visible through the blur.
   */
  isModalOpen = false;

  /**
   * Flag to indicate if a new card is currently being added.
   */
  isInAddCreditCard = false;

  /**
   * Flag than indicates which merch articles are in the cart
   */
  merchProductMode = "onlyReward"


  /**
   * Flag to indicate if the user is in the process of buying tickets right now.
   */
  isBuying: boolean = false;

  /**
   * Flag to indicate if the timeout modal (after 20 minutes) is open.
   */
  timeoutModalOpen = false;

  /**
   * Card number saved as a string so "-" can be added aswell.
   */
  cardNumber: string = '';

  /**
   * The loyaltyPoints of a user
   */
  loyaltyPoints: number = 0;

    /**
     * The worth of loyalty points in the cart
     */
    lpPrice: number = 0;

    /**
     * Determines if user comes from myTickets
     */
    fromMyTickets: boolean = false

    /**
   * Constructor for checkout.
   * @param router Router used for navigation.
   * @param paymentCardService service used for operations related to paymentcards.
   * @param ticketService service used for operations related to tickets.
   * @param modalService service used for displaying modals when making important desicions.
   * @param route ActivatedRoute used to pass route parameters into checkout.
   * @param location Location used to navigate back to previous page.
   * @param toastr ToastrService to display error and success messages.
   * @param merchProductService the service used for operations to merch products
   */
  constructor(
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
    private merchProductService: MerchProductService,
    private globals: Globals,
    private pdfService: PdfGeneratorService
  ) {
  }

    /**
     * ngOnInit Method runs when the page is first opened.
     * Starts the timer for checkout.
     * Checks if tickets are already reserved and displays selected tickets with correct price.
     */
    ngOnInit() {
        const isMerchString = sessionStorage.getItem("isMerch");
        const isMerch = isMerchString === 'true';

        if (isMerch) {
            this.loadCards();
            this.loadUser();
            this.isMerch = true;
            this.loadLoyaltyPoints().then(() => {
                this.loadMerch();
            });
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

    this.route.queryParams.subscribe({
      next: params => {
        this.orderId = params['orderId'];
        if (this.orderId) {
            this.fromMyTickets = true;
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
   * Submits a new credit card for payment.
   * Creates a new dto to submit the details of the card to the backend.
   */
  submitCard() {
    if (!this.name || !this.expiryInput) {
        console.error("Missing required fields");
        this.toastr.error("Missing required fields");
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
            this.toastr.success("Payment saved successfully");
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
   * Decides whether cardNumber is valid.
   * Checks for 16 digit length and if the luhnCheck is valid.
   */
  isCardNumberValid(): boolean {
    if (this.cardNumber.length !== 16) return false;

    return this.luhnCheck(Number(this.cardNumber));
  }

  /**
   * Decides whether CVV is valid.
   * Checks for 3 digit length.
   */
  isCvvValid(): boolean {
    return this.paymentDetails.cvvNumber?.toString().length === 3;
  }

  /**
   * Changes to flag isCardFlipped to true.
   * The card now displays the backside and the CVV is visible.
   */
  onCvvFocus(): void {
    this.isCardFlipped = true;
  }

  /**
   * Changes to flag isCardFlipped to false.
   * The card now displays the front and the number is visible.
   */
  onCvvBlur(): void {
    this.isCardFlipped = false;
  }

  /**
   * Algorithm that decides if card number is valid.
   *
   * @param cardNumber card number that should be checked.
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
    return sum % 10 === 0;
  }

  /**
   * Ensures that only certain keyboard events are allowed.
   * Allowed actions: Backspace, ArrowLeft, ArrowRight, Tab, Delete.
   * If the event is none of the above it is blocked.
   *
   * @param event the input event from the keyboard.
   */
  onKeyDown(event: KeyboardEvent) {
    const allowedKeys = ['Backspace', 'ArrowLeft', 'ArrowRight', 'Tab', 'Delete'];

    if (
        !allowedKeys.includes(event.key) &&
        !/^\d$/.test(event.key)
    ) {
        event.preventDefault();
    }
  }

  /**
   * Prevents pasting non-numeric values into an input field.
   *
   * @param {ClipboardEvent} event - The paste event triggered by the user.
   */
  onPaste(event: ClipboardEvent) {
    const pastedText = event.clipboardData?.getData('text') ?? '';
    if (!/^\d+$/.test(pastedText)) {
        event.preventDefault();
    }
  }

  /**
   * Used to buy tickets.
   * Ensures a card is selected and sets isBuying flag to true.
   * Gets the needed details of the card and checks if reserved tickets are being bought.
   * Send information about tickets being bought to ticketService and displays resulting errors or success.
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
                    this.ticketService.buyReservedTicket(card, this.orderId).subscribe({
                      next: (response) => {
                        this.uuids = response.uuids;
                        const ticketObservables = this.uuids.map(uuid =>
                          this.ticketService.getTicketBasedOnUuid(uuid)
                        );
                        forkJoin(ticketObservables).subscribe((ticketDtos: detailedTicketDto[]) => {
                          const ticketIds = ticketDtos.map(ticket => ticket.id);
                          this.ticketService.getOrderIdFromTicketId(ticketIds[0]).subscribe({
                            next: (orderId) => {
                              this.ticketService.generateQrCodeForTickets(ticketIds, orderId).subscribe({
                                next: async (hashes) => {
                                  const pdfArray: jsPDF[] = [];
                                  const promises = hashes.map(async (qrText) => {
                                    const parts = qrText.split('/');
                                    try {
                                      const ticket = await firstValueFrom(this.ticketService.getTicketBasedOnUuid(parts[2]));
                                      const qrUrl = `${window.location.origin}/#/qrCode/ofTicket/${qrText}`;
                                      const pdf = await this.pdfService.generateQrPdfFromTextReturn(qrUrl, ticket);
                                      pdfArray.push(pdf);
                                    } catch (error) {
                                      console.error(`Failed to process ticket for UUID: ${parts[2]}`, error);
                                    }
                                  });
                                  await Promise.all(promises);
                                  this.ticketService.sendPurchaseEmail(ticketIds, pdfArray);
                                },
                                error: (err) => {
                                  console.error("Failed to generate QR codes", err);
                                }
                              });
                            },
                            error: (err) => {
                              console.error("Failed to fetch order ID", err);
                            }
                          });
                        });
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

                          const ticketObservables = this.uuids.map(uuid =>
                            this.ticketService.getTicketBasedOnUuid(uuid)
                          );
                          forkJoin(ticketObservables).subscribe((ticketDtos: detailedTicketDto[]) => {
                            const ticketIds = ticketDtos.map(ticket => ticket.id);
                            this.ticketService.getOrderIdFromTicketId(ticketIds[0]).subscribe({
                              next: (orderId) => {
                                this.ticketService.generateQrCodeForTickets(ticketIds, orderId).subscribe({
                                  next: async (hashes) => {
                                    const pdfArray: jsPDF[] = [];
                                    const promises = hashes.map(async (qrText) => {
                                      const parts = qrText.split('/');
                                      try {
                                        const ticket = await firstValueFrom(this.ticketService.getTicketBasedOnUuid(parts[2]));
                                        const qrUrl = `${window.location.origin}/#/qrCode/ofTicket/${qrText}`;
                                        const pdf = await this.pdfService.generateQrPdfFromTextReturn(qrUrl, ticket);
                                        pdfArray.push(pdf);
                                      } catch (error) {
                                        console.error(`Failed to process ticket for UUID: ${parts[2]}`, error);
                                      }
                                    });
                                    await Promise.all(promises);
                                    this.ticketService.sendPurchaseEmail(ticketIds, pdfArray);
                                  },
                                  error: (err) => {
                                    console.error("Failed to generate QR codes", err);
                                  }
                                });
                              },
                              error: (err) => {
                                console.error("Failed to fetch order ID", err);
                              }
                            });
                          });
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
   * Loads the cards of the user already saved in the system.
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
            this.toastr.error(err);
            this.paymentCards = [];
        }
    });
  }

  /**
   * Method used to reserve tickets instead of buying them, NOT for buying reserved tickets.
   */
  onReserve() {
    const ticketsForReservation = mapTicketsToCreateDtos(this.tickets, true)
    const reserveTicketDto: ReserveTicketDto = {
        createTicketDtos: ticketsForReservation,
    }
    this.ticketService.reserveTickets(reserveTicketDto).subscribe({
        next: (response) => {
            this.uuids = response.uuids;
            this.activeTab = "reservationSuccess"
        }, error: (err) => {
            if (err.error?.message) {
                this.toastr.error(err.error.message, "Reservation failed");
            } else {
                this.toastr.error("Reservation failed. Please try again.", "Error");
            }
        }
    });
  }

  /**
   * Selects a card of the already saved cards of the user to use for the transaction.
   *
   * @param card the card the user selected from those he already saved in the system.
   */
  selectCard(card: SavedPaymentCardForDisplay): void {
    this.selectedCardId = this.isSelected(card) ? null : card.id;
  }

  /**
   * Checks if a card is the one selected for this transaction and should therefore have the indicator for this in the html file.
   *
   * @param card the card being checked against the selectedCardId
   */
  isSelected(card: SavedPaymentCardForDisplay): boolean {
    return this.selectedCardId === card.id;
  }

  /**
   * Validates if the user really wishes to delete the a card.
   *
   * @param card the card being removed.
   */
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

  /**
   * Deletes a card already saved in the system.
   * Called trough method confirmDelete to ensure the user is sure about deleting the card.
   *
   * @param card the cart that will be deleted.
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
   * Changes tab to adding a new card.
   * Sets flag isInAddCreditCard to true.
   */
  addCard() {
    this.activeTab = "addNewCard";
    this.isInAddCreditCard = true;
  }

  /**
   * Stops the process of adding new cards to the system.
   * Resets the tab to the cards already present.
   * Sets flag isInAddCreditCard to false.
   */
  cancelCardForm() {
    this.activeTab = 'hasCards';
    this.name = '';
    this.cardNumber = '';
    this.expiryInput = '';
    this.isInAddCreditCard = false;
  }

  /**
   * Removes a ticket from the order before paying or reserving the tickets.
   * A modal is used to ensure the user did this on purpose.
   * The seats removed are set to free in the backend so other users can now buy them.
   *
   * @param ticket the ticket being removed.
   */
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
                  this.toastr.error(err);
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

  /**
   * Used to start the 20-minute timer for the checkout process.
   * After 20 minutes to page is closed automatically.
   */
  startSelectionTimer(): void {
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

  /**
   * Sets the flag timeoutModalOpen to true and displays the modal after 20 minutes.
   */
  openTimeoutModal(): void {
    this.timeoutModalOpen = true;
  }

  /**
   * Sets the flag timeoutModalOpen to false.
   */
  closeTimeoutModal(): void {
    this.timeoutModalOpen = false;
  }

  /**
   * Closes the timeoutModal and redirects back to the events page.
   * Triggered by pressing the button from the timeoutModal.
   */
  onTimeoutModalClose(): void {
    this.closeTimeoutModal();
    this.router.navigate(['/events']);
  }

  /**
   * Used to get the remaining minutes of the countdown for displaying them to the user.
   */
  get countdownMinutes(): string {
    const minutes = Math.floor(this.countdownSeconds / 60);
    return minutes.toString().padStart(2, '0');
  }

  /**
   * Used to get the remaining seconds of the countdown for displaying them to the user.
   */
  get countdownDisplaySeconds(): string {
    const seconds = this.countdownSeconds % 60;
    return seconds.toString().padStart(2, '0');
  }

  /**
   * Method to reset the selection timer.
   */
  clearSelectionTimer(): void {
    if (this.selectionTimer) {
      clearTimeout(this.selectionTimer);
      this.selectionTimer = null;
    }
    if (this.intervalId) {
      clearInterval(this.intervalId);
      this.intervalId = null;
    }
  }

  /**
   * Method used to add the "-" to the card number being displayed.
   *
   * @param raw the card number saved as a string.
   */
  formatCardNumber(raw: string): string {
    const digitsOnly = raw.replace(/\D/g, '');

    return digitsOnly.replace(/(.{4})/g, '$1-').replace(/-$/, '');
  }

  /**
   * Handles user input for the card number field.
   * Removes all non-digit characters from the input.
   *
   * @param {string} value - The raw input value entered by the user.
   */
  onCardNumberInput(value: string): void {
    this.cardNumber = value.replace(/\D/g, '');
  }


  /**
   * Calculates the price of the whole order for displaying.
   */
  updatePrice() {
    this.price = 0;
    this.tickets.forEach(ticket => {
      this.price += ticket.price;
    });
  }

  /**
   * Method to return to previous page using location.
   */
  goBack(): void {
    this.location.back();
  }

    /**
     * Method that loads in this users data
     */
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

    searchCountry(event: any): void {
        const query = event.target.value.toLowerCase();
        this.filteredCountries = this.countries.filter(country =>
            country.toLowerCase().includes(query)
        );
        this.isDropdownVisible = this.filteredCountries.length > 0;
    }
/**
     * Method that searches for a specific country
     *
     * @param event th event that triggers the search
     *
 */
    /**
     * Sets a country name as this users country
     *
     * @param country the country to be set
     */
    selectCountry(country: string): void {
        this.user.country = country;
        this.filteredCountries = [];
        this.isDropdownVisible = false;
        this.isCountryValid = true;
    }

    /**
     * Validates existance of the slected country
     */
    validateCountry(): void {
        this.isCountryValid = this.countries.includes(this.user.country);
    }

    /**
     * helper function for selection
     */
    onCountryBlur() {
        setTimeout(() => {
            this.isDropdownVisible = false;
            this.isCountryValid = this.countries.includes(this.user.country);
        }, 150);
    }

    /**
     * Method that checks if user data is complete
     *
     */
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

    /**
     * Loads all merch articles in the local storage in the cart
     */
    loadMerch() {
        const raw = sessionStorage.getItem('merch');
        console.log(raw)
        this.merchArticles = raw ? JSON.parse(raw) : [];
        this.calculateMerchPrice();
        this.checkLoyaltyPointAvailable()
    }

    /**
     * Calculates the price of the merch cart
     */
    calculateMerchPrice() {
        this.price = 0;
        this.lpPrice = 0;
        this.subtotal = 0;
        if (!this.checked) {
            this.merchArticles.forEach((article: MinimalMerchInfoWithPictureDto) => {
                this.price += article.price * article.quantity
            })
        } else  {
            this.merchArticles.forEach((article: MinimalMerchInfoWithPictureDto) => {
                if (!this.checkIfMerchIsBoughtAsReward(article)) {
                    this.price += article.price * article.quantity
                } else {
                    this.lpPrice += article.price * article.quantity;
                }
            })
            this.subtotal = this.price + this.lpPrice;
        }
    }

    /**
     * Changes the quantity of a article
     *
     * @param merch the product the quantitiy should be changed on
     */
    onQuantityChange(merch: MinimalMerchInfoWithPictureDto) {
        console.log(merch)
        this.price = 0;
        this.calculateMerchPrice();
        this.checkLoyaltyPointAvailable()
    }

    /**
     * deletes a merch prdouct out of the cart
     *
     * @param article the product to be deleted
     */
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

        const originalLength = this.merchArticles.length;
        this.merchArticles = this.merchArticles.filter(t => {
            return t.merchId !== article.merchId;
        });

        sessionStorage.setItem('merch', JSON.stringify(this.merchArticles));

        this.price = 0;
        this.calculateMerchPrice();
        this.checkLoyaltyPointAvailable()

        if (this.merchArticles.length <= 0) {
            sessionStorage.removeItem('merch');
            this.router.navigate(['/']);
        }

        this.toastr.success('Article removed from cart');
    }

    /**
     * Method used to buy merch products
     */
    onBuyMerchArticles() {
        if (!this.checked || this.merchProductMode == "noReward" || this.merchArticlesRewards.length == 0) {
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
                    console.log(this.merchArticles);
                    const merchIdForPayment = this.merchArticles
                        .flatMap(merch => Array(+merch.quantity).fill(merch.merchId));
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
                                sessionStorage.removeItem('merch');
                                this.activeTab = "paymentSuccessMerch";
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
        } else {
            if (this.merchProductMode == "onlyRewards") {
                this.onBuyMerchArticlesWithLoyaltyPoints();
            } else {
                this.onBuyMerchArticlesMixed();
            }
        }
    }

    /**
     * Method used to buy merch products with loyalty points
     */
    onBuyMerchArticlesWithLoyaltyPoints() {
        const merchIdForPayment = this.merchArticlesRewards
            .flatMap(merch => Array(+merch.quantity).fill(merch.merchId));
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
                    sessionStorage.removeItem('merch');
                    this.activeTab = "paymentSuccessMerch";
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

    /**
     * Method that buys all possible merch products with loyalty points and the rest with card
     */
    onBuyMerchArticlesMixed() {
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
                console.log(this.merchArticles);
                const merchForPayment = []
                this.merchArticles.forEach((merch) => {
                    if (!this.merchArticlesRewards.includes(merch)) {
                        merchForPayment.push(merch);
                    }
                })
               // const merchForPayment = this.merchArticles.filter(merch => !this.merchArticlesRewards.includes(merch));
                const merchIdForPayment = merchForPayment
                    .flatMap(merch => Array(+merch.quantity).fill(merch.merchId));
                const merchIdForLoyaltyPoints =  this.merchArticlesRewards
                    .flatMap(merch => Array(+merch.quantity).fill(merch.merchId));
                console.log("PaymentIds:" + merchIdForPayment);
                console.log("LoyaltyPointIds:" + merchIdForLoyaltyPoints);
                const purchaseMerchandiseMixedDto: PurchaseMerchandiseMixedDto = {
                    idListCard: merchIdForPayment,
                    paymentCardForPaymentDto: card,
                    saveCard: false,
                    street: this.user.street,
                    idListPoints: merchIdForLoyaltyPoints,
                    city: this.user.city,
                    firstname: this.user.firstName,
                    lastname: this.user.lastName,
                    houseNr: this.user.houseNr,
                    zipCode: this.user.zipCode,
                    country: this.user.country
                };
                this.merchProductService.buyWithLoyaltyPointsAndPaymentCard(purchaseMerchandiseMixedDto).subscribe({
                    next: (response) => {
                        setTimeout(() => {
                            sessionStorage.removeItem('merch');
                            this.activeTab = "paymentSuccessMerch";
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
                if (err.error?.message) {
                    this.notification.error(err.error.message, "Failed to retrieve payment card:");
                } else {
                    this.notification.error("Failed to retrieve payment card:.", "Error");
                }
                this.isBuying = false;
            }
        });
    }

    /**
     * Method that checks which kind of merch articles are in the cart
     */
    checkLoyaltyPointAvailable() {
        let points: number = this.loyaltyPoints
        console.log(points)
        console.log(this.merchArticles)
        this.merchArticlesRewards = []
        this.merchArticles.forEach(merch => {
            if (merch.isReward && merch.price < points * 10 ) {
                points -= merch.price/10;
                this.merchArticlesRewards.push(merch)
            }
        })
        console.log(this.merchArticlesRewards);
        if (this.merchArticlesRewards.length > 0){
            this.merchProductMode = "hasRewards"
            if (this.merchArticlesRewards.length == this.merchArticles.length) {
                this.merchProductMode = "onlyRewards"
            }
        } else {
            this.merchProductMode = "noRewards"
        }
        console.log(this.merchProductMode);
    }

    /**
     * Getting the loyalty points of a user from the backend
     */
    loadLoyaltyPoints(): Promise<void> {
        return new Promise((resolve, reject) => {
            this.applicationUserService.getLoyaltyPoints().subscribe({
                next: (points) => {
                    this.loyaltyPoints = points;
                    resolve();
                },
                error: (err) => {
                    if (err.error?.message) {
                        this.notification.error(err.error.message, "Loading loyalty points failed");
                    } else {
                        this.notification.error("Loading loyalty points failed", "Error");
                    }
                    reject(err);
                }
            });
        });
    }

    checkIfMerchIsBoughtAsReward(merch: MinimalMerchInfoWithPictureDto):boolean {
        return this.merchArticlesRewards.includes(merch)
    }

  updateQuantitiesBasedOnStock(merchProduct: MinimalMerchInfoWithPictureDto): number[] {
    if (!merchProduct.itemsLeft) {
      return [0];
    }

    const maxAvailable = Math.min(merchProduct.itemsLeft, 10);
    return Array.from({ length: maxAvailable }, (_, i) => i + 1);
  }

}
