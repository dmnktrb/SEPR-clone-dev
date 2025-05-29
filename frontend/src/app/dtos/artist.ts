export class Artist {
  id: number;
  firstName?: string;
  lastName?: string;
  artistName: string;
  events?: Event[];
}

export interface SearchArtistDto {
  id?: number;
  firstname: string;
  lastname: string;
  artistname: string;
}

