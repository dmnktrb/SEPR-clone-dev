package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.ResetPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResetPasswordRepository extends JpaRepository<ResetPassword, Long> {

    void deleteByUserId(Long userId);

    @Query("SELECT r FROM ResetPassword r WHERE r.user.email = :email")
    ResetPassword containsResetPasswordForEmail(@Param("email") String email);

    ResetPassword getResetPasswordByUuid(UUID uuid);
}
