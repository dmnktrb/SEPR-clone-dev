package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "cancellation_receipt")
public class CancellationReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The type of the order (e.g. ticket, merch, cancellation).
     */
    @Column(nullable = false)
    private LocalDateTime invoiceCancellationDate;

    /**
     * The order this receipt belongs to.
     */
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "receipt_id", nullable = false)
    private Receipt receipt;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getInvoiceCancellationDate() {
        return invoiceCancellationDate;
    }

    public void setInvoiceCancellationDate(LocalDateTime invoiceCancellationDate) {
        this.invoiceCancellationDate = invoiceCancellationDate;
    }

    public Receipt getReceipt() {
        return receipt;
    }

    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
    }

}
