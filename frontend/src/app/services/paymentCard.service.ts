import {Injectable} from "@angular/core";
import {HttpClient} from "@angular/common/http";
import {Globals} from "../global/globals";
import {NewsPage} from "../dtos/newsPage";
import {PaymentCardForPaymentDto, SavedPaymentCardForDisplay} from "../dtos/paymentCard";
import {Observable} from "rxjs";

@Injectable({
    providedIn: "root",
})

export class PaymentCardService {

    private paymentCardUri: string = this.globals.backendUri + '/paymentCard';

    constructor(private httpClient: HttpClient, private globals: Globals) {}

    getPaymentCardsOfUser():Observable<SavedPaymentCardForDisplay[]> {
        return this.httpClient.get<SavedPaymentCardForDisplay[]>(this.paymentCardUri + "/user");
    }

    saveCard(card: PaymentCardForPaymentDto) {
        return this.httpClient.post(this.paymentCardUri, card);
    }

    deleteCard(id: number) {
        return this.httpClient.delete<void>(`${this.paymentCardUri}/${id}`);
    }

    getCard(id: number): Observable<PaymentCardForPaymentDto> {
        return this.httpClient.get<PaymentCardForPaymentDto>(`${this.paymentCardUri}/${id}`);
    }

}