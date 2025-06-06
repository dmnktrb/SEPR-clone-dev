import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { NewsPage } from '../dtos/newsPage';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { Events } from "../dtos/events";

@Injectable({
  providedIn: 'root'
})
export class NewsPageService {

  private newsPageBaseUri: string = this.globals.backendUri + '/newsPages';

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  public previewData: NewsPage | null = null;

  /**
   * Loads all news pages from the backend.
   */
  getNewspage(): Observable<NewsPage[]> {
    return this.httpClient.get<NewsPage[]>(this.newsPageBaseUri);
  }

  /**
   * Loads simplified list of news pages from the backend no images are included directly.
   */
  getNewspageSimple(): Observable<NewsPage[]> {
    return this.httpClient.get<NewsPage[]>(`${this.newsPageBaseUri}/simple`);
  }


  /**
   * Loads simplified list of news pages from the backend no images are included directly.
   */
  getNewspageSimpleNonDraft(): Observable<NewsPage[]> {
    return this.httpClient.get<NewsPage[]>(`${this.newsPageBaseUri}/notDraft`);
  }

  /**
   * Retrieves full details of a specific news page by ID.
   * @param id the ID of the news page
   */
  getNewsPageById(id: number): Observable<NewsPage> {
    console.log('Load NewsPage details for ' + id);
    return this.httpClient.get<NewsPage>(this.newsPageBaseUri + '/' + id);
  }

  /**
   * Retrieves simplified details of a specific news page by ID no images are included directly.
   * @param id the ID of the news page
   */
  getNewsPageByIdSimple(id: number): Observable<NewsPage> {
    return this.httpClient.get<NewsPage>(this.newsPageBaseUri + '/' + id + '/simple');
  }

  /**
   * Loads an image as a Blob by its image ID.
   * @param id image ID
   */
  getImageBlob(id: number): Observable<Blob> {
    return this.httpClient.get(`http://localhost:8080/api/v1/newsPages/image/${id}`, {
      responseType: 'blob',
    });
  }

  /**
   * Creates a new news page with optional images and event links.
   * @param NewsPage the data to create
   */
  createNewsPage(NewsPage: NewsPage): Observable<any> {
    const formData = new FormData();
    formData.append('id', '0');
    formData.append('title', NewsPage.title);
    formData.append('summary', NewsPage.summary);
    formData.append('text', NewsPage.text);
    formData.append('isDraft', String(NewsPage.isDraft ?? true));

    if (NewsPage.images && NewsPage.images.length > 0) {
      NewsPage.images.forEach((file, index) => {
        formData.append('image', file);
        formData.append('filetype', NewsPage.filetype.get(index) ?? 'image/png');
      });
    } else {
      formData.append('image', null);
      formData.append('filetype', null);
    }

    const eventIds = NewsPage.eventIds ?? [];
    formData.append('eventIds', JSON.stringify(eventIds));

    return this.httpClient.post(this.newsPageBaseUri, formData);
  }

  /**
   * Saves changes to an existing news page, including updated images or event links.
   * @param NewsPage the updated news page
   */
  saveChanges(NewsPage: NewsPage): Observable<any> {
    const formData = new FormData();
    formData.append('id', String(NewsPage.id));
    formData.append('title', NewsPage.title);
    formData.append('summary', NewsPage.summary);
    formData.append('text', NewsPage.text);
    formData.append('isDraft', String(NewsPage.isDraft ?? true));

    const imageIds = NewsPage.imageIds ?? [];
    if (imageIds.length > 0) {
      imageIds.forEach(id => {
        formData.append('alreadyExistingImages', String(id));
      });
    } else {
      formData.append('alreadyExistingImages', '');
    }

    if (NewsPage.images && NewsPage.images.length > 0) {
      NewsPage.images.forEach((file, index) => {
        formData.append('NewImages', file);
        formData.append('filetype', NewsPage.filetype.get(index) ?? 'image/png');
      });
    }

    const eventIds = NewsPage.eventIds ?? [];
    formData.append('eventIds', JSON.stringify(eventIds.length > 0 ? eventIds : []));

    return this.httpClient.put(this.newsPageBaseUri, formData);
  }

  /**
   * Changes the images of a news page by uploading new files.
   * @param newsImages the new image files
   * @param filetypes filetype map corresponding to images
   * @param newsPageId ID of the news page
   */
  changeImages(newsImages: File[], filetypes: Map<number, string>, newsPageId: number): Observable<any> {
    const formData = new FormData();
    formData.append('id', String(newsPageId));
    if (newsImages && newsImages.length > 0) {
      newsImages.forEach((file, index) => {
        formData.append('NewImages', file);
        formData.append('filetypes', filetypes.get(index) ?? 'image/png');
      });
    }
    return this.httpClient.put(`${this.newsPageBaseUri}/changeImages`, formData);
  }

  /**
   * Deletes a news page by its ID.
   * @param id the ID of the news page
   */
  deleteNewsPage(id: number): Observable<string> {
    return this.httpClient.delete(
      `${this.newsPageBaseUri}/${id}`,
      { responseType: 'text' }
    );
  }

  /**
   * Publishes a draft news page by its ID.
   * @param id the ID of the news page
   */
  publish(id: number): Observable<any> {
    return this.httpClient.put(`${this.newsPageBaseUri}/publish/${id}`, null);
  }

  /**
   * Deletes an image by its ID.
   * @param id the image ID
   */
  removeImage(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.newsPageBaseUri}/image/${id}`);
  }

  /**
   * Retrieves unread news pages by excluding read IDs.
   * @param ids list of read news page IDs
   */
  getUnreadNewsPages(ids: number[]): Observable<NewsPage[]> {
    return this.httpClient.post<NewsPage[]>(`${this.newsPageBaseUri}/unread`, ids);
  }

  /**
   * Retrieves events linked to a specific news page.
   * @param id the ID of the news page
   */
  getLinkedEvents(id: number): Observable<Events[]> {
    return this.httpClient.get<Events[]>(`${this.newsPageBaseUri}/events/${id}`);
  }

  /** Gets the id of a Newspaper */
  getId(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.newsPageBaseUri}/${id}/id`);
  }

  /** Gets the headline */
  getHeadline(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.newsPageBaseUri}/${id}/headline`);
  }

  /** Sets the headline */
  setHeadline(id: number, headline: string): Observable<void> {
    return this.httpClient.put<void>(`${this.newsPageBaseUri}/${id}/headline`, headline);
  }

  /** Gets the text */
  getText(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.newsPageBaseUri}/${id}/text`);
  }

  /** Sets the text */
  setText(id: number, text: string): Observable<void> {
    return this.httpClient.put<void>(`${this.newsPageBaseUri}/${id}/text`, text);
  }

  /** Gets the posting date */
  getPostingDate(id: number): Observable<Date> {
    return this.httpClient.get<Date>(`${this.newsPageBaseUri}/${id}/postingDate`);
  }

  /** Sets the posting date */
  setPostingDate(id: number, date: Date): Observable<void> {
    return this.httpClient.put<void>(`${this.newsPageBaseUri}/${id}/postingDate`, date);
  }

  /** Sets the list of linked events */
  setLinkedEvents(id: number, events: Event[]): Observable<void> {
    return this.httpClient.put<void>(`${this.newsPageBaseUri}/${id}/linkedEvents`, events);
  }

  /** Gets the image blob */
  getImage(id: number): Observable<Blob> {
    return this.httpClient.get(`${this.newsPageBaseUri}/${id}/image`, { responseType: 'blob' });
  }

  /** Sets the image blob */
  setImage(id: number, image: Blob): Observable<void> {
    return this.httpClient.put<void>(
      `${this.newsPageBaseUri}/${id}/image`,
      image,
      { headers: { 'Content-Type': 'application/octet-stream' } }
    );
  }
}
