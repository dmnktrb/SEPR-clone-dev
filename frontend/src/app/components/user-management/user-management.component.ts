import { Component, ElementRef, HostListener, OnInit, ViewChild } from "@angular/core";
import { NewsPageService } from "../../services/news-page.service";
import { NewsPage } from "../../dtos/newsPage";
import { AuthService } from "../../services/auth.service";
import { Events } from "../../dtos/events";
import { EventService } from "../../services/event.service";
import { Router, RouterLink } from "@angular/router";
import { ReadNewsByUser, User } from "../../dtos/applicationUser";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { Observable } from "rxjs";
import { ModalService } from '../../services/modal.service';
import { CommonModule } from "@angular/common";
import { FormsModule, NgForm } from "@angular/forms";
import { MerchProductService } from "../../services/merchproduct.service";
import { mapToMerchInfoDtoWithPicture, MerchInfoDto, MerchInfoDtoWithPicture } from "../../dtos/merchProduct";
import next from "ajv/dist/vocabularies/next";
import { ToastrService } from "ngx-toastr";
import { AuthRequest } from '../../dtos/auth-request';
import { HttpClient } from '@angular/common/http';

import { errorFormatterService } from 'src/app/services/errorFormatterService';
import { Globals } from 'src/app/global/globals';


@Component({
  selector: "app-management",
  templateUrl: "./user-management.component.html",
  styleUrls: ["./user-management.component.scss"],
  imports: [CommonModule, RouterLink, FormsModule],
  standalone: true,
})
export class UserManagementComponent implements OnInit {
  /**
   * Flag indicating whether an error occurred.
   */
  error = false;

  /**
   * Contains the error message if an error has occurred.
   */
  errorMessage = "";

  /**
   * Flag to control the display of a success message.
   */
  showSuccessMessage = false;

  /**
   * Flag indicating whether the "Add User" form is open.
   */
  isAddUserOpen = false;

  /**
   * Flag indicating whether the action menu is open.
   */
  isActionOpen = false;

  /**
   * Index of the currently opened action menu; null if none is open.
   */
  openActionIndex: number | null = null;

  /**
   * Available page size options (number of users per page).
   */
  pageSizeOptions = [5, 10, 20, 50, 100];

  /**
   * Current page size (number of users shown per page).
   */
  pageSize = 5;

  /**
   * Current page number (1-based).
   */
  currentPage = 1;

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
   * List of all users to display.
   */
  users: User[] = [
    { id: 1, username: "admin1", email: "admin1@ticketline.com", role: "admin", status: "active" },
    { id: 2, username: "admin2", email: "admin2@ticketline.com", role: "admin", status: "active" },
    { id: 3, username: "customer1", email: "customer1@example.com", role: "customer", status: "active" },
    { id: 4, username: "customer2", email: "customer2@example.com", role: "customer", status: "locked" },
    { id: 5, username: "customer3", email: "customer3@example.com", role: "customer", status: "active" },
    { id: 6, username: "customer4", email: "customer4@example.com", role: "customer", status: "active" },
    { id: 7, username: "customer5", email: "customer5@example.com", role: "customer", status: "locked" },
    { id: 8, username: "customer6", email: "customer6@example.com", role: "customer", status: "active" },
    { id: 9, username: "customer7", email: "customer7@example.com", role: "customer", status: "active" },
    { id: 10, username: "customer8", email: "customer8@example.com", role: "customer", status: "active" },
    { id: 11, username: "customer9", email: "customer9@example.com", role: "customer", status: "locked" },
    { id: 12, username: "customer10", email: "customer10@example.com", role: "customer", status: "active" },
    { id: 13, username: "customer11", email: "customer11@example.com", role: "customer", status: "active" },
    { id: 14, username: "customer12", email: "customer12@example.com", role: "customer", status: "locked" },
    { id: 15, username: "customer13", email: "customer13@example.com", role: "customer", status: "active" },
    { id: 16, username: "customer14", email: "customer14@example.com", role: "customer", status: "active" },
    { id: 17, username: "customer15", email: "customer15@example.com", role: "customer", status: "locked" },
    { id: 18, username: "customer16", email: "customer16@example.com", role: "customer", status: "active" },
    { id: 19, username: "customer17", email: "customer17@example.com", role: "customer", status: "active" },
    { id: 20, username: "customer18", email: "customer18@example.com", role: "customer", status: "active" },
    { id: 21, username: "customer19", email: "customer19@example.com", role: "customer", status: "locked" },
    { id: 22, username: "customer20", email: "customer20@example.com", role: "customer", status: "active" },
    { id: 23, username: "customer21", email: "customer21@example.com", role: "customer", status: "active" },
    { id: 24, username: "customer22", email: "customer22@example.com", role: "customer", status: "active" },
    { id: 25, username: "customer23", email: "customer23@example.com", role: "customer", status: "locked" },
    { id: 26, username: "customer24", email: "customer24@example.com", role: "customer", status: "active" },
    { id: 27, username: "customer25", email: "customer25@example.com", role: "customer", status: "active" },
    { id: 28, username: "customer26", email: "customer26@example.com", role: "customer", status: "active" },
    { id: 29, username: "customer27", email: "customer27@example.com", role: "customer", status: "locked" },
    { id: 30, username: "customer28", email: "customer28@example.com", role: "customer", status: "active" },
  ];

  constructor(
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private toastr: ToastrService,
    private modalService: ModalService,
    private http: HttpClient,
    private notification: ToastrService,
    private errorFormatter: errorFormatterService,
    private globals: Globals,
  ) {
  }

  /**
   * Lifecycle hook called on component initialization.
   * Loads saved page size from localStorage if available
   * and sets current page to 1.
   */
  ngOnInit(): void {
    const savedPageSize = localStorage.getItem('pageSize');
    if (savedPageSize) {
      this.pageSize = +savedPageSize;
    }
    this.currentPage = 1;
  }

  /**
   * Toggles the visibility of the "Add User" form.
   */
  changeAddUser(): void {
    this.isAddUserOpen = !this.isAddUserOpen;
  }

  /**
   * Toggles the visibility of the general action menu.
   */
  changeActionOpen(): void {
    this.isActionOpen = !this.isActionOpen;
  }

  /**
   * Toggles the action menu for a specific user by index.
   * If the menu is already open, it closes it; otherwise, opens it.
   * @param index Index of the user whose action menu should be toggled
   */
  toggleActionMenu(index: number): void {
    if (this.openActionIndex === index) {
      this.openActionIndex = null;
    } else {
      this.openActionIndex = index;
    }
  }

  /**
   * Returns the subset of users for the current page,
   * based on the current page number and page size.
   */
  get paginatedUsers(): User[] {
    const start = (this.currentPage - 1) * this.pageSize;
    const end = start + this.pageSize;
    return this.users.slice(start, Math.min(end, this.users.length));
  }

  /**
   * Returns the total number of pages based on the total number of users and page size.
   */
  get totalPages(): number {
    return Math.ceil(this.users.length / this.pageSize);
  }

  /**
   * Advances to the next page if not on the last page.
   */
  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
    }
  }

  /**
   * Goes back to the previous page if not on the first page.
   */
  prevPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
    }
  }

  /**
   * Changes the page size (number of users per page),
   * resets the current page to 1,
   * and persists the page size in localStorage.
   * @param size The new page size as a string
   */
  changePageSize(size: string): void {
    this.pageSize = +size;
    this.currentPage = 1;
    localStorage.setItem('pageSize', size);
  }


  private generateRandomPassword(length = 8): string {
  const uppercaseChars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
  const lowercaseChars = 'abcdefghijklmnopqrstuvwxyz';
  const digits = '0123456789';

  const getRandomUppercase = () => uppercaseChars[Math.floor(Math.random() * uppercaseChars.length)];
  const getRandomDigit = () => digits[Math.floor(Math.random() * digits.length)];
  const getRandomLowercase = () => lowercaseChars[Math.floor(Math.random() * lowercaseChars.length)];
  let password = getRandomUppercase() + getRandomDigit();
  while (password.length < length) {
    password += getRandomLowercase();
  }
  password = password.split('').sort(() => 0.5 - Math.random()).join('');

  return password;
}
  
  /**
   * Submits the registration form. Registers the user if the form is valid and passwords match.
   * @param form the registration form object
   */
  public onSubmit(form: NgForm): void {
  const generatedPassword = this.generateRandomPassword(15);
  this.user.password = generatedPassword;
  this.user.confirmPassword = generatedPassword;

  console.log('Form valid?', form.valid, this.user);

  if (form.valid && this.user.password === this.user.confirmPassword) {
    this.authService.addUserwhileAdmin(this.user).subscribe({
      next: () => {
        this.notification.success('User registered successfully', 'Registration');
        console.log(`User "${this.user.firstName}" saved successfully`);

        form.resetForm();
        this.resetUser();
        this.isAddUserOpen = false;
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

private resetUser(): void {
  this.user = {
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
}

  

}
