import { Component, OnInit, AfterViewInit } from "@angular/core";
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

  constructor(public authService: AuthService, public router: Router) {}

  ngOnInit(): void {}

  getUserName(): string {
    return this.authService.getUserEmail();
  }


  

  ngAfterViewInit(): void {
    // Collapse-Setup
    const $targetElCollapse = document.getElementById("navbar-sticky") as HTMLElement;
    const $triggerElCollapse = document.querySelector('[data-collapse-toggle="navbar-sticky"]') as HTMLElement;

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

    
    // Dropdown-Setup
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
    

    // Drawer-Setup
    const $targetEl = document.getElementById("drawer-js-example") as HTMLElement;
    if ($targetEl) {
      const options: DrawerOptions = {
        placement: "right",
        backdrop: true,
        bodyScrolling: false,
        edge: false,
        edgeOffset: "",
        backdropClasses: "fixed inset-0 z-30", // Removed the gray background classes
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

  changePerson(){
    this.person = !this.person;;
  }

  openDrawer() {
    //this.drawer?.show();
    sessionStorage.setItem("isMerch","true")
    this.router.navigate(["/checkout"]);
  }

  closeDrawer() {
    this.drawer?.hide();
  }

  logout() {
    this.authService.logoutUser();
  }

  isAdmin(): boolean {
    return this.authService.getUserRole() === "ADMIN";
  }

  isLoginPage(): boolean {
    return this.router.url === "/login";
  }
}
