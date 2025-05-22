import { Component, OnInit} from "@angular/core";
import { CommonModule } from "@angular/common";
import {FormsModule} from "@angular/forms";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";
import {Router, RouterLink} from "@angular/router";
import {NewsPageService} from "../../services/news-page.service";
import {AuthService} from "../../services/auth.service";
import {PaymentCard, PaymentCardForPaymentDto, SavedPaymentCardForDisplay} from "../../dtos/paymentCard";
import {PaymentCardService} from "../../services/paymentCard.service";
import {mapTicketsToCreateDtos, PurchaseTicketDto, ticketDto} from "src/app/dtos/ticketDto";
import {TicketService} from "../../services/ticket.service";

@Component({
    selector: 'app-checkout',
    templateUrl: './checkout.html',
    imports: [
        FormsModule,
        NgForOf,
        NgIf,
        NgClass,
        RouterLink,
        DatePipe,
        CommonModule
    ]
})
export class Checkout implements OnInit {
    /**
     * Carts of a user that are saved
     */
    paymentCards: SavedPaymentCardForDisplay[] | null = null;

    /**
     *
     */


    activeTab: String = "buyWithCard";
    /**
     * if a new card is added, this is used to sa
     */
    paymentDetails : PaymentCardForPaymentDto = new PaymentCardForPaymentDto();
    /**
     * first name of Cardholder, used to build paymentDetails
     */
    firstName: string = "";
    /**
     * last name of Cardholder, used to build paymentDetails
     */
    lastName: string = "";
    /**
     * Expiry date as a string, used to build paymentDetails
     */
    expiryInput: string = "";
    /**
     * hardcoded tickets to display
     */
    tickets: ticketDto[] =  [
        {
            id: 1,
            performanceId: 1,
            seatCategory: 'Premium',
            seatColNumber: 5,
            seatRowNumber: 3,
            price: 4999
        },
        {
            id: 2,
            performanceId: 1,
            seatCategory: 'Standard',
            seatColNumber: 8,
            seatRowNumber: 6,
            price: 2999
        },
        {
            id: 3,
            performanceId: 1,
            seatCategory: 'Economy',
            seatColNumber: 2,
            seatRowNumber: 10,
            price: 1999
        },
        {
            id: 4,
            performanceId: 1,
            seatCategory: 'Premium',
            seatColNumber: 1,
            seatRowNumber: 1,
            price: 5999
        },
        {
            id: 5,
            performanceId: 1,
            seatCategory: 'Standard',
            seatColNumber: 6,
            seatRowNumber: 4,
            price: 2499
        }
    ];
    /**
     * Card currenctly selected
     */
    selectedCardId: number | null = null;

    /**
     * uuids to display when payment finishes
     */
    uuids: String[] | null = null;


    constructor(
        private newsPageService: NewsPageService,
        private router: Router,
        private paymentCardService: PaymentCardService,
        private ticketService: TicketService,
        private authService: AuthService,
    ) {}

    ngOnInit() {
       this.loadCards()
    }

    /**
     * Submit card to save
     */
    submitCard() {
        if (!this.firstName || !this.lastName || !this.expiryInput) {
            console.error("Missing required fields");
            return;
        }

        const cardHolder = `${this.firstName.trim()} ${this.lastName.trim()}`;

        const expiryDate = new Date(this.expiryInput);

        this.paymentDetails = {
            cardHolderName: cardHolder,
            cardNumber: this.paymentDetails.cardNumber,
            cvvNumber: this.paymentDetails.cvvNumber,
            expiryDate: expiryDate
        };

        this.paymentCardService.saveCard(this.paymentDetails).subscribe({
            next: () => {
                console.log("Card saved successfully");
                this.loadCards();
                this.firstName = "";
                this.lastName = "";
                this.expiryInput = "";
                this.activeTab = "hasCards";
            },
            error: (err) => {
                console.error("Failed to save card", err);
            }
        });

        this.paymentDetails = new PaymentCardForPaymentDto();
    }

    /**
     * Decides wheter cardNumber is valid
     */
    isCardNumberValid(): boolean {
        return this.paymentDetails.cardNumber?.toString().length === 16 && this.luhnCheck(this.paymentDetails.cardNumber);
    }

    /**
     * Decides wheter cvv is valid
     */
    isCvvValid(): boolean {
        return this.paymentDetails.cvvNumber?.toString().length === 3;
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

        return sum % 10 === 0;
    }

    /**
     * Used to buy tickets, not yet fully implemented
     */
    submitSelectedCard(): void {
        if (!this.selectedCardId) {
            alert('Please choose a cart first');
            return;
        }
        this.paymentCardService.getCard(this.selectedCardId).subscribe({
            next: (card) => {
                console.log(card);
                const ticketsForPayment = mapTicketsToCreateDtos(this.tickets,false)
                console.log(ticketsForPayment)
                const purchaseTicketsDto: PurchaseTicketDto = {
                    createTicketDtos: ticketsForPayment,
                    paymentCardForPaymentDto: card,
                    saveCard: false
                };
                console.log(purchaseTicketsDto);
                /**
                 this.ticketService.buyTickets(purchaseTicketsDto).subscribe({
                    next: (response) => {
                        this.uuids = response.uuids
                    }
                })
                 */
            }
        })
    }

    /**
     * Load crads of a user
     */
    loadCards(): void {
        this.paymentCardService.getPaymentCardsOfUser().subscribe({
            next: (cards) => {
                this.paymentCards = cards;
                if (cards.length > 0) {
                    this.activeTab = "hasCards";
                }
            },
            error: (err) => {
                console.error("Failed to load cards", err);
                this.paymentCards = [];
            }
        });
    }


    /**
     * Selects a card
     *
     * @param card the card that is sleceted
     */
    selectCard(card: SavedPaymentCardForDisplay): void {
        if (!this.isSelected(card)) {
            this.selectedCardId = card.id;
        } else {
            this.selectedCardId = null;
        }

    }

    /**
     * whether or not a card is selected
     *
     * @param card the crad that should be checker
     */
    isSelected(card: SavedPaymentCardForDisplay): boolean {
        return this.selectedCardId === card.id;
    }

    /**
     * Deletes a card, not yet implemented
     *
     * @param card the cart that will be deleted
     */
    deleteCard(card: SavedPaymentCardForDisplay){
        this.paymentCardService.deleteCard(card.id).subscribe({ next: () => {
            this.loadCards();
            }
        });
    }

    /**
     * Changes tab to form to add card
     */
    addCard(){
        this.activeTab = "addNewCard";
    }

    /**
     * Deletes a ticket from the list
     *
     * @param ticket the ticket that should be deleted
     */
    deleteTicket(ticket: ticketDto) {
        this.tickets = this.tickets.filter(t => t.id !== ticket.id);
    }


}