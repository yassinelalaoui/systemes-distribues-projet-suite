package ma.glsid.credit.creditbot;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
@Component
public class McpClient {
 final ObjectMapper json; final HttpClient http=HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
   .connectTimeout(java.time.Duration.ofSeconds(10)).build();
 @Value("${credit.mcp-url:http://localhost:8061/mcp}") String url;
 @Value("${credit.bot-secret}") String secret;
 public McpClient(ObjectMapper json) { this.json=json; }
 private com.fasterxml.jackson.databind.JsonNode send(Map<String,Object> message) throws Exception {
   var req=HttpRequest.newBuilder(URI.create(url)).timeout(java.time.Duration.ofSeconds(45))
     .header("Content-Type","application/json").header("Accept","application/json, text/event-stream")
     .header("X-Bot-Secret",secret).POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(message))).build();
   var response=http.send(req,HttpResponse.BodyHandlers.ofString());
   if(response.statusCode()!=200 && response.statusCode()!=202) throw new IllegalStateException("Service crédit indisponible");
   return response.body().isBlank()?json.createObjectNode():json.readTree(response.body());
 }
 public String call(String name,Map<String,Object> args) {
   try {
     var init=send(Map.of("jsonrpc","2.0","id",1,"method","initialize","params",Map.of(
       "protocolVersion","2025-03-26","capabilities",Map.of(),"clientInfo",Map.of("name","credit-bot","version","1.0"))));
     if(!init.path("result").path("protocolVersion").asText().equals("2025-03-26")) throw new IllegalStateException("Version MCP incompatible");
     var notification=HttpRequest.newBuilder(URI.create(url)).timeout(java.time.Duration.ofSeconds(15))
       .header("Content-Type","application/json").header("X-Bot-Secret",secret)
       .POST(HttpRequest.BodyPublishers.ofString("{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}")).build();
     var acknowledged=http.send(notification,HttpResponse.BodyHandlers.ofInputStream());
     acknowledged.body().close();
     if(acknowledged.statusCode()!=202) throw new IllegalStateException("Notification MCP refusée");
     var result=send(Map.of("jsonrpc","2.0","id",2,"method","tools/call","params",Map.of("name",name,"arguments",args))).path("result");
     if(result.path("isError").asBoolean()) throw new IllegalStateException("Opération refusée");
     return result.path("content").path(0).path("text").asText();
   } catch(Exception e) { throw new IllegalStateException("Impossible de joindre le service crédit ou liaison invalide",e); }
 }
}
