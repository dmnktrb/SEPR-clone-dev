import {Injectable} from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import {NewsPage} from '../dtos/newsPage';
import {Observable} from 'rxjs';
import {Globals} from '../global/globals';

@Injectable({
  providedIn: 'root'
})
export class NewsPageService {

  private newsPageBaseUri: string = this.globals.backendUri + '/newsPages';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Loads all newspages from the backend
   */
  getNewspage(): Observable<NewsPage[]> {
    return this.httpClient.get<NewsPage[]>(this.newsPageBaseUri);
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

  /**
   * Persists NewsPage to the backend
   *
   * @param NewsPage to persist
   */
  createNewsPage(NewsPage: NewsPage): Observable<NewsPage> {
    console.log('Create NewsPage with title ' + NewsPage.title);
    return this.httpClient.post<NewsPage>(this.newsPageBaseUri, NewsPage);
  }

  getUnreadNewsPages(ids: number[]): Observable<NewsPage[]> {
    let params: HttpParams = new HttpParams();
    ids.forEach(id => {
      params.append('id', id);
    })
    console.log(params.toString());
    return this.httpClient.get<NewsPage[]>(this.newsPageBaseUri + '/unread', { params });

  }
}
