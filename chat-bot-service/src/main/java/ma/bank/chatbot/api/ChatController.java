package ma.bank.chatbot.api;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatClient chatClient;
    public ChatController(ChatClient.Builder builder, SyncMcpToolCallbackProvider tools) {
        this.chatClient = builder.defaultToolCallbacks(tools.getToolCallbacks()).build();
    }
    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String answer = chatClient.prompt()
                .system("Tu es l'assistant conversationnel d'une banque. Réponds en français, clairement. " +
                        "Pour les questions sur les bénéficiaires et les virements, utilise les outils MCP de lecture. " +
                        "N'invente jamais de données et ne prétends pas effectuer une opération bancaire.")
                .user(request.message())
                .call().content();
        return new ChatResponse(answer);
    }
    public record ChatRequest(String message) { }
    public record ChatResponse(String answer) { }
}
