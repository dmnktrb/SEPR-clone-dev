import {Component, OnInit} from '@angular/core';
import {NewsPage} from "../../../dtos/newsPage";
import {Router, RouterLink} from "@angular/router";
import {NewsPageService} from "../../../services/news-page.service";
import {NgForOf, NgIf} from "@angular/common";

@Component({
  selector: 'app-news-page-image-edit',
  imports: [
    NgForOf,
    NgIf,
    RouterLink
  ],
  templateUrl: './news-page-image-edit.component.html',
  styleUrl: './news-page-image-edit.component.css'
})
export class NewsPageImageEditComponent implements OnInit {

  pageData: NewsPage;
  originalPageData: NewsPage;
  imageList: { url: string, id?: number, file?: File }[] = [];
  deletedImageIds: number[] = [];

  constructor(private router: Router, private newsPageService: NewsPageService) {
  }

  ngOnInit(): void {
    this.pageData = this.deepCopy(this.newsPageService.previewData);
    this.originalPageData = this.deepCopy(this.newsPageService.previewData);

    this.imageList = [];
    this.pageData.imageIds = [...new Set(this.pageData.imageIds)]

    for (const id of this.pageData.imageIds ?? []) {
      this.newsPageService.getImageBlob(id).subscribe({
        next: (blob: Blob) => {
          const imageUrl = URL.createObjectURL(blob);
          this.imageList.push({ url: imageUrl, id: id });
        },
        error: (err) => {
          console.error(`Could not load image ID ${id}`, err);
        }
      });
    }
  }

  markImageForRemoval(index: number): void {
    const removed = this.imageList.splice(index, 1)[0];

    if (removed.id) {
      this.deletedImageIds.push(removed.id);
      this.pageData.imageIds = this.pageData.imageIds.filter(id => id !== removed.id);
    } else if (removed.file) {
      const fileIndex = this.pageData.images?.indexOf(removed.file);
      if (fileIndex !== undefined && fileIndex >= 0) {
        this.pageData.images?.splice(fileIndex, 1);
        this.pageData.filetype?.delete(fileIndex);

        const newFiletypeMap = new Map<number, string>();
        this.pageData.images?.forEach((file, idx) => {
          newFiletypeMap.set(idx, file.type);
        });
        this.pageData.filetype = newFiletypeMap;
      }
    }
  }


  addNewImageToNewsPage(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    const files = Array.from(input.files);

    for (const file of files) {
      if (!file.type.startsWith('image/')) continue;

      const reader = new FileReader();

      reader.onload = (e) => {
        const url = e.target?.result as string;

        this.imageList.push({ url: url, file: file });

        this.pageData.images ??= [];
        this.pageData.filetype ??= new Map<number, string>();

        const imageIndex = this.pageData.images.length;
        this.pageData.images.push(file);
        this.pageData.filetype.set(imageIndex, file.type);
      };

      reader.readAsDataURL(file);
    }

    input.value = '';
  }

  saveChagnedImages() {
    for (const oldImageId of this.deletedImageIds) {
      this.newsPageService.removeImage(oldImageId).subscribe({
        next: () => console.log(`Image ${oldImageId} removed`),
        error: (err) => console.error(`Failed to remove image ${oldImageId}`, err)
      });
    }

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
      imageUrls: [],
      filetype: this.pageData.filetype
    };

    this.router.navigate(['/news/preview']);
  }

  cancelChanges(): void {
    this.newsPageService.previewData = this.deepCopy(this.originalPageData);
    this.router.navigate(['/news/preview']);
  }

  private deepCopy(obj: any): any {
    return structuredClone(obj); // for Angular 15+ / modern browser support
  }
}
