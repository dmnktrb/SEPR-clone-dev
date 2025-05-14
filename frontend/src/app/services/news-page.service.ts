import {Injectable} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {NewsPage} from '../dtos/newsPage';
import {Observable, ObservedValueOf} from 'rxjs';
import {Globals} from '../global/globals';
import {forEach} from "lodash";
import {Events} from "../dtos/events";

@Injectable({
  providedIn: 'root'
})
export class NewsPageService {

  private newsPageBaseUri: string = this.globals.backendUri + '/newsPages';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  public previewData: NewsPage | null = null;

  /**
   * Loads all newspages from the backend
   */
  getNewspage(): Observable<NewsPage[]> {
    return this.httpClient.get<NewsPage[]>(this.newsPageBaseUri);
  }

  getNewspageSimple(): Observable<NewsPage[]> {
    return this.httpClient.get<NewsPage[]>(`${this.newsPageBaseUri}/simple`);
  }

  /**
   * Loads specific newsPage from the backend
   *
   * @param id of newsPage to load
   */
  getNewsPageById(id: number): Observable<NewsPage> {
    console.log('Load NewsPage details for ' + id);
    return this.httpClient.get<NewsPage>(this.newsPageBaseUri + '/' + id);
  }

  getNewsPageByIdSimple(id: number): Observable<NewsPage> {
    console.log('Load NewsPage details for ' + id);
    return this.httpClient.get<NewsPage>(this.newsPageBaseUri + '/' + id + '/simple');
  }

  getImageBlob(id: number): Observable<Blob> {
    return this.httpClient.get(`http://localhost:8080/api/v1/newsPages/image/${id}`, {
      responseType: 'blob',
    });
  }


  /**
   * Persists NewsPage to the backend
   *
   * @param NewsPage to persist
   */
  createNewsPage(NewsPage: NewsPage): Observable<any> {
    console.log('Create NewsPage with title ' + NewsPage.title);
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
    }else {
      formData.append('image', new Blob([], { type: 'application/octet-stream' }), 'empty.png');
      formData.append('filetype', 'image/png');
    }
    const eventIds = NewsPage.eventIds ?? [];
    formData.append('eventIds', JSON.stringify(eventIds));
    console.log(NewsPage)
    console.log(formData)
    return this.httpClient.post(this.newsPageBaseUri, formData);
  }

  saveChanges(NewsPage: NewsPage): Observable<any>{
    console.log('Saving changes to Newspage with title ' + NewsPage.title);
    console.log(NewsPage)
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
    console.log(formData)
    return this.httpClient.put(this.newsPageBaseUri, formData);
  }

  deleteNewsPage(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.newsPageBaseUri}/${id}`);
  }

  publish(id: number): Observable<any> {
    return this.httpClient.put(`${this.newsPageBaseUri}/publish/${id}`, null);
  }

  removeImage(id:number):Observable<void>{
    return this.httpClient.delete<void>(`${this.newsPageBaseUri}/image/${id}`);
  }

  getLinkedEvents(id: number): Observable<Events[]> {
    return this.httpClient.get<Events[]>(`${this.newsPageBaseUri}/events/${id}`);
  }

}
