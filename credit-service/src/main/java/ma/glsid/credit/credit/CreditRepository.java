package ma.glsid.credit.credit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CreditRepository extends JpaRepository<CreditRequest,String> {
 List<CreditRequest> findByOwnerOrderBySubmittedAtDesc(String owner);
}
