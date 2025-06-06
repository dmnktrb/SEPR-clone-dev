/**
 * Class contatining all information about an artist.
 */
export class Artist {
  id: number;
  firstName?: string;
  lastName?: string;
  artistName: string;
  events?: Event[];
}

/**
 * DTO used to search for an artitst based on his/her name.
 */
export interface SearchArtistDto {
  id?: number;
  firstname: string;
  lastname: string;
  artistname: string;
}
