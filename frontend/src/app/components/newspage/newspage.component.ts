import {ChangeDetectorRef, Component, OnInit, TemplateRef, ViewChild, ViewChildren} from '@angular/core';
import {NewsPageService} from '../../services/news-page.service';
import {NewsPage} from '../../dtos/newsPage';
import {NgbModal, NgbPaginationConfig} from '@ng-bootstrap/ng-bootstrap';
import {UntypedFormBuilder, NgForm} from '@angular/forms';
import {AuthService} from '../../services/auth.service';
import {Events} from "../../dtos/events";
import {EventService} from "../../services/event.service";
import {forEach} from "lodash";
import {convertElementSourceSpanToLoc} from "@angular-eslint/template-parser/dist/convert-source-span-to-loc";
import {NavigationEnd, Router} from "@angular/router";
import {filter} from "rxjs";
import {NewsPagePreviewComponent} from "./news-page-preview/news-page-preview.component";

@Component({
    selector: 'app-newspage',
    templateUrl: './newspage.component.html',
    styleUrls: ['./newspage.component.scss'],
    standalone: false
})
export class NewspageComponent implements OnInit {

  error = false;
  errorMessage = '';
  // After first submission attempt, form validation will start
  submitted = false;
  showDrafts = false;

  currentNewsPage: NewsPage;
  allEvents: Events[] = []

  private newsPage: NewsPage[];

  constructor(private newsPageService: NewsPageService,
              private eventService: EventService,
              private ngbPaginationConfig: NgbPaginationConfig,
              private formBuilder: UntypedFormBuilder,
              private cd: ChangeDetectorRef,
              private authService: AuthService,
              private modalService: NgbModal,
              private router: Router) {

    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        if (event.urlAfterRedirects === '/newspage') {
          this.loadNewsPage();
        }
      });
  }


  ngOnInit() {
    this.showDrafts = false;
    this.loadNewsPage();
    this.currentNewsPage = new NewsPage();
    this.allEvents = [];
    this.getAllEvents();
    this.currentNewsPage.isDraft = false;
  }

  private getAllEvents(): void {
    this.allEvents = [];
    this.eventService.getAllEventsInFuture().subscribe({
      next: (events: Events[]) => {
        this.allEvents = events;
      },
      error: (error) => {
        this.defaultServiceErrorHandling(error);
      }
    });
    console.log(this.allEvents);
  }

  /**
   * Returns true if the authenticated user is an admin
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  openAddModal(newsPageAddModal: TemplateRef<any>) {
    console.log(this.allEvents);
    this.currentNewsPage = new NewsPage();
    this.modalService.open(newsPageAddModal, {ariaLabelledBy: 'modal-basic-title'});
  }

  openExistingNewsPageModal(id: number) {
    this.newsPageService.getNewsPageByIdSimple(id).subscribe({
      next: res => {
        this.currentNewsPage = res;
        this.currentNewsPage.imageUrls = [];
        this.currentNewsPage.imageIds?.forEach(imageId => {
          this.newsPageService.getImageBlob(imageId).subscribe(blob => {
            const url = URL.createObjectURL(blob);
            this.currentNewsPage.imageUrls.push(url);
          });
        });
        this.currentNewsPage.eventIds = res.eventIds;
        this.newsPageService.previewData = {
          id: res.id,
          title: res.title,
          text: res.text,
          imageIds: res.imageIds,
          eventIds: res.eventIds,
          summary: res.summary,
          isDraft: res.isDraft,
          publishedAt: res.publishedAt,
          imageUrls: this.currentNewsPage.imageUrls,
          images: this.currentNewsPage.images
        };
        this.router.navigate(['/news/preview']);
      },
      error: err => {
        this.defaultServiceErrorHandling(err);
      }
    });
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

  saveChanges(form){
    this.submitted = true;
    if(form.valid){
      this.currentNewsPage.publishedAt = new Date().toISOString();
      this.currentNewsPage.images = [];
      this.currentNewsPage.isDraft = false;
      this.saveChangesToNewsPage(this.currentNewsPage)
      this.clearForm();
    }
  }

  getNewsPage(): NewsPage[] {
    if (!this.newsPage) return [];
    return this.showDrafts
      ? this.newsPage.filter(np => !this.isValidDate(np.publishedAt))
      : this.newsPage.filter(np => this.isValidDate(np.publishedAt));
  }

  /**
   * Error flag will be deactivated, which clears the error NewsPage
   */
  vanishError() {
    this.error = false;
  }

  /**
   * Sends message creation request
   *
   * @param NewsPage the NewsPage which should be created
   */
  private createNewsPage(NewsPage: NewsPage) {
    this.newsPageService.createNewsPage(NewsPage).subscribe({
        next:  (response) => {
          this.loadNewsPage();
          console.log(response)
        },
        error: error => {
          this.defaultServiceErrorHandling(error);
        }
      }
    );
  }

  private saveChangesToNewsPage(NewsPage: NewsPage){
    this.newsPageService.saveChanges(NewsPage).subscribe({
      next: (response) =>{
        this.loadNewsPage();
        console.log(response)
      },
      error: err =>
        this.defaultServiceErrorHandling(err)
    }
    );
  }

  /**
   * Loads the specified page of NewsPage from the backend
   */
  private loadNewsPage() {
    this.newsPageService.getNewspageSimple().subscribe({
      next: (NewsPage: NewsPage[]) => {
        this.newsPage = NewsPage;
        for (const newspage of NewsPage) {
          console.log('Draft status:', newspage.isDraft);
        }
        console.log('NewsPage:', this.newsPage);
      },
      error: error => {
        this.defaultServiceErrorHandling(error);
      }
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

  private clearForm() {
    this.currentNewsPage = new NewsPage();
    this.submitted = false;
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

    console.log(this.currentNewsPage.images);
    console.log(this.currentNewsPage.filetype);
  }

  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  changeBetweenDraft(){
    this.showDrafts = !this.showDrafts;
  }

  deleteDraft(id: number): void {
    if (confirm("Are you sure you want to delete this draft?")) {
      this.newsPageService.deleteNewsPage(id).subscribe({
        next: () => {
          this.getAllEvents();
          this.loadNewsPage();
        },
        error: (error) => {
          this.defaultServiceErrorHandling(error);
        }
      });
    }
  }

  publish(id: number) {
    console.log("Publihsing " + id);
    this.newsPageService.publish(id).subscribe({
      next: () => {
        this.getAllEvents();
        this.loadNewsPage();
    },
      error: (error) => {
        this.defaultServiceErrorHandling(error);
      }
    })
  }

  public showPreview(id: number) {
    this.newsPageService.getNewsPageByIdSimple(id).subscribe({
      next: (page) => {
        this.newsPageService.previewData = {
          id: page.id,
          title: page.title,
          text: page.text,
          imageIds: page.imageIds,
          eventIds: page.eventIds,
          summary: page.summary,
          isDraft: page.isDraft,
          publishedAt: page.publishedAt
        };
        this.router.navigate(['/news/preview']);
      },
      error: (err) => {
        console.error('Error loading NewsPage:', err);
      }
    });
  }




}
