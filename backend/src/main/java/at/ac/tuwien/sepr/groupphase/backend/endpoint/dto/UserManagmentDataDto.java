package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record UserManagmentDataDto(
    Long id,
    String unsername,
    String email,
    String role,
    String status
) {
}
