import {Component, OnInit} from '@angular/core';
import {FormsModule, NgForm} from '@angular/forms';
import {Router} from '@angular/router';
import {AuthService} from '../../services/auth.service';
import {AuthRequest} from '../../dtos/auth-request';
import {ApplicationuserService} from "../../services/applicationuser.service";


@Component({
    selector: 'app-register',
    templateUrl: './register.component.html',
    styleUrls: ['./register.component.scss'],
    standalone: true,
    imports: [FormsModule]
})
export class RegisterComponent implements OnInit {


  user = {
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
    street: '',
    houseNr: 0,
    zipCode: 0,
    country: ''
  };

  constructor(
    private service: ApplicationuserService,
    private router: Router
  ) {
  }

  ngOnInit() {
  }

  public onSubmit(form: NgForm): void {
    console.log('Form valid?', form.valid, this.user);
  
    if (form.valid && this.user.password === this.user.confirmPassword) {
      this.service.registerUser(this.user).subscribe({
        next: () => {
          console.log(`User "${this.user.firstName}" saved successfully`);
          this.router.navigate(['/newspage']);
        },
        error: err => {
          console.error('Error saving user', err);
          console.log('Could not save user.');
        }
      });
    } else {
      console.log('Passwords do not match');
    }
  }

}
