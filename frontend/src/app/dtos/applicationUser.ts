import {NewsPage} from "./newsPage";

/**
 * Class containing all information about a user
 */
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
}

/**
 * DTO to receive all NewsPages already read by a user by his/her Id.
 */
export interface ReadNewsByUser {
  id: number;
  readNews : NewsPage[];
}

/**
 * Class to receive information about the address details of a user.
 */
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

/**
 * Class to update information about the address details of a user.
 */
export class UserUpdateDto {
  firstName: string;
  lastName: string;
  street?: string;
  city?: string;
  houseNr?: string;
  country?: string;
  zipCode?: number;
}

/**
 * Class used for registering users.
 */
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

/**
 * Class used for user management.
 */
export class User {
  id: number;
  username: string;
  email: string;
  role: "admin" | "customer";
  status: "active" | "locked" | "banned";
};

/**
 * Class used for searching users.
 */
export interface SearchForUserDto {
    email: string | null;
    admin: boolean | null;
    banned: boolean | null;
}


