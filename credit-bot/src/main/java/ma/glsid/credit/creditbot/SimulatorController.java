package ma.glsid.credit.creditbot;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** Local demonstration only. Real Telegram updates use TelegramAdapter. */
@RestController
@ConditionalOnProperty(name="credit.simulator-enabled",havingValue="true")
public class SimulatorController {
    final Conversation conversation;
    @Value("${credit.bot-secret}") String secret;
    public SimulatorController(Conversation conversation) { this.conversation=conversation; }
    public record Message(String telegramId,String text) {}
    @PostMapping("/simulate")
    public String simulate(@RequestHeader(value="X-Bot-Secret",defaultValue="") String supplied,@RequestBody Message message) {
        if(!MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return conversation.reply(message.telegramId(),message.text());
    }
}
