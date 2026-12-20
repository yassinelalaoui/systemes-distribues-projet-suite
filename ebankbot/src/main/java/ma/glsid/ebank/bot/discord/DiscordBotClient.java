package ma.glsid.ebank.bot.discord;

import jakarta.annotation.PreDestroy;
import ma.glsid.ebank.bot.agent.EbankAgent;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "integrations.discord.enabled", havingValue = "true")
public class DiscordBotClient {
    private final String token;
    private final EbankAgent agent;
    private JDA jda;

    public DiscordBotClient(@Value("${integrations.discord.token}") String token, EbankAgent agent) {
        this.token = token;
        this.agent = agent;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void connect() {
        jda = JDABuilder.createDefault(token)
                .addEventListeners(new ListenerAdapter() {
                    @Override
                    public void onMessageReceived(MessageReceivedEvent event) {
                        Message message = event.getMessage();
                        if (message.getAuthor().isBot() || message.getContentRaw().isBlank()) return;
                        String answer = agent.chat(message.getContentRaw(), "discord-" + event.getChannel().getId());
                        event.getChannel().sendMessage(limit(answer)).queue();
                    }
                })
                .build();
    }

    @PreDestroy
    public void disconnect() {
        if (jda != null) jda.shutdownNow();
    }

    private String limit(String text) {
        if (text == null || text.length() <= 1900) return text == null ? "" : text;
        return text.substring(0, 1897) + "…";
    }
}
