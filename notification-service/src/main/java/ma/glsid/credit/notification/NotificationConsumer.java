package ma.glsid.credit.notification;
import org.springframework.stereotype.Service;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
@Service
public class NotificationConsumer {
 final NotificationRepository repo; final ObjectMapper json;
 public NotificationConsumer(NotificationRepository repo,ObjectMapper json) { this.repo=repo;this.json=json; }
 @KafkaListener(topics="${credit.topic}",groupId="credit-notifications")
 @Transactional public void consume(String value) throws Exception {
   var event=json.readTree(value);
   if(!"DECIDED".equals(event.path("type").asText())) return;
   String id=event.path("eventId").asText();
   if(id.isBlank()) throw new IllegalArgumentException("Identifiant événement absent");
   if(!repo.existsById(id)) repo.save(new Notification(id,event.path("owner").asText(),event.path("reference").asText(),event.path("status").asText()));
 }
}
