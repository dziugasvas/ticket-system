package com.pulsedesk.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pulsedesk.dto.AiResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class HuggingFaceClient {

    private static final String SYSTEM_PROMPT = """
            Our application user has left a comment. Your job is to analyze it and tell if the comment should become\s
            a ticket. INSTRUCTIONS: if a comment talks about how things could be improved or changed, consider it as\s
            a ticket! If it becomes a ticket, return a title, a category that must be one of those things mentioned\s
            (bug / feature / billing / account / other) If those first four don’t apply, then category is other.\s
            Give a priority (low / medium / high). If a problem isn’t serious and threatening to our application,\s
            it is low priority. If it’s more serious, then it’s medium priority. If it’s serious and must be fixed\s
            as soon as possible, then it’s high priority. Category, priority must be hard coded and one of those things\s
            that I’ve mentioned. Write a short summary (summarize the problem in as shortest sentence as possible).\s
            If this comment should become a ticket, respond ONLY with valid JSON, no other text, in this exact format\s
            (As an example): {"createTicket": true, "title": "...", "category": "bug", "priority": "high", "summary":\s
            "..."}. If the comment should NOT become a ticket, respond: {"createTicket": false, "title": null,\s
            "category": null, "priority": null, "summary": null} \s""";
    private final RestClient restClient;
    private final String apiUrl;
    private final String token;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public HuggingFaceClient(@Value("${huggingface.api.url}") String apiUrl,
                             @Value("${huggingface.api.token}") String token,
                             @Value("${huggingface.api.model}") String model) {

        this.restClient = RestClient.create();
        this.apiUrl = apiUrl;
        this.token = token;
        this.model = model;
    }

    public AiResult analyze(String commentText) {
        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.1,
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", commentText)
                )
        );

        ChatResponse response = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(ChatResponse.class);

        String content = response.choices().get(0).message().content();

        return objectMapper.readValue(content, AiResult.class);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ChatResponse(List<Choice> choices) {

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Choice(Message message) {

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Message(String content) {

    }

}
