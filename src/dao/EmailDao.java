package dao;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/** Sends application email through Gmail SMTP using environment-provided credentials. */
public final class EmailDao {

    private EmailDao() {
    }

    public static String send(String to, String subject, String body) {
        String username = System.getenv("GATI_SMTP_USERNAME");
        String password = System.getenv("GATI_SMTP_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return "SMTP credentials are not configured.";
        }
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(System.getenv().getOrDefault("GATI_SMTP_FROM", username)));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject, "UTF-8");
            message.setText(body, "UTF-8");
            Transport.send(message);
            return null;
        } catch (MessagingException e) {
            return "Could not send email: " + e.getMessage();
        }
    }
}
