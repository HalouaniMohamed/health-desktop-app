package tools;

import java.io.File;
import java.io.IOException;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

/**
 * The only class that sends emails. The code was copied in five classes before.
 *
 * @author ALPHA
 */
public final class Mailer {

    private static final Logger LOG = Logger.getLogger(Mailer.class.getName());

    private Mailer() {
    }

    public static boolean isConfigured() {
        return Config.isSet("MAIL_USER", "MAIL_PASSWORD");
    }

    /**
     * Sends a message without blocking the screen. An email is a bonus: if it
     * fails, the booking or the order stays valid, and the log keeps the error.
     */
    public static void sendInBackground(String to, String subject, String text, File attachment) {
        if (!isConfigured()) {
            LOG.info("Email not configured, message not sent: " + subject);
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                send(to, subject, text, attachment);
            } catch (MessagingException | IOException ex) {
                LOG.log(Level.WARNING, "Email not sent: " + subject, ex);
            }
        });
    }

    public static void send(String to, String subject, String text, File attachment)
            throws MessagingException, IOException {
        String user = Config.require("MAIL_USER");
        String password = Config.require("MAIL_PASSWORD");

        Properties properties = new Properties();
        properties.put("mail.smtp.host", Config.get("MAIL_HOST", "smtp.gmail.com"));
        properties.put("mail.smtp.port", Config.get("MAIL_PORT", "587"));
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(user));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject, "UTF-8");

        MimeBodyPart body = new MimeBodyPart();
        body.setText(text, "UTF-8");
        MimeMultipart content = new MimeMultipart(body);
        if (attachment != null) {
            MimeBodyPart file = new MimeBodyPart();
            file.attachFile(attachment);
            content.addBodyPart(file);
        }
        message.setContent(content);
        Transport.send(message);
    }
}
