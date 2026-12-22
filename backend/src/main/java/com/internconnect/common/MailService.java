package com.internconnect.common;

import com.internconnect.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final JavaMailSender mailSender;
    private final AppProperties props;

    public MailService(JavaMailSender mailSender, AppProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    /**
     * Returns false when delivery is not configured or fails. OTP issuance checks this
     * result so an undelivered code is never reported as successfully dispatched.
     */
    public boolean sendEmail(String to, String subject, String body) {
        if (!props.getMail().isEnabled()) {
            log.warn("Email delivery disabled; message not sent (recipient={}, subject={})", to, subject);
            return false;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(props.getMail().getFrom());
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            return true;
        } catch (Exception ex) {
            // Do not log the message body: it may contain an OTP or other sensitive data.
            log.error("Failed to send email to {} subject={}", to, subject, ex);
            return false;
        }
    }
}
