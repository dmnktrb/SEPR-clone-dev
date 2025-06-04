import {ApplicationUser} from "./applicationUser";

/**
 * DTO used to send information about a payment card.
 */
export interface PaymentCard {
    id: number;
    cardHolderName: string;
    cardNumber: number;
    cvvNumber: number;
    expiryDate: Date;
    applicationUser: ApplicationUser;
}

/**
 * Class containing information about a already saved card being displayed.
 */
export class SavedPaymentCardForDisplay {
    id: number;
    lastFourDigits: string;
    cartHolderName: string;
    expiryDate: Date;
    paymentCardType: PaymentCardType;
}

/**
 * Class used for a payment card to be only used once and not saved.
 */
export class PaymentCardForPaymentDto {
    cardHolderName: string;
    cardNumber: number;
    cvvNumber: number;
    expiryDate: Date;
}

/**
 * Enum for the different payment providers of credit cards.
 */
export enum PaymentCardType {
    VISA = 'VISA',
    MASTERCARD = 'MASTERCARD',
    UNKNOWN = 'UNKNOWN'
}
