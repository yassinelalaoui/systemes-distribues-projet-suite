package ma.glsid.credit.credit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.security.SecureRandom;
@Service
public class LinkService {
 final LinkRepository repo; final SecureRandom random=new SecureRandom();
 public LinkService(LinkRepository repo) { this.repo=repo; }
 @Transactional public String issue(String owner) {
   var link=repo.findById(owner).orElseGet(()->new TelegramLink(owner));
   byte[] bytes=new byte[18]; random.nextBytes(bytes);
   link.code=java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
   link.expires=Instant.now().plusSeconds(300); repo.save(link); return link.code;
 }
 @Transactional public void bind(String code,String id) {
   if(id==null||!id.matches("[0-9]{1,20}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
   var link=repo.findByCode(code).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
   if(link.expires==null||Instant.now().isAfter(link.expires)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
   var existing=repo.findByTelegramId(id);
   if(existing.isPresent()&&!existing.get().owner.equals(link.owner)) throw new ResponseStatusException(HttpStatus.CONFLICT);
   link.telegramId=id; link.code=null; link.expires=null; repo.save(link);
 }
 public String owner(String id) {
   return repo.findByTelegramId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED)).owner;
 }
}
