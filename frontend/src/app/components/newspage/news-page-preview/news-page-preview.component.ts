import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {NewsPageService} from "../../../services/news-page.service";
import {Router, RouterLink} from "@angular/router";
import {NewsPage} from "../../../dtos/newsPage";
import {CommonModule, DatePipe, NgForOf} from "@angular/common";
import {isValidDate} from "rxjs/internal/util/isDate";
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-news-page-preview',
  imports: [
    CommonModule,
    RouterLink,
    DatePipe,
    NgForOf,
    FormsModule
  ],
  templateUrl: './news-page-preview.component.html',
  styleUrl: './news-page-preview.component.css'
})
export class NewsPagePreviewComponent implements OnInit{

  pageData: NewsPage;
  public today: Date = new Date();
  imageUrls: String[];
  isPreview = false;

  constructor(private router: Router, private newsPageService: NewsPageService, private cdRef: ChangeDetectorRef) {
  }

  ngOnInit() {
    this.pageData = this.newsPageService.previewData;
    this.getImages();
    this.isPreview = this.isValidDate(this.pageData.publishedAt);
  }

  getImages(): void {
    this.imageUrls = [];
    if (!this.pageData.images) {
      this.pageData.images = [];
    }

    for (const id of this.pageData.imageIds ?? []) {
      this.newsPageService.getImageBlob(id).subscribe({
        next: (blob: Blob) => {
          const imageUrl = URL.createObjectURL(blob);
          this.imageUrls.push(imageUrl);
          this.cdRef.detectChanges();
        },
        error: (error) => {
          console.error(`Failed to load image with ID ${id}`, error);
        }
      });
    }

    for (const file of this.pageData.images ?? []) {
      const reader = new FileReader();
      reader.onload = (e) => {
        this.imageUrls.push(e.target?.result as string);
      };
      this.pageData.images.push(file);
      reader.readAsDataURL(file);
    }
  }

  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  publishWithChanges(id: number) {
    console.log("Publishing with Changes NewsPage Number " + id);
    let page = this.pageData;
    page.isDraft = false;
    page.publishedAt = new Date().toISOString();

    this.newsPageService.saveChanges(page).subscribe({
      next: (updatedPage) => {
        this.newsPageService.previewData = {
          id: updatedPage.id,
          title: updatedPage.title,
          text: updatedPage.text,
          summary: updatedPage.summary,
          eventIds: updatedPage.eventIds,
          imageIds: updatedPage.imageIds,
          isDraft: updatedPage.isDraft,
          publishedAt: updatedPage.publishedAt,
          images: [],
          filetype: new Map(),
          imageUrls: []
        };

        let loaded = 0;
        const total = updatedPage.imageIds?.length ?? 0;

        if (total === 0) {
          this.router.navigate(['/newspage']);
          return;
        }

        updatedPage.imageIds?.forEach((id) => {
          this.newsPageService.getImageBlob(id).subscribe({
            next: (blob) => {
              const url = URL.createObjectURL(blob);
              this.newsPageService.previewData.imageUrls.push(url);
              loaded++;
              if (loaded === total) {
                this.router.navigate(['/newspage']);
              }
            },
            error: (err) => {
              console.error("Failed to load image with ID", id, err);
              loaded++;
              if (loaded === total) {
                this.router.navigate(['/newspage']);
              }
            }
          });
        });
      },
      error: (error) => {
        console.error("Error saving changes", error);
        alert("Failed to save changes. Please check console.");
      }
    });
  }



  deleteDraft(id: number): void {
    if (confirm("Are you sure you want to delete this draft?")) {
      this.newsPageService.deleteNewsPage(id).subscribe({
        next: () => {
          this.router.navigate(['/newspage']);
        },
        error: (error) => {
          console.error('Failed to delete draft:', error);
          alert('An error occurred while deleting the draft.');
        }
      });
    }
  }

  setData(){
    this.newsPageService.previewData = {
      id: this.pageData.id,
      title: this.pageData.title,
      text: this.pageData.text,
      imageIds: this.pageData.imageIds,
      eventIds: this.pageData.eventIds,
      summary: this.pageData.summary,
      isDraft: this.pageData.isDraft,
      publishedAt: this.pageData.publishedAt,
      images: this.pageData.images,
      filetype: this.pageData.filetype,
      imageUrls: this.pageData.imageUrls
    };
  }


}
