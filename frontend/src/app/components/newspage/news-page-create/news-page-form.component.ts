import { Component, OnInit } from '@angular/core';
import {FormsModule, NgForm} from "@angular/forms";
import { NgForOf, NgIf } from "@angular/common";
import { NewsPageService } from "../../../services/news-page.service";
import { EventService } from "../../../services/event.service";
import { AuthService } from "../../../services/auth.service";
import { NewsPage } from "../../../dtos/newsPage";
import { Events } from "../../../dtos/events";
import { Router, RouterLink } from "@angular/router";
import {ToastrService} from "ngx-toastr";

@Component({
  selector: 'app-news-page-form',
  templateUrl: './news-page-form.component.html',
  imports: [
    FormsModule,
    NgForOf,
    NgIf,
    RouterLink
  ]
})
/**
 * Component used to create new NewsPages.
 */
export class NewsPageFormComponent implements OnInit {

  /**
   * Flag used for error handling.
   */
  error = false;

  /**
   * The NewsPage being created.
   */
  currentNewsPage: NewsPage;

  /**
   * Flag to indicate if NewsPage is being submitted for publishing.
   */
  submitted = false;

  /**
   * List of all events needed to link new Events to the NewsPage.
   */
  allEvents: Events[] = [];

  /**
   * The search term to add new events to the NewsPage.
   */
  searchTerm: string = '';

  /**
   * Filtered subgroup of allevents matched to the searchTerm.
   */
  filteredEvents: Events[] = [];

  /**
   * All Events selected to be linked to this NewsPage.
   */
  selectedEvents: Events[] = [];

  /**
   * Constructor for the component.
   * @param newsPageService NewsPageService for NewsPage related queries.
   * @param router Router for navigation.
   * @param eventService EventService for Event related queries.
   * @param authService AuthService for authentication.
   * @param toastr ToastrService for success, info and error display.
   */
  constructor(
    private newsPageService: NewsPageService,
    private router: Router,
    private eventService: EventService,
    private authService: AuthService,
    private toastr: ToastrService
  ) {}

  /**
   * Lifecycle hook, runs upon initialization.
   * Initialises the NewsPage being created and fetches events from backend.
   */
  ngOnInit(): void {
    this.currentNewsPage = new NewsPage();
    this.submitted = false;
    this.getEvents();
  }

  /**
   * Validates the NewsPage has the correct form
   *
   * @param form the form of the NewsPage
   */
  onSubmit(form: NgForm): void {
    this.submitted = true;
    if (form.invalid) {
      this.toastr.error("Invalid Form");
      return;
    }
    this.addNewsPage(form);
  }


  /**
   * Checks whether the current user has admin privileges.
   *
   * @returns true if user is admin
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  /**
   * Handles form submission: validates form and triggers creation of the news page.
   *
   * @param form the form object to validate
   */
  addNewsPage(form): void {
    this.submitted = true;
    if (form.valid) {
      this.currentNewsPage.publishedAt = new Date().toISOString();
      this.createNewsPage(this.currentNewsPage);
    }
  }

  /**
   * Clears the current form, resetting the NewsPage object and submission state.
   */
  private clearForm(): void {
    this.currentNewsPage = new NewsPage();
    this.submitted = false;
  }

  /**
   * Sends the NewsPage creation request to the backend.
   *
   * @param NewsPage the news page DTO to submit
   */
  private createNewsPage(NewsPage: NewsPage): void {
    this.newsPageService.createNewsPage(NewsPage).subscribe({
      next: () => {
        this.toastr.success("Created Newspage successfully")
        this.clearForm();
        this.router.navigate(['/newspage']).then(r => console.log(r));
      },
      error: error => {
        this.handleError(error);
      }
    });
  }

  /**
   * Adds selected image files to the NewsPage and displays previews with remove buttons.
   *
   * @param event the input change event from the file picker
   */
  public addNewImageToNewsPage(event: Event): void {
    const input = event.target as HTMLInputElement;
    const previewContainer = document.getElementById('imagePreview');
    if (!input.files || !previewContainer) return;

    const files = Array.from(input.files);

    files.forEach(file => {
      if (!file.type.startsWith('image/')) return;

      const reader = new FileReader();

      reader.onload = (e) => {
        const wrapper = document.createElement('div');
        wrapper.className = 'relative group';

        const img = document.createElement('img');
        img.src = e.target?.result as string;
        img.className = 'w-full h-auto rounded shadow z-0';

        this.currentNewsPage.images.push(file);
        const imageKey = this.currentNewsPage.images.length - 1;
        this.currentNewsPage.filetype.set(imageKey, file.type);

        const removeButton = document.createElement('button');
        removeButton.innerText = '✕';
        removeButton.className = `
        absolute top-2 right-2 z-20
        bg-red-600 text-white
        rounded-full w-6 h-6
        flex items-center justify-center
        text-xs font-bold
        hover:bg-red-700
        shadow-lg
        transition`;

        removeButton.onclick = () => {
          previewContainer.removeChild(wrapper);

          const fileIndex = this.currentNewsPage.images.indexOf(file);
          if (fileIndex !== -1) {
            this.currentNewsPage.images.splice(fileIndex, 1);
          }

          this.currentNewsPage.filetype.clear();
          this.currentNewsPage.images.forEach((imgFile, idx) => {
            this.currentNewsPage.filetype.set(idx, imgFile.type);
          });
        };

        wrapper.appendChild(img);
        wrapper.appendChild(removeButton);
        previewContainer.appendChild(wrapper);
      };

      reader.readAsDataURL(file);
    });
  }


  /**
   * Retrieves all upcoming events to be used in the selection dropdown.
   */
  getEvents(): void {
    this.allEvents = [];
    this.eventService.getAllEventsInFuture().subscribe({
      next: (allevents) => {
        this.allEvents = allevents.map(e => {
          return {
            id: e.id,
            name: e.title,
            description: e.description,
            date: '',
            category: ''
          };
        });
      },
      error: (error) => {
        this.handleError("Failed to load events")
        console.error('Failed to load events', error);
      }
    });
  }

  /**
   * Filters the event list based on the search term and excludes already selected events.
   */
  filterEvents(): void {
    const term = this.searchTerm?.toLowerCase() || '';
    this.filteredEvents = this.allEvents
      .filter(event =>
        event.name.toLowerCase().includes(term) &&
        !this.selectedEvents.some(e => e.id === event.id)
      );
  }

  /**
   * Adds the selected event to the NewsPage and updates selection lists.
   *
   * @param event the event to select
   */
  selectEvent(event: Events): void {
    this.selectedEvents.push(event);
    this.currentNewsPage.eventIds ??= [];
    this.currentNewsPage.eventIds.push(event.id);
    this.searchTerm = '';
    this.filteredEvents = [];
  }

  /**
   * Removes a previously selected event from the NewsPage and UI.
   *
   * @param event the event to remove
   */
  removeEvent(event: Events): void {
    this.selectedEvents = this.selectedEvents.filter(e => e.id !== event.id);
    this.currentNewsPage.eventIds = this.currentNewsPage.eventIds?.filter(id => id !== event.id);
  }

  /**
   * Universal error handler using Toastr
   */
  private handleError(error: any): void {
    console.error("Backend error:", error);
    let msg = "An unexpected error occurred.";
    if (error.error && typeof error.error === "object") {
      const base = error.error.message || msg;
      const validation = error.error.errors;
      msg = Array.isArray(validation) && validation.length
        ? `${base}: ${validation.join(", ")}`
        : base;
    } else if (typeof error.error === "string") {
      msg = error.error;
    }
    this.toastr.error(msg, "Error");
  }
}
