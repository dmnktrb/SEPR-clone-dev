import { Component } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NgIf, NgFor, NgClass } from '@angular/common';
import { Location } from '@angular/common';

interface Staff {
  name: string;
  role: string;
  phone: string;
  status: string;
  statusClass: string;
}

@Component({
  selector: 'app-support',
  standalone: true,
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgIf,
    NgFor,
    NgClass
  ],
  templateUrl: './support.component.html',
  styleUrls: ['./support.component.css']
})


export class SupportComponent {
  contactFrom = '08:00';
  contactTo   = '18:00';
  constructor(private location: Location) {}

  private statuses = [
    'Available now',
    'In meeting',
    'Busy',
  ];

  private statusClasses = [
    'text-green-300',
    'text-yellow-300',
    'text-red-300',
  ];

  supportStaff: Staff[] = [
    { name: 'Simon Moser',       role: 'Project Manager',         phone: '+43 660 7050060', status: '', statusClass: '' },
    { name: 'Dominik Trebo',     role: 'Documentation Lead',       phone: '+43 680 7654321', status: '', statusClass: '' },
    { name: 'Christoffer Trebo', role: 'Technical Architect',      phone: '+39 391 377 8318', status: '', statusClass: '' },
    { name: 'Martin Knoll',      role: 'Git & Deployment Lead',    phone: '+39 338 8542291', status: '', statusClass: '' },
    { name: 'Nikolaus Winkelhofer', role: 'UI/UX Lead',            phone: '+43 650 9830929', status: '', statusClass: '' },
    { name: 'Jakob Lesny',       role: 'Test Lead',                phone: '+43 676 5814824', status: '', statusClass: '' },
  ].map(staff => {
    const idx = Math.floor(Math.random() * this.statuses.length);
    return {
      ...staff,
      status: this.statuses[idx],
      statusClass: this.statusClasses[idx]
    };
  });

  getInitials(name: string): string {
    return name
      .split(' ')
      .map(word => word.charAt(0))
      .join('')
      .toUpperCase();
  }

  /**
   * Navigates back to the previous page using browser history.
   */
  goBack(): void {
    this.location.back();
  }

  getAvatarClass(index: number): string {
    const classes = [
      'avatar-blue',
      'avatar-purple',
      'avatar-emerald',
      'avatar-rose',
      'avatar-amber',
      'avatar-indigo'
    ];
    return classes[index % classes.length];
  }

  getRoleBadgeClass(index: number): string {
    const badgeClasses = [
      'bg-green-500/20',
      'bg-blue-500/20',
      'bg-purple-500/20',
      'bg-rose-500/20',
      'bg-amber-500/20',
      'bg-indigo-500/20'
    ];
    return badgeClasses[index % badgeClasses.length];
  }

  getRoleTextClass(index: number): string {
    const textClasses = [
      'text-green-300',
      'text-blue-300',
      'text-purple-300',
      'text-rose-300',
      'text-amber-300',
      'text-indigo-300'
    ];
    return textClasses[index % textClasses.length];
  }
}
