import {ApplicationUser} from "./applicationUser";

export interface PaymentCard {
    id: number;
    cardHolderName: string;
    cardNumber: number;
    cvvNumber: number;
    expiryDate: Date;
    applicationUser: ApplicationUser;
}

export class SavedPaymentCardForDisplay {
    id: number;
    lastFourDigits: string;
    cartHolderName: string;
    expiryDate: Date;
    paymentCardType: PaymentCardType;
}

export class PaymentCardForPaymentDto {
    cardHolderName: string;
    cardNumber: number;
    cvvNumber: number;
    expiryDate: Date;
}

export enum PaymentCardType {
    VISA = 'VISA',
    MASTERCARD = 'MASTERCARD',
    UNKNOWN = 'UNKNOWN'
}