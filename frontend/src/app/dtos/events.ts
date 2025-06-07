/**
 * Class containing all information about an Event.
 */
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

/**
 * DTO used to get limited information about an event.
 */
export interface EventDto {
  id?: number;
  title: string;
  beginDate: Date;
  endDate: Date;
  venue: string;
  stageName: string;
}

/**
 * DTO used to get minimal information about an event - only the name and Id.
 */
export interface MinimalEventInfoDto {
  id?: number;
  name: string;
}

/**
 * DTO to get basic information about an event.
 */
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

/**
 * DTO used to search an event based on certain properties of the event.
 */
export interface searchEventDto {
  title: string;
  duration: number;
  type: string;
  content: string;
}


