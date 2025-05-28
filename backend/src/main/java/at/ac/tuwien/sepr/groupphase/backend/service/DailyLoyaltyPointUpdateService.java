package at.ac.tuwien.sepr.groupphase.backend.service;

import java.time.LocalDateTime;

public interface DailyLoyaltyPointUpdateService {

    void addLoyaltyPointsToUsers();

    LocalDateTime getLastRunTime();
}
