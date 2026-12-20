package ma.glsid.credit.creditbot;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;
@Service
public class Conversation {
 record Draft(long amount,int months,Instant expires) {}
 final Map<String,Draft> drafts=new ConcurrentHashMap<>();
 final McpClient mcp;
 public Conversation(McpClient mcp) { this.mcp=mcp; }
 public synchronized String reply(String id,String input) {
   String text=input.trim();
   if(text.equals("/status")) return mcp.call("my_requests",Map.of("telegramId",id));
   if(text.startsWith("/link ")) return mcp.call("link_telegram",Map.of("telegramId",id,"code",text.substring(6).trim()));
   if(text.equals("/cancel")) { drafts.remove(id); return "Brouillon annulé."; }
   if(text.equals("/confirm")) {
     Draft d=drafts.remove(id);
     if(d==null||Instant.now().isAfter(d.expires())) return "Aucun brouillon valide.";
     String ref=mcp.call("submit_credit",Map.of("telegramId",id,"amount",d.amount(),"months",d.months(),"confirmed",true));
     return "Demande enregistrée. Référence : "+ref;
   }
   if(text.startsWith("/credit ")) {
     try {
       String[] p=text.split("\s+");
       long amount=Long.parseLong(p[1]); int months=Integer.parseInt(p[2]);
       if(p.length!=3||amount<=0||amount>100000000||months<1||months>360) throw new IllegalArgumentException();
       drafts.put(id,new Draft(amount,months,Instant.now().plusSeconds(300)));
       return "Montant "+amount+", durée "+months+" mois. Confirmez avec /confirm ou annulez avec /cancel.";
     } catch(RuntimeException e) { return "Format attendu : /credit montant durée_en_mois"; }
   }
   return "Commandes : /link code, /credit montant mois, /confirm, /cancel, /status.";
 }
}
