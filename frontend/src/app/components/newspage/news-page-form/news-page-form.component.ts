import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {FormsModule, UntypedFormBuilder} from "@angular/forms";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {NewsPageService} from "../../../services/news-page.service";
import {EventService} from "../../../services/event.service";
import {NgbModal, NgbPaginationConfig} from "@ng-bootstrap/ng-bootstrap";
import {AuthService} from "../../../services/auth.service";
import {NewsPage} from "../../../dtos/newsPage";
import {Events} from "../../../dtos/events";
import {Router, RouterLink} from "@angular/router";
import {every} from "rxjs";

@Component({
  selector: 'app-news-page-form',
  templateUrl: './news-page-form.component.html',
  imports: [
    FormsModule,
    NgForOf,
    NgIf,
    NgClass,
    RouterLink
  ]
})
export class NewsPageFormComponent implements OnInit {

  error = false;
  errorMessage = '';
  currentNewsPage: NewsPage;
  submitted = false;
  allEvents: Events[] = []
  searchTerm: string = '';
  filteredEvents: Events[] = [];
  selectedEvents: Events[] = [];

  constructor(private newsPageService: NewsPageService,
              private router: Router,
              private eventService: EventService,
              private ngbPaginationConfig: NgbPaginationConfig,
              private formBuilder: UntypedFormBuilder,
              private cd: ChangeDetectorRef,
              private authService: AuthService,
              private modalService: NgbModal) {
  }

  ngOnInit(): void {
    this.currentNewsPage = new NewsPage();
    this.submitted = false;
    this.getEvents();
  }

  /**
   * Returns true if the authenticated user is an admin
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  /**
   * Starts form validation and builds a NewsPage dto for sending a creation request if the form is valid.
   * If the procedure was successful, the form will be cleared.
   */
  addNewsPage(form) {
    this.submitted = true;
    if (form.valid) {
      this.currentNewsPage.publishedAt = new Date().toISOString();
      this.createNewsPage(this.currentNewsPage);
      this.clearForm();
    }
  }

  private clearForm() {
    this.currentNewsPage = new NewsPage();
    this.submitted = false;
  }

  /**
   * Sends message creation request
   *
   * @param NewsPage the NewsPage which should be created
   */
  private createNewsPage(NewsPage: NewsPage) {
    this.newsPageService.createNewsPage(NewsPage).subscribe({
        next:  () => {
          this.router.navigate(['/newspage']).then(r => console.log(r));
        },
        error: error => {
          this.defaultServiceErrorHandling(error);
        }
      }
    );
  }

  public addNewImageToNewsPage(event: Event) {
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

  private defaultServiceErrorHandling(error: any) {
    console.log(error);
    this.error = true;
    if (typeof error.error === 'object') {
      this.errorMessage = error.error.error;
    } else {
      this.errorMessage = error.error;
    }
  }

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
        console.error('Failed to load events', error);
      }
    });
  }


  filterEvents(): void {
    console.log(this.allEvents)
    const term = this.searchTerm?.toLowerCase() || '';
    this.filteredEvents = this.allEvents
      .filter(event =>
        event.name.toLowerCase().includes(term) &&
        !this.selectedEvents.some(e => e.id === event.id)
      );
  }

  selectEvent(event: Events): void {
    this.selectedEvents.push(event);
    this.currentNewsPage.eventIds ??= [];
    this.currentNewsPage.eventIds.push(event.id);
    console.log(event.id)
    this.searchTerm = '';
    this.filteredEvents = [];
  }

  removeEvent(event: Events): void {
    this.selectedEvents = this.selectedEvents.filter(e => e.id !== event.id);
    this.currentNewsPage.eventIds = this.currentNewsPage.eventIds?.filter(id => id !== event.id);
  }


  protected readonly console = console;
}
