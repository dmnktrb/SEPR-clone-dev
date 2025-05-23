package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.QrCodeLink;
import org.springframework.context.annotation.ReflectiveScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface QrCodeRepository extends JpaRepository<QrCodeLink, Long> {

    @Query("SELECT q FROM QrCodeLink q WHERE q.ticket.id = :ticketId")
    QrCodeLink getQrCodeLinkByTicketId(@Param("ticketId") Long ticketId);
}
