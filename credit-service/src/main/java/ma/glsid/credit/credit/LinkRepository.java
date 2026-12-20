package ma.glsid.credit.credit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface LinkRepository extends JpaRepository<TelegramLink,String> {
 Optional<TelegramLink> findByCode(String code);
 Optional<TelegramLink> findByTelegramId(String telegramId);
}
