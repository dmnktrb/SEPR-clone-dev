/**
 * DTO containing minimal information about a venue.
 */
export interface VenueDto {
    id: number;
    name: string;
  }

/**
 * DTO used to search for a venue based on parameters.
 */
export interface SearchVenueDto {
    id?: number;
    name?: string;
    street?: string;
    city?: string;
    country?: string;
    zipCode?: string;
}

