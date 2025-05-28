import { Component, OnInit } from "@angular/core";
import { NewsPageService } from "../../../services/news-page.service";
import { NewsPage } from "../../../dtos/newsPage";
import { AuthService } from "../../../services/auth.service";
import { Events } from "../../../dtos/events";
import { EventService } from "../../../services/event.service";
import { Router, RouterLink } from "@angular/router";
import { ReadNewsByUser } from "../../../dtos/applicationUser";
import { ApplicationuserService } from "../../../services/applicationuser.service";
import { Observable } from "rxjs";
import { ModalService } from '../../../services/modal.service';
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";

import {
  AfterViewInit,
  ElementRef,
  ViewChild,
} from "@angular/core";

// ... (deine anderen Importe)

@Component({
  selector: "app-merchandisedetailed",
  templateUrl: "./merchandise-detailed.component.html",
  styleUrls: ["./merchandise-detailed.component.scss"],
  imports: [CommonModule, RouterLink, FormsModule],
  standalone: true,
})
export class MerchandiseDetailedComponent implements OnInit, AfterViewInit {
  @ViewChild("zoomContainer") zoomContainerRef: ElementRef;
  @ViewChild("zoomImage") zoomImageRef: ElementRef;

  // ... (deine anderen Variablen)

  constructor(
    private newsPageService: NewsPageService,
    private eventService: EventService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private modalService: ModalService
  ) { }

  ngOnInit(): void { }

  sizes: string[] = ['XS', 'S', 'M', 'L'];
  selectedSize: string = 'M';
  isSubmitting = false;

  selectSize(size: string): void {
    this.selectedSize = size;
  }

  quantities: number[] = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10];
  selectedQuantity: number = 1;

  imageList: string[] = [
  "https://www.11teamsports.com/cdn-cgi/image/format=webp,width=601/media/47/65/e6/1626728300/nike-tee-t-shirt-schwarz-weiss-f013-lifestyle-textilien-t-shirts-ar4997.png",
  "https://www.11teamsports.com/cdn-cgi/image/format=webp,width=1400/media/8f/72/c5/1626851547/nike-park-t-shirt-weiss-schwarz-f100-cw6952-fussballtextilien-front.png",
  "https://static.nike.com/a/images/t_default/1a424349-4264-4358-9a6e-681418cf54b6/SAS+M+NK+ES+NN+SS+TEE.png",
  "https://static.nike.com/a/images/t_default/ad1bfbdc-b7f0-42d5-9f23-ae3f801f9a5c/BOS+M+NK+ES+LOGO1+SS+TEE.png"
];

selectedImage: string = this.imageList[0];

selectImage(image: string): void {
  this.selectedImage = image;
}

scrollToEditPurchase() {
  const element = document.getElementById('editPurchase');
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}


  ngAfterViewInit(): void {
    const container = this.zoomContainerRef.nativeElement as HTMLElement;
    const image = this.zoomImageRef.nativeElement as HTMLImageElement;
    const scale = 1.4; // Zoom-Factor

    container.addEventListener("mouseenter", () => {
      image.style.transform = `scale(${scale})`;
    });

    container.addEventListener("mousemove", (e: MouseEvent) => {
      const rect = container.getBoundingClientRect();
      const x = e.clientX - rect.left;
      const y = e.clientY - rect.top;

      const xPercent = (x / rect.width) * 100;
      const yPercent = (y / rect.height) * 100;

      image.style.transformOrigin = `${xPercent}% ${yPercent}%`;
    });

    container.addEventListener("mouseleave", () => {
      image.style.transform = "scale(1)";
      image.style.transformOrigin = "center center";
    });
  }
}
