package cs302.g4t4.account_service.amqp;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import java.util.Map;

import static cs302.g4t4.account_service.amqp.RabbitMQConfig.exchange;

@Service
public class MessagePublisher {

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "RabbitTemplate is immutable and safe to store directly. Trying to solve this creates circular dependency issues when injecting application context.")
    private final RabbitTemplate rabbitTemplate;

    public MessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishAccountDeletedEvent(String userId) {
        Map<String, Object> payload = Map.of(
            "user_id", userId,
            "timestamp", System.currentTimeMillis()
        );

        String routingKey = "event.account-service.delete";

        rabbitTemplate.convertAndSend(exchange, routingKey, payload);
    }
}
