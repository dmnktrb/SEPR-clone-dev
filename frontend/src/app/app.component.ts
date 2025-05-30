import { Component, OnInit } from "@angular/core";
import { initFlowbite } from "flowbite";
import { ModalService } from "../app/services/modal.service";
import { Router, NavigationEnd } from "@angular/router";
import { filter } from "rxjs/operators";

@Component({
  selector: "app-root",
  templateUrl: "./app.component.html",
  styleUrls: ["./app.component.scss"],
  standalone: false,
})
export class AppComponent implements OnInit {
  layoutType: "default" | "middle" = "default";
  title = "SE PR Group Phase";

  modalVisible = false;
  modalData = {
    title: "",
    message: "",
    confirmText: "",
    cancelText: "",
    confirmColor: "",
  };

  constructor(private modalService: ModalService, private router: Router) {}

  ngOnInit(): void {
    initFlowbite();

    this.modalService.modalRequested.subscribe((data) => {
      this.modalData = {
        title: data.title ?? "Confirm",
        message: data.message,
        confirmText: data.confirmText ?? "Yes",
        cancelText: data.cancelText ?? "Cancel",
        confirmColor: data.confirmColor ?? "bg-red-600 hover:bg-red-700",
      };
      this.modalVisible = true;
      document.body.style.overflow = "hidden";
    });

    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        const url = event.urlAfterRedirects;

        if (
          url.startsWith("/login") ||
          url.startsWith("/register") ||
          url.startsWith("/newspage/create") //||
          //url.startsWith("/checkout")
        ) {
          this.layoutType = "middle";
        } else {
          this.layoutType = "default";
        }
      });
  }

  handleModalResult(result: boolean) {
    this.modalVisible = false;
    this.modalService.resolve(result);
    document.body.style.overflow = "";
  }
}
