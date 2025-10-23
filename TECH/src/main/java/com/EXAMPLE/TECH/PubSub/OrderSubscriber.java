package com.EXAMPLE.TECH.PubSub;

import com.EXAMPLE.TECH.Repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.subscriber.PubSubSubscriberTemplate;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderSubscriber {

    private final PubSubSubscriberTemplate subscriberTemplate;
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void subscribeToOrders() {
        subscriberTemplate.subscribe("order-sub", this::receiveMessage);
        log.info("✅ Subscribed to subscription 'order-sub'");
    }

    private void receiveMessage(BasicAcknowledgeablePubsubMessage message) {
        try {
            String jsonBody = message.getPubsubMessage().getData().toStringUtf8();

            JsonNode orderNode = objectMapper.readTree(jsonBody);
            log.info("📦 Received ORDER_CREATED message:\n{}", objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(orderNode));

            message.ack();
        } catch (Exception e) {
            log.error("❌ Error processing message: {}", e.getMessage(), e);
        }
    }
}
