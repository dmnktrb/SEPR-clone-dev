package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Repository
public interface ApplicationUserRepository extends JpaRepository<ApplicationUser, Long> {

    ApplicationUser findUserByEmail(String email);

    Optional<ApplicationUser> findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByAdminTrueAndBannedFalseAndIdNot(Long id);

    ApplicationUser getApplicationUserByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE ApplicationUser u SET u.password = :password WHERE u.id = :id")
    void changePasswordToNewPassword(@Param("password") String password, @Param("id") Long id);

    @Query("SELECT u FROM ApplicationUser u WHERE u.email != :email")
    List<ApplicationUser> getAllUsersWithoutCurrentBasedOnCurrentEmail(@Param("email") String email);

    @Query("SELECT u FROM ApplicationUser u WHERE "
        + "u.email != :ownEmail AND "
        + "(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) "
        + "AND (:admin IS NULL OR u.admin = :admin) "
        + "AND (:banned IS NULL OR u.banned = :banned)")
    List<ApplicationUser> findUsersByFilter(
        @Param("email") String email,
        @Param("admin") Boolean admin,
        @Param("banned") Boolean banned,
        @Param("ownEmail") String ownEmail
    );




}
