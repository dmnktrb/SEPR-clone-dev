import { Component, OnInit } from "@angular/core";
import { NewsPageService } from "../../../services/news-page.service";
import { NewsPage } from "../../../dtos/newsPage";
import { AuthService } from "../../../services/auth.service";
import { Events } from "../../../dtos/events";
import { EventService } from "../../../services/event.service";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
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
import {MerchProductDetailDto} from "../../../dtos/merchProduct";
import {MerchProductService} from "../../../services/merchproduct.service";
import {ToastrService} from "ngx-toastr";
import {errorFormatterService} from "../../../services/errorFormatterService";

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

  merchandiseId: number;
  merchProduct: MerchProductDetailDto;
  sizes: string[] = ['XS', 'S', 'M', 'L'];
  selectedSize: string = 'M';
  isSubmitting = false;
  imageUrls = [];
  selectedImage = null;
  private autoSlideInterval: any;


  selectSize(size: string): void {
    this.selectedSize = size;
  }

  quantities: number[] = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10];
  selectedQuantity: number = 1;

  constructor(
    private service: MerchProductService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private route: ActivatedRoute,
    private notification: ToastrService
  ) { }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = Number(params.get('merchandiseId'));

      if (!id) {
        this.router.navigate(['/']);
        return;
      }

      this.merchandiseId = id;

      this.service.getById(id).subscribe({
        next: (merchProduct: MerchProductDetailDto) => {
          this.merchProduct = merchProduct;
          this.updateQuantitiesBasedOnStock();
          this.loadImages();

        },
        error: (err) => {
          this.notification.error('Error fetching merchandise details:', err);
          this.router.navigate(['/']);
        }
      });
    });
  }

  updateQuantitiesBasedOnStock(): void {
    if (!this.merchProduct?.itemsLeft) {
      this.quantities = [0];
      return;
    }

    const maxAvailable = Math.min(this.merchProduct.itemsLeft, 10);
    this.quantities = Array.from({length: maxAvailable}, (_, i) => i + 1);

    // Reset selected quantity if it's now invalid
    if (!this.quantities.includes(this.selectedQuantity)) {
      this.selectedQuantity = 1;
    }
  }

  selectImage(image: string): void {
    this.selectedImage = image;

  }



  scrollToEditPurchase() {
    const element = document.getElementById('editPurchase');
    if (element) {
      element.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  loadImages(): void {
    let loadedCount = 0;
    const noDuplicates = new Set(this.merchProduct?.imageIds ?? []);
    const imageIds = Array.from(noDuplicates);

    imageIds.forEach((id, index) => {
      this.service.getImageBlob(id).subscribe(blob => {
        const objectUrl = URL.createObjectURL(blob);
        this.imageUrls.push(objectUrl);
        loadedCount++;
        if (this.imageUrls.length === 1) {
          this.selectedImage = objectUrl;
          this.startAutoSlide();
        }
      });
    });

  }

  startAutoSlide(): void {
    if (this.autoSlideInterval) {
      clearInterval(this.autoSlideInterval);
    }

    this.autoSlideInterval = setInterval(() => {
      if (this.imageUrls.length === 0) return;

      const currentIndex = this.imageUrls.indexOf(this.selectedImage);

      const nextIndex = (currentIndex + 1) % this.imageUrls.length;

      this.selectedImage = this.imageUrls[nextIndex];
    }, 3000);
  }

  ngOnDestroy(): void {
    if (this.autoSlideInterval) {
      clearInterval(this.autoSlideInterval);
    }
  }


  ngAfterViewInit(): void {
    if (!this.zoomContainerRef?.nativeElement) return;

    const container = this.zoomContainerRef.nativeElement as HTMLElement;

    const observer = new MutationObserver((mutations) => {
      for (const mutation of mutations) {
        if (mutation.type === 'childList') {
          const image = this.zoomImageRef?.nativeElement as HTMLImageElement;
          if (image) {
            this.setupZoom(container, image);
            observer.disconnect();
          }
        }
      }
    });

    observer.observe(container, { childList: true, subtree: true });
  }

  private setupZoom(container: HTMLElement, image: HTMLImageElement): void {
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
