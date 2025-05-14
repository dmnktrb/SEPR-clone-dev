package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Represents a temporary reservation for a seat during the booking process.
 */
@Entity
@Table(name = "seat_reservation")
public class SeatReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The seat that is temporarily reserved.
     */
    @ManyToOne
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    /**
     * The performance for which this seat is reserved.
     */
    @ManyToOne
    @JoinColumn(name = "performance_id", nullable = false)
    private Performance performance;

    /**
     * The user who has reserved this seat.
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private ApplicationUser user;

    /**
     * When this reservation was created.
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * When this reservation expires.
     */
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    /**
     * Default constructor.
     */
    public SeatReservation() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public ApplicationUser getUser() {
        return user;
    }

    public void setUser(ApplicationUser user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    @Override
    public String toString() {
        return "SeatReservation{"
            + "id=" + id
            + ", seat=" + (seat != null ? seat.getId() : null)
            + ", performance=" + (performance != null ? performance.getId() : null)
            + ", user=" + (user != null ? user.getId() : null)
            + ", createdAt=" + createdAt
            + ", expiresAt=" + expiresAt
            + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SeatReservation that = (SeatReservation) o;

        if (!id.equals(that.id)) {
            return false;
        }
        if (!seat.equals(that.seat)) {
            return false;
        }
        if (!performance.equals(that.performance)) {
            return false;
        }
        return user.equals(that.user);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + seat.hashCode();
        result = 31 * result + performance.hashCode();
        result = 31 * result + user.hashCode();
        return result;
    }

    public static final class SeatReservationBuilder {
        private Long id;
        private Seat seat;
        private Performance performance;
        private ApplicationUser user;
        private LocalDateTime createdAt;
        private LocalDateTime expiresAt;

        private SeatReservationBuilder() {}

        public static SeatReservationBuilder aSeatReservation() {
            return new SeatReservationBuilder();
        }

        public SeatReservationBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public SeatReservationBuilder withSeat(Seat seat) {
            this.seat = seat;
            return this;
        }

        public SeatReservationBuilder withPerformance(Performance performance) {
            this.performance = performance;
            return this;
        }

        public SeatReservationBuilder withUser(ApplicationUser user) {
            this.user = user;
            return this;
        }

        public SeatReservationBuilder withCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public SeatReservationBuilder withExpiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public SeatReservation build() {
            SeatReservation seatReservation = new SeatReservation();
            seatReservation.setId(id);
            seatReservation.setSeat(seat);
            seatReservation.setPerformance(performance);
            seatReservation.setUser(user);
            seatReservation.setCreatedAt(createdAt);
            seatReservation.setExpiresAt(expiresAt);
            return seatReservation;
        }
    }
}