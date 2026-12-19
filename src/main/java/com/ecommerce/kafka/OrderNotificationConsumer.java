package com.ecommerce.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecommerce.event.OrderPlacedEvent;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class OrderNotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderNotificationConsumer.class);

    @Autowired
    private OrderEmailService orderEmailService;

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

        orderEmailService.sendOrderConfirmationEmail(event);
    }
}
