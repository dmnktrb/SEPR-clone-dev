export class UserUpdateDto {
  email: string;
  firstName: string;
  lastName: string;
  street?: string;
  houseNr?: string;
  country?: string;
  zipCode?: number;
}
