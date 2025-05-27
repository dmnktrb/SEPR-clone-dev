package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.QrCodeLink;
import org.springframework.context.annotation.ReflectiveScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
public interface QrCodeRepository extends JpaRepository<QrCodeLink, Long> {

    @Query("SELECT q FROM QrCodeLink q WHERE q.ticket.id = :ticketId")
    QrCodeLink getQrCodeLinkByTicketId(@Param("ticketId") Long ticketId);

    @Query("SELECT q FROM QrCodeLink q WHERE q.uuid = :qrUuid")
    QrCodeLink findByQrCodeUuid(@Param("qrUuid") UUID qrUuid);

    @Modifying
    @Transactional
    @Query("DELETE FROM QrCodeLink q WHERE q.ticket.id = :ticketId")
    void removeByTicketId(@Param("ticketId") Long ticketId);
}
