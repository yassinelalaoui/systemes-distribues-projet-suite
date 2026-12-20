package ma.glsid.credit.notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification,String> {
 List<Notification> findByOwnerOrderByReceivedAtDesc(String owner);
}
