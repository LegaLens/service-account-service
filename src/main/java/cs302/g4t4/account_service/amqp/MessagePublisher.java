package cs302.g4t4.account_service.amqp;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.util.Map;

@Service
public class MessagePublisher {

    @Value("${rabbitmq.exchange}")
    private String exchange;

    private final RabbitTemplate rabbitTemplate;

    public MessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishAccountDeletedEvent(String userId) {
        Map<String, Object> payload = Map.of(
            // TODO: Determine mapping used by document and users
            // "user_id", userId,
            "timestamp", System.currentTimeMillis()
        );

        String routingKey = "event.account-service.delete";

        rabbitTemplate.convertAndSend(exchange, routingKey, payload);
    }
}
