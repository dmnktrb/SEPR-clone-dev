import { Component, OnInit, AfterViewInit, HostListener, ViewChild, ElementRef } from "@angular/core";
import { AuthService } from "../../services/auth.service";
import { Router } from "@angular/router";

import { Collapse, Dropdown, Drawer } from "flowbite";
import type {
  CollapseOptions,
  DropdownOptions,
  DrawerOptions,
  DrawerInterface,
} from "flowbite";
import type { InstanceOptions } from "flowbite";

@Component({
  selector: "app-header",
  templateUrl: "./header.component.html",
  styleUrls: ["./header.component.scss"],
  standalone: false,
})
export class HeaderComponent implements OnInit, AfterViewInit {
  private drawer?: DrawerInterface;
  private name: string;
  person: boolean = false;
  private closeTimeout: ReturnType<typeof setTimeout> | null = null;

  /**
   * Constructor for the components.
   *
   * @param authService AuthService for authentication.
   * @param router Router for navigation.
   */
  constructor(public authService: AuthService, public router: Router) { }

  /**
   * Angular lifecycle hook that is invoked once after component initialization.
   */
  ngOnInit(): void { }

  /**
   * Retrieves the currently authenticated user’s email from the AuthService.
   * @returns The user’s email as a string.
   */
  getUserName(): string {
    return this.authService.getUserEmail();
  }

  /**
   * Boolean for dropdown for mobile
   */
  isMenuOpen = false;

  /**
   * Angular lifecycle hook called after the component’s view has been fully initialized.
   * Sets up Flowbite components: Collapse for the navbar, Dropdown for user menu, and Drawer for side navigation.
   */
  ngAfterViewInit(): void {
    const $targetElCollapse = document.getElementById("navbar-sticky") as HTMLElement;
    const $triggerElCollapse = document.querySelector(
      '[data-collapse-toggle="navbar-sticky"]'
    ) as HTMLElement;

    if ($targetElCollapse && $triggerElCollapse) {
      const collapseOptions: CollapseOptions = {
        onCollapse: () => console.log("element has been collapsed"),
        onExpand: () => console.log("element has been expanded"),
        onToggle: () => console.log("element has been toggled"),
      };

      const instanceOptions: InstanceOptions = {
        id: "navbar-sticky",
        override: true,
      };

      new Collapse(
        $targetElCollapse,
        $triggerElCollapse,
        collapseOptions,
        instanceOptions
      );
    }

    const $targetElDropdown = document.getElementById("dropdownUser") as HTMLElement;
    const $triggerElDropdown = document.getElementById("dropdownUserButton") as HTMLElement;

    if ($targetElDropdown && $triggerElDropdown) {
      const dropdownOptions: DropdownOptions = {
        placement: "bottom",
        triggerType: "click",
        offsetSkidding: 0,
        offsetDistance: 10,
        delay: 300,
        onHide: () => console.log("dropdown has been hidden"),
        onShow: () => console.log("dropdown has been shown"),
        onToggle: () => console.log("dropdown has been toggled"),
      };

      const dropdownInstanceOptions: InstanceOptions = {
        id: "dropdownUser",
        override: true,
      };

      new Dropdown(
        $targetElDropdown,
        $triggerElDropdown,
        dropdownOptions,
        dropdownInstanceOptions
      );
    }

    const $targetEl = document.getElementById("drawer-js-example") as HTMLElement;
    if ($targetEl) {
      const options: DrawerOptions = {
        placement: "right",
        backdrop: true,
        bodyScrolling: false,
        edge: false,
        edgeOffset: "",
        backdropClasses: "fixed inset-0 z-30",
        onHide: () => console.log("drawer is hidden"),
        onShow: () => console.log("drawer is shown"),
        onToggle: () => console.log("drawer has been toggled"),
      };

      const instanceOptions: InstanceOptions = {
        id: "drawer-js-example",
        override: true,
      };

      this.drawer = new Drawer($targetEl, options, instanceOptions);
    }
  }

  /**
   * Toggles the boolean flag that controls person-specific UI elements.
   * Flips `person` between true and false.
   */
  changePerson(): void {
    this.person = !this.person;
    this.scheduleClose();
  }

  /**
   * Planning to close the modal of the person after specific time.
   */
  scheduleClose(): void {
    this.closeTimeout = setTimeout(() => {
      this.person = false;
    }, 1500);
  }

  /**
   * Close Person modal.
   */
  closePerson(): void {
    this.person = false;
    }

  /**
   * Cancels the scheduled close when hovering over modal.
   */
  cancelClose(): void {
    if (this.closeTimeout) {
      clearTimeout(this.closeTimeout);
      this.closeTimeout = null;
    }
  }

  /**
   * Opens the side drawer by invoking the Flowbite Drawer instance’s show method.
   */
  openDrawer() {
    //this.drawer?.show();
    sessionStorage.setItem("isMerch", "true")
    this.router.navigate(["/checkout"]);
  }

  /**
   * Closes the side drawer by invoking the Flowbite Drawer instance’s hide method.
   */
  closeDrawer(): void {
    this.drawer?.hide();
  }

  /**
   * Logs out the current user by calling the AuthService’s logout method.
   */
  logout(): void {
    this.authService.logoutUser();
  }

  /**
   * Checks if the currently authenticated user has the 'ADMIN' role.
   * @returns True if the user’s role is "ADMIN"; otherwise false.
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === "ADMIN";
  }

  /**
   * Determines if the current route is the login page.
   * Useful for conditionally hiding/showing header elements on the login screen.
   * @returns True if the router’s URL is exactly "/login"; otherwise false.
   */
  isLoginPage(): boolean {
    return this.router.url === "/login";
  }

  
  /**
   * Toggles Menu for dropdown
   */
  toggleMenu() {
    this.isMenuOpen = !this.isMenuOpen;
  }

  /**
   * Closes Menu for dropdown
   */
  closeMenu() {
    this.isMenuOpen = false;
  }
  
}
