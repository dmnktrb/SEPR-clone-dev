import {Component, OnInit} from '@angular/core';
import {FormsModule, NgForm} from '@angular/forms';
import {Router} from '@angular/router';
import { CommonModule } from '@angular/common';
import {AuthService} from '../../services/auth.service';
import {AuthRequest} from '../../dtos/auth-request';
import { HttpClient } from '@angular/common/http';
import { ToastrService } from 'ngx-toastr';
import { errorFormatterService } from 'src/app/services/errorFormatterService';
import { Globals } from 'src/app/global/globals';

@Component({
  selector: "app-reset-password",
  templateUrl: "./reset-password.component.html",
  styleUrls: ["./reset-password.component.scss"],
  standalone: true,
  imports: [FormsModule, CommonModule]
})
export class ResetPassword implements OnInit {



  /**
   * Information about the user registering.
   * This information will be filled out by the user in the process of registration.
   */
  user = {
    password: '',
    confirmPassword: '',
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
   * Constructor for the component.
   *
   * @param authService AuthService for authentication.
   * @param router Router for navigation.
   * @param notification ToastrService for displaying success, info or errors.
   */
  constructor(

    private authService: AuthService,
    private router: Router,
    private notification: ToastrService,
  ) {
  }

  /**
   * Lifecycle hook, runs upon initialisation.
   * Checks if logged in, if true navigates to the homepage.
   */
  ngOnInit() {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(["/"]);
    }
  }

  public onSubmit(form: NgForm): void {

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
