import { MinimalEventInfoDto } from "./eventDto";

export interface PerformanceDto {
  id?: number;
  title: string;
  date: Date;
  endDate?: Date;
  venue: string;
  floorplanName: string;
  economicalPrice: number;
  standardPrice: number;
  vipPrice: number;
  standingPrice: number;
}
