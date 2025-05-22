package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    @Override
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setFrom("ticketline.officialcontact@gmail.com");
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    @Async
    @Override
    public void sendRegistrationEmailAsHtml(String to, String subject, String name) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        message.setFrom(new InternetAddress("ticketline.officialcontact@gmail.com"));
        message.setRecipients(Message.RecipientType.TO, to);
        message.setSubject(subject);
        String htmlContent = String.format("""
        <h1>Welcome to Ticketline %s!</h1>
        <p>Thank you for choosing Ticketline!</p>
        <p>Check out the newest events with the link below:</p>
        <a href="http://localhost:4200/#/events">Go to Events</a>
            """, name);
        message.setContent(htmlContent, "text/html; charset=utf-8");
        mailSender.send(message);
    }

}
