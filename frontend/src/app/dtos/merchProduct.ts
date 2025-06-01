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
}

export class MinimalMerchInfoWithPictureDto {
    merchId!: number;
    price!: number;
    name!: string;
    artistName?: string;
    imageUrl: string;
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