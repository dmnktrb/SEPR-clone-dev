import { Artist } from "./artist";

export interface EventDto {
  id?: number;
  title: string;
  beginDate: Date;
  endDate: Date;
  venue: string;
  stageName: string;
}

export interface MinimalEventInfoDto {
  id?: number;
  name: string;
}

export interface EventInfoDto {
  id?: number;
  title: string;
  beginDate: Date;
  endDate: Date;
  categoryName: string;
  description: string;
  image: string;
  mediaType: string;
}
