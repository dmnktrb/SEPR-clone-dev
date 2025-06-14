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
import { errorFormatterService } from "src/app/services/errorFormatterService";

@Component({
  selector: "app-merchandise",
  templateUrl: "./merchandise.component.html",
  styleUrls: ["./merchandise.component.scss"],
  imports: [CommonModule, RouterLink, FormsModule],
  standalone: true,
})
export class MerchandiseComponent implements OnInit {
  merchList: MerchInfoDtoWithPicture[] = [];
  categories = ['ACCESSOIRE', 'POSTER', 'CD', 'VINYL', 'CLOTHING'];

  searchDto = {
    productName: null,
    artistName: null,
    category: "",
    isReward: false,
    maxPrice: null,
  };

  private searchSubject = new Subject<void>();
  private readonly placeholderUrl = '/assets/no-image.svg';

  constructor(
    private merchService: MerchProductService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private toastr: ToastrService,
    private modalService: ModalService,
    private errorFormatter: errorFormatterService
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

    const dtoToSend = {
      productName: this.searchDto.productName,
      artistName: this.searchDto.artistName,
      category: this.searchDto.category,
      isReward: this.searchDto.isReward,
      maxPrice: this.searchDto.maxPrice ? this.searchDto.maxPrice * 100 : null,
    };

    this.merchService.getMerchBySearch(dtoToSend).subscribe({
      next: (merchList) => {
        merchList.forEach(merch => {
          this.loadMerchImage(merch);
        });
      },
      error: (err) => {
        this.toastr.error(this.errorFormatter.format(err), "Error", {
          enableHtml: true
        });
      }
    });
  }

  private loadMerchImage(merch: any) {
    this.merchService.getImageBlob(merch.merchId).subscribe({
      next: (merchImage) => {
        const objectUrl = merchImage?.size > 0
          ? URL.createObjectURL(merchImage)
          : this.placeholderUrl;

        this.merchList.push(mapToMerchInfoDtoWithPicture(merch, objectUrl));
      },
      error: () => {
        this.merchList.push(mapToMerchInfoDtoWithPicture(merch, this.placeholderUrl));
      }
    });
  }
}
