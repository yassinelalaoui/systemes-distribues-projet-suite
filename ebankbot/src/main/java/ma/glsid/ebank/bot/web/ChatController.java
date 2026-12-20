package ma.glsid.ebank.bot.web;

import ma.glsid.ebank.bot.agent.EbankAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {
    private final EbankAgent agent;

    public ChatController(EbankAgent agent) {
        this.agent = agent;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(name = "query", defaultValue = "Bonjour") String query,
                       @RequestParam(name = "conversationId", defaultValue = "web-default") String conversationId) {
        return agent.chat(query, conversationId);
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> stream(@RequestParam(name = "query") String query,
                                                 @RequestParam(name = "conversationId", defaultValue = "web-default") String conversationId) {
        return agent.stream(query, conversationId).map(text -> ServerSentEvent.builder(text).build());
    }
}
