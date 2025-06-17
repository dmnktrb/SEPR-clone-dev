package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.ResetPassword;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import jakarta.mail.MessagingException;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EmailService {

    /**
     * Sends a mail in plain text to the specified mail.
     *
     * @param to the email address of the recipient
     * @param subject the subject of the mail
     * @param body the text of the mail in plain string
     */
    void sendEmail(String to, String subject, String body);

    /**
     * Sends an html formatted email to the user when he was blocked on the login.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     * @throws MessagingException when something goes wrong with sending
     */
    public void sendEmailWhenUsergetsBlocked(String to, String subject, String name) throws MessagingException;

    /**
     * Sends an html formatted email to the user when he was blocked by an admin.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     * @throws MessagingException when something goes wrong with sending
     */
    public void sendEmailWhenUsergetsBlockedByAdmin(String to, String subject, String name) throws MessagingException;

    /**
     * Sends an html formatted email to the user when he was unblocked by an admin.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     * @throws MessagingException when something goes wrong with sending
     */
    public void sendEmailWhenUsergetsUnBlockedByAdmin(String to, String subject, String name) throws MessagingException;

    /**
     * Sends an html formatted email to the user after successful registration´.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     */
    void sendRegistrationEmailAsHtml(String to, String subject, String name) throws MessagingException;

    /**
     * Send a html formatted email to the user after reserving tickets.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     * @param tickets the tickets purchased
     */
    void sendReservationMailAsHtml(String to, String subject, String name, List<Ticket> tickets) throws MessagingException;

    /**
     * Send a html formatted email to the user after purchasing tickets with the Qr-Codes for the tickets attached.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     * @param tickets the tickets purchased
     */
    void sendPurchaseEmailWithAttachedQrCodes(String to, String subject, String name, List<Ticket> tickets, MultipartFile [] qr) throws MessagingException;

    /**
     * Sends a confirmation email after merchandise purchase.
     *
     * @param to The recipient email address
     * @param subject The email subject
     * @param name The customer's name
     * @param merch all articles bought
     * @throws MessagingException if email sending fails
     */
    void sendPurchaseEmailForMerchandiseAsHtml(String to, String subject, String name, List<MerchProduct> merch) throws MessagingException;

    /**
     * Sends a mail with a link to reset the password.
     *
     * @param resetPassword information needed to reset the password.
     * @param location the location where the user clicked on the button in the frontend.
     * @throws MessagingException if email sending fails.
     */
    void sendForgotEmailAsHtml(ResetPassword resetPassword, String location) throws MessagingException;

}
