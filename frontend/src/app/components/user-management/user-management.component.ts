import { Component, ElementRef, HostListener, OnInit, ViewChild } from "@angular/core";
import { NewsPageService } from "../../services/news-page.service";
import { NewsPage } from "../../dtos/newsPage";
import { AuthService } from "../../services/auth.service";
import { Events } from "../../dtos/events";
import { EventService } from "../../services/event.service";
import { Router, RouterLink } from "@angular/router";
import { ReadNewsByUser, SearchForUserDto, User } from "../../dtos/applicationUser";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { debounceTime, Observable, Subject } from "rxjs";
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
import { ConfirmationModalComponent } from "../confirmation-modal/confirmation-modal.component";


@Component({
  selector: "app-management",
  templateUrl: "./user-management.component.html",
  styleUrls: ["./user-management.component.scss"],
  imports: [CommonModule, FormsModule],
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
  users: User[] = [];

  /**
   * Wheter a admin or a normal user should be created
   */
  role: string = "customer";

  searchDto = {
    email: null,
    role: "all",
    status: "all"
  };

  private searchSubject = new Subject<void>();

  constructor(
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private toastr: ToastrService,
    private http: HttpClient,
    private notification: ToastrService,
    private errorFormatter: errorFormatterService,
    private globals: Globals,
    private modalService: ModalService
  ) {
  }

  /**
   * Lifecycle hook called on component initialization.
   * Loads saved page size from localStorage if available
   * and sets current page to 1.
   */
  ngOnInit(): void {
    this.searchSubject.pipe(debounceTime(300)).subscribe(() => {
      this.performUserSearch();
    });

    const savedPageSize = localStorage.getItem('pageSize');
    if (savedPageSize) {
      this.pageSize = +savedPageSize;
    }
    this.currentPage = 1;

    this.loadUsersWithoutCurrentUser();
  }

  private loadUsersWithoutCurrentUser(): void {
    this.applicationUserService.getAllUsersWithoutCurrentUser(this.authService.getUserEmail()).subscribe({
      next: (users) => {
        this.users = users;
      },
      error: (error) => {
        this.notification.error(error);
      }
    });
  }

  onInputChange() {
    this.searchSubject.next();
  }

  public performUserSearch() {
    const emailEmpty = !this.searchDto.email || this.searchDto.email.trim() === '';
    const roleEmpty = !this.searchDto.role || this.searchDto.role.trim() === '';
    const statusEmpty = !this.searchDto.status || this.searchDto.status.trim() === '';

    if (emailEmpty && roleEmpty && statusEmpty) {
      this.loadUsersWithoutCurrentUser();
      return;
    }

    const adminBoolean: boolean | null = this.searchDto.role === "admin" ? true
      : this.searchDto.role === "customer" ? false
        : null;

    const bannedBoolean: boolean | null = this.searchDto.status === "banned" ? true
      : (this.searchDto.status === "active") ? false
        : null;

    const dtoToSend: SearchForUserDto = {
      email: this.searchDto.email?.trim() || null,
      admin: adminBoolean,
      banned: bannedBoolean
    };

    console.log("Search DTO to send:", dtoToSend);

    this.applicationUserService.getUserBySearch(dtoToSend).subscribe({
      next: (users) => {
        this.users = users;
      },
      error: (err) => {
        this.toastr.error(this.errorFormatter.format(err), "Error", {
          enableHtml: true
        });
      }
    });
  }


  lockUser(id: number): void {
    this.openActionIndex = null;
    this.applicationUserService.banUser(id).subscribe({
      next: () => {
        this.notification.success("User locked successfully");
        this.users = this.users.map(user => user.id === id ? { ...user, status: 'banned' } : user);
      },
      error: (error) => {
        this.notification.error("Failed to lock user: " + error);
      }
    });
  }

  unLockUser(id: number): void {
    this.openActionIndex = null;
    this.applicationUserService.unBanUser(id).subscribe({
      next: () => {
        this.notification.success("User unlocked successfully");
        this.users = this.users.map(user => user.id === id ? { ...user, status: 'active' } : user);
      },
      error: (error) => {
        this.notification.error("Failed to unlock user: " + error);
      }
    });
  }

  deleteUser(id: number): void {
    this.openActionIndex = null;
    this.applicationUserService.deleteUser(id).subscribe({
      next: () => {
        this.notification.success("Successfully deleted user");
        this.users = this.users.filter(user => user.id !== id);
      },
      error: (error) => {
        this.notification.error("Failed to delete user: " + error);
      }
    });
  }

  async confirmDelete(email: string, id: number) {
    this.openActionIndex = null;
    const confirmed = await this.modalService.confirm({
      message: `Do you really want to delete "${email}"?`,
      title: 'Please Confirm',
      confirmText: 'Delete',
      cancelText: 'Cancel',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });

    if (confirmed) {
      this.deleteUser(id)
    }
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

  async sendResetMailToUser(email: String, role: String) {
    const confirmed = await this.modalService.confirm({
      message: 'Do you really want to reset the password of this user?',
      title: 'Please Confirm',
      confirmText: 'Reset',
      cancelText: 'Cancel',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });
    if (confirmed) {
      await new Promise(r => setTimeout(r, 0));
      let confirmedAdmin: boolean;
      if (role.toLowerCase().includes("admin")) {
        confirmedAdmin = await this.modalService.confirm({
          message: 'You are about to reset the password of a fellow admin, are you sure this is what you want to do?',
          title: 'Please Confirm',
          confirmText: 'Reset',
          cancelText: 'Cancel',
          confirmColor: 'bg-blue-600 hover:bg-blue-700'
        });
      } else {
        confirmedAdmin = true;
      }
      if (confirmedAdmin) {
        this.applicationUserService.sendForgotEmail(email, window.location.href).subscribe({
          next: () => {
            this.notification.success("Reset Email Sent")
          },
          error: () => {
            this.notification.error("Failed to send email")
          }
        })
      }
    }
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

    console.log(this.role)
    console.log('Form valid?', form.valid, this.user);

    if (form.valid && this.user.password === this.user.confirmPassword && this.role === 'customer') {
      this.authService.addUserWhileAdmin(this.user).subscribe({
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
    } if (form.valid && this.user.password === this.user.confirmPassword && this.role === 'admin') {
      this.authService.addAdminWhileAdmin(this.user).subscribe({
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
