import {Component, OnInit} from '@angular/core';
import {FormsModule, NgForm} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import { CommonModule } from '@angular/common';
import {AuthService} from '../../services/auth.service';
import {AuthRequest} from '../../dtos/auth-request';
import { HttpClient } from '@angular/common/http';
import { ToastrService } from 'ngx-toastr';
import { errorFormatterService } from 'src/app/services/errorFormatterService';
import { Globals } from 'src/app/global/globals';
import {ApplicationuserService} from "../../services/applicationuser.service";

@Component({
  selector: "app-reset-password",
  templateUrl: "./reset-password.component.html",
  styleUrls: ["./reset-password.component.scss"],
  standalone: true,
  imports: [FormsModule, CommonModule]
})
export class ResetPassword implements OnInit {


  /**
   * Uuid to identify the user in the backend
   */
  uuid: string;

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
    private applicationUserService: ApplicationuserService,
    private route: ActivatedRoute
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
    this.route.paramMap.subscribe(params => {
      this.uuid = params.get('uuid') ?? '';
    });
  }

  public onSubmit(form: NgForm): void {
    if (this.user.password == this.user.confirmPassword) {
      this.applicationUserService.resetPassword(this.user.password, this.uuid).subscribe({
        next: (response) => {
          if (response) {
            this.notification.success("Password Reset successfully! Please login now!")
            this.router.navigate(["/login"]);
          } else {
            this.notification.error("Your token expired! Please start the process again. Keep in mind, you have exactly one hour before the link becomes invalid!")
          }
        },
        error: (error) => {
          this.notification.error(error)
        }
        }
      );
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
