package com.ecommerce.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.ecommerce.event.OrderPlacedEvent;

import jakarta.mail.internet.MimeMessage;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class OrderNotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderNotificationConsumer.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @KafkaListener(
        topics = "${app.kafka.order-topic:velmora-orders}",
        groupId = "${spring.kafka.consumer.group-id:velmora-notification-group}"
    )
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("[KAFKA CONSUMER] Received OrderPlacedEvent -> Order #{}, Customer: {} ({}), Amount: ₹{}, Payment: {}",
                event.getOrderId(),
                event.getCustomerName(),
                event.getCustomerEmail(),
                event.getTotalAmount(),
                event.getPaymentMethod());

        if (mailSender != null && mailFrom != null && !mailFrom.isBlank() && event.getCustomerEmail() != null) {
            try {
                MimeMessage mimeMessage = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
                helper.setFrom(mailFrom);
                helper.setTo(event.getCustomerEmail());
                helper.setSubject("VELMORA Order Confirmed — #VEL-" + event.getOrderId());
                helper.setText(buildOrderEmailHtml(event), true);

                mailSender.send(mimeMessage);
                log.info("[KAFKA CONSUMER] HTML confirmation email sent to {}", event.getCustomerEmail());
            } catch (Exception e) {
                log.warn("[KAFKA CONSUMER] Could not send email for Order #{}: {}",
                        event.getOrderId(), e.getMessage());
            }
        } else {
            log.info("[KAFKA CONSUMER] SMTP not configured — async notification logged for Order #{} ({})",
                    event.getOrderId(), event.getCustomerEmail());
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
