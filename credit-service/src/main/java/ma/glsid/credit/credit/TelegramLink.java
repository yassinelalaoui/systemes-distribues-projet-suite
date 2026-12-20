package ma.glsid.credit.credit;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class TelegramLink {
 @Id public String owner;
 @Column(unique=true) public String telegramId;
 @Column(unique=true) public String code;
 public Instant expires;
 protected TelegramLink() {}
 public TelegramLink(String owner) { this.owner=owner; }
}
