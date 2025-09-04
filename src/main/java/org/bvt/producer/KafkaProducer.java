package org.bvt.producer;

import org.bvt.dto.ResultDto;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;


import java.util.concurrent.CompletableFuture;

@Component
public class KafkaProducer {

    private final KafkaTemplate<String, ResultDto> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, ResultDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic, String key, ResultDto message) {
        CompletableFuture<SendResult<String, ResultDto>> future = kafkaTemplate.send(topic, key, message);

        future.whenComplete((sendResult, ex) -> {
                System.out.println("Message with the key " + sendResult.getProducerRecord().key() +
                        " sent successfully to partition: " + sendResult.getRecordMetadata().partition());
        }).exceptionally(ex -> {
            System.err.println("Failed to send message: " + ex.getMessage());
            return null;
        });
    }
}