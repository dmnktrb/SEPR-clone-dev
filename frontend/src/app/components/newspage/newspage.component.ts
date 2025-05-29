import { Component, OnInit } from "@angular/core";
import {Router, RouterLink} from "@angular/router";
import { Observable } from "rxjs";

import { ToastrService } from "ngx-toastr";

import { NewsPageService } from "../../services/news-page.service";
import { EventService } from "../../services/event.service";
import { AuthService } from "../../services/auth.service";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { ModalService } from "../../services/modal.service";

import { NewsPage } from "../../dtos/newsPage";
import { Events } from "../../dtos/events";
import { ReadNewsByUser } from "../../dtos/applicationUser";
import {DatePipe, NgClass, NgForOf, NgIf} from "@angular/common";

@Component({
  selector: "app-newspage",
  templateUrl: "./newspage.component.html",
  styleUrls: ["./newspage.component.scss"],
  imports: [
    RouterLink,
    DatePipe,
    NgClass,
    NgForOf,
    NgIf
  ]
})
export class NewspageComponent implements OnInit {
  showDrafts = false;
  currentNewsPage: NewsPage;
  allEvents: Events[] = [];

  private newsPage: NewsPage[];
  private readIds: number[] = [];
  numberOfDrafts: number;
  numberOfNewsPages: number;
  activeTab: string = "news";

  constructor(
    private newsPageService: NewsPageService,
    private eventService: EventService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private modalService: ModalService,
    private toastr: ToastrService
  ) {}

  ngOnInit() {
    this.showDrafts = false;
    this.currentNewsPage = new NewsPage();
    this.currentNewsPage.isDraft = true;
    this.loadNewsPage();
    this.getAllEvents();
    this.getNewsPage();
  }

  /** Retrieves all upcoming events. */
  private getAllEvents(): void {
    this.eventService.getAllEventsInFuture().subscribe({
      next: (events: Events[]) => (this.allEvents = events),
      error: (err) => this.handleError(err),
    });
  }

  /** @return true if user has ADMIN role */
  isAdmin(): boolean {
    return this.authService.getUserRole() === "ADMIN";
  }

  /** @return observable of ReadNewsByUser */
  getReadNewsByUser(): Observable<ReadNewsByUser> {
    return this.applicationUserService.getReadNewsByEmail(
      this.authService.getUserEmail()
    );
  }

  /** Switches between 'news' and 'past' tabs */
  changeActiveTab(newTab: string) {
    if (this.activeTab !== newTab) {
      this.activeTab = newTab;
      this.showDrafts = false;
      this.loadNewsPage();
    }
  }

  isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  /** Filters out drafts/published, updates counts */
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

  /** Marks a news item as read and navigates to its detail */
  public markNewsPageAsRead(id: number) {
    if (!this.readIds.includes(id) && this.isLoggedIn()) {
      this.applicationUserService
        .markNewsAsRead(id, this.authService.getUserEmail())
        .subscribe({
          next: () => {
            this.toastr.info("News marked as read", "Info");
            this.loadNewsPage();
            this.router.navigate(["/newspages", id]);
          },
          error: (err) => this.handleError(err),
        });
    }
  }

  /** Loads news pages based on login state, read/unread & tab */
  private loadNewsPage() {
    if (this.isLoggedIn()) {
      this.readIds = [];
      this.getReadNewsByUser().subscribe({
        next: (user) => {
          this.readIds = user.readNews.map((r) => r.id);
          if (this.activeTab === "news" && this.readIds.length) {
            this.newsPageService.getUnreadNewsPages(this.readIds).subscribe({
              next: (pages) => (this.newsPage = pages),
              error: (err) => this.handleError(err),
            });
          } else if (this.activeTab === "past") {
            this.applicationUserService.getReadNewsByEmail(
              this.authService.getUserEmail()
            ).subscribe({
              next: (u) => (this.newsPage = u.readNews),
              error: (err) => this.handleError(err),
            });
          } else {
            this.newsPageService.getNewspageSimple().subscribe({
              next: (pages) => (this.newsPage = pages),
              error: (err) => this.handleError(err),
            });
          }
        },
        error: (err) => this.handleError(err),
      });
    } else {
      this.newsPageService.getNewspageSimpleNonDraft().subscribe({
        next: (pages) => (this.newsPage = pages),
        error: (err) => this.handleError(err),
      });
    }
  }

  /** Deletes a draft after confirmation */
  async deleteDraft(id: number): Promise<void> {
    const confirmed = await this.modalService.confirm({
      message: "Do you really want to delete this draft?",
      title: "Please Confirm",
      confirmText: "Delete",
      cancelText: "Cancel",
      confirmColor: "bg-blue-600 hover:bg-blue-700",
    });
    if (confirmed) {
      this.newsPageService.deleteNewsPage(id).subscribe({
        next: () => {
          this.toastr.success("Draft deleted", "Success");
          this.getAllEvents();
          this.loadNewsPage();
        },
        error: (err) => this.handleError(err),
      });
    }
  }

  /** Publishes a draft and shows a toast */
  publish(id: number) {
    this.newsPageService.publish(id).subscribe({
      next: () => {
        this.toastr.success("News published successfully", "Success");
        this.getAllEvents();
        this.loadNewsPage();
      },
      error: (err) => this.handleError(err),
    });
  }

  /** Universal error handler using Toastr */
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

  /** Checks if string is a valid date */
  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  /** Toggles between draft/published view */
  changeBetweenDraft() {
    this.showDrafts = !this.showDrafts;
    this.loadNewsPage();
  }
}
