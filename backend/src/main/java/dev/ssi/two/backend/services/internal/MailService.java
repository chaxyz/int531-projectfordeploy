package dev.ssi.two.backend.services.internal;

import dev.ssi.two.backend.dtos.mail.EmailRequest;
import dev.ssi.two.backend.utils.DotEnvUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public void sendMail(EmailRequest emailRequest) throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        String senderEmail = DotEnvUtil.EMAIL;
        String senderName = "ITBKK-SSI-2";
        helper.setFrom(new InternetAddress(senderEmail, senderName));

        helper.setReplyTo(Objects.requireNonNull(DotEnvUtil.NO_REPLY_EMAIL));
        helper.setTo(emailRequest.getTo().trim());
        helper.setSubject(emailRequest.getSubject());
        helper.setText(emailRequest.getBody(), true);

        mailSender.send(mimeMessage);
    }

}
