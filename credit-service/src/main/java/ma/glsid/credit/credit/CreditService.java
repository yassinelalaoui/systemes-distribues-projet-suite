package ma.glsid.credit.credit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.*;
@Service
public class CreditService {
 final CreditRepository repo;
 final OutboxRepository outbox;
 final ObjectMapper json;
 public String listFor(String owner) {
   return repo.findByOwnerOrderBySubmittedAtDesc(owner).stream()
     .map(r->r.reference+" : "+r.status).collect(java.util.stream.Collectors.joining("\n","Demandes :\n",""));
 }
 public CreditService(CreditRepository repo,OutboxRepository outbox,ObjectMapper json) { this.repo=repo; this.outbox=outbox; this.json=json; }
 @Transactional public CreditRequest submit(String owner,long amount,int months,String channel) {
   if(owner==null || owner.isBlank() || amount<=0 || amount>100000000 || months<1 || months>360)
     throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Montant ou durée invalide");
   var r=repo.save(new CreditRequest(owner,amount,months,channel)); event(r,"CREATED"); return r;
 }
 @Transactional public CreditRequest decide(String reference,String decision,String reason) {
   var r=repo.findById(reference).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
   if(!"PENDING".equals(r.status)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Demande déjà traitée");
   if(!Set.of("ACCEPTED","REFUSED").contains(decision) || reason==null || reason.isBlank() || reason.length()>500)
     throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Décision et motif requis");
   r.status=decision; r.reason=reason; r.decidedAt=Instant.now(); event(r,"DECIDED"); return r;
 }
 void event(CreditRequest r,String type) {
   String id=UUID.randomUUID().toString();
   try {
     String payload=json.writeValueAsString(Map.of("eventId",id,"type",type,"reference",r.reference,
       "owner",r.owner,"status",r.status,"occurredAt",Instant.now().toString(),"channel",r.channel));
     outbox.save(new Outbox(id,r.reference,payload));
   } catch(Exception e) { throw new IllegalStateException(e); }
 }
}
