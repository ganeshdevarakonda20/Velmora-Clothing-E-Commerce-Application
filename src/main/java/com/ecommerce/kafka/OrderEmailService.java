package com.ecommerce.kafka;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.ecommerce.event.OrderPlacedEvent;

import jakarta.mail.internet.MimeMessage;

@Service
public class OrderEmailService {

    private static final Logger log = LoggerFactory.getLogger(OrderEmailService.class);
    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @Value("${app.brevo.api-key:}")
    private String brevoApiKey;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public void sendOrderConfirmationEmail(OrderPlacedEvent event) {
        if (event.getCustomerEmail() == null || event.getCustomerEmail().isBlank()) {
            log.warn("[EMAIL SERVICE] No customer email found for Order #{}", event.getOrderId());
            return;
        }

        String subject = "VELMORA Order Confirmed — #VEL-" + event.getOrderId();
        String htmlContent = buildOrderEmailHtml(event);

        // 1. Prefer Brevo HTTPS API (port 443) if BREVO_API_KEY is configured (works on Render!)
        if (brevoApiKey != null && !brevoApiKey.isBlank() && mailFrom != null && !mailFrom.isBlank()) {
            sendViaBrevoHttps(event, subject, htmlContent);
            return;
        }

        // 2. Fallback to Gmail SMTP (works locally!)
        if (mailSender != null && mailFrom != null && !mailFrom.isBlank()) {
            try {
                MimeMessage mimeMessage = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
                helper.setFrom(mailFrom);
                helper.setTo(event.getCustomerEmail());
                helper.setSubject(subject);
                helper.setText(htmlContent, true);

                mailSender.send(mimeMessage);
                log.info("[EMAIL SERVICE] HTML confirmation email sent via SMTP to {} for Order #{}",
                        event.getCustomerEmail(), event.getOrderId());
            } catch (Exception e) {
                log.warn("[EMAIL SERVICE] Could not send email via SMTP for Order #{}: {}",
                        event.getOrderId(), e.getMessage());
            }
        } else {
            log.info("[EMAIL SERVICE] Email not configured — async notification logged for Order #{} ({})",
                    event.getOrderId(), event.getCustomerEmail());
        }
    }

    private void sendViaBrevoHttps(OrderPlacedEvent event, String subject, String htmlContent) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("sender", new JSONObject()
                    .put("name", "Team VELMORA")
                    .put("email", mailFrom));
            payload.put("to", new JSONArray()
                    .put(new JSONObject()
                            .put("email", event.getCustomerEmail())
                            .put("name", event.getCustomerName() != null ? event.getCustomerName() : "Customer")));
            payload.put("subject", subject);
            payload.put("htmlContent", htmlContent);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BREVO_API_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("accept", "application/json")
                    .header("content-type", "application/json")
                    .header("api-key", brevoApiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("[EMAIL SERVICE] HTML confirmation email sent via Brevo HTTPS to {} for Order #{}",
                        event.getCustomerEmail(), event.getOrderId());
            } else {
                log.warn("[EMAIL SERVICE] Brevo returned status {} for Order #{}: {}",
                        response.statusCode(), event.getOrderId(), response.body());
            }
        } catch (Exception e) {
            log.warn("[EMAIL SERVICE] Could not send email via Brevo for Order #{}: {}",
                    event.getOrderId(), e.getMessage());
        }
    }

    private String buildOrderEmailHtml(OrderPlacedEvent event) {
        StringBuilder itemsHtml = new StringBuilder();
        if (event.getItems() != null && !event.getItems().isEmpty()) {
            for (OrderPlacedEvent.OrderItemSummary item : event.getItems()) {
                String imgTag = (item.getImageUrl() != null && !item.getImageUrl().isBlank())
                        ? "<img src=\"" + escapeHtml(item.getImageUrl()) + "\" alt=\"" + escapeHtml(item.getProductName())
                          + "\" width=\"64\" height=\"64\" style=\"width:64px;height:64px;object-fit:cover;border-radius:8px;display:block;border:1px solid #e5e7eb;\" />"
                        : "";
                itemsHtml.append("<tr>")
                        .append("<td style=\"padding:10px 12px 10px 0;vertical-align:top;width:72px;\">").append(imgTag).append("</td>")
                        .append("<td style=\"padding:10px 0;vertical-align:middle;\">")
                        .append("<div style=\"font-weight:700;color:#111827;font-size:14px;\">").append(escapeHtml(item.getProductName())).append("</div>")
                        .append("<div style=\"color:#6b7280;font-size:13px;margin-top:3px;\">Qty: ").append(item.getQuantity())
                        .append(" &bull; &#8377;").append(String.format("%.2f", item.getPrice())).append("</div>")
                        .append("</td>")
                        .append("</tr>");
            }
        }

        return "<div style=\"font-family:Arial,sans-serif;max-width:560px;margin:0 auto;padding:24px;color:#1f2937;background:#ffffff;border:1px solid #e5e7eb;border-radius:12px;\">"
                + "<p style=\"font-size:15px;margin:0 0 12px;\">Hi " + escapeHtml(event.getCustomerName()) + ",</p>"
                + "<p style=\"font-size:15px;line-height:1.5;margin:0 0 16px;\">Thank you for shopping with <strong>VELMORA</strong>! Your order <strong>#VEL-" + event.getOrderId() + "</strong> has been confirmed.</p>"
                + (itemsHtml.length() > 0
                    ? "<table style=\"width:100%;border-collapse:collapse;margin:12px 0;border-top:1px solid #e5e7eb;border-bottom:1px solid #e5e7eb;\">" + itemsHtml + "</table>"
                    : "")
                + "<div style=\"background:#f9fafb;padding:14px 16px;border-radius:8px;margin:16px 0;font-size:14px;line-height:1.7;\">"
                + "<div><strong>Total Amount:</strong> &#8377;" + String.format("%.2f", event.getTotalAmount()) + "</div>"
                + "<div><strong>Payment Method:</strong> " + escapeHtml(event.getPaymentMethod()) + "</div>"
                + "<div><strong>Shipping Address:</strong> " + escapeHtml(event.getShippingAddress()) + "</div>"
                + "</div>"
                + "<p style=\"font-size:14px;margin:0 0 16px;\">We will notify you once your items are shipped.</p>"
                + "<p style=\"font-size:14px;font-weight:700;margin:0 0 18px;\">Team VELMORA</p>"
                + "<div style=\"border-top:1px dashed #d1d5db;padding-top:14px;font-size:13px;color:#4b5563;line-height:1.55;\">"
                + "&#128230; <strong>Plot twist:</strong> Your outfit isn&#39;t actually on a truck &#128516;. "
                + "This is a portfolio &amp; system-design project I&#39;m upgrading to production-level architecture&mdash;built to test real payments, caching, and event-driven emails, not physical shipping."
                + "</div>"
                + "</div>";
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
