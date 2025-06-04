package at.ac.tuwien.sepr.groupphase.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;

import java.io.File;

public interface EmailService {

    /**
     * Sends a mail in plain text to the specified mail.
     *
     * @param to the email address of the recipient
     * @param subject the subject of the mail
     * @param body the text of the mail in plain string
     */
    public void sendEmail(String to, String subject, String body);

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
    public void sendRegistrationEmailAsHtml(String to, String subject, String name) throws MessagingException;

}
