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
  error = false;
  errorMessage = "";
  showSuccessMessage = false;
  isAddUserOpen = false;
  isActionOpen = false;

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

  ngOnInit() {


  }

  
  changeAddUser() {
    this.isAddUserOpen = !this.isAddUserOpen;
  }

  changeActionOpen() {
    this.isActionOpen = !this.isActionOpen;
  }

  openActionIndex: number | null = null;

  toggleActionMenu(index: number): void {
    if (this.openActionIndex === index) {
      this.openActionIndex = null; // schließen
    } else {
      this.openActionIndex = index; // öffnen
    }
  }

  /**
   * Submits the registration form. Registers the user if the form is valid and passwords match.
   * @param form the registration form object
   */
  /*public onSubmit(form: NgForm): void {


    this.authService.registerUser(this.user).subscribe({
      next: () => {
        this.notification.success('User registered successfully', 'Registration');
        console.log(`User "${this.user.firstName}" saved successfully`);
      },
      error: err => {
        this.notification.error(this.errorFormatter.format(err), "Error");
        console.error('Error saving user', err);
        console.log('Could not save user.');
      }
    });
  }*/

}
