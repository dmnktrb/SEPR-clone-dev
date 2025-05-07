import { Component, OnInit, AfterViewInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

import { Collapse, Dropdown, Drawer } from 'flowbite';
import type {
  CollapseOptions,
  CollapseInterface,
  DropdownOptions,
  DropdownInterface,
  DrawerOptions,
  DrawerInterface
} from 'flowbite';
import type { InstanceOptions } from 'flowbite';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.scss'],
  standalone: false
})
export class HeaderComponent implements OnInit, AfterViewInit {

  constructor(public authService: AuthService, public router: Router) {}

  ngOnInit(): void {}

  ngAfterViewInit(): void {
    // Collapse-Setup
    const $targetElCollapse = document.getElementById('targetEl');
    const $triggerElCollapse = document.getElementById('triggerEl');

    if ($targetElCollapse && $triggerElCollapse) {
      const collapseOptions: CollapseOptions = {
        onCollapse: () => console.log('element has been collapsed'),
        onExpand: () => console.log('element has been expanded'),
        onToggle: () => console.log('element has been toggled')
      };

      const instanceOptions: InstanceOptions = {
        id: 'targetEl',
        override: true
      };

      const collapse: CollapseInterface = new Collapse(
        $targetElCollapse,
        $triggerElCollapse,
        collapseOptions,
        instanceOptions
      );
    }

    // Dropdown-Setup
    const $targetElDropdown: HTMLElement = document.getElementById('dropdownMenu');
    const $triggerElDropdown: HTMLElement = document.getElementById('dropdownButton');

    if ($targetElDropdown && $triggerElDropdown) {
      const dropdownOptions: DropdownOptions = {
        placement: 'bottom',
        triggerType: 'click',
        offsetSkidding: 0,
        offsetDistance: 10,
        delay: 300,
        onHide: () => {
          console.log('dropdown has been hidden');
        },
        onShow: () => {
          console.log('dropdown has been shown');
        },
        onToggle: () => {
          console.log('dropdown has been toggled');
        },
      };

      const dropdownInstanceOptions: InstanceOptions = {
        id: 'dropdownMenu',
        override: true
      };

      const dropdown: DropdownInterface = new Dropdown(
        $targetElDropdown,
        $triggerElDropdown,
        dropdownOptions,
        dropdownInstanceOptions
      );
    }

    // Drawer-Setup (Cart Button)
    const $targetEl: HTMLElement | null = document.getElementById('drawer-js-example');
    const $triggerEl: HTMLElement | null = document.getElementById('cartButton');
    const $closeEl: HTMLElement | null = document.getElementById('closeCart');

    if ($targetEl) {
      const options: DrawerOptions = {
        placement: 'right',
        backdrop: true,
        bodyScrolling: false,
        edge: false,
        edgeOffset: '',
        backdropClasses: 'bg-gray-900/50 dark:bg-gray-900/80 fixed inset-0 z-30',
        onHide: () => console.log('drawer is hidden'),
        onShow: () => console.log('drawer is shown'),
        onToggle: () => console.log('drawer has been toggled'),
      };

      const instanceOptions: InstanceOptions = {
        id: 'drawer-js-example',
        override: true
      };

      const drawer: DrawerInterface = new Drawer($targetEl, options, instanceOptions);

      if ($triggerEl) {
        $triggerEl.addEventListener('click', () => drawer.show());
      }

      if ($closeEl) {
        $closeEl.addEventListener('click', () => drawer.hide());
      }
    }
  }

  logout() {
    this.authService.logoutUser();
  }

  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  isLoginPage(): boolean {
    return this.router.url === '/login';
  }
}
