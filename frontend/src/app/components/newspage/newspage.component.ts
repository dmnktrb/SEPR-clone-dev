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
import {ApplicationUser, ReadNewsByUser} from '../../dtos/applicationUser';
import {ApplicationuserService} from "../../services/applicationuser.service";
import {Observable} from "rxjs";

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
  private readIds: number[];
  activeTab: String = 'news';


  constructor(private newsPageService: NewsPageService,
              private eventService: EventService,
              private ngbPaginationConfig: NgbPaginationConfig,
              private formBuilder: UntypedFormBuilder,
              private cd: ChangeDetectorRef,
              private authService: AuthService,
              private modalService: NgbModal,
              private applicationUserService: ApplicationuserService,
              private router: Router) {
  }


  ngOnInit() {
    this.showDrafts = false;
    this.loadNewsPage();
    this.currentNewsPage = new NewsPage();
    this.getAllEvents();
    this.currentNewsPage.isDraft = false;
  }

  private getAllEvents(): void {
    this.eventService.getAllEventsInFuture().subscribe({
      next: (events: Events[]) => {
        this.allEvents = [];
        this.allEvents = events;
      },
      error: (error) => {
        this.defaultServiceErrorHandling(error);
      }
    });
  }

  /**
   * Returns true if the authenticated user is an admin
   *
   * @return whether the user is a admin
   */
  isAdmin(): boolean {
    console.log(this.authService.getUserRole());
    return this.authService.getUserRole() === 'ADMIN';
  }

  /**
   * Gets all previously Read news by a user
   *
   * @return all Read news by a user
   */
  getReadNewsByUser(): Observable<ReadNewsByUser> {
    return this.applicationUserService.getReadNewsByEmail(this.authService.getUserEmail())
  }

  openAddModal(newsPageAddModal: TemplateRef<any>) {
    this.currentNewsPage = new NewsPage();
    this.modalService.open(newsPageAddModal, {ariaLabelledBy: 'modal-basic-title'});
  }

  openExistingNewsPageModal(id: number) {
    this.newsPageService.getNewsPageByIdSimple(id).subscribe({
      next: res => {
        this.currentNewsPage = res;
        this.currentNewsPage.imageUrls = [];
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
          images: this.currentNewsPage.images,
        };
        this.router.navigate(['/news/preview']);
      },
      error: err => {
        this.defaultServiceErrorHandling(err);
      }
    });
  }

  /**
   * Changes active tab
   *
   * @param newTab the new tab the active tab should be changed to
   */
  changeActiveTab(newTab: String) {
    if ((newTab === 'news' && this.activeTab === 'past') || (newTab === 'past' && this.activeTab === 'news')) {
      this.activeTab = newTab;
      this.loadNewsPage()
    }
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

  getNewsPage(): NewsPage[] {
    if (!this.newsPage) return [];
    return this.showDrafts
      ? this.newsPage.filter(np => !this.isValidDate(np.publishedAt))
      : this.newsPage.filter(np => this.isValidDate(np.publishedAt));
  }

  /**
   * Marks a specific newspage as read
   *
   * @param id the id of the newspage that should be marked as read
   */
  public markNewsPageAsRead(id: number) {
    if (!this.isNewsRead(id)) {
      console.log('markNewsPageAsRead called with id:', id);
      this.applicationUserService.markNewsAsRead(id, this.authService.getUserEmail())
        .subscribe(
          () => {
            console.log('News marked as read successfully');
            this.loadNewsPage();
            this.router.navigate(['/newspages', id]);
          },
          error => {
            console.error('Error marking news as read:', error);
          }
        );
    }
  }

  /**
   * Checks if a Newspage is already read by a user
   *
   * @param id the id of the newspage that is checked
   * @return true if already read
   */
  isNewsRead(id : number): boolean {
    if (this.readIds.includes(id)){
      return true;
    } else {
      return false;
    }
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
        next: () => {
          this.loadNewsPage();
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
      },
      error: err =>
        this.defaultServiceErrorHandling(err)
    }
    );
  }

  /**
   * Loads the specified page of NewsPage from the backend. Here, only unread news are loaded
   */
  private loadNewsPage() {
      this.readIds = [];
      this.getReadNewsByUser().subscribe({
        next: (user: ReadNewsByUser) => {
          user.readNews.forEach(readNew => {
            this.readIds.push(readNew.id);
          });

          if (this.readIds.length > 0 && this.activeTab === 'news') {
            this.newsPageService.getUnreadNewsPages(this.readIds).subscribe({
              next: (NewsPage: NewsPage[]) => {
                this.newsPage = NewsPage;
              },
              error: error => {
                this.defaultServiceErrorHandling(error);
              }
            });
          } else if (this.activeTab === 'past') {
            this.getReadNewsByUser().subscribe({
              next: (user:ReadNewsByUser) => {
                this.newsPage = user.readNews;
              },
              error: error => {
                this.defaultServiceErrorHandling(error);
              }
            });
          } else {
            this.newsPageService.getNewspage().subscribe({
              next: (NewsPage: NewsPage[]) => {
                this.newsPage = NewsPage;
              },
              error: error => {
                this.defaultServiceErrorHandling(error);
              }
            });
          }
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
