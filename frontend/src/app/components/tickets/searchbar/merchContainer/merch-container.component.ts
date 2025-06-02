import { Component, Input, Output, EventEmitter } from "@angular/core";
import { myMerchandiseDto } from "src/app/dtos/merchProduct";
import { NgModule } from "@angular/core";
import { CommonModule } from "@angular/common";

@Component({
  selector: "app-merch-container",
  imports: [CommonModule],
  templateUrl: "./merch-container.component.html",
  styleUrl: "./merch-container.component.css",
})
export class MerchContainerComponent {
  @Input() myMerchandiseContainer: myMerchandiseDto[] = [];

  generateInvoicePDF(orderId: number) {}
}
