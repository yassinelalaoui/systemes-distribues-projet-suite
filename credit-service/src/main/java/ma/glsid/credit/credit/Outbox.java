package ma.glsid.credit.credit;
import jakarta.persistence.*;
@Entity
public class Outbox {
 @Id public String id;
 public String reference;
 @Column(length=4000) public String payload;
 public boolean sent;
 protected Outbox() {}
 public Outbox(String id,String reference,String payload) { this.id=id; this.reference=reference; this.payload=payload; }
}
