import { CommonModule } from "@angular/common";
import { Component, Input } from "@angular/core";
import { CarouselComponent } from "./carousel/carousel.component";

@Component({
  selector: "app-image",
  standalone: true,
  imports: [CommonModule, CarouselComponent],
  templateUrl: "./image.component.html",
  styleUrls: ["./image.component.css"],
})
export class ImageComponent {
  /**
   * Input to receive the data from the parent component.
   */
  @Input() currentData: any;
}
