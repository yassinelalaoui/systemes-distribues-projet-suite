package ma.glsid.credit.notification;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.List;
@RestController
public class NotificationController {
 final NotificationRepository repo;
 public NotificationController(NotificationRepository repo) { this.repo=repo; }
 @GetMapping("/api/notifications") public List<Notification> mine(@AuthenticationPrincipal Jwt jwt) {
   return repo.findByOwnerOrderByReceivedAtDesc(jwt.getSubject());
 }
}
