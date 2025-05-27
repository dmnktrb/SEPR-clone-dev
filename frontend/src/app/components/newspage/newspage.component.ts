import { Component, OnInit } from "@angular/core";
import { NewsPageService } from "../../services/news-page.service";
import { NewsPage } from "../../dtos/newsPage";
import { AuthService } from "../../services/auth.service";
import { Events } from "../../dtos/events";
import { EventService } from "../../services/event.service";
import { Router } from "@angular/router";
import { ReadNewsByUser } from "../../dtos/applicationUser";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { Observable } from "rxjs";
import { ModalService } from '../../services/modal.service';

@Component({
  selector: "app-newspage",
  templateUrl: "./newspage.component.html",
  styleUrls: ["./newspage.component.scss"],
  standalone: false,
})
export class NewspageComponent implements OnInit {
  error = false;
  errorMessage = "";
  showSuccessMessage = false;
  showDrafts = false;

  currentNewsPage: NewsPage;
  allEvents: Events[] = [];

  private newsPage: NewsPage[];
  numberOfDrafts: number;
  numberOfNewsPages: number;
  private readIds: number[];
  activeTab: String = "news";

  constructor(
    private newsPageService: NewsPageService,
    private eventService: EventService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private modalService: ModalService
  ) {}

  ngOnInit() {
    this.showDrafts = false;
    this.currentNewsPage = new NewsPage();
    this.currentNewsPage.isDraft = true;
    this.loadNewsPage();
    this.getAllEvents();
    this.getNewsPage();
  }

  /**
   * Retrieves all upcoming events.
   */
  private getAllEvents(): void {
    this.eventService.getAllEventsInFuture().subscribe({
      next: (events: Events[]) => {
        this.allEvents = [];
        this.allEvents = events;
      },
      error: (error) => {
        this.defaultServiceErrorHandling(error);
      },
    });
  }

  /**
   * Checks if the current user is an admin.
   *
   * @return true if user has admin role
   */
  isAdmin(): boolean {
    console.log(this.authService.getUserRole());
    return this.authService.getUserRole() === "ADMIN";
  }

  /**
   * Gets the list of newspages the current user has read.
   *
   * @return observable of ReadNewsByUser
   */
  getReadNewsByUser(): Observable<ReadNewsByUser> {
    return this.applicationUserService.getReadNewsByEmail(
      this.authService.getUserEmail()
    );
  }

  /**
   * Changes the active tab between 'news' and 'past' and reloads data.
   *
   * @param newTab tab to switch to
   */
  changeActiveTab(newTab: String) {
    this.showDrafts = false;
    if (
      (newTab === "news" && this.activeTab !== "news") ||
      (newTab === "past" && this.activeTab !== "past")
    ) {
      this.activeTab = newTab;
      this.loadNewsPage();
    }
  }

  isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  /**
   * Returns a filtered list of newspages based on draft status.
   * Also calculates the count of drafts and published news.
   *
   * @return filtered list of NewsPages
   */
  getNewsPage(): NewsPage[] {
    if (!this.newsPage) return [];
    this.numberOfDrafts = this.newsPage.filter(
      (np) => !this.isValidDate(np.publishedAt)
    ).length;
    this.numberOfNewsPages = this.newsPage.length - this.numberOfDrafts;

    return this.showDrafts
      ? this.newsPage.filter((np) => !this.isValidDate(np.publishedAt))
      : this.newsPage.filter((np) => this.isValidDate(np.publishedAt));
  }

  /**
   * Marks the specified newspage as read by the current user.
   *
   * @param id the ID of the newspage
   */
  public markNewsPageAsRead(id: number) {
    if (!this.isNewsRead(id) && this.isLoggedIn()) {
      console.log("markNewsPageAsRead called with id:", id);
      this.applicationUserService
        .markNewsAsRead(id, this.authService.getUserEmail())
        .subscribe(
          () => {
            console.log("News marked as read successfully");
            this.loadNewsPage();
            this.router.navigate(["/newspages", id]);
          },
          (error) => {
            console.error("Error marking news as read:", error);
          }
        );
    }
  }

  /**
   * Checks whether a newspage has already been read by the user.
   *
   * @param id the ID of the newspage
   * @return true if read
   */
  isNewsRead(id: number): boolean {
    return this.readIds.includes(id);
  }

  /**
   * Clears any existing error message state.
   */
  vanishError() {
    this.error = false;
  }

  /**
   * Loads newspages based on read/unread status and active tab.
   */
  private loadNewsPage() {
    if (this.isLoggedIn()) {
      this.readIds = [];
      this.getReadNewsByUser().subscribe({
        next: (user: ReadNewsByUser) => {
          user.readNews.forEach((readNew) => {
            this.readIds.push(readNew.id);
          });

          if (this.readIds.length > 0 && this.activeTab === "news") {
            this.newsPageService.getUnreadNewsPages(this.readIds).subscribe({
              next: (NewsPage: NewsPage[]) => {
                this.newsPage = NewsPage;
              },
              error: (error) => {
                this.defaultServiceErrorHandling(error);
              },
            });
          } else if (this.activeTab === "past") {
            this.getReadNewsByUser().subscribe({
              next: (user: ReadNewsByUser) => {
                this.newsPage = user.readNews;
              },
              error: (error) => {
                this.defaultServiceErrorHandling(error);
              },
            });
          } else {
            this.newsPageService.getNewspageSimple().subscribe({
              next: (NewsPage: NewsPage[]) => {
                this.newsPage = NewsPage;
              },
              error: (error) => {
                this.defaultServiceErrorHandling(error);
              },
            });
          }
        },
        error: (error) => {
          this.defaultServiceErrorHandling(error);
        },
      });
    } else {
      console.log("else");
      this.newsPageService.getNewspageSimpleNonDraft().subscribe({
        next: (NewsPage: NewsPage[]) => {
          this.newsPage = NewsPage;
          console.log(this.newsPage);
        },
        error: (error) => {
          this.defaultServiceErrorHandling(error);
        },
      });
    }
  }

  /**
   * Handles errors and sets the error message accordingly.
   *
   * @param error the error to handle
   */
  private defaultServiceErrorHandling(error: any): void {
    console.error("Backend error:", error);
    this.error = true;

    if (error.error && typeof error.error === "object") {
      const errorMsg = error.error.message || "An error occurred";
      const validationErrors = error.error.errors;

      if (Array.isArray(validationErrors) && validationErrors.length > 0) {
        this.errorMessage = `${errorMsg}: ${validationErrors.join(", ")}`;
      } else {
        this.errorMessage = errorMsg;
      }
    } else if (typeof error.error === "string") {
      this.errorMessage = error.error;
    } else {
      this.errorMessage = "An unexpected error occurred.";
    }
  }

  /**
   * Checks if the given string is a valid date.
   *
   * @param date the date string to validate
   * @return true if valid date
   */
  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  /**
   * Toggles the display mode between drafts and published news.
   */
  changeBetweenDraft() {
    this.showDrafts = !this.showDrafts;
    this.loadNewsPage();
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
          this.getAllEvents();
          this.loadNewsPage();
        },
        error: (error) => {
          this.defaultServiceErrorHandling(error);
        },
      });
    }
  }
  /**
   * Publishes a draft newspage and shows a success popup.
   *
   * @param id the ID of the newspage to publish
   */
  publish(id: number) {
    this.newsPageService.publish(id).subscribe({
      next: () => {
        this.showSuccessPopup();
      },
      error: (error) => {
        this.defaultServiceErrorHandling(error);
      },
    });
  }

  /**
   * Shows a short popup after successful publish.
   */
  showSuccessPopup() {
    this.showSuccessMessage = true;
    this.getAllEvents();
    setTimeout(() => {
      this.showSuccessMessage = false;
      this.loadNewsPage();
    }, 1000);
  }
}
