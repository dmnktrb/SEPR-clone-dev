package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UpdateUserDto;

@Repository
public interface ApplicationUserRepository extends JpaRepository<ApplicationUser, Long> {

    ApplicationUser findUserByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    ApplicationUser updateUserData(UpdateUserDto updateUserDto);
}
