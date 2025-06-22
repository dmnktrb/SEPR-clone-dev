import { CommonModule } from '@angular/common';
import {
  AfterViewInit,
  Component,
  ElementRef,
  OnInit,
  ViewChild,
} from '@angular/core';
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import type { CarouselInterface, CarouselItem, CarouselOptions, InstanceOptions } from 'flowbite';
import { Carousel } from 'flowbite';
import { NewsPage } from 'src/app/dtos/newsPage';
import { NewsPageService } from 'src/app/services/news-page.service';
import { Events } from "../../dtos/events";
import { AuthService } from "../../services/auth.service";
import { ModalService } from '../../services/modal.service';

import { Pipe, PipeTransform } from '@angular/core';
import { ToastrService } from "ngx-toastr";
import { EventService } from "../../services/event.service";

@Pipe({
  name: 'filter',
  standalone: true
})
export class FilterPipe implements PipeTransform {
  transform<T>(items: T[], search: string, key: keyof T): T[] {
    if (!items || !search) return items;
    const lowerSearch = search.toLowerCase();
    return items.filter(item => (item[key] as string).toLowerCase().includes(lowerSearch));
  }
}


@Component({
  selector: 'app-newsdetailpage',
  templateUrl: './newsdetailpage.component.html',
  styleUrls: ['./newsdetailpage.component.scss'],
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, FormsModule],
})
/**
 * Component used for displaying details about a NewsPage but also for editing this NewsPage if it is still a Draft.
 */
export class DetailedNewsComponent implements OnInit, AfterViewInit {

  /**
   * The NewsPage being shown.
   */
  newsPage?: NewsPage;

  /**
   * The URLs for displaying the images of the NewsPage.
   */
  imageUrls: string[];

  /**
   * Index for displaying the images in the carousel.
   */
  activeSlideIndex = 0;

  /**
   * List of events linked to this NewsPage
   */
  linkedEvents: Events[] = [];

  /**
   * List of all Events from the backend, needed for filtering events when eddeting the NewsPage.
   */
  allEvents: Events[] = [];

  /**
   * The input for the event-search.
   */
  eventSearch = '';

  /**
   * The IDs of the events selected to link to this NewsPage.
   */
  selectedEventIds = new Set<number>();

  /**
   * Makes text title editable when in Draft Mode
   */
  @ViewChild('editableContent', { static: false }) editableContent!: ElementRef;

  /**
   * Makes the title editable when in Draft Mode
   */
  @ViewChild('editableTitle', { static: false }) editableTitle!: ElementRef;

  /**
   * Constructor for the component.
   * @param route ActivatedRoute for RouteParameters.
   * @param newsPageService NewsPageService for NewsPage related queries.
   * @param eventService EventService for Event related queries.
   * @param authService AuthService for authentication.
   * @param router Router for navigation.
   * @param modalService ModalService for confirmation modals
   * @param toastr ToastrService for success, info and error display.
   */
  constructor(
    private route: ActivatedRoute,
    private newsPageService: NewsPageService,
    private eventService: EventService,
    private authService: AuthService,
    private router: Router,
    private modalService: ModalService,
    private toastr: ToastrService
  ) { }

  /**
   * Lifecycle hook, runs upon initialisation.
   * Retrieves route parameters and uses them to get information from the backend.
   */
  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.newsPageService.getNewsPageByIdSimple(id).subscribe({
        next: (data) => {
          this.newsPage = data;
          this.loadAllEvents();
          this.loadImagesAndInitCarousel();
          this.loadLinkedEvents();
        },
        error: (err) => {
          console.error('Error loading newspage', err)
          this.handleError("Failed to load Newspage")
        },
      });
    }
  }

  /**
   * Lifecycle hook, runs after full initialisation is complete.
   * Sets the fields of text and title to editable for draft mode.
   */
  ngAfterViewInit(): void {
    this.setEditableFields();
    if (this.newsPage?.text) {
      this.editableContent.nativeElement.innerText = this.newsPage.text;
    }
  }

  /**
   * Sets the fields of text and title into an editable format.
   */
  setEditableFields(): void {
    if (this.newsPage?.text && this.editableContent?.nativeElement) {
      this.editableContent.nativeElement.innerText = this.newsPage.text;
    }

    if (this.newsPage?.title && this.editableTitle?.nativeElement) {
      this.editableTitle.nativeElement.innerText = this.newsPage.title;
    }
  }

  /**
   * Updates the text to match the new input
   */
  updateText(): void {
    if (this.editableContent?.nativeElement) {
      this.newsPage.text = this.editableContent.nativeElement.innerText;
    }
  }

  /**
   * Updates the title to match the new input
   */
  updateTitle(): void {
    if (this.editableTitle?.nativeElement) {
      this.newsPage.title = this.editableTitle.nativeElement.innerText;
    }
  }

  /**
   * Filters the events to match the search results for selection of new linked events.
   */
  mergedEvents(): Events[] {
    const searchResults = this.eventSearch
      ? this.allEvents.filter(e =>
        e.title.toLowerCase().includes(this.eventSearch.toLowerCase())
      )
      : [];

    const pool = [...this.linkedEvents, ...this.allEvents];

    const selected = pool.filter(e =>
      this.selectedEventIds.has(e.id)
    );

    const map = new Map<number, Events>();
    [...searchResults, ...selected].forEach(e => map.set(e.id, e));
    return Array.from(map.values());
  }

  /**
   * Loads linked events for the NewsPage from the backend.
   */
  loadLinkedEvents(): void {
    if (this.newsPage?.id) {
      this.newsPageService.getLinkedEvents(this.newsPage.id).subscribe({
        next: (events) => {
          this.linkedEvents = events;
          this.selectedEventIds = new Set(events.map(e => e.id));
        },
        error: (err) => {
          console.error('Error loading linked events', err)
          this.handleError("Failed to load linked events")
        },
      });
    }
  }

  /**
   * Loads all events for filtering.
   */
  loadAllEvents(): void {
    this.eventService.getAllEventsInFuture().subscribe({
      next: (events) => this.allEvents = events,
      error: (err) => this.handleError(err),
    });
  }

  /**
   * When in draft mode used to select and unselect new events to link them.
   *
   * @param event the event selected
   */
  toggleEvent(event: Events): void {
    if (!this.newsPage) return;

    if (this.selectedEventIds.has(event.id)) {
      this.selectedEventIds.delete(event.id);
    } else {
      this.selectedEventIds.add(event.id);
    }
    this.newsPage.eventIds = Array.from(this.selectedEventIds);
  }

  /**
   * Checks if a date is a valid date.
   * Dates are set up such that drafts do not have a valid date.
   *
   * @param date the date being checked.
   */
  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  /**
   * Returns true if the user is an admin, false otherwise.
   * Used to show edit buttons for draft mode to admins and authentication.
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  /**
   * Loads the linked images from the backend and initializes the carousel.
   */
  loadImagesAndInitCarousel(): void {
    this.imageUrls = [];

    let loadedCount = 0;
    const noDuplicates = new Set(this.newsPage?.imageIds ?? []);
    const imageIds = Array.from(noDuplicates);

    imageIds.forEach((id, index) => {
      this.newsPageService.getImageBlob(id).subscribe(blob => {
        const objectUrl = URL.createObjectURL(blob);
        this.imageUrls.push(objectUrl);
        loadedCount++;

        if (loadedCount === imageIds.length) {
          setTimeout(() => this.initCarousel(), 0);
        }
      });
    });
  }

  /**
   * Starts the carousel to display the images of the NewsPage.
   */
  initCarousel(): void {
    const carouselElement = document.getElementById('carousel-example');
    if (!carouselElement) return;

    const items: CarouselItem[] = this.imageUrls.map((_, i) => ({
      position: i,
      el: document.getElementById(`carousel-item-${i + 1}`),
    }));

    const options: CarouselOptions = {
      defaultPosition: 0,
      interval: 3000,
      indicators: {
        activeClasses: 'bg-white dark:bg-gray-800',
        inactiveClasses: 'bg-white/50 dark:bg-gray-800/50 hover:bg-white dark:hover:bg-gray-800',
        items: this.imageUrls.map((_, i) => ({
          position: i,
          el: document.getElementById(`carousel-indicator-${i + 1}`),
        })),
      },
    };

    const instanceOptions: InstanceOptions = {
      id: 'carousel-example',
      override: true,
    };

    const carousel: CarouselInterface = new Carousel(
      carouselElement,
      items,
      options,
      instanceOptions
    );

    carousel.cycle();

    const $prevButton = document.getElementById('data-carousel-prev');
    const $nextButton = document.getElementById('data-carousel-next');

    $prevButton?.addEventListener('click', () => carousel.prev());
    $nextButton?.addEventListener('click', () => carousel.next());
  }

  /**
   * Deletes a news draft after confirmation using a modal.
   *
   * @param id the ID of the draft to delete
   */
  async deleteDraft(id: number): Promise<void> {
    const confirmed = await this.modalService.confirm({
      message: 'Do you really want to delete this draft?',
      title: 'Please Confirm',
      confirmText: 'Delete',
      cancelText: 'Cancel',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });

    if (confirmed) {
      this.newsPageService.deleteNewsPage(id).subscribe({
        next: () => {
          this.toastr.success("Deleted draft successfully")
          this.router.navigate(['/newspage']);
        },
        error: (error) => {
          this.handleError(error);
        }
      });
    }
  }

  /**
   * Publishes the NewsPage with all changes made.
   * If no changes were made during draft mode the original NewsPage is published.
   */
  publishWithChanges() {
    let page = this.newsPage;
    page.isDraft = false;
    page.publishedAt = new Date().toISOString();

    this.newsPageService.saveChanges(page).subscribe({
      next: (updatedPage) => {
        this.toastr.success("Publisehd draft successfully")
        this.router.navigate(['/newspage']);
      },
      error: (error) => {
        this.handleError(error);
      }
    });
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

  /**
   * Displays a warning that unsaved changes will be lost
   */
  async warningToastr() {
    if (this.newsPage.isDraft || !this.isValidDate(this.newsPage.publishedAt)) {
      const confirmed = await this.modalService.confirm({
        message: 'Do you really want to go back? Changes made will not be saved unless published',
        title: 'Please Confirm',
        confirmText: 'Go Back',
        cancelText: 'Stay here',
        confirmColor: 'bg-blue-600 hover:bg-blue-700'
      });

      if (confirmed) {
        this.toastr.info("Removed changes to newspage");
        this.router.navigate(['/newspage']);
      }
    } else {
      this.router.navigate(['/newspage']);
    }
  }
}
