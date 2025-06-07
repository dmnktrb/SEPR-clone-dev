/**
 * Class containing all information about a NewsPage
 */
export class NewsPage {
  id: number;
  title: string;
  summary: string;
  text: string;
  filetype?: Map<number, string> = new Map<number, string>();
  images?: File[] = [];
  events?: Event[] = [];
  imageIds?: number[];
  imageUrls?: string[] = [];
  eventIds?: number[];
  publishedAt?: string;
  isDraft: boolean = true;
}
