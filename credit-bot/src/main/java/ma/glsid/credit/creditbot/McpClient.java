package ma.glsid.credit.creditbot;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
@Component
public class McpClient {
 final ObjectMapper json; final HttpClient http=HttpClient.newHttpClient();
 @Value("${credit.mcp-url:http://localhost:8061/mcp}") String url;
 @Value("${credit.bot-secret}") String secret;
 public McpClient(ObjectMapper json) { this.json=json; }
 public String call(String name,Map<String,Object> args) {
   try {
     var body=json.writeValueAsString(Map.of("jsonrpc","2.0","id",1,"method","tools/call","params",Map.of("name",name,"arguments",args)));
     var req=HttpRequest.newBuilder(URI.create(url)).timeout(java.time.Duration.ofSeconds(8))
       .header("Content-Type","application/json").header("X-Bot-Secret",secret).POST(HttpRequest.BodyPublishers.ofString(body)).build();
     var response=http.send(req,HttpResponse.BodyHandlers.ofString());
     if(response.statusCode()!=200) throw new IllegalStateException("Service crédit indisponible");
     var result=json.readTree(response.body()).path("result");
     if(result.path("isError").asBoolean()) throw new IllegalStateException("Opération refusée");
     return result.path("content").path(0).path("text").asText();
   } catch(Exception e) { throw new IllegalStateException("Impossible de joindre le service crédit ou liaison invalide",e); }
 }
}
