package com.example.springai.service;

import com.example.springai.exceptions.OpenAIChatException;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    @Value("${spring.ai.openai.api-key}")
    private String OPENAI_API_KEY;

    //private static final String OPENAI_API_KEY = "OPENAI_API_KEY";
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    private static final String OPENAI_MODEL = "gpt-6-luna";

    private static final String CONTENT_TYPE_VALUE = "application/json";

    private final static String SYSTEM_PROMPT = "You are a helpful assistant that summarize any given content. " +
            "Ensure the summary is concise, informative, and captures the key points. " +
            "Use a friendly and approachable tone while maintaining professionalism." +
            "Do not answer anything other than the summarization. If the question is not about summarization, respond with 'I can only help with summarization tasks.'";

    private final ObjectMapper objectMapper;

    public OpenAIService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String chat(String prompt) throws OpenAIChatException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            var request = getRequest(prompt);
            var response = httpClient.execute(request, resp -> EntityUtils.toString(resp.getEntity()));
            return parseResponse(response);
        } catch (Exception e) {
            throw new OpenAIChatException("Error occurred while communicating with OpenAI API", e);
        }
    }


    private HttpPost getRequest(String prompt) {
        var request = new HttpPost(OPENAI_API_URL);
        request.addHeader(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE_VALUE);
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + OPENAI_API_KEY);

        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "content", prompt
        );
        Map<String, Object> systemMessage = Map.of(
                "role", "system",
                "content", SYSTEM_PROMPT
        );
        Map<String, Object> body = Map.of(
                "model", OPENAI_MODEL,
                "messages", List.of(systemMessage, userMessage)
        );
        String requestBody = objectMapper.writeValueAsString(body);
        request.setEntity(new StringEntity(requestBody));
        return request;
    }


    private String parseResponse(String response) {
        Map<?, ?> openAIResponse = objectMapper.readValue(response, Map.class);
        Object choicesValue = openAIResponse.get("choices");
        if (!(choicesValue instanceof List<?> choices) || choices.isEmpty()
                || !(choices.get(0) instanceof Map<?, ?> firstChoice)
                || !(firstChoice.get("message") instanceof Map<?, ?> message)
                || !(message.get("content") instanceof String content)) {
            throw new IllegalStateException("OpenAI response does not contain assistant message content");
        }
        return content;
    }
}
