import {PaymentCardForPaymentDto} from "./paymentCard";

export class MerchInfoDto {
  merchId!: number;
  price!: number;
  isReward!: boolean;
  name!: string;
  description!: string;
  artistName?: string;
}

export class MerchInfoDtoWithPicture {
  merchId!: number;
  price!: number;
  isReward!: boolean;
  name!: string;
  description!: string;
  artistName?: string;
  imageUrl: string;
}

export class myMerchandiseDto {
  orderId: number;
  merchProducts: SimpleMerchProductDto[];
  totalprice: number;
  orderDate: Date;
}

export class SimpleMerchProductDto {
  id: number;
  name: string;
  description: string;
  price: number;
  signed: boolean;
  reward: boolean;
  itemsLeft: number;
}

export interface PurchaseMerchandiseMixedDto {
    idListCard: number[];
    paymentCardForPaymentDto: PaymentCardForPaymentDto;
    saveCard: boolean;
    idListPoints: number[];
    street: string;
    city: string;
    country: string;
    firstname: string;
    lastname: string;
    houseNr: string;
    zipCode: number;
}

export class MerchProductDetailDto {
  merchId!: number;
  price!: number;
  itemsLeft: number;
  isReward!: boolean;
  name!: string;
  description!: string;
  artistName?: string;
  imageIds: number[];
  category: string;
  isSigned: boolean;
  sizing?: string[];
}

export class MinimalMerchInfoWithPictureDto {
    merchId!: number;
    price!: number;
    name!: string;
    artistName?: string;
    imageUrl: string;
    isReward!: boolean;
    quantity: number;
    selectedSize?: string;
    itemsLeft: number;
}

export interface PurchaseMerchandiseDto {
    idList: number[];
    paymentCardForPaymentDto: PaymentCardForPaymentDto;
    saveCard: boolean;
    street: string;
    city: string;
    country: string;
    firstname: string;
    lastname: string;
    houseNr: string;
    zipCode: number;
}

export interface PurchaseMerchandiseWithLoyaltyPointsDto {
    idList: number[];
    street: string;
    city: string;
    country: string;
    firstname: string;
    lastname: string;
    houseNr: string;
    zipCode: number;
}

export interface SearchForMerchDto {
  productName: string,
  artistName: string;
  maxPrice: number;
  category: string;
  isReward: boolean;
}


export function mapToMerchInfoDtoWithPicture(
  dto: MerchInfoDto,
  base64Image: string
): MerchInfoDtoWithPicture {
  return {
    merchId: dto.merchId,
    price: dto.price,
    isReward: dto.isReward,
    name: dto.name,
    description: dto.description,
    artistName: dto.artistName,
    imageUrl: base64Image,
  };
}
