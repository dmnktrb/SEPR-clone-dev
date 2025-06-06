import { Component, AfterViewInit, OnDestroy } from "@angular/core";
import { CommonModule } from "@angular/common";
import { CarouselComponent } from "./carousel/carousel.component";
import {
  Input,
  type OnChanges,
  type SimpleChanges,
  type OnInit,
} from "@angular/core";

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
