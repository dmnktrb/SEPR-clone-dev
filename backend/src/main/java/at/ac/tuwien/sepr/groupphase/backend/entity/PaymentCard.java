package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentCardType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

/**
 * Represents a payment card stored for a specific application user.
 */
@Entity
public class PaymentCard {

    /**
     * A unique ID to identify a specific card.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the cardholder.
     */
    @Column(nullable = false)
    private String cardHolderName;

    /**
     * The number of this card.
     */
    @Column(nullable = false)
    private Long cardNumber;

    /**
     * The CVV number of this card.
     */
    @Column(nullable = false)
    private Long cvvNumber;

    /**
     * The expiry date of this card.
     */
    @Column(nullable = false)
    private LocalDate expiryDate;

    /**
     * The application user that has this card saved.
     */
    @ManyToOne(optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "application_user_id")
    private ApplicationUser applicationUser;

    /**
     * The payment card type (e.g Mastercard or Visa).
     */
    @Column(nullable = false)
    private PaymentCardType paymentCardType;

    /**
     * Returns the ID of this card.
     *
     * @return the ID of the card
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the ID of this card.
     *
     * @param id the ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the cardholder's name.
     *
     * @return the cardholder's name
     */
    public String getCardHolderName() {
        return cardHolderName;
    }

    /**
     * Sets the cardholder's name.
     *
     * @param cardHolderName the name to set
     */
    public void setCardHolderName(String cardHolderName) {

        this.cardHolderName = cardHolderName;
    }

    /**
     * Returns the card number.
     *
     * @return the card number
     */
    public Long getCardNumber() {
        return cardNumber;
    }

    /**
     * Sets the card number.
     *
     * @param cardNumber the number to set
     */
    public void setCardNumber(Long cardNumber) {
        this.cardNumber = cardNumber;
    }

    /**
     * Returns the CVV number.
     *
     * @return the CVV number
     */
    public Long getCvvNumber() {
        return cvvNumber;
    }

    /**
     * Sets the CVV number.
     *
     * @param cvvNumber the CVV number to set
     */
    public void setCvvNumber(Long cvvNumber) {
        this.cvvNumber = cvvNumber;
    }

    /**
     * Returns the expiry date.
     *
     * @return the expiry date
     */
    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the expiry date.
     *
     * @param expiryDate the expiry date to set
     */
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Returns the application user associated with this card.
     *
     * @return the application user
     */
    public ApplicationUser getApplicationUser() {
        return applicationUser;
    }

    /**
     * Returns this payment card type.
     *
     * @return this payment card type
     */
    public PaymentCardType getPaymentCardType() {
        return paymentCardType;
    }

    /**
     * Sets this payment card type.
     *
     * @param paymentCardType the payment card type to be set
     */
    public void setPaymentCardType(PaymentCardType paymentCardType) {
        this.paymentCardType = paymentCardType;
    }

    /**
     * Sets the application user associated with this card.
     *
     * @param applicationUser the user to associate
     */
    public void setApplicationUser(ApplicationUser applicationUser) {
        this.applicationUser = applicationUser;
    }

    @Override
    public String toString() {
        return "PaymentCard{"
            + "id=" + id
            + ", cardHolderName='" + cardHolderName + '\''
            + ", cardNumber=" + cardNumber
            + ", cvvNumber=" + cvvNumber
            + ", expiryDate=" + expiryDate
            + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentCard)) {
            return false;
        }

        PaymentCard that = (PaymentCard) o;

        if (id != null ? !id.equals(that.id) : that.id != null) {
            return false;
        }
        if (cardHolderName != null ? !cardHolderName.equals(that.cardHolderName) : that.cardHolderName != null) {
            return false;
        }
        if (cardNumber != null ? !cardNumber.equals(that.cardNumber) : that.cardNumber != null) {
            return false;
        }
        if (cvvNumber != null ? !cvvNumber.equals(that.cvvNumber) : that.cvvNumber != null) {
            return false;
        }
        return expiryDate != null ? expiryDate.equals(that.expiryDate) : that.expiryDate == null;
    }

    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (cardHolderName != null ? cardHolderName.hashCode() : 0);
        result = 31 * result + (cardNumber != null ? cardNumber.hashCode() : 0);
        result = 31 * result + (cvvNumber != null ? cvvNumber.hashCode() : 0);
        result = 31 * result + (expiryDate != null ? expiryDate.hashCode() : 0);
        return result;
    }


    public static class PaymentCardBuilder {
        private Long id;
        private String cardHolderName;
        private Long cardNumber;
        private Long cvvNumber;
        private LocalDate expiryDate;
        private ApplicationUser applicationUser;
        private PaymentCardType paymentCardType;

        private PaymentCardBuilder() {
        }

        public static PaymentCardBuilder aPaymentCard() {
            return new PaymentCardBuilder();
        }

        public PaymentCardBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public PaymentCardBuilder withCardHolderName(String cardHolderName) {
            this.cardHolderName = cardHolderName;
            return this;
        }

        public PaymentCardBuilder withCardNumber(Long cardNumber) {
            this.cardNumber = cardNumber;
            this.paymentCardType = calculatePaymentCardType(cardNumber);
            return this;
        }

        public PaymentCardBuilder withCvvNumber(Long cvvNumber) {
            this.cvvNumber = cvvNumber;
            return this;
        }

        public PaymentCardBuilder withExpiryDate(LocalDate expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }

        public PaymentCardBuilder withApplicationUser(ApplicationUser applicationUser) {
            this.applicationUser = applicationUser;
            return this;
        }

        private PaymentCardType calculatePaymentCardType(Long cardNumber) {
            String cardNumberAsString = cardNumber.toString();

            if (cardNumberAsString.startsWith("4")) {
                return PaymentCardType.VISA;
            }

            int firstTwo = Integer.parseInt(cardNumberAsString.substring(0, 2));
            int firstFour = Integer.parseInt(cardNumberAsString.substring(0, 4));

            if ((firstTwo >= 51 && firstTwo <= 55) || (firstFour >= 2221 && firstFour <= 2720)) {
                return PaymentCardType.MASTERCARD;
            }

            return PaymentCardType.UNKNOWN;
        }

        public PaymentCard build() {
            PaymentCard paymentCard = new PaymentCard();
            paymentCard.setId(id);
            paymentCard.setCardHolderName(cardHolderName);
            paymentCard.setCardNumber(cardNumber);
            paymentCard.setCvvNumber(cvvNumber);
            paymentCard.setExpiryDate(expiryDate);
            paymentCard.setApplicationUser(applicationUser);
            paymentCard.setPaymentCardType(calculatePaymentCardType(cardNumber));
            paymentCard.setPaymentCardType(paymentCardType);
            return paymentCard;
        }
    }
}
