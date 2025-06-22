package at.ac.tuwien.sepr.groupphase.backend.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "qrcode")
public class QrCodeLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "ticket_id", referencedColumnName = "id", unique = true)
    private Ticket ticket;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false, unique = true)
    private UUID uuid;

    // Getters
    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public String getUrl() {
        return url;
    }

    public UUID getUuid() {
        return uuid;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof QrCodeLink)) {
            return false;
        }
        QrCodeLink that = (QrCodeLink) o;
        return Objects.equals(id, that.id)
            && Objects.equals(ticket, that.ticket)
            && Objects.equals(url, that.url)
            && Objects.equals(uuid, that.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, ticket.hashCode(), url, uuid);
    }

    // Builder
    public static final class QrCodeLinkBuilder {
        private Long id;
        private Ticket ticket;
        private String url;
        private UUID uuid;

        private QrCodeLinkBuilder() {}

        public static QrCodeLinkBuilder aQrCodeLink() {
            return new QrCodeLinkBuilder();
        }

        public QrCodeLinkBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public QrCodeLinkBuilder withTicket(Ticket ticket) {
            this.ticket = ticket;
            return this;
        }

        public QrCodeLinkBuilder withUrl(String url) {
            this.url = url;
            return this;
        }

        public QrCodeLinkBuilder withUuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public QrCodeLink build() {
            QrCodeLink qrCodeLink = new QrCodeLink();
            qrCodeLink.setId(this.id);
            qrCodeLink.setTicket(this.ticket);
            qrCodeLink.setUrl(this.url);
            qrCodeLink.setUuid(this.uuid);
            return qrCodeLink;
        }
    }
}
