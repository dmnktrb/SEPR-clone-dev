package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a receipt for a placed order.
 */
@Entity
@Table(name = "receipt")
public class Receipt {

    /**
     * The unique receipt number.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user who placed the order.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", nullable = false)
    private ApplicationUser user;

    /**
     * The order this receipt belongs to.
     */
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * The type of the order (e.g. ticket, merch, cancellation).
     */
    @Column(nullable = false)
    private OrderType orderType;


    /**
     * The type of the order (e.g. ticket, merch, cancellation).
     */
    @Column(nullable = false)
    private LocalDateTime invoiceDate;

    /**
     * Gets the unique receipt/order number.
     *
     * @return the order number
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets the user who placed the order.
     *
     * @return the user
     */
    public ApplicationUser getUser() {
        return user;
    }


    /**
     * Gets the order this receipt refers to.
     *
     * @return the order
     */
    public Order getOrder() {
        return order;
    }

    /**
     * Gets the order this receipt refers to.
     *
     * @return the order
     */
    public LocalDateTime receiptDate() {
        return this.invoiceDate;
    }

    /**
     * Gets the order this receipt refers to.
     *
     */
    public void setReceiptDate(LocalDateTime invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    /**
     * Gets the type of the order.
     *
     * @return the order type
     */
    public OrderType getOrderType() {
        return orderType;
    }

    /**
     * Sets the unique receipt ID.
     *
     * @param receiptId the new receipt ID
     */
    public void setId(Long receiptId) {
        this.id = receiptId;
    }

    /**
     * Sets the user who placed the order.
     *
     * @param user the new user
     */
    public void setUser(ApplicationUser user) {
        this.user = user;
    }


    /**
     * Sets the order this receipt refers to.
     *
     * @param order the order
     */
    public void setOrder(Order order) {
        this.order = order;
    }

    /**
     * Sets the type of the order.
     *
     * @param orderType the order type
     */
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    @Override
    public String toString() {
        return "Receipt{"
            + "receiptId=" + id
            + ", user=" + user
            + ", order=" + order
            + ", orderType=" + orderType
            + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Receipt)) {
            return false;
        }
        Receipt receipt = (Receipt) o;
        return
             id.equals(receipt.id)
            && user.equals(receipt.user)
            && order.equals(receipt.order)
            && orderType == receipt.orderType;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + user.hashCode();
        result = 31 * result + order.hashCode();
        result = 31 * result + orderType.hashCode();
        return result;
    }

    public static final class ReceiptBuilder {
        private Long receiptId;
        private ApplicationUser user;
        private Order order;
        private OrderType orderType;
        private LocalDateTime invoiceDate;

        private ReceiptBuilder() {
        }

        public static ReceiptBuilder aReceipt() {
            return new ReceiptBuilder();
        }

        public ReceiptBuilder withReceiptId(Long receiptId) {
            this.receiptId = receiptId;
            return this;
        }


        public ReceiptBuilder withInvoiceDate(LocalDateTime invoiceDate) {
            this.invoiceDate = invoiceDate;
            return this;
        }

        public ReceiptBuilder withUser(ApplicationUser user) {
            this.user = user;
            return this;
        }


        public ReceiptBuilder withOrder(Order order) {
            this.order = order;
            return this;
        }

        public ReceiptBuilder withOrderType(OrderType orderType) {
            this.orderType = orderType;
            return this;
        }

        public Receipt build() {
            Receipt receipt = new Receipt();
            receipt.setId(receiptId);
            receipt.setUser(user);
            receipt.setOrder(order);
            receipt.setReceiptDate(invoiceDate);
            receipt.setOrderType(orderType);
            return receipt;
        }
    }
}
