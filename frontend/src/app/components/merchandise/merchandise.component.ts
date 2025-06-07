import { Component, OnInit } from "@angular/core";
import { NewsPageService } from "../../services/news-page.service";
import { NewsPage } from "../../dtos/newsPage";
import { AuthService } from "../../services/auth.service";
import { Events } from "../../dtos/events";
import { EventService } from "../../services/event.service";
import { Router, RouterLink } from "@angular/router";
import { ReadNewsByUser } from "../../dtos/applicationUser";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { Observable } from "rxjs";
import { ModalService } from '../../services/modal.service';
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import {MerchProductService} from "../../services/merchproduct.service";
import {mapToMerchInfoDtoWithPicture, MerchInfoDto, MerchInfoDtoWithPicture} from "../../dtos/merchProduct";
import next from "ajv/dist/vocabularies/next";
import {ToastrService} from "ngx-toastr";


@Component({
  selector: "app-merchandise",
  templateUrl: "./merchandise.component.html",
  styleUrls: ["./merchandise.component.scss"],
  imports: [CommonModule, RouterLink, FormsModule],
  standalone: true,
})
export class MerchandiseComponent implements OnInit {
  error = false;
  errorMessage = "";
  showSuccessMessage = false;

  merchListNoPicture: MerchInfoDto[] = [];

  merchList: MerchInfoDtoWithPicture[]  = [];

  constructor(
      private merchService: MerchProductService,
      private authService: AuthService,
      private applicationUserService: ApplicationuserService,
      private router: Router,
      private toastr: ToastrService,
      private modalService: ModalService,
  ) {
  }

  ngOnInit() {
    this.loadData()


  }

  /**
   * loads all merch products out of the backend to display them
   */
  public loadData() {
    this.merchService.getAll().subscribe({
      next: (merchList) => {
        this.merchListNoPicture = merchList;
        this.loadImages();
        console.log(merchList);

      },
      error: (err) => {
        this.toastr.error(err.message);
      }
    });

  }

  loadImages() {
    this.merchList = [];
    if (this.merchListNoPicture) {
      this.merchListNoPicture.forEach(merch => {
        this.merchService.getImageBlob(merch.merchId).subscribe({
          next: (merchImage) => {
            if (merchImage && merchImage.size > 0) {
              const objectUrl = URL.createObjectURL(merchImage);
              this.merchList.push(mapToMerchInfoDtoWithPicture(merch, objectUrl));
            } else {
              this.merchList.push(mapToMerchInfoDtoWithPicture(merch, 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg'));
            }
            console.log(this.merchList)
          },
          error: () => {
            this.merchList.push(mapToMerchInfoDtoWithPicture(merch, 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg'));
          }
        });
      });
    }

    if (!this.merchList || !this.merchListNoPicture) {
      this.toastr.error("Error loading pictures");
    }
  }
}
