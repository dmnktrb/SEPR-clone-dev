import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, HostListener, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Globals } from 'src/app/global/globals';
import { errorFormatterService } from 'src/app/services/errorFormatterService';
import { ModalService } from 'src/app/services/modal.service';
import { userDataDto, UserUpdateDto } from '../../dtos/applicationUser';
import { ApplicationuserService } from "../../services/applicationuser.service";
import { AuthService } from '../../services/auth.service';



@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  standalone: true,
  imports: [FormsModule, CommonModule]
})
export class ProfileComponent implements OnInit {

  /**
   * Information about the user logged in.
   */
  user = {
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
    city: '',
    street: '',
    houseNr: '',
    zipCode: null,
    country: ''
  };

  /**
   * Model for the reset‐password email field
   */
  resetEmail: string = '';

  /**
   * Spinner flag for reset emailing
   */
  isSubmittingReset = false;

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
  countries: string[] = this.globals.validCountries;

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
   * String to navigate to the correct page based on user input.
   */
  activeSection: string = 'myProfile';

  /**
   * Flag to indicate if the user is currently submitting changes.
   */
  isSubmitting = false;

  /**
   * Flag to indicate if the submit process was a success.
   */
  submitSuccess: boolean | null = null;

  /**
   * The amout of loyalty points user has
   */
  loyaltyPoints: number = 0;

  /**
   * Counter to reset the success message after a timeout.
   */
  messageTimeout?: any;

  /**
   * List of possible sections the user can visit.
   */
  sectionIds = ['myProfile', 'myRewards', 'myTickets', 'changePassword', 'deleteAccount', 'myIssues'];

  /**
   * Constructor for the component.
   * @param service AuthService for authentication.
   * @param router Router for navigation.
   * @param http HttpClient for API calls.
   * @param userService UserSevrice for getting loyalty points
   */
  constructor(
    private service: AuthService,
    private router: Router,
    private http: HttpClient,
    private globals: Globals,
    private userService: ApplicationuserService,
    private modalService: ModalService,
    private notification: ToastrService,
    private errorFormatter: errorFormatterService
  ) { }


  /**
   * Lifecycle hook, runs upon initialisation.
   * Initializes the component by loading countries, setting up scroll listener and loading user data
   */
  ngOnInit() {
    this.onScroll();
    this.loadData();
  }

  deleteUser(): void {
    this.userService.deleteUserByJwtToken().subscribe({
      next: () => {
        this.notification.success("Successfully deleted user");
        this.service.logoutUser();
        this.router.navigate(['login/']);
      },
      error: (error) => {
        this.notification.error("Failed to delete user: " + this.errorFormatter.format(error));
      }
    });
  }

  async confirmDelete() {
    const confirmed = await this.modalService.confirm({
      message: `Do you really want to delete your account?`,
      title: 'Please Confirm',
      confirmText: 'Delete',
      cancelText: 'Cancel',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });

    if (confirmed) {
      this.deleteUser()
    }
  }

  /**
   * Filters the list of countries based on user input
   * @param event input event containing search string
   */
  searchCountry(event: any): void {
    const query = event.target.value.toLowerCase().trim();

    if (!query) {
      this.filteredCountries = [];
      this.isDropdownVisible = false;
      return;
    }

    this.filteredCountries = this.countries.filter(country =>
      country.toLowerCase().includes(query)
    );

    this.isDropdownVisible = this.filteredCountries.length > 0;
  }
  /**
   * Selects a country from the dropdown and updates the user profile
   * @param country selected country name
   */
  selectCountry(country: string): void {
    this.user.country = country;
    this.filteredCountries = [];
    this.isDropdownVisible = false;
    this.isCountryValid = true;
  }

  /**
   * Validates the country input by checking if it's in the list of countries
   */
  validateCountry(): void {
    this.isCountryValid = this.countries.includes(this.user.country);
  }

  /**
   * Loads user profile data from the backend and populates the user model
   */
  private loadData(): void {
    this.service.getUserProfile().subscribe({
      next: (data: userDataDto) => {
        console.log('Received user data:', data);
        this.user.firstName = data.firstName;
        this.user.lastName = data.lastName;
        this.user.email = data.email;
        this.user.city = data.city ?? '';
        this.user.street = data.street ?? '';
        this.user.houseNr = data.houseNr ?? '';
        this.user.country = data.country ?? '';
        this.user.zipCode = data.zipCode ?? null;
        this.userService.getLoyaltyPoints().subscribe({
          next: (lp: number) => {
            this.loyaltyPoints = lp;
          },
          error: (error: any) => {
            console.error("Error loading loyalty points", error);
          }
        })
      },
      error: (error) => {
        console.error('Error loading user data', error);
        this.router.navigate(['/']);
      }
    });
  }

  /**
   * Navigates to the tickets page
   */
  goToTickets() {
    this.router.navigate(['/tickets']);
  }

  /**
   * Navigates to the merchandise page
   */
  goToMerchandise() {
    this.router.navigate(['/merchandise']);
  }

  /**
   * Navigates to the support page
   */
  goToSupport() {
    this.router.navigate(['/support']);
  }


  /**
   * Submits the profile form and updates user data if valid
   * @param form form object representing the user input
   */
  public onSubmit(form: NgForm): void {
    console.log('Form valid?', form.valid, this.user);
    this.submitSuccess = null;

    if (form.valid) {
      this.isSubmitting = true;

      const userUpdateDto: UserUpdateDto = {
        firstName: this.user.firstName,
        lastName: this.user.lastName,
        street: this.user.street || undefined,
        city: this.user.city || undefined,
        houseNr: this.user.houseNr || undefined,
        country: this.user.country || undefined,
        zipCode: this.user.zipCode ?? undefined
      };

      this.service.updateUserProfile(userUpdateDto).subscribe({
        next: () => {
          setTimeout(() => {
            this.isSubmitting = false;
            this.showResult(true);
            console.log(`User ${this.service.getUserEmail()} updated successfully`);
          }, 1500);
        },
        error: err => {
          setTimeout(() => {
            this.isSubmitting = false;
            this.showResult(false);
            console.error('Error updating user:', err);
          }, 1500);
        }
      });
    } else {
      console.log('Something went wrong');
      this.isSubmitting = false;
    }
  }

  /**
   * Displays the result message after submit and resets it after a timeout
   * @param success true if submission was successful
   */
  private showResult(success: boolean) {
    this.submitSuccess = success;

    if (this.messageTimeout) {
      clearTimeout(this.messageTimeout);
    }

    this.messageTimeout = setTimeout(() => {
      this.submitSuccess = null;
    }, 3000);
  }

  /**
   * Checks if password has minimum length of 8 characters
   */
  get hasMinLength(): boolean {
    return this.user.password?.length >= 8;
  }

  /**
   * Checks if password contains at least one uppercase letter
   */
  get hasUppercase(): boolean {
    return /[A-Z]/.test(this.user.password || '');
  }

  /**
   * Checks if password contains at least one number
   */
  get hasNumber(): boolean {
    return /\d/.test(this.user.password || '');
  }

  /**
   * Scroll event listener that updates the active section based on scroll position
   */
  @HostListener('window:scroll', [])
  onScroll(): void {
    const scrollTop = window.scrollY;
    const viewportHeight = window.innerHeight;
    const documentHeight = document.documentElement.scrollHeight;

    let currentSection = this.activeSection;

    // Wenn ganz oben: erste Section aktiv
    if (scrollTop === 0) {
      currentSection = this.sectionIds[0];
    }
    // Wenn ganz unten: letzte Section aktiv
    else if (scrollTop + viewportHeight >= documentHeight - 5) {
      currentSection = this.sectionIds[this.sectionIds.length - 1];
    } else {
      for (const id of this.sectionIds) {
        const section = document.getElementById(id);
        if (section) {
          const rect = section.getBoundingClientRect();
          if (rect.top <= 150 && rect.bottom >= 150) {
            currentSection = id;
            break;
          }
        }
      }
    }

    if (this.activeSection !== currentSection) {
      this.activeSection = currentSection;
    }
  }

  /**
   * Sends the forgot-password email via the ApplicationuserService.
   */
  onSendResetEmail(): void {
    if (!this.resetEmail) return;

    this.isSubmittingReset = true;

    const resetLinkBase = window.location.origin + '/reset-password';

    this.userService
      .sendForgotEmail(this.resetEmail, resetLinkBase)
      .subscribe({
        next: () => {
          this.notification.success(
            `Password reset link sent to ${this.resetEmail}`
          );
          this.isSubmittingReset = false;
        },
        error: (err) => {
          this.notification.error(
            'Failed to send reset email: ' + this.errorFormatter.format(err)
          );
          this.isSubmittingReset = false;
        }
      });
  }

}
