package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.config.UrlUtil;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.EmailServiceImpl;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceUnitTest {

    @Mock
    private JavaMailSender javaMailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @Test
    void testSendEmail_shouldSendSimpleTextEmail() {
        SimpleMailMessage expectedMessage = new SimpleMailMessage();
        expectedMessage.setTo("test@example.com");
        expectedMessage.setFrom("ticketline.officialcontact@gmail.com");
        expectedMessage.setSubject("Test Subject");
        expectedMessage.setText("Test Body");

        emailService.sendEmail("test@example.com", "Test Subject", "Test Body");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(messageCaptor.capture());

        SimpleMailMessage actualMessage = messageCaptor.getValue();
        assertAll(
            () -> assertEquals("test@example.com", Objects.requireNonNull(actualMessage.getTo())[0]),
            () -> assertEquals("Test Subject", actualMessage.getSubject()),
            () -> assertEquals("Test Body", actualMessage.getText())
        );
    }

    @Test
    void testSendRegistrationEmailAsHtml_sendsMailWithCorrectSubject() throws MessagingException {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);

        try (MockedStatic<UrlUtil> u = Mockito.mockStatic(UrlUtil.class)) {
            u.when(() -> UrlUtil.getOrigin(any(HttpServletRequest.class)))
                .thenReturn("http://localhost");

            emailService.sendRegistrationEmailAsHtml("html@example.com", "Welcome", "John Doe");
        }

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(javaMailSender).send(captor.capture());

        MimeMessage capturedMessage = captor.getValue();
        assertEquals("Welcome", capturedMessage.getSubject());
    }

}
