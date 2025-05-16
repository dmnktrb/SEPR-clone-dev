import {MinimalEventInfoDto} from "./eventDto";

export interface PerformanceDto {
  performanceId?: number;
  title: string;
  date: Date;
  venue: string;
  stageName: string;
}

export interface SimplePerformanceDto {
  id: number;
  date: Date;
  event: MinimalEventInfoDto;
  venue: string;
}

export function mapSimpleToPerformance(simple: SimplePerformanceDto): PerformanceDto {
  return {
    performanceId: simple.id,
    title: simple.event.name,
    date: simple.date,
    venue: simple.venue,
    stageName: simple.event.stageName
  };
}

