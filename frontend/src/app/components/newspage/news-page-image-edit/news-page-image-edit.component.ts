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
export class NewsPageImageEditComponent implements OnInit{

  pageData: NewsPage;
  imageList: { url: string, id?: number, file?: File }[] = [];
  deletedImageIds: number[] = [];

  constructor(private router: Router, private newsPageService: NewsPageService) {
  }

  ngOnInit(): void {
    this.pageData = this.newsPageService.previewData;
    this.imageList = [];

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

  saveChagnedImages(){
    for (const oldImageId of this.deletedImageIds){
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
      filetype: this.pageData.filetype
    };
    this.router.navigate(['/news/preview']);
  }





}
