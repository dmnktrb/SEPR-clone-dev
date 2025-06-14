package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationUserRepository extends JpaRepository<ApplicationUser, Long> {

    ApplicationUser findUserByEmail(String email);

    Optional<ApplicationUser> findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByAdminTrueAndBannedFalseAndIdNot(Long id);

}
