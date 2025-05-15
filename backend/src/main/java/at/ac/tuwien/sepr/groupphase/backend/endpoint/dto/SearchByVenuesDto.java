package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


/**
 * DTO used to search for venues.
 */
public record SearchByVenuesDto(
    String name,
    String street,
    String city,
    String country,
    String zipCode
) {
    public boolean isEmpty() {
        if (name == null) {
            if (street == null) {
                if (city == null) {
                    if (country == null) {
                        if (zipCode == null) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}