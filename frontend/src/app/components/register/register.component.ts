import {Component, OnInit} from '@angular/core';
import {FormsModule, NgForm} from '@angular/forms';
import {Router} from '@angular/router';
import { CommonModule } from '@angular/common';
import {AuthService} from '../../services/auth.service';
import {AuthRequest} from '../../dtos/auth-request';
import { HttpClient } from '@angular/common/http';
import { ToastrService } from 'ngx-toastr';
import { errorFormatterService } from 'src/app/services/errorFormatterService';


@Component({
    selector: 'app-register',
    templateUrl: './register.component.html',
    styleUrls: ['./register.component.scss'],
    standalone: true,
    imports: [FormsModule, CommonModule]
})
export class RegisterComponent implements OnInit {

  /**
   * Information about the user registering.
   * This information will be filled out by the user in the process of registration.
   */
  user = {
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
    street: '',
    city: '',
    houseNr: '',
    zipCode: null,
    country: ''
  };

  /**
   * Flag to indicate if the password is currently being displayed.
   */
  showPassword: boolean = false;

  /**
   * Flag to indicate if the confirmPassword is currently being displayed.
   */
  showConfirmPassword: boolean = false;

  /**
   * Flag to indicate if password is currently in focus.
   */
  isPasswordFocused: boolean = false;

  /**
   * List of countries for registration.
   */
  countries: string[] = [];

  /**
   * Filtered list of countries based on user input.
   */
  filteredCountries: string[] = [];

  /**
   * Flag to indicate if the dropdown menu is visible.
   */
  isDropdownVisible: boolean = false;

  /**
   * Flag to indicate if the input is a valid country.
   */
  isCountryValid: boolean = true;

  /**
   * Constructor for the component.
   * @param service AuthService for authentication.
   * @param router Router for navigation.
   * @param http HttpClient for API calls.
   * @param notification ToastrService for success, info and error display.
   * @param errorFormatter errorFormatterService for formatting errors for display.
   */
  constructor(
    private service: AuthService,
    private router: Router,
    private http: HttpClient,
    private notification: ToastrService,
    private errorFormatter: errorFormatterService) {}

  /**
   * Lifecycle hook, runs upon initialization.
   * Redirects to homepage if the user is already logged in and loads country data.
   */
  ngOnInit() {
    if (this.service.isLoggedIn()) {
      this.router.navigate(['/']);
    }
    this.getCountries();
  }

  /**
   * Fetches a list of countries and extracts their common names.
   */
  getCountries(): void {
    this.http.get('https://restcountries.com/v3.1/all').subscribe((data: any) => {
      this.countries = data.map((country: any) => country.name.common);
    });
  }

  /**
   * Filters the list of countries based on user input and toggles dropdown visibility.
   * @param event input event containing the query string
   */
  searchCountry(event: any): void {
    const query = event.target.value.toLowerCase();
    this.filteredCountries = this.countries.filter(country =>
      country.toLowerCase().includes(query)
    );
    this.isDropdownVisible = this.filteredCountries.length > 0;
  }

  /**
   * Handles country selection from the dropdown.
   * @param country the selected country
   */
  selectCountry(country: string): void {
    this.user.country = country;
    this.filteredCountries = [];
    this.isDropdownVisible = false;
    this.isCountryValid = true;
  }

  /**
   * Validates whether the selected country is in the list of known countries.
   */
  validateCountry(): void {
    this.isCountryValid = this.countries.includes(this.user.country);
  }

  /**
   * Submits the registration form. Registers the user if the form is valid and passwords match.
   * @param form the registration form object
   */
  public onSubmit(form: NgForm): void {
    console.log('Form valid?', form.valid, this.user);

    if (form.valid && this.user.password === this.user.confirmPassword) {
      this.service.registerUser(this.user).subscribe({
        next: () => {
          this.notification.success('User registered successfully', 'Registration');
          console.log(`User "${this.user.firstName}" saved successfully`);
          this.router.navigate(['/newspage']);
        },
        error: err => {
          this.notification.error(this.errorFormatter.format(err), "Error");
          console.error('Error saving user', err);
          console.log('Could not save user.');
        }
      });
    } else {
      console.log('Passwords do not match');
    }
  }

  /**
   * Checks whether the password has at least 8 characters.
   * @returns true if password length is at least 8
   */
  get hasMinLength(): boolean {
    return this.user.password?.length >= 8;
  }

  /**
   * Checks whether the password contains at least one uppercase letter.
   * @returns true if password contains uppercase character
   */
  get hasUppercase(): boolean {
    return /[A-Z]/.test(this.user.password || '');
  }

  /**
   * Checks whether the password contains at least one numeric digit.
   * @returns true if password contains a number
   */
  get hasNumber(): boolean {
    return /\d/.test(this.user.password || '');
  }

}
