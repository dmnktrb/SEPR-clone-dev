import { Component, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Router, RouterLink } from "@angular/router";
import { ToastrService } from "ngx-toastr";
import { Subject, debounceTime } from "rxjs";

import { MerchProductService } from "../../services/merchproduct.service";
import { mapToMerchInfoDtoWithPicture, MerchInfoDtoWithPicture } from "../../dtos/merchProduct";
import { AuthService } from "../../services/auth.service";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { ModalService } from "../../services/modal.service";

@Component({
  selector: "app-merchandise",
  templateUrl: "./merchandise.component.html",
  styleUrls: ["./merchandise.component.scss"],
  imports: [CommonModule, RouterLink, FormsModule],
  standalone: true,
})
export class MerchandiseComponent implements OnInit {
  merchList: MerchInfoDtoWithPicture[] = [];
  categories = [
    'ACCESSOIRE',
    'POSTER',
    'CD',
    'VINYL',
    'CLOTHING'
  ];

  searchDto = {
    productName: null,
    artistName: null,
    category: null,
    isReward: false,
    maxPrice: null  // this is the selected price filter key
  };

  private searchSubject = new Subject<void>();

  constructor(
    private merchService: MerchProductService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private toastr: ToastrService,
    private modalService: ModalService,
  ) {}

  ngOnInit() {
    this.performSearch();
    this.searchSubject.pipe(debounceTime(300)).subscribe(() => {
      this.performSearch();
    });
  }

  onInputChange() {
    this.searchSubject.next();
  }

  isUserLoggedIn() {
    return this.authService.isLoggedIn();
  }

  private performSearch() {
    this.merchList = [];

    // Build DTO to send to backend including minPrice and maxPrice
    const dtoToSend = {
      productName: this.searchDto.productName,
      artistName: this.searchDto.artistName,
      category: this.searchDto.category,
      isReward: this.searchDto.isReward,
      maxPrice: this.searchDto.maxPrice ? this.searchDto.maxPrice * 100 : null
    };

    this.merchService.getMerchBySearch(dtoToSend).subscribe({
      next: (merchList) => {
        merchList.forEach(merch => {
          this.merchService.getImageBlob(merch.merchId).subscribe({
            next: (merchImage) => {
              const objectUrl = merchImage?.size
                ? URL.createObjectURL(merchImage)
                : 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg';
              this.merchList.push(mapToMerchInfoDtoWithPicture(merch, objectUrl));
            },
            error: () => {
              this.merchList.push(mapToMerchInfoDtoWithPicture(merch, 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg'));
            }
          });
        });
      },
      error: (err) => {
        this.toastr.error(err.message);
      }
    });
  }
}
