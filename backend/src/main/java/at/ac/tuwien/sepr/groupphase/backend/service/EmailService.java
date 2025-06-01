package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import jakarta.mail.MessagingException;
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
     * Sends an html formatted email to the user after successful registration´.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     */
    void sendRegistrationEmailAsHtml(String to, String subject, String name) throws MessagingException;

    /**
     * Send a html formatted email to the user after purchasing tickets.
     *
     * @param to the email address of the recipient
     * @param name the name of the recipient
     * @param subject the subject of the mail
     * @param tickets the tickets purchased
     */
    void sendPurchaseEmailForTicketsAsHtml(String to, String subject, String name, List<Ticket> tickets) throws MessagingException;

    /**
     * Sends a confirmation email after merchandise purchase.
     *
     * @param to The recipient email address
     * @param subject The email subject
     * @param name The customer's name
     * @param order The order containing merchandise products
     * @throws MessagingException if email sending fails
     */
    void sendPurchaseEmailForMerchandiseAsHtml(String to, String subject, String name, Order order) throws MessagingException;

}
