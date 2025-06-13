import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";
import { MerchInfoDto, SearchForMerchDto } from "../dtos/merchProduct";
import {
  MerchProductDetailDto,
  PurchaseMerchandiseDto,
  PurchaseMerchandiseMixedDto,
  PurchaseMerchandiseWithLoyaltyPointsDto,
} from "../dtos/merchProduct";
import { AuthService } from "./auth.service";

@Injectable({
  providedIn: "root",
})
export class MerchProductService {
  private merchProductBaseUri: string = this.globals.backendUri + "/merch";

  constructor(private httpClient: HttpClient, private globals: Globals, private authService: AuthService) {}

  /** Gets full MerchProduct object */
  /**
  getMerchProductById(id: number): Observable<MerchProduct> {
    return this.httpClient.get<MerchProduct>(`${this.merchProductBaseUri}/${id}`);
  }*/

  /** Gets the id of a MerchProduct */
  getId(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.merchProductBaseUri}/${id}/id`);
  }

  /** Gets the price */
  getPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(
      `${this.merchProductBaseUri}/${id}/price`
    );
  }

  /** Sets the price */
  setPrice(id: number, price: number): Observable<void> {
    return this.httpClient.put<void>(
      `${this.merchProductBaseUri}/${id}/price`,
      price
    );
  }

  /** Gets the loyalty point price */
  getLoyaltyPointPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(
      `${this.merchProductBaseUri}/${id}/loyaltyPointPrice`
    );
  }

  /** Sets the loyalty point price */
  setLoyaltyPointPrice(id: number, points: number): Observable<void> {
    return this.httpClient.put<void>(
      `${this.merchProductBaseUri}/${id}/loyaltyPointPrice`,
      points
    );
  }

  /** Gets the name */
  getName(id: number): Observable<string> {
    return this.httpClient.get<string>(
      `${this.merchProductBaseUri}/${id}/name`
    );
  }

  /** Sets the name */
  setName(id: number, name: string): Observable<void> {
    return this.httpClient.put<void>(
      `${this.merchProductBaseUri}/${id}/name`,
      name
    );
  }

  /** Gets the description */
  getDescription(id: number): Observable<string> {
    return this.httpClient.get<string>(
      `${this.merchProductBaseUri}/${id}/description`
    );
  }

  /** Sets the description */
  setDescription(id: number, description: string): Observable<void> {
    return this.httpClient.put<void>(
      `${this.merchProductBaseUri}/${id}/description`,
      description
    );
  }

  getAll(): Observable<MerchInfoDto[]> {
    return this.httpClient.get<MerchInfoDto[]>(
      `${this.merchProductBaseUri}/all`
    );
  }

  getById(id: number): Observable<MerchProductDetailDto> {
    return this.httpClient.get<MerchProductDetailDto>(
      `${this.merchProductBaseUri}/${id}`
    );
  }

  getImageBlob(id: number): Observable<Blob> {
    return this.httpClient.get(`${this.merchProductBaseUri}/${id}/image`, {
      responseType: "blob",
    });
  }

  getMerchandiseOfUser(searchMyTicketsDto: any): Observable<any[]> {
    console.log("API call for the Merch with the DTO:", searchMyTicketsDto);

    return this.httpClient.post<any[]>(
      `${this.merchProductBaseUri}/search`,
      searchMyTicketsDto
    );
  }
  /**
   * Sends a request to buy a merch product using a payment card.
   * @returns Observable<void>
   */
  buyWithPaymentCard(dto: PurchaseMerchandiseDto): Observable<void> {
    return this.httpClient.post<void>(
      `${this.merchProductBaseUri}/buy/card`,
      dto
    );
  }

  /**
   * Sends a request to buy a merch product using loyalty points.
   * @param dto - PurchaseMerchandiseWithLoyaltyPointsDto containing order details and loyalty points
   */
  buyWithLoyaltyPoints(
    dto: PurchaseMerchandiseWithLoyaltyPointsDto
  ): Observable<void> {
    return this.httpClient.post<void>(
      `${this.merchProductBaseUri}/buy/points`,
      dto
    );
  }

  buyWithLoyaltyPointsAndPaymentCard(dto: PurchaseMerchandiseMixedDto) {
    return this.httpClient.post<void>(
      `${this.merchProductBaseUri}/buy/mixed`,
      dto
    );
  }

  getMerchBySearch(dto: SearchForMerchDto) {
    const urlForSearch = `${this.merchProductBaseUri}${this.authService.isLoggedIn() ? "/searchForUsers" : "/search"}`;
    const params: any = {};
  
    if (dto.productName) params.productName = dto.productName;
    if (dto.artistName) params.artistName = dto.artistName;
    if (dto.maxPrice !== null && dto.maxPrice !== undefined) params.maxPrice = dto.maxPrice.toString();
    if (dto.category) params.category = dto.category;
    // boolean isReward is required in backend, so pass it always
    params.isReward = dto.isReward.toString();
  
    return this.httpClient.get<any[]>(
      urlForSearch,
      { params }
    );
  }


}
