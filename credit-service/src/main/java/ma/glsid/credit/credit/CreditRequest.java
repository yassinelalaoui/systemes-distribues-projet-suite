package ma.glsid.credit.credit;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class CreditRequest {
 @Id public String reference;
 public String owner;
 public long amount;
 public int months;
 public String channel;
 public String status;
 public String reason;
 public Instant submittedAt;
 public Instant decidedAt;
 @Version public long version;
 protected CreditRequest() {}
 public CreditRequest(String owner,long amount,int months,String channel) {
   this.reference=java.util.UUID.randomUUID().toString(); this.owner=owner;
   this.amount=amount; this.months=months; this.channel=channel;
   this.status="PENDING"; this.submittedAt=Instant.now();
 }
}
