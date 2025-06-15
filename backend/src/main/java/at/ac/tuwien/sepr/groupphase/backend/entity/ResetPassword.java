package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Column;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.UUID;

/**
 * Represents a password reset token for a user, including its expiry.
 */
@Entity
@Table(name = "resetPassword")
public class ResetPassword {

    /**
     * Primary key of the reset token entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The date and time until which this reset token is valid.
     */
    @DateTimeFormat
    @Column(name = "valid_until", nullable = false)
    private Date validUntil;

    /**
     * Unique identifier for the reset token.
     */
    @Column(name = "token", nullable = false, unique = true)
    private UUID uuid;

    /**
     * The user associated with this reset token.
     */
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private ApplicationUser user;


    public ResetPassword() {}

    private ResetPassword(Builder builder) {
        this.id = builder.id;
        this.validUntil = builder.validUntil;
        this.uuid = builder.uuid;
        this.user = builder.user;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(Date validUntil) {
        this.validUntil = validUntil;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public ApplicationUser getUser() {
        return user;
    }

    public void setUser(ApplicationUser user) {
        this.user = user;
    }

    /**
     * Creates a new builder for {@link ResetPassword}.
     *
     * @return builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder pattern for constructing {@link ResetPassword} instances.
     */
    public static class Builder {
        private Long id;
        private Date validUntil;
        private UUID uuid;
        private ApplicationUser user;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder validUntil(Date validUntil) {
            this.validUntil = validUntil;
            return this;
        }

        public Builder uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public Builder user(ApplicationUser user) {
            this.user = user;
            return this;
        }

        public ResetPassword build() {
            return new ResetPassword(this);
        }
    }
}
