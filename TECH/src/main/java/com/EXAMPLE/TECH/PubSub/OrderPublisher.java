package com.EXAMPLE.TECH.PubSub;

import com.EXAMPLE.TECH.Entity.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderPublisher {

    private final PubSubTemplate pubSubTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Publishes an ORDER_CREATED event to the Pub/Sub topic
     */
    public void publishOrderCreated(Order order) {
        String topicName = "order-notification"; // Your Pub/Sub topic name

        try {
            // Convert the order object to JSON
            String orderJson = objectMapper.writeValueAsString(order);

            // Publish asynchronously
            ApiFuture<String> future = (ApiFuture<String>) pubSubTemplate.publish(topicName, orderJson);

            // Add callback to handle success/failure
            ApiFutures.addCallback(
                    future,
                    new ApiFutureCallback<>() {
                        @Override
                        public void onSuccess(String messageId) {
                            log.info("✅ Published ORDER_CREATED event for {} with messageId={}",
                                    order.getLogisticOrderId(), messageId);
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            log.error("❌ Failed to publish ORDER_CREATED event for {}: {}",
                                    order.getLogisticOrderId(), t.getMessage(), t);
                        }
                    },
                    Runnable::run
            );

        } catch (Exception e) {
            log.error("🔥 Exception while publishing ORDER_CREATED event: {}", e.getMessage(), e);
        }
    }
}
