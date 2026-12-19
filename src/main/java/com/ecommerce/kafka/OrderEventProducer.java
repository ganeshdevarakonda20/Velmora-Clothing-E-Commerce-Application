package com.ecommerce.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce.event.OrderPlacedEvent;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    @Autowired
    private KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @Value("${app.kafka.order-topic:velmora-orders}")
    private String orderTopic;

    public void publishOrderPlaced(OrderPlacedEvent event) {
        try {
            String key = String.valueOf(event.getOrderId());
            kafkaTemplate.send(orderTopic, key, event).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.warn("Failed to publish OrderPlacedEvent for Order #{} to Kafka: {}",
                            event.getOrderId(), ex.getMessage());
                } else {
                    log.info("[KAFKA PRODUCER] Published OrderPlacedEvent for Order #{} to topic '{}' (partition={}, offset={})",
                            event.getOrderId(),
                            orderTopic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        } catch (Exception ex) {
            log.warn("Kafka publish skipped for Order #{}: {}", event.getOrderId(), ex.getMessage());
        }
    }
}
