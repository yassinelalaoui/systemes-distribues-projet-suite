package ma.glsid.credit.notification;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class Notification {
 @Id public String eventId;
 public String owner;
 public String reference;
 public String status;
 public Instant receivedAt;
 protected Notification() {}
 public Notification(String eventId,String owner,String reference,String status) {
   this.eventId=eventId; this.owner=owner;this.reference=reference;this.status=status;this.receivedAt=Instant.now();
 }
}
