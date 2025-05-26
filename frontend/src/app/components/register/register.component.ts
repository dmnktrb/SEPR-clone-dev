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

  showPassword: boolean = false;
  showConfirmPassword: boolean = false;
  isPasswordFocused: boolean = false;
  countries: string[] = [];
  filteredCountries: string[] = [];
  isDropdownVisible: boolean = false;
  isCountryValid: boolean = true;

  constructor(private service: AuthService, private router: Router,private http: HttpClient, private notification: ToastrService, private errorFormatter: errorFormatterService) {}

  ngOnInit() {
    if (this.service.isLoggedIn()) {
      this.router.navigate(['/']);
    }
    this.getCountries();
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

  get hasMinLength(): boolean {
    return this.user.password?.length >= 8;
  }

  get hasUppercase(): boolean {
    return /[A-Z]/.test(this.user.password || '');
  }

  get hasNumber(): boolean {
    return /\d/.test(this.user.password || '');
  }
}
