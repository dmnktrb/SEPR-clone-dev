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

}
