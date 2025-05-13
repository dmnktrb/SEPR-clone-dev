import {Component, OnInit} from '@angular/core';
import {NewsPageService} from "../../../services/news-page.service";
import {RouterLink} from "@angular/router";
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

  constructor(private newsPageService: NewsPageService) {
  }

  ngOnInit() {
    this.pageData = this.newsPageService.previewData;
    this.getImages();
    this.isPreview = isValidDate(this.pageData.publishedAt);
  }

  getImages(): void {
    this.imageUrls = [];
    for (const id of this.pageData.imageIds) {
      this.newsPageService.getImageBlob(id).subscribe({
        next: (blob: Blob) => {
          const imageUrl = URL.createObjectURL(blob);
          this.imageUrls.push(imageUrl);
        },
        error: (error) => {
          console.error(`Failed to load image with ID ${id}`, error);
        }
      });
    }
  }

  isValidDate(date: string): boolean {
    return !isNaN(Date.parse(date));
  }

  publish(id: number) {
    console.log("Publihsing " + id);
    this.newsPageService.publish(id).subscribe({
      next: () => {

      }
    })
  }

}
