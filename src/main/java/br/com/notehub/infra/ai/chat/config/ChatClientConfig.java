package br.com.notehub.infra.ai.chat.config;

import br.com.notehub.application.chat.enums.HelpSection;
import br.com.notehub.infra.ai.chat.tools.NoteSearchTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class ChatClientConfig {

    @Bean
    ChatClient chatClient(
            ChatClient.Builder builder,
            NoteSearchTools noteSearchTools,
            @Value("classpath:/prompts/system.st") Resource systemPrompt,
            @Value("classpath:/prompts/help.st") Resource helpContent
    ) throws IOException {
        String help = StreamUtils.copyToString(helpContent.getInputStream(), StandardCharsets.UTF_8);
        return builder
                .defaultSystem(s -> s.text(systemPrompt).param("help", help).param("helpIds", HelpSection.ids()))
                .defaultTools(noteSearchTools)
                .build();
    }

}