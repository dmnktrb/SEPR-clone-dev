import {ChangeDetectorRef, Component, OnInit, TemplateRef, ViewChild, ViewChildren} from '@angular/core';
import {NewsPageService} from '../../services/news-page.service';
import {NewsPage} from '../../dtos/newsPage';
import {NgbModal, NgbPaginationConfig} from '@ng-bootstrap/ng-bootstrap';
import {UntypedFormBuilder, NgForm} from '@angular/forms';
import {AuthService} from '../../services/auth.service';
import {ApplicationUser, ReadNewsByUser} from '../../dtos/applicationUser';
import {ApplicationuserService} from "../../services/applicationuser.service";
import {Observable} from "rxjs";
import {Router} from "@angular/router";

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

  currentNewsPage: NewsPage;

  private newsPage: NewsPage[];
  private readIds: number[];
  activeTab: String = 'news';


  constructor(private newsPageService: NewsPageService,
              private ngbPaginationConfig: NgbPaginationConfig,
              private formBuilder: UntypedFormBuilder,
              private cd: ChangeDetectorRef,
              private authService: AuthService,
              private modalService: NgbModal,
              private applicationUserService: ApplicationuserService,
              private router: Router) {
  }

  ngOnInit() {
    this.loadNewsPage();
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

  openExistingNewsPageModal(id: number, NewsPageAddModal: TemplateRef<any>) {
    this.newsPageService.getNewsPageById(id).subscribe({
      next: res => {
        this.currentNewsPage = res;
        this.modalService.open(NewsPageAddModal, {ariaLabelledBy: 'modal-basic-title'});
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
    if ((newTab === 'news' && this.activeTab !== 'news') || (newTab === 'past' && this.activeTab !== 'past')) {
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
    return this.newsPage;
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
            this.router.navigate(['/newspage', id]);
          },
          error => {
            console.error('Error marking news as read:', error);
          }
        );
    } else {
      this.router.navigate(['/newspage', id]);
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
   * Gets all the newspage drafts as a Array of NewsPages
   *
   * @return a array of all drafts
   */
  getDrafts() {
    //TODO: [us6] implement getting drafts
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
          } else if (this.activeTab === 'drafts') {
            //TODO: [US6] getter für alle drafts schreiben und hier alle drafts laden
            /*this.getDrafts().subscribe({
              next: (NewsPage: NewsPage[]) => {
                this.newsPage = NewsPage;
              },
              error: error => {
                this.defaultServiceErrorHandling(error);
              }
            }) */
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

}
