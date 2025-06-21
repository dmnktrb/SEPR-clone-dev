package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.config.UrlUtil;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.ResetPassword;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import ch.qos.logback.classic.Logger;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final HttpServletRequest request;

    public EmailServiceImpl(JavaMailSender mailSender, HttpServletRequest request) {
        this.mailSender = mailSender;
        this.request = request;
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
    public void sendEmailWhenUsergetsBlockedByAdmin(String to, String subject, String name) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");

        String htmlContent = String.format("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Blocked by Admin</title>
            </head>
            <body style="font-family: Arial, sans-serif; background-color: #f8fafc; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background-color: #ffffff; border-radius: 10px;
                            box-shadow: 0 4px 20px rgba(0,0,0,0.1); padding: 30px;">
                    <h2 style="color: #e53e3e;">🔒 Account Blocked by Admin</h2>
                    <p>Dear %s,</p>
                    <p>Your account has been blocked by an administrator due to a violation of our terms of service or community guidelines.</p>
                    <p><strong>You will not be able to access your account until further notice.</strong></p>

                    <p>If you believe this was a mistake or want more information, please contact our support team.</p>

                    <div style="margin: 30px 0; text-align: center;">
                        <a href="mailto:support@ticketline.com"
                           style="background-color: #667eea; color: white; padding: 12px 25px; border-radius: 5px;
                                  text-decoration: none; font-weight: bold;">📧 Contact Support</a>
                    </div>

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
    public void sendEmailWhenUsergetsUnBlockedByAdmin(String to, String subject, String name) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");

        String htmlContent = String.format("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Account Unblocked</title>
            </head>
            <body style="font-family: Arial, sans-serif; background-color: #f8fafc; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background-color: #ffffff; border-radius: 10px;
                            box-shadow: 0 4px 20px rgba(0,0,0,0.1); padding: 30px;">
                    <h2 style="color: #38a169;">✅ Account Unblocked</h2>
                    <p>Dear %s,</p>
                    <p>We are pleased to inform you that your account has been <strong>unblocked</strong> by an administrator.</p>
                    <p>You may now log in and resume using our services.</p>

                    <p>If you have any questions or require further assistance, feel free to contact our support team.</p>

                    <div style="margin: 30px 0; text-align: center;">
                        <a href="mailto:support@ticketline.com"
                           style="background-color: #667eea; color: white; padding: 12px 25px; border-radius: 5px;
                                  text-decoration: none; font-weight: bold;">📧 Contact Support</a>
                    </div>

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
        String baseUrl = UrlUtil.getOrigin(request);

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
                    <a href="%s#/events"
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
            """, name, baseUrl);
        message.setContent(htmlContent, "text/html; charset=utf-8");
        mailSender.send(message);
    }

    @Async
    @Override
    public void sendReservationMailAsHtml(String to, String subject, String name, List<Ticket> tickets) throws MessagingException {
        final String baseUrl = UrlUtil.getOrigin(request);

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
<div style="background-color: #f7fafc; border: 2px solid #e2e8f0; padding: 30px; margin: 0 auto 30px; border-radius: 12px; max-width: 500px; position: relative; text-align: center;">
    <!-- Payment Status Badge - Top Right -->
    <div style="position: absolute; top: 20px; right: 20px;">
        <span style="display: inline-block; background-color: %s; color: white; padding: 8px 16px; border-radius: 20px; font-size: 11px; font-weight: 700; line-height: 1; text-transform: uppercase; letter-spacing: 0.5px;">
            %s
        </span>
    </div>

    <div style="margin-bottom: 25px; padding-top: 15px;">
        <div style="margin-bottom: 15px;">
            <span style="font-size: 28px; margin-right: 8px;">🎭</span>
        </div>
        <h3 style="color: #2d3748; margin: 0 0 15px; font-size: 18px; font-weight: 700; line-height: 1.3;">%s</h3>
        <div style="background-color: #667eea; color: white; padding: 12px 24px; border-radius: 25px; font-size: 13px; font-weight: 600; display: inline-block; margin-bottom: 15px;">
            RESERVATION #%s
        </div>
    </div>

    <div style="background-color: white; border-radius: 8px; padding: 25px; margin-bottom: 20px;">
        <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="border-collapse: collapse; margin-bottom: 15px;">
            <tr>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">📅</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Date &amp; Time</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">📍</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Venue</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
            </tr>
        </table>
        <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="border-collapse: collapse;">
            <tr>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">🪑</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Seat</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">⭐</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Category</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
            </tr>
        </table>
    </div>

    <div style="text-align: center; padding: 20px; background-color: #edf2f7; border-radius: 8px;">
        <span style="color: #718096; font-size: 13px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Reservation Price</span>
        <p style="margin: 8px 0 0; color: #2d3748; font-size: 22px; font-weight: 700;">€%.2f</p>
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
    <title>Reservation Confirmation - Ticketline</title>
</head>
<body style="margin: 0; padding: 20px; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8fafc; line-height: 1.6;">
    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; box-shadow: 0 10px 25px rgba(0,0,0,0.1); border-radius: 12px; overflow: hidden;">

        <!-- Header Section -->
        <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 50px 40px; text-align: center;">
            <div style="background-color: rgba(255,255,255,0.15); border-radius: 50%%; width: 80px; height: 80px; margin: 0 auto 25px; display: flex; align-items: center; justify-content: center;">
                <span style="font-size: 36px;">🎫</span>
            </div>
            <h1 style="margin: 0; font-size: 24px; font-weight: 700;">Reservation Confirmed!</h1>
            <p style="margin: 10px 0 0; font-size: 16px; opacity: 0.9;">Your seats are reserved</p>
        </div>

        <!-- Payment Notice -->
        <div style="background-color: #fed7d7; border-left: 4px solid #e53e3e; padding: 25px; margin: 0;">
            <div style="margin-bottom: 15px;">
                <span style="font-size: 20px; margin-right: 8px;">⚠️</span>
                <span style="color: #c53030; font-size: 16px; font-weight: 700; vertical-align: middle;">Payment Required</span>
            </div>
            <p style="color: #742a2a; margin: 0 0 15px; font-size: 14px; line-height: 1.6; font-weight: 600;">
                Your tickets are currently reserved but not yet purchased. To secure your tickets and receive your actual tickets, please complete payment on our website.
            </p>
            <div style="text-align: center; margin-top: 20px;">
                <a href="%s#/tickets"
                   style="display: inline-block; background-color: #e53e3e; color: white; text-decoration: none;
                          padding: 14px 28px; border-radius: 25px; font-weight: 700; font-size: 14px;
                          box-shadow: 0 4px 15px rgba(229, 62, 62, 0.4);">
                          Complete Payment Now
                </a>
            </div>
        </div>

        <!-- Main Content -->
        <div style="padding: 40px 30px;">
            <!-- Transaction Summary -->
            <div style="background-color: #edf2f7; border-radius: 12px; padding: 30px; margin-bottom: 35px; text-align: center;">
                <h2 style="color: #2d3748; font-size: 18px; margin: 0 0 20px; font-weight: 600;">
                    Reservation Summary
                </h2>
                <div style="margin-bottom: 15px;">
                    <div style="display: inline-block; width: 45%%; text-align: left; vertical-align: top;">
                        <span style="color: #4a5568; font-size: 14px;">Number of Reservations:</span>
                    </div>
                    <div style="display: inline-block; width: 45%%; text-align: right; vertical-align: top;">
                        <span style="color: #2d3748; font-size: 14px; font-weight: 600;">%d</span>
                    </div>
                </div>
                <div style="padding-top: 20px; border-top: 2px solid #cbd5e0; margin-top: 20px;">
                    <div style="display: inline-block; width: 45%%; text-align: left; vertical-align: top;">
                        <span style="color: #2d3748; font-size: 16px; font-weight: 600;">Total Amount Due:</span>
                    </div>
                    <div style="display: inline-block; width: 45%%; text-align: right; vertical-align: top;">
                        <span style="color: #667eea; font-size: 20px; font-weight: 700;">€%.2f</span>
                    </div>
                </div>
            </div>

            <!-- Reservation Details -->
            <div style="margin-bottom: 35px; text-align: center;">
                <div style="margin-bottom: 15px;">
                    <span style="font-size: 24px;">🎟️</span>
                </div>
                <h2 style="color: #2d3748; font-size: 20px; margin: 0 0 20px; font-weight: 600; line-height: 1.3;">
                    Your Reservation Details
                </h2>
                <p style="color: #4a5568; font-size: 15px; margin-bottom: 30px; line-height: 1.5;">
                    Thank you, %s, for choosing Ticketline! Here are your reservation details:
                </p>
                %s
            </div>

            <!-- Important Information -->
            <div style="background-color: #fef5e7; border-left: 4px solid #f6ad55; padding: 25px; margin-bottom: 25px; border-radius: 8px;">
                <div style="margin-bottom: 15px;">
                    <span style="font-size: 18px; margin-right: 8px;">📋</span>
                    <span style="color: #c05621; font-size: 15px; font-weight: 600; vertical-align: middle;">Important Information</span>
                </div>
                <div style="color: #744210; font-size: 13px; line-height: 1.6;">
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Complete payment within 24 hours to secure your reservations
                    </div>
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Unpaid reservations will be automatically cancelled
                    </div>
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        After payment, you'll receive your actual tickets via email
                    </div>
                    <div style="margin-bottom: 0; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Please arrive at least 30 minutes before the performance starts
                    </div>
                </div>
            </div>

            <!-- Call to Action -->
            <div style="text-align: center; margin-bottom: 20px;">
                <p style="color: #4a5568; font-size: 15px; margin-bottom: 25px; line-height: 1.5;">
                    Need help or have questions about your reservation?
                </p>
                <div style="margin-bottom: 15px;">
                    <a href="%s#/"
                       style="display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                              color: white; text-decoration: none; padding: 14px 28px; border-radius: 25px;
                              font-weight: 600; font-size: 14px; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
                              margin: 0 8px 10px 8px;">
                              Contact Support
                    </a>
                </div>
                <div>
                    <a href="%s#/tickets"
                       style="display: inline-block; background-color: transparent; border: 2px solid #667eea;
                              color: #667eea; text-decoration: none; padding: 12px 28px; border-radius: 25px;
                              font-weight: 600; font-size: 14px; margin: 0 8px;">
                              View My Reservations
                    </a>
                </div>
            </div>
        </div>

        <!-- Footer -->
        <div style="background-color: #2d3748; color: #a0aec0; padding: 30px 25px; text-align: center;">
            <div style="margin-bottom: 15px;">
                <span style="font-size: 20px; margin-right: 8px;">🎭</span>
            </div>
            <p style="margin: 0 0 20px; font-size: 14px; line-height: 1.5;">
                Thanks for choosing Ticketline - Where every seat tells a story!
            </p>
            <div style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #4a5568;">
                <p style="margin: 0; font-size: 11px; color: #718096; line-height: 1.5;">
                    © 2025 Ticketline. All rights reserved.
                </p>
            </div>
        </div>
    </div>
</body>
</html>
            """,
            baseUrl,
            tickets.size(),
            totalPrice / 100.0,
            name,
            ticketDetailsHtml.toString(),
            baseUrl,
            baseUrl
        );

        message.setContent(htmlContent, "text/html; charset=utf-8");
        mailSender.send(message);
    }

    @Async
    @Override
    public void sendPurchaseEmailWithAttachedQrCodes(String to, String subject, String name, List<Ticket> tickets, MultipartFile[] qr) throws MessagingException {
        final String baseUrl = UrlUtil.getOrigin(request);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("ticketline.officialcontact@gmail.com");
        helper.setTo(to);
        helper.setSubject(subject);

        long totalPrice = tickets.stream().mapToLong(Ticket::getPrice).sum();

        StringBuilder ticketDetailsHtml = new StringBuilder();
        for (int i = 0; i < tickets.size(); i++) {
            Ticket ticket = tickets.get(i);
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
            String qrCodeReference = (i < qr.length) ? String.format("QR-Code-%s.pdf", ticket.getUuid().toString().substring(0, 8).toUpperCase()) : "";

            ticketDetailsHtml.append(String.format("""
<div style="background-color: #f0fff4; border: 2px solid #68d391; padding: 30px; margin: 0 auto 30px; border-radius: 12px; max-width: 500px; position: relative; text-align: center;">
    <!-- Payment Status Badge - Top Right -->
    <div style="position: absolute; top: 20px; right: 20px;">
        <span style="display: inline-block; background-color: #38a169; color: white; padding: 8px 16px; border-radius: 20px; font-size: 11px; font-weight: 700; line-height: 1; text-transform: uppercase; letter-spacing: 0.5px;">
            PAID
        </span>
    </div>

    <div style="margin-bottom: 25px; padding-top: 15px;">
        <div style="margin-bottom: 15px;">
            <span style="font-size: 28px; margin-right: 8px;">🎭</span>
        </div>
        <h3 style="color: #2d3748; margin: 0 0 15px; font-size: 18px; font-weight: 700; line-height: 1.3;">%s</h3>
        <div style="background-color: #38a169; color: white; padding: 12px 24px; border-radius: 25px; font-size: 13px; font-weight: 600; display: inline-block; margin-bottom: 15px;">
            TICKET #%s
        </div>
    </div>

    <div style="background-color: white; border-radius: 8px; padding: 25px; margin-bottom: 20px;">
        <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="border-collapse: collapse; margin-bottom: 15px;">
            <tr>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">📅</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Date &amp; Time</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">📍</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Venue</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
            </tr>
        </table>
        <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="border-collapse: collapse;">
            <tr>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">🪑</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Seat</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
                <td width="50%%" valign="top" style="text-align: center; padding: 15px 10px;">
                    <div style="margin-bottom: 8px;">
                        <span style="font-size: 18px;">⭐</span>
                    </div>
                    <p style="margin: 0 0 5px; color: #718096; font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Category</p>
                    <p style="margin: 0; color: #2d3748; font-size: 13px; font-weight: 600; line-height: 1.4;">%s</p>
                </td>
            </tr>
        </table>
    </div>

    <div style="text-align: center; padding: 20px; background-color: #edf2f7; border-radius: 8px; margin-bottom: 15px;">
        <span style="color: #718096; font-size: 13px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Ticket Price</span>
        <p style="margin: 8px 0 0; color: #2d3748; font-size: 22px; font-weight: 700;">€%.2f</p>
    </div>

    <!-- QR Code Reference -->
    %s
</div>
                """,
                performanceTitle,
                ticket.getUuid().toString().substring(0, 8).toUpperCase(),
                performanceDate,
                venueInfo,
                seatInfo,
                seatCategory,
                ticket.getPrice() / 100.0,
                !qrCodeReference.isEmpty() ? String.format("""
    <div style="background-color: #e6fffa; border-radius: 8px; padding: 15px; text-align: center;">
        <span style="font-size: 16px; margin-right: 8px;">📱</span>
        <span style="color: #234e52; font-size: 13px; font-weight: 600;">QR Code: %s (attached)</span>
    </div>""", qrCodeReference) : ""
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
<body style="margin: 0; padding: 20px; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8fafc; line-height: 1.6;">
    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; box-shadow: 0 10px 25px rgba(0,0,0,0.1); border-radius: 12px; overflow: hidden;">

        <!-- Header Section -->
        <div style="background: linear-gradient(135deg, #38a169 0%%, #2f855a 100%%); color: white; padding: 50px 40px; text-align: center;">
            <div style="background-color: rgba(255,255,255,0.15); border-radius: 50%%; width: 80px; height: 80px; margin: 0 auto 25px; display: flex; align-items: center; justify-content: center;">
                <span style="font-size: 36px;">🎫</span>
            </div>
            <h1 style="margin: 0; font-size: 24px; font-weight: 700;">Purchase Confirmed!</h1>
            <p style="margin: 10px 0 0; font-size: 16px; opacity: 0.9;">Your tickets are ready</p>
        </div>

        <!-- Success Notice -->
        <div style="background-color: #f0fff4; border-left: 4px solid #38a169; padding: 25px; margin: 0;">
            <div style="margin-bottom: 15px;">
                <span style="font-size: 20px; margin-right: 8px;">✅</span>
                <span style="color: #22543d; font-size: 16px; font-weight: 700; vertical-align: middle;">Payment Successful</span>
            </div>
            <p style="color: #22543d; margin: 0 0 15px; font-size: 14px; line-height: 1.6; font-weight: 600;">
                Congratulations! Your payment has been processed successfully. Your tickets are now confirmed and ready to use.
            </p>
            <div style="text-align: center; margin-top: 20px;">
                <a href="%s#/tickets"
                   style="display: inline-block; background-color: #38a169; color: white; text-decoration: none;
                          padding: 14px 28px; border-radius: 25px; font-weight: 700; font-size: 14px;
                          box-shadow: 0 4px 15px rgba(56, 161, 105, 0.4);">
                          View My Tickets
                </a>
            </div>
        </div>

        <!-- Main Content -->
        <div style="padding: 40px 30px;">
            <!-- Transaction Summary -->
            <div style="background-color: #f0fff4; border-radius: 12px; padding: 30px; margin-bottom: 35px; text-align: center;">
                <h2 style="color: #2d3748; font-size: 18px; margin: 0 0 20px; font-weight: 600;">
                    Purchase Summary
                </h2>
                <div style="margin-bottom: 15px;">
                    <div style="display: inline-block; width: 45%%; text-align: left; vertical-align: top;">
                        <span style="color: #4a5568; font-size: 14px;">Number of Tickets:</span>
                    </div>
                    <div style="display: inline-block; width: 45%%; text-align: right; vertical-align: top;">
                        <span style="color: #2d3748; font-size: 14px; font-weight: 600;">%d</span>
                    </div>
                </div>
                <div style="padding-top: 20px; border-top: 2px solid #68d391; margin-top: 20px;">
                    <div style="display: inline-block; width: 45%%; text-align: left; vertical-align: top;">
                        <span style="color: #2d3748; font-size: 16px; font-weight: 600;">Total Paid:</span>
                    </div>
                    <div style="display: inline-block; width: 45%%; text-align: right; vertical-align: top;">
                        <span style="color: #38a169; font-size: 20px; font-weight: 700;">€%.2f</span>
                    </div>
                </div>
            </div>

            <!-- Ticket Details -->
            <div style="margin-bottom: 35px; text-align: center;">
                <div style="margin-bottom: 15px;">
                    <span style="font-size: 24px;">🎟️</span>
                </div>
                <h2 style="color: #2d3748; font-size: 20px; margin: 0 0 20px; font-weight: 600; line-height: 1.3;">
                    Your Ticket Details
                </h2>
                <p style="color: #4a5568; font-size: 15px; margin-bottom: 30px; line-height: 1.5;">
                    Thank you, %s, for your purchase! Here are your confirmed ticket details:
                </p>
                %s
            </div>

            <!-- QR Code Information -->
            <div style="background-color: #e6fffa; border-left: 4px solid #38b2ac; padding: 25px; margin-bottom: 25px; border-radius: 8px;">
                <div style="margin-bottom: 15px;">
                    <span style="font-size: 18px; margin-right: 8px;">📱</span>
                    <span style="color: #234e52; font-size: 15px; font-weight: 600; vertical-align: middle;">Your Digital Tickets</span>
                </div>
                <div style="color: #234e52; font-size: 13px; line-height: 1.6;">
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        QR codes for each ticket are attached to this email
                    </div>
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Save the QR codes to your phone for easy access at the venue
                    </div>
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Each QR code is unique to its respective ticket
                    </div>
                    <div style="margin-bottom: 0; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        You can also access your tickets anytime through your account
                    </div>
                </div>
            </div>

            <!-- Important Information -->
            <div style="background-color: #fef5e7; border-left: 4px solid #f6ad55; padding: 25px; margin-bottom: 25px; border-radius: 8px;">
                <div style="margin-bottom: 15px;">
                    <span style="font-size: 18px; margin-right: 8px;">📋</span>
                    <span style="color: #c05621; font-size: 15px; font-weight: 600; vertical-align: middle;">Important Information</span>
                </div>
                <div style="color: #744210; font-size: 13px; line-height: 1.6;">
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Please arrive at least 30 minutes before the performance starts
                    </div>
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Present your QR code at the venue entrance for scanning
                    </div>
                    <div style="margin-bottom: 10px; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Tickets are only refundable up to 24 hours before the event
                    </div>
                    <div style="margin-bottom: 0; padding-left: 20px; position: relative;">
                        <span style="position: absolute; left: 0; top: 2px;">•</span>
                        Keep your confirmation email as proof of purchase
                    </div>
                </div>
            </div>

            <!-- Call to Action -->
            <div style="text-align: center; margin-bottom: 20px;">
                <p style="color: #4a5568; font-size: 15px; margin-bottom: 25px; line-height: 1.5;">
                    Need help or have questions about your tickets?
                </p>
                <div style="margin-bottom: 15px;">
                    <a href="%s#/"
                       style="display: inline-block; background: linear-gradient(135deg, #38a169 0%%, #2f855a 100%%);
                              color: white; text-decoration: none; padding: 14px 28px; border-radius: 25px;
                              font-weight: 600; font-size: 14px; box-shadow: 0 4px 15px rgba(56, 161, 105, 0.4);
                              margin: 0 8px 10px 8px;">
                              Contact Support
                    </a>
                </div>
                <div>
                    <a href="%s#/tickets"
                       style="display: inline-block; background-color: transparent; border: 2px solid #38a169;
                              color: #38a169; text-decoration: none; padding: 12px 28px; border-radius: 25px;
                              font-weight: 600; font-size: 14px; margin: 0 8px;">
                              View All My Tickets
                    </a>
                </div>
            </div>
        </div>

        <!-- Footer -->
        <div style="background-color: #2d3748; color: #a0aec0; padding: 30px 25px; text-align: center;">
            <div style="margin-bottom: 15px;">
                <span style="font-size: 20px; margin-right: 8px;">🎭</span>
            </div>
            <p style="margin: 0 0 20px; font-size: 14px; line-height: 1.5;">
                Thanks for choosing Ticketline - Where every seat tells a story!
            </p>
            <div style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #4a5568;">
                <p style="margin: 0; font-size: 11px; color: #718096; line-height: 1.5;">
                    © 2025 Ticketline. All rights reserved.
                </p>
            </div>
        </div>
    </div>
</body>
</html>
            """,
            baseUrl + "#/tickets",
            tickets.size(),
            totalPrice / 100.0,
            name,
            ticketDetailsHtml.toString(),
            baseUrl + "#/",
            baseUrl + "#/tickets"
        );

        helper.setText(htmlContent, true);

        if (qr != null && qr.length > 0) {
            for (int i = 0; i < qr.length && i < tickets.size(); i++) {
                MultipartFile qrFile = qr[i];
                if (qrFile != null && !qrFile.isEmpty()) {
                    String ticketId = tickets.get(i).getUuid().toString().substring(0, 8).toUpperCase();
                    String attachmentName = String.format("QR-Code-%s.pdf", ticketId);

                    try {
                        helper.addAttachment(attachmentName, new ByteArrayResource(qrFile.getBytes()) {
                            @Override
                            public String getFilename() {
                                return attachmentName;
                            }
                        });
                    } catch (IOException e) {
                        System.err.println("Failed to attach QR code for ticket " + ticketId + ": " + e.getMessage());
                    }
                }
            }
        }
        mailSender.send(message);
    }

    @Async
    @Override
    public void sendPurchaseEmailForMerchandiseAsHtml(String to, String subject, String name, List<MerchProduct> merch) throws MessagingException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setFrom("ticketline.officialcontact@gmail.com");

            long totalPrice = merch.stream()
                .mapToLong(MerchProduct::getPrice)
                .sum() / 100;

            StringBuilder htmlContent = new StringBuilder();
            htmlContent.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Purchase Confirmation</title>
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                        background-color: #f4f4f4;
                    }
                    .container {
                        background-color: white;
                        padding: 30px;
                        border-radius: 10px;
                        box-shadow: 0 0 10px rgba(0,0,0,0.1);
                    }
                    .header {
                        text-align: center;
                        border-bottom: 2px solid #007bff;
                        padding-bottom: 20px;
                        margin-bottom: 30px;
                    }
                    .header h1 {
                        color: #007bff;
                        margin: 0;
                        font-size: 28px;
                    }
                    .greeting {
                        font-size: 18px;
                        margin-bottom: 20px;
                    }
                    .product-item {
                        border: 1px solid #ddd;
                        border-radius: 8px;
                        padding: 20px;
                        margin-bottom: 20px;
                        background-color: #fafafa;
                    }
                    .product-header {
                        display: flex;
                        align-items: center;
                        margin-bottom: 15px;
                    }
                    .product-image {
                        max-width: 100px;
                        max-height: 100px;
                        border-radius: 5px;
                        margin-right: 20px;
                        object-fit: cover;
                    }
                    .product-info h3 {
                        margin: 0 0 10px 0;
                        color: #333;
                        font-size: 20px;
                    }
                    .product-price {
                        font-size: 18px;
                        font-weight: bold;
                        color: #007bff;
                    }
                    .product-description {
                        margin-top: 10px;
                        color: #666;
                        font-style: italic;
                    }
                    .product-badges {
                        margin-top: 10px;
                    }
                    .badge {
                        display: inline-block;
                        padding: 4px 8px;
                        border-radius: 4px;
                        font-size: 12px;
                        font-weight: bold;
                        margin-right: 5px;
                    }
                    .badge-signed {
                        background-color: #28a745;
                        color: white;
                    }
                    .badge-reward {
                        background-color: #ffc107;
                        color: #333;
                    }
                    .total-section {
                        border-top: 2px solid #007bff;
                        padding-top: 20px;
                        margin-top: 30px;
                        text-align: right;
                    }
                    .total-price {
                        font-size: 24px;
                        font-weight: bold;
                        color: #007bff;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 30px;
                        padding-top: 20px;
                        border-top: 1px solid #ddd;
                        color: #666;
                        font-size: 14px;
                    }
                    .no-image {
                        width: 100px;
                        height: 100px;
                        background-color: #e9ecef;
                        border: 1px solid #ddd;
                        border-radius: 5px;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        color: #6c757d;
                        font-size: 12px;
                        margin-right: 20px;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🎉 Purchase Confirmation</h1>
                    </div>

                    <div class="greeting">
                        Hello """).append(escapeHtml(name)).append("""
                        ,<br><br>
                        Thank you for your purchase! We're excited to confirm that your order has been successfully processed.
                    </div>

                    <h2>📦 Your Items:</h2>
                """);

            for (MerchProduct product : merch) {
                htmlContent.append("<div class=\"product-item\">");
                htmlContent.append("<div class=\"product-header\">");

                if (product.getImages() != null && !product.getImages().isEmpty()) {
                    Image firstImage = product.getImages().get(0);
                    String base64Image = Base64.getEncoder().encodeToString(firstImage.getData());
                    String mimeType = getMimeType(firstImage.getFiletype());
                    htmlContent.append("<img src=\"data:").append(mimeType).append(";base64,")
                        .append(base64Image).append("\" alt=\"").append(escapeHtml(product.getName()))
                        .append("\" class=\"product-image\">");
                } else {
                    htmlContent.append("<div class=\"no-image\">No Image</div>");
                }

                htmlContent.append("<div class=\"product-info\">");
                htmlContent.append("<h3>").append(escapeHtml(product.getName())).append("</h3>");
                htmlContent.append("<div class=\"product-price\">$")
                    .append(String.format("%.2f", product.getPrice() / 100.0))
                    .append("</div>");
                htmlContent.append("</div>");
                htmlContent.append("</div>");

                if (product.getDescription() != null && !product.getDescription().trim().isEmpty()) {
                    htmlContent.append("<div class=\"product-description\">")
                        .append(escapeHtml(product.getDescription()))
                        .append("</div>");
                }

                htmlContent.append("<div class=\"product-badges\">");
                if (product.isSigned()) {
                    htmlContent.append("<span class=\"badge badge-signed\">✍️ Signed</span>");
                }
                if (product.isReward()) {
                    htmlContent.append("<span class=\"badge badge-reward\">🎁 Reward Item</span>");
                }
                htmlContent.append("</div>");

                htmlContent.append("</div>");
            }

            htmlContent.append("""
                <div class="total-section">
                    <h3>Total: <span class="total-price">$""")
                .append(String.format("%.2f", totalPrice / 100.0))
                .append("""
                    </span></h3>
                </div>

                <div class="footer">
                    <p>If you have any questions about your order, please don't hesitate to contact our support team.</p>
                    <p>Thank you for your business! 🛍️</p>
                </div>
            </div>
        </body>
        </html>
                    """);

            helper.setText(htmlContent.toString(), true);

            mailSender.send(message);

        } catch (Exception e) {
            throw new MessagingException("Failed to send purchase confirmation email", e);
        }
    }

    @Override
    public void sendForgotEmailAsHtml(ResetPassword resetPassword, String location) throws MessagingException {
        if (location.contains("://")) {
            int hashSlash = location.indexOf("#/");
            if (hashSlash != -1) {
                location = location.substring(0, hashSlash);
            } else {
                int protoEnd = location.indexOf("://") + 3;
                String host = location.substring(protoEnd).split("/")[0];
                location = location.substring(0, protoEnd) + host;
            }
        }

        String baseUrl = UrlUtil.getOrigin(request);

        String resetLink   = String.format("%s#/reset-password/%s", baseUrl, resetPassword.getUuid());
        String supportLink = String.format("%s#/support", baseUrl);


        String htmlTemplate = """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8"/>
          <title>Password Reset</title>
          <style>
            body { margin:0; padding:0; background:#f4f4f4; font-family:Arial,sans-serif; color:#333; }
            .container { max-width:600px; margin:20px auto; background:#fff; padding:20px; border-radius:6px; }
            h1 { font-size:24px; margin-bottom:10px; }
            p { font-size:16px; line-height:1.5; }
            .button { display:inline-block; margin:20px 0; padding:12px 20px;
                      background:#007bff; color:#fff; text-decoration:none; border-radius:4px; font-weight:bold; }
            .footer { font-size:12px; color:#777; margin-top:30px; }
          </style>
        </head>
        <body>
          <div class="container">
            <h1>Password Reset Requested</h1>
            <p>Hello <strong>%s %s</strong>,</p>                                        <!-- 1,2: first + last name -->
            <p>You requested a password reset. This link expires on <strong>%s</strong>.</p> <!-- 3: expiration -->
            <p style="text-align:center;">
              <a href="%s" class="button">Reset your password</a>                      <!-- 4: resetLink -->
            </p>
            <p>If the button doesn’t work, copy & paste this URL into your browser:</p>
            <p><a href="%s">%s</a></p>                                                  <!-- 5,6: resetLink href + text -->
            <p>If you didn’t request this, or need further assistance, contact support:</p>
            <p style="text-align:center;">
              <a href="%s" class="button">Contact Support</a>                         <!-- 7: supportLink -->
            </p>
          </div>
        </body>
        </html>
            """;

        String html = String.format(
            htmlTemplate,
            resetPassword.getUser().getFirstName(),
            resetPassword.getUser().getLastName(),
            new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                .format(resetPassword.getValidUntil()),
            resetLink,
            resetLink,
            resetLink,
            supportLink
        );

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
            message,
            MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
            StandardCharsets.UTF_8.name()
        );
        helper.setFrom("ticketline.officialcontact@gmail.com");
        helper.setTo(resetPassword.getUser().getEmail());
        helper.setSubject("Reset Forgotten Password");
        helper.setText(html, true);

        mailSender.send(message);
    }




    /**
     * Helper method to escape HTML characters to prevent XSS.
     */
    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    /**
     * Helper method to get MIME type from file extension.
     */
    private String getMimeType(String filetype) {
        if (filetype == null) {
            return "image/jpeg";
        }


        return switch (filetype.toLowerCase()) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            case "bmp" -> "image/bmp";
            default -> "image/jpeg";
        };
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
