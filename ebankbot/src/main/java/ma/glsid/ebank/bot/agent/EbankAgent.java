package ma.glsid.ebank.bot.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class EbankAgent {
    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant de l'application EBank. Réponds en français, clairement et avec concision.
            Pour toute information sur les clients ou les comptes, utilise les outils métier disponibles.
            Ne prétends jamais qu'une opération a réussi si l'outil ne l'a pas confirmé.
            Si les outils ne fournissent pas l'information, indique que tu ne la connais pas.
            """;

    private final ChatClient chatClient;

    public EbankAgent(ChatClient.Builder builder, ToolCallbackProvider tools, ChatMemory chatMemory) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(tools)
                .build();
    }

    public String chat(String query, String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String query, String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }
}
