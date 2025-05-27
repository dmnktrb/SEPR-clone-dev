import {
  Component,
  OnInit,
  AfterViewInit, ElementRef, ViewChild,
} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import { NewsPageService } from 'src/app/services/news-page.service';
import { NewsPage } from 'src/app/dtos/newsPage';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Carousel } from 'flowbite';
import type { CarouselItem, CarouselOptions, CarouselInterface } from 'flowbite';
import type { InstanceOptions } from 'flowbite';
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {AuthService} from "../../services/auth.service";
import {Events} from "../../dtos/events";
import { ModalService } from '../../services/modal.service';

import { Pipe, PipeTransform } from '@angular/core';
import {EventService} from "../../services/event.service";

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
export class DetailedNewsComponent implements OnInit, AfterViewInit {
  newsPage?: NewsPage;
  imageUrls: string[];
  error = false;
  errorMessage = '';
  activeSlideIndex = 0;
  linkedEvents: Events[] = [];
  allEvents: Events[] = [];
  eventSearch = '';
  selectedEventIds = new Set<number>();
  showSuccessMessage = false;

  constructor(
    private route: ActivatedRoute,
    private newsPageService: NewsPageService,
    private eventService: EventService,
    private authService: AuthService,
    private router: Router,
    private modalService: ModalService
  ) { }

  ngOnInit(): void {
    this.showSuccessMessage = false;
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.newsPageService.getNewsPageByIdSimple(id).subscribe({
        next: (data) => {
          this.newsPage = data;
          this.loadAllEvents();
          this.loadImagesAndInitCarousel();
          this.loadLinkedEvents();
        },
        error: (err) => console.error('Error loading newspage', err),
      });
    }
  }

  /**
   * Handles errors and sets the error message accordingly.
   *
   * @param error the error to handle
   */
  private defaultServiceErrorHandling(error: any): void {
    console.error('Backend error:', error);
    this.error = true;

    if (error.error && typeof error.error === 'object') {
      const errorMsg = error.error.message || 'An error occurred';
      const validationErrors = error.error.errors;

      if (Array.isArray(validationErrors) && validationErrors.length > 0) {
        this.errorMessage = `${errorMsg}: ${validationErrors.join(', ')}`;
      } else {
        this.errorMessage = errorMsg;
      }

    } else if (typeof error.error === 'string') {
      this.errorMessage = error.error;

    } else {
      this.errorMessage = 'An unexpected error occurred.';
    }
    window.location.reload();
  }

  /**
   * Clears any existing error message state.
   */
  vanishError() {
    this.error = false;
  }

  @ViewChild('editableContent', { static: false }) editableContent!: ElementRef;

  ngAfterViewInit(): void {
    this.setEditableFields();
    if (this.newsPage?.text) {
      this.editableContent.nativeElement.innerText = this.newsPage.text;
    }
  }

  updateText(): void {
    if (this.editableContent?.nativeElement) {
      this.newsPage.text = this.editableContent.nativeElement.innerText;
    }
  }

  @ViewChild('editableTitle', { static: false }) editableTitle!: ElementRef;

  updateTitle(): void {
    if (this.editableTitle?.nativeElement) {
      this.newsPage.title = this.editableTitle.nativeElement.innerText;
    }
  }

  setEditableFields(): void {
    if (this.newsPage?.text && this.editableContent?.nativeElement) {
      this.editableContent.nativeElement.innerText = this.newsPage.text;
    }

    if (this.newsPage?.title && this.editableTitle?.nativeElement) {
      this.editableTitle.nativeElement.innerText = this.newsPage.title;
    }
  }

  mergedEvents(): Events[] {
    const searchResults = this.eventSearch
      ? this.allEvents.filter(e =>
        e.title.toLowerCase().includes(this.eventSearch.toLowerCase())
      )
      : [];

    const selected = this.linkedEvents.filter(e =>
      this.selectedEventIds.has(e.id)
    );

    const map = new Map<number, Events>();
    [...searchResults, ...selected].forEach(e => map.set(e.id, e));
    return Array.from(map.values());
  }



  loadLinkedEvents(): void {
    if (this.newsPage?.id) {
      this.newsPageService.getLinkedEvents(this.newsPage.id).subscribe({
        next: (events) => {
          this.linkedEvents = events;
          this.selectedEventIds = new Set(events.map(e => e.id)); // initialize set
        },
        error: (err) => console.error('Error loading linked events', err),
      });
    }
  }

  loadAllEvents(): void {
    this.eventService.getAllEventsInFuture().subscribe({
      next: (events) => this.allEvents = events,
      error: (err) => this.defaultServiceErrorHandling(err),
    });
  }

  toggleEvent(event: Events): void {
    if (!this.newsPage) return;

    if (this.selectedEventIds.has(event.id)) {
      this.selectedEventIds.delete(event.id);
    } else {
      this.selectedEventIds.add(event.id);
    }

    this.newsPage.eventIds = Array.from(this.selectedEventIds);
  }

  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  isAdmin(): boolean {
    console.log(this.authService.getUserRole());
    return this.authService.getUserRole() === 'ADMIN';
  }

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
      onNext: () => console.log('next slider item is shown'),
      onPrev: () => console.log('previous slider item is shown'),
      onChange: () => console.log('new slider item has been shown'),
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
          this.router.navigate(['/newspage']);
        },
        error: (error) => {
          this.defaultServiceErrorHandling(error);
        }
      });
    }
  }

  publishWithChanges() {
    let page = this.newsPage;
    page.isDraft = false;
    page.publishedAt = new Date().toISOString();

    this.newsPageService.saveChanges(page).subscribe({
      next: (updatedPage) => {
        this.showSuccessMessage = true;
        setTimeout(() => {
          this.router.navigate(['/newspage']);
        }, 1000);
      },
      error: (error) => {
        this.defaultServiceErrorHandling(error);
      }
    });
  }
}
