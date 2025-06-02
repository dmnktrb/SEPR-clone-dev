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
