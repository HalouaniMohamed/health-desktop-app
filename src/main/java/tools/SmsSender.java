package tools;

import com.twilio.Twilio;
import com.twilio.exception.TwilioException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Sends an SMS with Twilio. Without the Twilio variables, it only writes a line
 * in the log.
 *
 * @author Mongi
 */
public final class SmsSender {

    private static final Logger LOG = Logger.getLogger(SmsSender.class.getName());

    private SmsSender() {
    }

    public static void sendInBackground(String text) {
        if (!Config.isSet("TWILIO_ACCOUNT_SID", "TWILIO_AUTH_TOKEN", "SMS_FROM", "SMS_TO")) {
            LOG.info("SMS not configured, message not sent");
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                Twilio.init(Config.require("TWILIO_ACCOUNT_SID"), Config.require("TWILIO_AUTH_TOKEN"));
                Message.creator(new PhoneNumber(Config.require("SMS_TO")),
                        new PhoneNumber(Config.require("SMS_FROM")), text).create();
            } catch (TwilioException ex) {
                LOG.log(Level.WARNING, "SMS not sent", ex);
            }
        });
    }
}
