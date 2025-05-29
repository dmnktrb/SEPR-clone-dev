export interface VenueDto {
    id: number;
    name: string;
  }

export interface SearchVenueDto {
    id?: number;
    name?: string;
    street?: string;
    city?: string;
    country?: string;
    zipCode?: string;
}

