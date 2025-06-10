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
/**
 * Root component of the application.
 * Handles global modal behavior and layout switching based on route.
 */
export class AppComponent implements OnInit {

  /** Determines which layout variant to use: default or middle */
  layoutType: "default" | "middle" = "default";

  /** Title of the application */
  title = "SE PR Group Phase";


  /** Flag to control visibility of the confirmation modal */
  modalVisible = false;

  /** Configuration data for the modal dialog */
  modalData = {
    title: "",
    message: "",
    confirmText: "",
    cancelText: "",
    confirmColor: "",
  };

  /**
   * Constructor injecting services for modal handling and routing
   * @param modalService Service to trigger and respond to modals
   * @param router Angular router for URL-based layout switching
   */
  constructor(
    private modalService: ModalService,
    private router: Router
  ) {}


  /**
   * Initializes Flowbite and subscribes to modal requests and route changes.
   */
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
          url.startsWith("/newspage/create") ||
          url.startsWith("/forgot-password") ||
          url.startsWith("/reset-password")
        ) {
          this.layoutType = "middle";
        } else {
          this.layoutType = "default";
        }
      });
  }

  /**
   * Handles the result of the modal (confirm or cancel).
   * Resumes scroll and emits response to the ModalService.
   *
   * @param result The user's decision from the modal (true = confirmed, false = canceled)
   */
  handleModalResult(result: boolean) {
    this.modalVisible = false;
    this.modalService.resolve(result);
    document.body.style.overflow = "";
  }
}
