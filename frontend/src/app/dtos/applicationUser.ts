import {NewsPage} from "./newsPage";

export class ApplicationUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  loyaltyPoints: number;
  street?: string;
  city?: string;
  country?: string;
  zipcode?: number;
  //cart?: MerchProduct[];
}

export interface ReadNewsByUser {
  id: number;
  readNews : NewsPage[];
}

export class userDataDto {
  firstName: string;
  lastName: string;
  email: string;
  city?: string;
  street?: string;
  houseNr?: string;
  country?: string;
  zipCode?: number;
}

export class UserUpdateDto {
  firstName: string;
  lastName: string;
  street?: string;
  city?: string;
  houseNr?: string;
  country?: string;
  zipCode?: number;
}

export class RegisterUserDto {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  confirmPassword: string;
  city: string;
  street: string;
  houseNr: string;
  zipCode: number;
  country: string;
}



