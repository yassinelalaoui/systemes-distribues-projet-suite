package ma.glsid.credit.credit;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.*;
import java.util.*;
@RestController
@RequestMapping("/api")
public class CreditController {
 final CreditService service; final CreditRepository repo; final LinkService links;
 public CreditController(CreditService service,CreditRepository repo,LinkService links) { this.service=service;this.repo=repo;this.links=links; }
 public record Submission(long amount,int months) {}
 public record Decision(String status,String reason) {}
 @PostMapping("/requests") public CreditRequest submit(@AuthenticationPrincipal Jwt jwt,@RequestBody Submission body) {
   return service.submit(jwt.getSubject(),body.amount(),body.months(),"ANGULAR");
 }
 @GetMapping("/requests") public List<CreditRequest> mine(@AuthenticationPrincipal Jwt jwt) {
   return repo.findByOwnerOrderBySubmittedAtDesc(jwt.getSubject());
 }
 @GetMapping("/requests/{reference}") public CreditRequest mineByReference(@AuthenticationPrincipal Jwt jwt,@PathVariable String reference) {
   return repo.findById(reference).filter(r->r.owner.equals(jwt.getSubject()))
     .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
 @PostMapping("/telegram/link-code") public Map<String,String> link(@AuthenticationPrincipal Jwt jwt) {
   return Map.of("code",links.issue(jwt.getSubject()));
 }
 @GetMapping("/advisor/requests") public List<CreditRequest> all() { return repo.findAll(); }
 @PostMapping("/advisor/requests/{reference}/decision") public CreditRequest decide(@PathVariable String reference,@RequestBody Decision body) {
   return service.decide(reference,body.status(),body.reason());
 }
 @GetMapping("/advisor/dashboard") public Map<String,Object> dashboard(@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to) {
   var rows=repo.findAll().stream().filter(r->(from==null||!r.submittedAt.isBefore(from))&&(to==null||r.submittedAt.isBefore(to))).toList();
   double avg=rows.stream().filter(r->r.decidedAt!=null).mapToDouble(r->Duration.between(r.submittedAt,r.decidedAt).toMillis()/1000.0).average().orElse(0);
   return Map.of("pending",rows.stream().filter(r->r.status.equals("PENDING")).count(),
     "accepted",rows.stream().filter(r->r.status.equals("ACCEPTED")).count(),
     "refused",rows.stream().filter(r->r.status.equals("REFUSED")).count(),"averageSeconds",avg);
 }
}
