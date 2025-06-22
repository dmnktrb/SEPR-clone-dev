import { Component, OnInit } from "@angular/core";
import { NewsPageService } from "../../../services/news-page.service";
import { NewsPage } from "../../../dtos/newsPage";
import { AuthService } from "../../../services/auth.service";
import { Events } from "../../../dtos/events";
import { EventService } from "../../../services/event.service";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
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
import { MerchProductDetailDto, MinimalMerchInfoWithPictureDto } from "../../../dtos/merchProduct";
import { MerchProductService } from "../../../services/merchproduct.service";
import { ToastrService } from "ngx-toastr";
import { errorFormatterService } from "../../../services/errorFormatterService";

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

  showModal: boolean = false;
  merchandiseId: number;
  merchProduct: MerchProductDetailDto = {
    merchId: 0,
    price: 0,
    itemsLeft: 0,
    isReward: false,
    name: '',
    description: '',
    imageIds: [],
    category: '',
    isSigned: false,
    sizing: [],
  };

  addedMerchItem: MinimalMerchInfoWithPictureDto | undefined = undefined;

  selectedSize: string | null = null;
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
    private newsPageService: NewsPageService,
    private service: MerchProductService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    public router: Router,
    private route: ActivatedRoute,
    private notification: ToastrService
  ) { }

  private cleanUp(): void {
    // Clear any existing auto-slide interval
    if (this.autoSlideInterval) {
      clearInterval(this.autoSlideInterval);
      this.autoSlideInterval = null;
    }

    // Revoke all existing image URLs to prevent memory leaks
    this.imageUrls.forEach(url => URL.revokeObjectURL(url));

    // Reset image-related state
    this.imageUrls = [];
    this.selectedImage = null;

    // Reset product-related state
    this.merchProduct = null;
    this.selectedQuantity = 1;
  }

  ngOnDestroy(): void {
    if (this.autoSlideInterval) {
      clearInterval(this.autoSlideInterval);
    }

    // Clean up object URLs to prevent memory leaks
    this.imageUrls.forEach(url => URL.revokeObjectURL(url));
    this.imageUrls = [];
  }


  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = Number(params.get('merchandiseId'));

      if (!id) {
        this.router.navigate(['/']);
        return;
      }
      this.cleanUp();
      this.merchandiseId = id;

      this.service.getById(id).subscribe({
        next: (merchProduct: MerchProductDetailDto) => {
          this.merchProduct = merchProduct;
          this.updateQuantitiesBasedOnStock();
          this.loadImages();
          if (this.merchProduct.sizing?.length > 0) {
            this.selectedSize = this.merchProduct.sizing[0];
          }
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
    this.quantities = Array.from({ length: maxAvailable }, (_, i) => i + 1);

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

    if (imageIds.length === 0) {
      this.selectedImage = null;
      return;
    }

    imageIds.forEach((id, index) => {
      // Use here newpage service because it already implments functionality to get image blob by its id

      this.newsPageService.getImageBlob(id).subscribe({
        next: (blob) => {
          const objectUrl = URL.createObjectURL(blob);
          this.imageUrls.push(objectUrl);
          loadedCount++;

          // Set first image as selected only if we haven't selected one yet
          if (this.selectedImage === null && this.imageUrls.length > 0) {
            this.selectedImage = this.imageUrls[0];
          }

          // Start auto-slide only after all images are loaded
          if (loadedCount === imageIds.length && this.imageUrls.length > 0) {
            this.startAutoSlide();
          }
        },
        error: (err) => {
          console.error('Error loading image:', err);
          loadedCount++;
          // Even if some images fail, we might still have others
          if (loadedCount === imageIds.length && this.imageUrls.length > 0) {
            this.startAutoSlide();
          }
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

  onAddToCart() {
    console.log("called")

    const toAdd = {
      merchId: this.merchandiseId,
      price: this.merchProduct.price,
      name: this.merchProduct.name,
      artistName: this.merchProduct.artistName,
      imageUrl: this.imageUrls.pop(),
      isReward: this.merchProduct.isReward,
      quantity: this.selectedQuantity,
      selectedSize: this.selectedSize,
      itemsLeft: this.merchProduct.itemsLeft
    };

    const currentMerch = JSON.parse(sessionStorage.getItem('merch')) ?? [];
    const existing = currentMerch.find(item => item.merchId === toAdd.merchId);

    if (existing) {
      const quantity: number = parseInt(existing.quantity);
      const newQuantity = Number(quantity) + Number(toAdd.quantity);
      if (newQuantity > 10) {
        this.notification.error("the maximal quantity is 10", "Could not add to cart")
        return;
      }
      if (newQuantity > toAdd.itemsLeft) {
        this.notification.error("No more items left", "Could not add to cart")
        return;
      }
      existing.quantity = newQuantity;
    } else {
      currentMerch.push(toAdd);
    }
    sessionStorage.setItem('merch', JSON.stringify(currentMerch));


    this.addedMerchItem = toAdd;

    this.showModal = true;

    this.isSubmitting = false;
  }

  closeModal() {
    this.showModal = false;
  }

  continueShopping() {
    this.closeModal();
    sessionStorage.setItem("isMerch", "true")
    this.router.navigate(['/merchandise']);
  }

  goToCart() {
    this.closeModal();
    sessionStorage.setItem("isMerch", "true")
    this.router.navigate(['/checkout']);
  }

  calculatePrice(): number {
    if (this.merchProduct && this.merchProduct.price) {
      let price = this.merchProduct.price;
      price = price * this.selectedQuantity;
      return price;
    }
    return 0
  }

  /**
   * Returns true if the user is loggen in, otherwise false
   */
  isLoggedIn(): boolean {
    return this.authService.isLoggedIn()
  }

  /**
   * Redirects users to login but keeps their cart
   */
  onLoginAndBuy() {
    console.log("called")

    const toAdd = {
      merchId: this.merchandiseId,
      price: this.merchProduct.price,
      name: this.merchProduct.name,
      artistName: this.merchProduct.artistName,
      imageUrl: this.imageUrls.pop(),
      isReward: this.merchProduct.isReward,
      quantity: this.selectedQuantity,
      selectedSize: this.selectedSize,
      itemsLeft: this.merchProduct.itemsLeft
    };

    const currentMerch = JSON.parse(sessionStorage.getItem('merch')) ?? [];
    const existing = currentMerch.find(item => item.merchId === toAdd.merchId);

    if (existing) {
      const quantity: number = parseInt(existing.quantity);
      const newQuantity = Number(quantity) + Number(toAdd.quantity);
      console.log(quantity);
      console.log(newQuantity);
      existing.quantity = newQuantity;
      console.log(existing);
    } else {
      currentMerch.push(toAdd);
    }
    sessionStorage.setItem('merch', JSON.stringify(currentMerch));

    console.log(toAdd)

    this.addedMerchItem = toAdd;

    this.isSubmitting = false;

    sessionStorage.setItem("isMerch", "true")
    sessionStorage.setItem("fromCheckout", "true")
    this.router.navigate(['/login']);
  }
}

