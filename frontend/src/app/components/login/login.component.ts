import { Component, OnInit } from "@angular/core";
import {
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from "@angular/forms";
import { Router } from "@angular/router";
import { AuthService } from "../../services/auth.service";
import { AuthRequest } from "../../dtos/auth-request";
import { ToastrService } from "ngx-toastr";
import { errorFormatterService } from "src/app/services/errorFormatterService";

@Component({
  selector: "app-login",
  templateUrl: "./login.component.html",
  styleUrls: ["./login.component.scss"],
  standalone: false,
})
export class LoginComponent implements OnInit {
  /**
   * Flag to indicate if the user is currently logging in
   */
  isLoggingIn = false;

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
   * Checks if the user was redirected from seatselection or merch
   */
  fromCheckout: boolean = false;

  /**
   * Constructor for the component.
   *
   * @param formBuilder UntypedFormBuilder for building forms for validation.
   * @param authService AuthService for authentication.
   * @param router Router for navigation.
   * @param notification ToastrService for displaying success, info or errors.
   */
  constructor(
    private formBuilder: UntypedFormBuilder,
    private authService: AuthService,
    private router: Router,
    private notification: ToastrService,
  ) {
    this.loginForm = this.formBuilder.group({
      username: ["", [Validators.required]],
      password: ["", [Validators.required, Validators.minLength(8)]],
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
    if (this.isLoggingIn) return; // Prevent multiple submissions
    
    this.isLoggingIn = true;
    console.log("Try to authenticate user: " + authRequest.email);
    
    this.authService.loginUser(authRequest).subscribe({
      next: () => {
        this.notification.success("Logged in successfully", "Login");
        console.log("Successfully logged in user: " + authRequest.email);
        console.log(this.fromCheckout)
        if (this.fromCheckout) {
          sessionStorage.removeItem('fromCheckout');
          this.router.navigate(["/checkout"]);
          return;
        }
        this.router.navigate(["/newspage"]);
        this.isLoggingIn = false;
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
        
        // Re-enable after delay (e.g., 1 second)
        setTimeout(() => {
          this.isLoggingIn = false;
        }, 200);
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
    const isFromCheckout = sessionStorage.getItem("fromCheckout");
    console.log(isFromCheckout);
    this.fromCheckout = isFromCheckout === 'true';
  }


}
