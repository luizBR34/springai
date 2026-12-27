package com.example.springai.model;

import java.util.List;

public record SummarizationResponse(
        List<String> actionItems,
        List<String> decisions,
        String errorMessage) {
}
