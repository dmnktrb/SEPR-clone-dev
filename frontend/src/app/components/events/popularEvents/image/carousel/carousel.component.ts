import { ImageComponent } from "./../image.component";
import {
  Component,
  OnInit,
  Input,
  OnDestroy,
  OnChanges,
  SimpleChanges,
} from "@angular/core";
import { NgIf } from "@angular/common";

@Component({
  selector: "app-carousel",
  imports: [NgIf],
  templateUrl: "./carousel.component.html",
  styleUrls: ["./carousel.component.css"],
})
export class CarouselComponent implements OnInit, OnDestroy, OnChanges {
  // Input property: receives image data (likely Base64-encoded) from parent component
  @Input() currentData: any;

  // Array to store image URLs formatted for display
  images: string[] = [];

  // Tracks the index of the currently displayed image
  currentIndex = 0;

  // Stores the interval timer ID used for automatic cycling
  intervalId: any;

  // Lifecycle hook: runs once when component is initialized
  ngOnInit() {
    if (this.currentData?.imageUrls) {
      // Convert base64 strings to data URLs for use in <img> tags
      this.images = this.currentData.imageUrls.map(
        (base64Str: string) => `data:image/png;base64,${base64Str}`
      );
      this.startCarousel();
    }
  }

  // Lifecycle hook: triggered when @Input data changes
  async ngOnChanges(changes: SimpleChanges) {
    const imagesArr = changes["currentData"]?.currentValue?.imageUrls;

    if (imagesArr && imagesArr.length > 0) {
      // Update image array with new data
      this.images = imagesArr.map(
        (base64Str: string) => `data:image/png;base64,${base64Str}`
      );
      this.currentIndex = 0; // Reset index to show first image
      this.resetCarousel();
    } else {
      this.images = []; // If no images, clear the array
    }
  }

  // Starts the automatic image carousel with a 5-second interval
  startCarousel() {
    this.intervalId = setInterval(() => {
      this.nextImage();
    }, 5000);
  }

  // Stops the current carousel timer and starts a new one
  resetCarousel() {
    clearInterval(this.intervalId);
    this.startCarousel();
  }

  // Moves one step backward in the image array, wrapping to the last image if at the beginning
  prevImage() {
    this.currentIndex =
      (this.currentIndex - 1 + this.images.length) % this.images.length;
    this.resetCarousel();
  }

  // Moves one step forward in the image array, wrapping to the first image if at the end
  nextImage() {
    this.currentIndex = (this.currentIndex + 1) % this.images.length;
    this.resetCarousel();
  }

  // Lifecycle hook: cleans up the interval timer to prevent memory leaks
  ngOnDestroy() {
    clearInterval(this.intervalId);
  }

  navigateTo(index: number): void {
    const id = this.currentData?.eventIds?.[index];
    // Für Hash-Routing (Angular default mit useHash: true)
    window.location.href = `/#/events?id=${id}`;
  }
}
