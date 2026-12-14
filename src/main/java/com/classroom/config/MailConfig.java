package com.classroom.config;

import java.io.InputStream;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class MailConfig {

    private static final Properties mailProps = new Properties();

    static {
        try (InputStream in = MailConfig.class.getClassLoader().getResourceAsStream("mail.properties")) {
            if (in != null) {
                mailProps.load(in);
            }
        } catch (Exception ignored) {
        }
    }

    public static void sendHtmlEmail(String to, String subject, String htmlContent) {
        String host = mailProps.getProperty("mail.host", "smtp.gmail.com");
        String port = mailProps.getProperty("mail.port", "587");
        String username = mailProps.getProperty("mail.username", "naybhonekhant115@gmail.com");
        String password = mailProps.getProperty("mail.password", "dunihsmtdqrqzhwy");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username, "Global Classroom"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject, "UTF-8");
            message.setContent(htmlContent, "text/html; charset=UTF-8");
            Transport.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send OTP email: " + e.getMessage(), e);
        }
    }

    public static String buildOtpEmailHtml(String heading, String description, String otpCode, int expiryMinutes) {
        return "<!DOCTYPE html>"
                + "<html><body style='margin:0;padding:0;background-color:#ffffff;font-family:Inter,Segoe UI,Arial,sans-serif;color:#0f172a;'>"
                + "<table width='100%' cellpadding='0' cellspacing='0' style='background-color:#ffffff;padding:24px 16px;'>"
                + "<tr><td align='center'>"
                + "<table width='100%' cellpadding='0' cellspacing='0' style='max-width:520px;background-color:#ffffff;border:1px solid #e2e8f0;border-radius:12px;overflow:hidden;'>"
                + "<tr><td style='height:4px;background-color:#4f46e5;'></td></tr>"
                + "<tr><td style='padding:28px 32px 12px 32px;'>"
                + "<div style='font-size:11px;font-weight:700;letter-spacing:0.06em;text-transform:uppercase;color:#4f46e5;'>Global Classroom Security</div>"
                + "<h1 style='margin:10px 0 8px 0;font-size:22px;line-height:30px;color:#0f172a;'>" + heading + "</h1>"
                + "<p style='margin:0;font-size:14px;line-height:22px;color:#475569;'>" + description + "</p>"
                + "</td></tr>"
                + "<tr><td style='padding:16px 32px;'>"
                + "<div style='border:1px solid #e2e8f0;border-radius:8px;padding:18px;text-align:center;'>"
                + "<div style='font-size:11px;font-weight:700;letter-spacing:0.08em;text-transform:uppercase;color:#64748b;margin-bottom:6px;'>Your 6-Digit Verification Code</div>"
                + "<div style='font-family:monospace;font-size:32px;font-weight:700;letter-spacing:0.25em;color:#4338ca;'>" + otpCode + "</div>"
                + "</div>"
                + "</td></tr>"
                + "<tr><td style='padding:0 32px 28px 32px;'>"
                + "<p style='margin:0 0 12px 0;font-size:13px;line-height:20px;color:#475569;'>This code will expire in <strong>" + expiryMinutes + " minutes</strong>. For your security, never share this code with anyone.</p>"
                + "<div style='border-top:1px solid #e2e8f0;padding-top:16px;font-size:12px;color:#64748b;'>If you did not request this verification code, you can safely ignore this email.</div>"
                + "</td></tr>"
                + "</table>"
                + "</td></tr></table>"
                + "</body></html>";
    }

}