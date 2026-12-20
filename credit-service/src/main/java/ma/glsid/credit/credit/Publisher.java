package ma.glsid.credit.credit;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.TimeUnit;
@Component
public class Publisher {
 final OutboxRepository repo; final KafkaTemplate<String,String> kafka;
 @Value("${credit.topic}") String topic;
 public Publisher(OutboxRepository repo,KafkaTemplate<String,String> kafka) { this.repo=repo; this.kafka=kafka; }
 @Scheduled(fixedDelay=2000) @Transactional public void publish() {
   for(var item:repo.findTop100BySentFalse()) {
     try { kafka.send(topic,item.reference,item.payload).get(5,TimeUnit.SECONDS); item.sent=true; }
     catch(Exception e) { break; }
   }
 }
}
