package com.ecommerce.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaTopicConfig {

    @Value("${app.kafka.order-topic:velmora-orders}")
    private String orderTopic;

    @Bean
    public NewTopic velmoraOrdersTopic() {
        return TopicBuilder.name(orderTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public static BeanPostProcessor kafkaPemNormalizer() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
                if (bean instanceof KafkaProperties props) {
                    String pem = props.getProperties().get("ssl.truststore.certificates");
                    if (pem != null && !pem.isBlank()) {
                        String normalized = normalizePem(pem);
                        props.getProperties().put("ssl.truststore.certificates", normalized);
                    }
                }
                return bean;
            }
        };
    }

    private static String normalizePem(String raw) {
        String cleaned = raw.replace("\\n", "\n").trim();
        if (cleaned.contains("\n")) {
            return cleaned;
        }
        // Render single-line env vars flatten newlines into spaces; restore standard 64-char PEM lines
        String begin = "-----BEGIN CERTIFICATE-----";
        String end = "-----END CERTIFICATE-----";
        if (cleaned.contains(begin) && cleaned.contains(end)) {
            String body = cleaned.replace(begin, "").replace(end, "").replaceAll("\\s+", "");
            StringBuilder sb = new StringBuilder(begin).append("\n");
            for (int i = 0; i < body.length(); i += 64) {
                sb.append(body, i, Math.min(i + 64, body.length())).append("\n");
            }
            sb.append(end);
            return sb.toString();
        }
        return cleaned;
    }
}
