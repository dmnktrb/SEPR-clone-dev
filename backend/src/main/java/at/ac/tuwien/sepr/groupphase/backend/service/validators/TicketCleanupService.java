package at.ac.tuwien.sepr.groupphase.backend.service.validators;

public interface TicketCleanupService {
    /**
     * Calncels all reserved tickets that are not bought 30 minutes before the Performance starts.
     */
    void cancelReservedTicketsBeforePerformance();
}