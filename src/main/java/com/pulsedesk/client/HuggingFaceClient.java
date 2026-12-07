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
            a ticket. INSTRUCTIONS: Only create a ticket if the comment is about our application (its features, \s
            account, billing or usage). Comments about unrelated things (e.g. "my car doesn't work") are NOT tickets. \s
            If a comment talks about how things could be improved or changed, consider it as\s
            a ticket! If it becomes a ticket, return a title, a category that must be one of those things mentioned\s
            (bug / feature / billing / account / other). Categories: bug = something existing doesn't work; feature = \s
            request for new functionality; billing = payments, charges, refunds; account = login, password, profile \s
            access; If those first four don’t apply, then category is other.\s
            Give a priority (low / medium / high). Priority rules: - high: the app crashes, data is lost, security \s
            problems or payment/billing errors. (example : "My account was hacked", "App crashed on login", "I was \s
            charged twice"). - medium: a feature does not work as expected, but the app is still usable (example: \s
            "Search button doesn't respond", "Export to PDF format fails"). - low: small visual bugs, typos or just \s
            improvement suggestions (example: "Button color is too dark", "Please add white/dark mode"). \s
            Category, priority must be hard coded and one of those things that I’ve mentioned. The title must be \s
            a short, clear label of the issue of 3-6 words in correct English, written in your own words. Never copy \s
            the comment text. Summary: one full sentence that describes the problem in more detail than the title.\s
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
