import { Component, OnInit } from "@angular/core";
import { UntypedFormBuilder, UntypedFormGroup, Validators } from "@angular/forms";
import { Router } from "@angular/router";
import { ToastrService } from "ngx-toastr";
import { AuthRequest } from "../../dtos/auth-request";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { AuthService } from "../../services/auth.service";

@Component({
  selector: "app-forgot-password",
  templateUrl: "./forgot-password.component.html",
  styleUrls: ["./forgot-password.component.scss"],
  standalone: false,
})
export class ForgotPassword implements OnInit {

  /**
   * Form group for login inputs
   */
  loginForm: UntypedFormGroup;

  /**
   * Tracks form submission state
   */
  submitted = false;

  /**
   * Error display flag
   */
  error = false;

  /**
   * Message to display when an error occurs
   */
  errorMessage = "";

  /**
   * Toggles password visibility in the input field
   */
  showPassword: boolean = false;

  /**
   * Constructor for the component.
   *
   * @param formBuilder UntypedFormBuilder for building forms for validation.
   * @param authService AuthService for authentication.
   * @param router Router for navigation.
   * @param notification ToastrService for displaying success, info or errors.
   * @param applicationUserSerice Service for user realted actions.
   */
  constructor(
    private formBuilder: UntypedFormBuilder,
    private authService: AuthService,
    private router: Router,
    private notification: ToastrService,
    private applicationUserSerice: ApplicationuserService
  ) {
    this.loginForm = this.formBuilder.group({
      email: ["", [Validators.required, Validators.email]],
    });
  }

  /**
   * Form validation will start after the method is called, additionally an AuthRequest will be sent
   */
  loginUser() {
    this.submitted = true;
    if (this.loginForm.valid) {
      const authRequest: AuthRequest = new AuthRequest(
        this.loginForm.controls.username.value,
        this.loginForm.controls.password.value
      );
      this.authenticateUser(authRequest);
    } else {
      console.log("Invalid input");
    }
  }

  /**
   * Send authentication data to the authService. If the authentication was successfully, the user will be forwarded to the message page
   *
   * @param authRequest authentication data from the user login form
   */
  authenticateUser(authRequest: AuthRequest) {
    console.log("Try to authenticate user: " + authRequest.email);
    this.authService.loginUser(authRequest).subscribe({
      next: () => {
        this.notification.success("Logged in successfully", "Login");
        console.log("Successfully logged in user: " + authRequest.email);
        this.router.navigate(["/newspage"]);
      },
      error: (error) => {
        console.log("Could not log in due to:");
        console.log(error);
        this.error = true;
        if (typeof error.error === "object") {
          this.errorMessage = error.error.error;
        } else {
          this.errorMessage = error.error;
        }
      },
    });
  }

  /**
   * Error flag will be deactivated, which clears the error message
   */
  vanishError() {
    this.error = false;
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

  /**
   * Sends a mail to the given email address so the user can reset the password.
   */
  sendForgottEmail() {
    this.submitted = true;
    if (this.loginForm.valid) {
      const email = this.loginForm.controls['email'].value;
      this.applicationUserSerice.sendForgotEmail(email, window.location.href).subscribe({
        next: () => {
          this.notification.success("Reset email sent to given address. Please note you have one hour starting now to reset the password.");
          this.router.navigate(["/"]);
          },
        error: () => {
          this.notification.error("Something went wrong. Please make sure you used the correct email linked to your account. If you are certain the mail is correct please check your inbox for the mail or older reset links.");
        },
      });

    }
  }
}
