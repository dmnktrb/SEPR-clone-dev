import {
  Component,
  OnInit,
  Input,
  OnDestroy,
  OnChanges,
  SimpleChanges,
} from "@angular/core";

@Component({
  selector: "app-carousel",
  templateUrl: "./carousel.component.html",
  styleUrls: ["./carousel.component.css"],
})
export class CarouselComponent implements OnInit, OnDestroy, OnChanges {
  // Input property to receive data from a parent component
  @Input() currentData: any;

  // Array to hold the image URLs
  images: string[] = [];

  // Index of the currently displayed image
  currentIndex = 0;

  // Stores the ID of the interval timer
  intervalId: any;

  // Lifecycle hook: called once after component initialization
  ngOnInit() {
    if (this.currentData?.images) {
      this.images = this.currentData.images;
      this.startCarousel();
    }
  }

  // Lifecycle hook: called whenever an input-bound property changes
  ngOnChanges(changes: SimpleChanges) {
    if (changes["currentData"] && changes["currentData"].currentValue?.images) {
      this.images = changes["currentData"].currentValue.images;
      this.currentIndex = 0;
      this.resetCarousel();
    }
  }

  // Starts the carousel auto-rotation with a 4-second interval
  startCarousel() {
    this.intervalId = setInterval(() => {
      this.nextImage();
    }, 4000);
  }

  // Clears the existing interval and starts a new one
  resetCarousel() {
    clearInterval(this.intervalId);
    this.startCarousel();
  }

  // Moves to the previous image, with wrap-around behavior
  prevImage() {
    this.currentIndex =
      (this.currentIndex - 1 + this.images.length) % this.images.length;
  }

  // Moves to the next image, looping back to the first after the last
  nextImage() {
    this.currentIndex = (this.currentIndex + 1) % this.images.length;
  }

  // Lifecycle hook: called right before the component is destroyed
  ngOnDestroy() {
    clearInterval(this.intervalId);
  }
}
