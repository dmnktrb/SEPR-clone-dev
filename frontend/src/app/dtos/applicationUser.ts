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
