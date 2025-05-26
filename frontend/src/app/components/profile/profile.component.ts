import { Component, OnInit, HostListener } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { AuthRequest } from '../../dtos/auth-request';
import { HttpClient } from '@angular/common/http';
import { UserUpdateDto } from 'src/app/dtos/userUpdateDto';
import { userDataDto } from '../../dtos/userDataDto';
import { RouterLink } from '@angular/router';


@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  standalone: true,
  imports: [FormsModule, CommonModule]
})
export class ProfileComponent implements OnInit {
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




  showPassword: boolean = false;
  showConfirmPassword: boolean = false;
  isPasswordFocused: boolean = false;
  countries: string[] = [];
  filteredCountries: string[] = [];
  isDropdownVisible: boolean = false;
  isCountryValid: boolean = true;


  activeSection: string = 'myProfile';

  isSubmitting = false;
  submitSuccess: boolean | null = null;
  messageTimeout?: any;

  sectionIds = ['myProfile', 'myRewards', 'myTickets', 'changePassword', 'deleteAccount'];

  constructor(private service: AuthService, private router: Router, private http: HttpClient) { }



  ngOnInit() {
    this.getCountries();
    this.onScroll();
    this.loadData();
  }


  getCountries(): void {
    this.http.get('https://restcountries.com/v3.1/all').subscribe((data: any) => {
      this.countries = data.map((country: any) => country.name.common);
    });
  }


  searchCountry(event: any): void {
    const query = event.target.value.toLowerCase();
    this.filteredCountries = this.countries.filter(country =>
      country.toLowerCase().includes(query)
    );
    this.isDropdownVisible = this.filteredCountries.length > 0;
  }

  selectCountry(country: string): void {
    this.user.country = country;
    this.filteredCountries = [];
    this.isDropdownVisible = false;
    this.isCountryValid = true;
  }

  validateCountry(): void {
    this.isCountryValid = this.countries.includes(this.user.country);
  }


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

      },
      error: (error) => {
        console.error('Error loading user data', error);
        this.router.navigate(['/']);
      }
    });
  }


  goToTickets() {
    this.router.navigate(['/tickets']);
  }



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

  private showResult(success: boolean) {
    this.submitSuccess = success;

    if (this.messageTimeout) {
      clearTimeout(this.messageTimeout);
    }

    this.messageTimeout = setTimeout(() => {
      this.submitSuccess = null;
    }, 3000);
  }

  get hasMinLength(): boolean {
    return this.user.password?.length >= 8;
  }

  get hasUppercase(): boolean {
    return /[A-Z]/.test(this.user.password || '');
  }

  get hasNumber(): boolean {
    return /\d/.test(this.user.password || '');
  }

  // NEU: Scroll-Listener
  @HostListener('window:scroll', [])
  onScroll(): void {
    let currentSection = this.activeSection;

    for (const id of this.sectionIds) {
      const section = document.getElementById(id);
      if (section) {
        const rect = section.getBoundingClientRect();

        if (rect.top >= 0 && rect.top <= 150) {
          currentSection = id;
          break;
        }
      }
    }

    if (this.activeSection !== currentSection) {
      this.activeSection = currentSection;
    }
  }
}
