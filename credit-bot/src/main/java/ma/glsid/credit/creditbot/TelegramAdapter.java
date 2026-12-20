package ma.glsid.credit.creditbot;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
@Component
@ConditionalOnProperty(name="telegram.enabled",havingValue="true")
public class TelegramAdapter implements SpringLongPollingBot,LongPollingSingleThreadUpdateConsumer {
 final String token; final OkHttpTelegramClient client; final Conversation conversation;
 public TelegramAdapter(@Value("${telegram.token}") String token,Conversation conversation) {
   this.token=token;this.client=new OkHttpTelegramClient(token);this.conversation=conversation;
 }
 public String getBotToken() { return token; }
 public LongPollingUpdateConsumer getUpdatesConsumer() { return this; }
 public void consume(Update update) {
   if(!update.hasMessage()||!update.getMessage().hasText()||!update.getMessage().getChat().isUserChat()) return;
   var m=update.getMessage(); String answer;
   try { answer=conversation.reply(m.getFrom().getId().toString(),m.getText()); }
   catch(RuntimeException e) { answer="Opération impossible. Vérifiez la liaison ou réessayez plus tard."; }
   try { client.execute(SendMessage.builder().chatId(m.getChatId()).text(answer).build()); }
   catch(Exception e) { org.slf4j.LoggerFactory.getLogger(getClass()).warn("Envoi Telegram impossible"); }
 }
}
