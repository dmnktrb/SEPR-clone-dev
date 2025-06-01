package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import ch.qos.logback.classic.Logger;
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
import java.time.format.DateTimeFormatter;
import java.util.List;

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
    public void sendEmailWhenUsergetsBlocked(String to, String subject, String name) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");

        String htmlContent = String.format("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Account Blocked</title>
            </head>
            <body style="font-family: Arial, sans-serif; background-color: #f8fafc; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background-color: #ffffff; border-radius: 10px;
                            box-shadow: 0 4px 20px rgba(0,0,0,0.1); padding: 30px;">
                    <h2 style="color: #e53e3e;">⚠️ Account Blocked</h2>
                    <p>Dear %s,</p>
                    <p>We noticed multiple unsuccessful login attempts to your account, which triggered our security protocol.</p>
                    <p><strong>As a result, your account has been temporarily blocked.</strong></p>

                    <p>If this was not you, we strongly recommend contacting our support team as soon as possible to restore your access and secure your account.</p>

                    <div style="margin: 30px 0; text-align: center;">
                        <a href="mailto:support@ticketline.com"
                           style="background-color: #667eea; color: white; padding: 12px 25px; border-radius: 5px;
                                  text-decoration: none; font-weight: bold;">📧 Contact Support</a>
                    </div>

                    <p style="font-size: 14px; color: #718096;">
                        If you blocked the account by mistake please contact support to unblock it manually.
                    </p>

                    <hr style="margin-top: 40px;">
                    <p style="font-size: 12px; color: #a0aec0; text-align: center;">
                        © 2025 Ticketline. All rights reserved.
                    </p>
                </div>
            </body>
            </html>
            """, name);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setFrom("ticketline.officialcontact@gmail.com");
        helper.setText(htmlContent, true);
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
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Welcome to Ticketline</title>
    </head>
    <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8fafc; line-height: 1.6;">
        <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; box-shadow: 0 10px 25px rgba(0,0,0,0.1);">

            <!-- Header Section -->
            <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 40px 30px; text-align: center;">
                <div style="background-color: rgba(255,255,255,0.1); border-radius: 50%%; width: 80px; height: 80px; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center;">
                    <span style="font-size: 40px; font-weight: bold;">🎫</span>
                </div>
                <h1 style="margin: 0; font-size: 28px; font-weight: 700; text-shadow: 0 2px 4px rgba(0,0,0,0.2);">
                    Welcome to Ticketline, %s!
                </h1>
                <p style="margin: 10px 0 0; font-size: 16px; opacity: 0.9;">
                    Your gateway to amazing events starts here
                </p>
            </div>

            <!-- Main Content -->
            <div style="padding: 40px 30px;">
                <div style="text-align: center; margin-bottom: 30px;">
                    <h2 style="color: #2d3748; font-size: 22px; margin-bottom: 15px; font-weight: 600;">
                        🎉 Thank You for Joining Us!
                    </h2>
                    <p style="color: #4a5568; font-size: 16px; margin-bottom: 20px; line-height: 1.7;">
                        We're thrilled to have you as part of the Ticketline community. Get ready to discover incredible events,
                        connect with your passions, and create unforgettable memories.
                    </p>
                </div>

                <!-- Features Section -->
                <div style="background-color: #f7fafc; border-radius: 12px; padding: 25px; margin-bottom: 30px;">
                    <h3 style="color: #2d3748; font-size: 18px; margin-bottom: 20px; text-align: center; font-weight: 600;">
                        What You Can Do:
                    </h3>
                    <div style="display: flex; flex-wrap: wrap; gap: 15px; justify-content: center;">
                        <div style="flex: 1; min-width: 120px; text-align: center; padding: 15px;">
                            <div style="font-size: 24px; margin-bottom: 8px;">🎭</div>
                            <div style="color: #4a5568; font-size: 14px; font-weight: 500;">Discover Events</div>
                        </div>
                        <div style="flex: 1; min-width: 120px; text-align: center; padding: 15px;">
                            <div style="font-size: 24px; margin-bottom: 8px;">🎟️</div>
                            <div style="color: #4a5568; font-size: 14px; font-weight: 500;">Book Tickets</div>
                        </div>
                        <div style="flex: 1; min-width: 120px; text-align: center; padding: 15px;">
                            <div style="font-size: 24px; margin-bottom: 8px;">⭐</div>
                            <div style="color: #4a5568; font-size: 14px; font-weight: 500;">Save Favorites</div>
                        </div>
                    </div>
                </div>

                <!-- Call to Action -->
                <div style="text-align: center; margin-bottom: 30px;">
                    <p style="color: #4a5568; font-size: 16px; margin-bottom: 25px;">
                        Ready to explore what's happening? Check out our latest events:
                    </p>
                    <a href="http://localhost:4200/#/events"
                       style="display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                              color: black; text-decoration: none; padding: 15px 30px; border-radius: 50px;
                              font-weight: 600; font-size: 16px; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
                              transition: all 0.3s ease;">
                        🚀 Explore Events Now
                    </a>
                </div>

                <!-- Tips Section -->
                <div style="border-left: 4px solid #667eea; background-color: #edf2f7; padding: 20px; border-radius: 0 8px 8px 0; margin-bottom: 20px;">
                    <h4 style="color: #2d3748; margin: 0 0 10px; font-size: 16px; font-weight: 600;">
                        💡 Pro Tip:
                    </h4>
                    <p style="color: #4a5568; margin: 0; font-size: 14px; line-height: 1.6;">
                        Enable notifications to never miss out on early bird discounts and exclusive presales for your favorite artists and venues.
                    </p>
                </div>
            </div>

            <!-- Footer -->
            <div style="background-color: #2d3748; color: #a0aec0; padding: 30px; text-align: center;">
                <p style="margin: 0 0 10px; font-size: 14px;">
                    Thanks for choosing Ticketline
                </p>
                <p style="margin: 0; font-size: 12px; opacity: 0.8;">
                    If you have any questions, feel free to contact our support team.
                </p>
                <div style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #4a5568;">
                    <p style="margin: 0; font-size: 11px; color: #718096;">
                        © 2025 Ticketline. All rights reserved.
                    </p>
                </div>
            </div>
        </div>
    </body>
    </html>
            """, name);
        message.setContent(htmlContent, "text/html; charset=utf-8");
        mailSender.send(message);
    }

    @Override
    public void sendPurchaseEmailForTicketsAsHtml(String to, String subject, String name, List<Ticket> tickets) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        message.setFrom(new InternetAddress("ticketline.officialcontact@gmail.com"));
        message.setRecipients(Message.RecipientType.TO, to);
        message.setSubject(subject);

        long totalPrice = tickets.stream().mapToLong(Ticket::getPrice).sum();

        StringBuilder ticketDetailsHtml = new StringBuilder();
        for (Ticket ticket : tickets) {
            String performanceTitle = ticket.getPerformance() != null ? ticket.getPerformance().getEvent().getName() : "Unknown Performance";
            String performanceDate = ticket.getPerformance() != null && ticket.getPerformance().getStartDate() != null
                ? ticket.getPerformance().getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm"))
                : "Date TBD";
            String venueInfo = ticket.getPerformance() != null && ticket.getPerformance().getVenue() != null
                ? ticket.getPerformance().getVenue().getName()
                : "Venue TBD";
            String seatInfo = ticket.getSeat() != null
                ? String.format("Row %s, Seat %s", ticket.getSeat().getRowNr(), ticket.getSeat().getColNr())
                : "General Admission";
            String seatCategory = ticket.getSeat() != null && ticket.getSeat().getSeatCategory() != null
                ? ticket.getSeat().getSeatCategory().toString()
                : "Standard";

            ticketDetailsHtml.append(String.format("""
            <div style="background-color: #f7fafc; border: 2px solid #e2e8f0; padding: 25px; margin: 0 auto 25px; border-radius: 12px; max-width: 500px; position: relative; text-align: center;">
                <!-- Payment Status Badge - Top Right -->
                <div style="position: absolute; top: 15px; right: 15px;">
                    <span style="background-color: %s; color: white; padding: 6px 14px; border-radius: 25px; font-size: 12px; font-weight: 700; text-transform: uppercase;">
                        %s
                    </span>
                </div>

                <div style="margin-bottom: 20px; padding-top: 10px;">
                    <h3 style="color: #2d3748; margin: 0 0 10px; font-size: 20px; font-weight: 700;">🎭 %s</h3>
                    <div style="background-color: #667eea; color: white; padding: 8px 16px; border-radius: 25px; font-size: 14px; font-weight: 600; display: inline-block; margin-bottom: 15px;">
                        TICKET #%s
                    </div>
                </div>

                <div style="background-color: white; border-radius: 8px; padding: 20px; margin-bottom: 20px;">
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 20px;">
                        <div style="text-align: center; padding: 10px;">
                            <p style="margin: 0 0 5px; color: #718096; font-size: 12px; font-weight: 600; text-transform: uppercase;">Date & Time</p>
                            <p style="margin: 0; color: #2d3748; font-size: 14px; font-weight: 600;">📅 %s</p>
                        </div>
                        <div style="text-align: center; padding: 10px;">
                            <p style="margin: 0 0 5px; color: #718096; font-size: 12px; font-weight: 600; text-transform: uppercase;">Venue</p>
                            <p style="margin: 0; color: #2d3748; font-size: 14px; font-weight: 600;">📍 %s</p>
                        </div>
                    </div>
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
                        <div style="text-align: center; padding: 10px;">
                            <p style="margin: 0 0 5px; color: #718096; font-size: 12px; font-weight: 600; text-transform: uppercase;">Seat</p>
                            <p style="margin: 0; color: #2d3748; font-size: 14px; font-weight: 600;">🪑 %s</p>
                        </div>
                        <div style="text-align: center; padding: 10px;">
                            <p style="margin: 0 0 5px; color: #718096; font-size: 12px; font-weight: 600; text-transform: uppercase;">Category</p>
                            <p style="margin: 0; color: #2d3748; font-size: 14px; font-weight: 600;">⭐ %s</p>
                        </div>
                    </div>
                </div>

                <div style="text-align: center; padding: 15px; background-color: #edf2f7; border-radius: 8px;">
                    <span style="color: #718096; font-size: 14px; font-weight: 600; text-transform: uppercase;">Ticket Price</span>
                    <p style="margin: 5px 0 0; color: #2d3748; font-size: 24px; font-weight: 700;">€%.2f</p>
                </div>
            </div>
                """,
                getPaymentStatusColor(ticket.getPaymentStatus()),
                getPaymentStatusText(ticket.getPaymentStatus()),
                performanceTitle,
                ticket.getUuid().toString().substring(0, 8).toUpperCase(),
                performanceDate,
                venueInfo,
                seatInfo,
                seatCategory,
                ticket.getPrice() / 100.0
            ));
        }

        String htmlContent = String.format("""
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Purchase Confirmation - Ticketline</title>
</head>
<body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8fafc; line-height: 1.6;">
    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; box-shadow: 0 10px 25px rgba(0,0,0,0.1);">

        <!-- Header Section -->
        <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 40px 30px; text-align: center;">
            <div style="background-color: rgba(255,255,255,0.1); border-radius: 50%%; width: 80px; height: 80px; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center;">
                <span style="font-size: 40px; font-weight: bold;">🎫</span>
            </div>
            <h1 style="margin: 0; font-size: 28px; font-weight: 700; text-shadow: 0 2px 4px rgba(0,0,0,0.2);">
                Purchase Confirmed, %s!
            </h1>
            <p style="margin: 10px 0 0; font-size: 16px; opacity: 0.9;">
                Your tickets are ready - let the show begin! 🎉
            </p>
        </div>

        <!-- Main Content -->
        <div style="padding: 40px 30px;">
            <!-- Purchase Summary -->
            <div style="background-color: #edf2f7; border-radius: 12px; padding: 25px; margin-bottom: 30px; text-align: center;">
                <h2 style="color: #2d3748; font-size: 20px; margin: 0 0 15px; font-weight: 600;">
                    Purchase Summary
                </h2>
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;">
                    <span style="color: #4a5568; font-size: 16px;">Number of Tickets:</span>
                    <span style="color: #2d3748; font-size: 16px; font-weight: 600;">%d</span>
                </div>
                <div style="display: flex; justify-content: space-between; align-items: center; padding-top: 15px; border-top: 2px solid #cbd5e0;">
                    <span style="color: #2d3748; font-size: 18px; font-weight: 600;">Total Amount:</span>
                    <span style="color: #667eea; font-size: 24px; font-weight: 700;">€%.2f</span>
                </div>
            </div>

            <!-- Ticket Details -->
            <div style="margin-bottom: 30px; text-align: center;">
                <h2 style="color: #2d3748; font-size: 22px; margin-bottom: 25px; font-weight: 600;">
                    🎟️ Your Ticket Details
                </h2>
                <p style="color: #4a5568; font-size: 16px; margin-bottom: 30px;">
                    Thank you, %s, for choosing Ticketline! Here are your tickets:
                </p>
                %s
            </div>

            <!-- Important Information -->
            <div style="background-color: #fef5e7; border-left: 4px solid #f6ad55; padding: 20px; margin-bottom: 30px; border-radius: 8px;">
                <h3 style="color: #c05621; margin: 0 0 15px; font-size: 16px; font-weight: 600;">📋 Important Information</h3>
                <ul style="color: #744210; margin: 0; padding-left: 20px; font-size: 14px;">
                    <li style="margin-bottom: 8px;">Please arrive at least 30 minutes before the performance starts</li>
                    <li style="margin-bottom: 8px;">Keep your ticket number handy for entry verification</li>
                    <li style="margin-bottom: 8px;">Tickets are only refundable up to 24 hours before the event</li>
                    <li style="margin-bottom: 8px;">Mobile tickets can be shown on your phone at the venue</li>
                </ul>
            </div>

            <!-- Digital Ticket Notice -->
            <div style="background-color: #e6fffa; border-left: 4px solid #38b2ac; padding: 20px; margin-bottom: 30px; border-radius: 8px;">
                <h3 style="color: #234e52; margin: 0 0 10px; font-size: 16px; font-weight: 600;">📱 Digital Tickets</h3>
                <p style="color: #234e52; margin: 0; font-size: 14px;">
                    Your tickets are digital! Simply log into your Ticketline account to generate a QR-Code for easy entry at the venue.
                </p>
            </div>

            <!-- Call to Action -->
            <div style="text-align: center; margin-bottom: 30px;">
                <p style="color: #4a5568; font-size: 16px; margin-bottom: 25px;">
                    Need help or have questions about your purchase?
                </p>
                <a href="http://localhost:4200/"
                   style="display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                          color: white; text-decoration: none; padding: 15px 30px; border-radius: 50px;
                          font-weight: 600; font-size: 16px; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
                          transition: all 0.3s ease; margin-right: 15px;">
                          Contact Support
                </a>
                <a href="http://localhost:4200/tickets"
                   style="display: inline-block; background-color: transparent; border: 2px solid #667eea;
                          color: #667eea; text-decoration: none; padding: 13px 28px; border-radius: 50px;
                          font-weight: 600; font-size: 16px; transition: all 0.3s ease;">
                          View My Tickets
                </a>
            </div>
        </div>

        <!-- Footer -->
        <div style="background-color: #2d3748; color: #a0aec0; padding: 30px; text-align: center;">
            <p style="margin: 0 0 10px; font-size: 14px;">
                Thanks for choosing Ticketline - Where every seat tells a story! 🎭
            </p>
            <div style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #4a5568;">
                <p style="margin: 0; font-size: 11px; color: #718096;">
                    © 2025 Ticketline. All rights reserved. |
                    <a href="http://localhost:4200/privacy" style="color: #667eea; text-decoration: none;">Privacy Policy</a> |
                    <a href="http://localhost:4200/terms" style="color: #667eea; text-decoration: none;">Terms of Service</a>
                </p>
            </div>
        </div>
    </div>
</body>
</html>
            """,
            name,
            tickets.size(),
            totalPrice / 100.0,
            name,
            ticketDetailsHtml
        );

        message.setContent(htmlContent, "text/html; charset=utf-8");
        mailSender.send(message);
    }

    private String getPaymentStatusColor(PaymentStatus status) {
        return switch (status) {
            case PAYED -> "#38a169";
            case RESERVED -> "#d69e2e";
            case CANCELLED -> "#e53e3e";
        };
    }

    private String getPaymentStatusText(PaymentStatus status) {
        return switch (status) {
            case PAYED -> "✅ PAID";
            case RESERVED -> "⏳ RESERVED";
            case CANCELLED -> "🚫 CANCELLED";
        };
    }

}