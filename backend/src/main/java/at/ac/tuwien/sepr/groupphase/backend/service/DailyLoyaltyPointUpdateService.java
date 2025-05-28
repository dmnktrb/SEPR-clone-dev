package at.ac.tuwien.sepr.groupphase.backend.service;

import java.time.LocalDateTime;

public interface DailyLoyaltyPointUpdateService {
    /**
     * Adds loyalty points to users who baught tickets.
     */
    void addLoyaltyPointsToUsers();

    /**
     * Get the last time the job ran.
     *
     * @return returns the last time the scheduled job ran
     */
    LocalDateTime getLastRunTime();
}
