export interface SeatDto {
  row: number;
  col: number;
  selected: boolean;
  occupied: boolean;
  type: 'VIP' | 'Sta' | 'Eco' | 'Standing';
}

export interface SeatInfoDto {
  rowNr: number
  colNr: number
  status: 'RESERVED' | 'PAYED' | 'CANCELLED'
}
