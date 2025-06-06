import { Component, OnInit } from '@angular/core';
import { NewsPage } from "../../../dtos/newsPage";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { NewsPageService } from "../../../services/news-page.service";
import { NgForOf, NgIf } from "@angular/common";
import { forkJoin } from "rxjs";
import {ToastrService} from "ngx-toastr";

@Component({
  selector: 'app-news-page-image-edit',
  imports: [
    NgForOf,
    NgIf,
  ],
  templateUrl: './news-page-image-edit.component.html',
  styleUrl: './news-page-image-edit.component.css'
})
/**
 * Component used to edit the linked Images of a NewsPage when in draft mode.
 */
export class NewsPageImageEditComponent implements OnInit {

  /**
   * The NewsPage being edited.
   */
  pageData: NewsPage;

  /**
   * A list containing all images, old and newly linked of the NewsPage.
   */
  imageList: { url: string, id?: number, file?: File }[] = [];

  /**
   * Ids of the images the user wants to remove from the NewsPage.
   */
  deletedImageIds: number[] = [];

  /**
   * Flag used for error display.
   */
  error = false;

  /**
   * Constructor for the component.
   *
   * @param route ActivatedRoute for route parameters.
   * @param router Router for navigation.
   * @param newsPageService NewsPageService for NewsPage related queries.
   * @param toastr ToastrService for displaying success, info or errors.
   */
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private newsPageService: NewsPageService,
    private toastr: ToastrService
  ) {}

  /**
   * Initializes the component and loads the existing news page and its images.
   */
  ngOnInit(): void {
    this.pageData = new NewsPage();
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.newsPageService.getNewsPageByIdSimple(id).subscribe({
        next: (data) => {
          this.pageData = data;
          this.imageList = [];
          this.pageData.imageIds = [...new Set(this.pageData.imageIds)];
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
        },
        error: (error => this.handleError(error)),
      });
    }
  }

  /**
   * Marks an image for removal from the image list and tracks its ID or file.
   *
   * @param index index of the image to remove
   */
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

  /**
   * Handles file input change event and adds new image files to the news page.
   *
   * @param event input event from file picker
   */
  addNewImageToNewsPage(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    const files = Array.from(input.files);

    for (const file of files) {
      if (!file.type.startsWith('image/')) continue;

      const reader = new FileReader();

      reader.onload = (e) => {
        const url = e.target?.result;
        if (!url || typeof url !== 'string') return;

        this.imageList.push({ url, file });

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

  /**
   * Saves changes by deleting marked images and uploading new ones if any.
   */
  saveChangedImages(): void {
    if (this.deletedImageIds == null) this.deletedImageIds = [];
    if (this.pageData.images == null) this.pageData.images = [];
    const hasImagesToDelete = this.deletedImageIds.length > 0;
    const hasImagesToUpload = this.pageData.images.length > 0;

    if (hasImagesToDelete) {
      const deleteCalls = this.deletedImageIds.map(id =>
        this.newsPageService.removeImage(id)
      );

      forkJoin(deleteCalls).subscribe({
        next: () => {
          if (hasImagesToUpload) {
            this.uploadImages();
          } else {
            this.navigateToNewsPage();
          }
          this.toastr.success("Saved changes successfully")
        },
        error: error => {
          this.handleError(error);
        }
      });
    } else if (hasImagesToUpload) {
      this.uploadImages();
    } else {
      this.toastr.success("Saved changes successfully")
      this.navigateToNewsPage();
    }
  }

  /**
   * Uploads new images to the server and redirects afterward.
   */
  private uploadImages(): void {
    this.newsPageService.changeImages(
      this.pageData.images,
      this.pageData.filetype,
      this.pageData.id
    ).subscribe({
      next: () => {
        this.toastr.success("Saved changes successfully")
        this.navigateToNewsPage()
      },
      error: error => {
        this.handleError(error);
      }
    });
  }

  /**
   * Navigates back to the news page details view.
   */
  private navigateToNewsPage(): void {
    this.router.navigate(['/newspages', this.pageData.id]);
  }

  /**
   * Cancels changes and navigates back without saving.
   */
  cancelChanges(): void {
    this.toastr.info("Canceld changes to images and restored previous state", "Info")
    this.router.navigate(['/newspages', this.pageData.id]);
  }

  /**
   * Universal error handler using Toastr
   */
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

}
