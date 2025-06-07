/**
 * Class used for authentication requests.
 */
export class AuthRequest {
  constructor(
    public email: string,
    public password: string
  ) {}
}
