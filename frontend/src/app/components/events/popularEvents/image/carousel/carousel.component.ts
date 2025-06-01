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

  /**
   * Input to receive data from parent component.
   */
  @Input() currentData: any;

  /**
   * Stores images as a string for displaying them
   */
  images: string[] = [];

  /**
   * Tracks the index of the currently shown image.
   */
  currentIndex = 0;

  /**
   * Stores the interval timer for automatic rotation between images.
   */
  intervalId: any;

  /**
   * Lifecycle hook, runs upon initialization.
   * Maps the images form the currentData to the images array.
   */
  ngOnInit() {
    if (this.currentData?.imageUrls && this.currentData?.mediaType) {
      this.images = this.currentData.imageUrls.map(
        (base64Str: string, i: number) =>
          `data:image/${this.currentData.mediaType[i]};base64,${base64Str}`
      );
      this.startCarousel();
    }
  }

  /**
   * Lifecycle hook, runs upon changes.
   * Updates currentData if the changes necessitate it.
   *
   * @param changes the changes made.
   */
  async ngOnChanges(changes: SimpleChanges) {
    const imagesArr = changes["currentData"]?.currentValue?.imageUrls;
    const mediaArr = changes["currentData"]?.currentValue?.mediaType;

    if (imagesArr && imagesArr.length > 0 && mediaArr && mediaArr.length > 0) {
      this.images = imagesArr.map(
        (base64Str: string, i: number) =>
          `data:image/${mediaArr[i]};base64,${base64Str}`
      );
      this.currentIndex = 0;
      this.resetCarousel();
    } else {
      this.images = [];
    }
  }

  /**
   * Starts the carousel with a 5-second interval
   */
  startCarousel() {
    this.intervalId = setInterval(() => {
      this.nextImage();
    }, 5000);
  }

  /**
   * Stops the current carousel, resets it and starts a new one.
   */
  resetCarousel() {
    clearInterval(this.intervalId);
    this.startCarousel();
  }

  /**
   * Moves one image back in the carousel.
   */
  prevImage() {
    this.currentIndex =
      (this.currentIndex - 1 + this.images.length) % this.images.length;
    this.resetCarousel();
  }

  /**
   * Moves one image forward in the carousel.
   */
  nextImage() {
    this.currentIndex = (this.currentIndex + 1) % this.images.length;
    this.resetCarousel();
  }

  /**
   * Lifecycle hook, runs upon destruction.
   * Clears the interval of the carousel.
   */
  ngOnDestroy() {
    clearInterval(this.intervalId);
  }

  /**
   * Navigates to a specific event based on its id.
   *
   * @param index the index of the event navigating to.
   */
  navigateTo(index: number): void {
    const id = this.currentData?.eventIds?.[index];
    window.location.href = `/#/events?id=${id}`;
  }
}
