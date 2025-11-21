package utilities;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.io.OutputStream;

import org.apache.commons.mail.Email;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;

/**
 * AlertManager:
 * -------------------------
 * - Sends Slack alert via webhook
 * - Sends Email alert via SMTP
 * - Used when search_product response is slow
 */
public class AlertManager {

    // --------- SLACK ALERT ----------
    public static void sendSlackAlert(String webhookUrl, String message) {

        if (webhookUrl == null || webhookUrl.trim().isEmpty()) {
            System.out.println("Slack webhook not set.");
            return;
        }

        try {
            URL url = new URL(webhookUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.addRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String payload = "{\"text\": \"" + message.replace("\"", "\\\"") + "\"}";
            byte[] out = payload.getBytes(StandardCharsets.UTF_8);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(out);
            }

            System.out.println("Slack alert sent. Response: " + conn.getResponseCode());

        } catch (Exception e) {
            System.out.println("Slack alert failed: " + e.getMessage());
        }
    }


    // --------- EMAIL ALERT ----------
    public static void sendEmailAlert(
            String host, int port,
            String username, String password,
            String from, String to,
            boolean sslOn,
            String subject, String message) {

        try {
            Email email = new SimpleEmail();

            email.setHostName(host);
            email.setSmtpPort(port);
            email.setAuthentication(username, password);
            email.setSSLOnConnect(sslOn);

            email.setFrom(from);
            email.setSubject(subject);
            email.setMsg(message);
            email.addTo(to);

            email.send();

        } catch (EmailException e) {
            System.out.println("Email alert failed: " + e.getMessage());
        }
    }
}