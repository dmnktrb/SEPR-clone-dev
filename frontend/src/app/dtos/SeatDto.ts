/**
 * DTO containing all information about a Seat.
 */
export interface SeatDto {
  row: number;
  col: number;
  selected: boolean;
  occupied: boolean;
  type: 'VIP' | 'STANDARD' | 'Eco' | 'STANDING';
}

/**
 * Containing Minimal information about a seat.
 */
export interface SeatInfoDto {
  rowNr: number
  colNr: number
  status: 'RESERVED' | 'PAYED' | 'CANCELLED'
}

/**
 * DTO used to query for empty seats during seat selection.
 */
export interface PerformanceSeatingSelectionInfoDto {
  title: string;
  date: Date;
  endDate: Date;
  venue: string;
  floorplanName: string;
  economicalPrice: number;
  standardPrice: number;
  vipPrice: number;
  standingPrice: number;
  numberOfCols: number;
  numberOfRows: number;
  endVipRow: number;
  endStandardRow: number;
  endEconomicalRow: number;
}




