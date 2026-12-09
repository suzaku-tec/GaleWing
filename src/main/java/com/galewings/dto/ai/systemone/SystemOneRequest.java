package com.galewings.dto.ai.systemone;

import java.util.Map;

public record SystemOneRequest(
        String model,
        Object state,
        Map<String, Question> questions
) {
}

