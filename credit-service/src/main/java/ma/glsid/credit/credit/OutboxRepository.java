package ma.glsid.credit.credit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OutboxRepository extends JpaRepository<Outbox,String> {
 List<Outbox> findTop100BySentFalse();
}
