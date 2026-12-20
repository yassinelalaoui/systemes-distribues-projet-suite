package ma.glsid.ebank.bot.telegram;

import ma.glsid.ebank.bot.agent.EbankAgent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@ConditionalOnProperty(name = "integrations.telegram.enabled", havingValue = "true")
public class EbankTelegramBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {
    private final String token;
    private final TelegramClient telegramClient;
    private final EbankAgent agent;

    public EbankTelegramBot(@Value("${integrations.telegram.token}") String token, EbankAgent agent) {
        this.token = token;
        this.telegramClient = new OkHttpTelegramClient(token);
        this.agent = agent;
    }

    @Override
    public String getBotToken() { return token; }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() { return this; }

    @Override
    public void consume(Update update) {
        if (update == null || !update.hasMessage() || !update.getMessage().hasText()) return;
        long chatId = update.getMessage().getChatId();
        String query = update.getMessage().getText();
        try {
            String answer = agent.chat(query, "telegram-" + chatId);
            telegramClient.execute(SendMessage.builder().chatId(chatId).text(limit(answer)).build());
        } catch (TelegramApiException exception) {
            throw new IllegalStateException("Unable to send the Telegram response", exception);
        }
    }

    private String limit(String text) {
        if (text == null || text.length() <= 4000) return text == null ? "" : text;
        return text.substring(0, 3997) + "…";
    }
}
