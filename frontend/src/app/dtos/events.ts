export class Events {
  id: number;
  name: string;
  title?: string;
  description: string;
  date: string;
  category: string;
  floorplan?: string;
  performances?: string[];
}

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

export interface searchEventDto {
  title: string;
  duration: number;
  type: string;
  content: string;
}


