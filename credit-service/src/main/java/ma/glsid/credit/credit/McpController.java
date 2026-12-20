package ma.glsid.credit.credit;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
@RestController
public class McpController {
 final CreditService credit; final LinkService links;
 public McpController(CreditService credit,LinkService links) { this.credit=credit;this.links=links; }
 @PostMapping("/mcp") public org.springframework.http.ResponseEntity<?> rpc(@RequestBody JsonNode req) {
   String method=req.path("method").asText(); var id=req.get("id");
   if(id==null) return org.springframework.http.ResponseEntity.accepted().contentLength(0).build();
   Object result;
   try {
     if(method.equals("initialize")) result=Map.of("protocolVersion","2025-03-26","capabilities",Map.of("tools",Map.of()),"serverInfo",Map.of("name","credit-mcp","version","1.0"));
     else if(method.equals("tools/list")) result=Map.of("tools",List.of(
       tool("my_requests",Map.of("telegramId",Map.of("type","string")),List.of("telegramId")),
       tool("link_telegram",Map.of("code",Map.of("type","string"),"telegramId",Map.of("type","string")),List.of("code","telegramId")),
       tool("submit_credit",Map.of("telegramId",Map.of("type","string"),"amount",Map.of("type","integer"),"months",Map.of("type","integer"),"confirmed",Map.of("type","boolean")),List.of("telegramId","amount","months","confirmed"))));
     else if(method.equals("tools/call")) {
       var params=req.path("params"); var args=params.path("arguments"); String name=params.path("name").asText(); String value;
       if(name.equals("my_requests")) {
         var owner=links.owner(args.path("telegramId").asText());
         value=credit.listFor(owner);
       }
       else if(name.equals("link_telegram")) { links.bind(args.path("code").asText(),args.path("telegramId").asText()); value="Compte associé"; }
       else if(name.equals("submit_credit") && args.path("confirmed").asBoolean(false)) {
         var r=credit.submit(links.owner(args.path("telegramId").asText()),args.path("amount").asLong(),args.path("months").asInt(),"TELEGRAM"); value=r.reference;
       } else throw new IllegalArgumentException("Confirmation requise ou outil inconnu");
       result=Map.of("content",List.of(Map.of("type","text","text",value)));
     } else throw new IllegalArgumentException("Méthode inconnue");
     return org.springframework.http.ResponseEntity.ok(Map.of("jsonrpc","2.0","id",id,"result",result));
   } catch(RuntimeException e) {
     return org.springframework.http.ResponseEntity.ok(Map.of("jsonrpc","2.0","id",id,"result",Map.of("isError",true,"content",List.of(Map.of("type","text","text","Opération refusée. Vérifiez la liaison et les données.")))));
   }
 }
 Object tool(String name,Map<String,Object> properties,List<String> required) {
   return Map.of("name",name,"description",name,"inputSchema",Map.of("type","object","properties",properties,"required",required));
 }
}
