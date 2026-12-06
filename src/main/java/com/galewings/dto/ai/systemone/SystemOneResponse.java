package com.galewings.dto.ai.systemone;

import java.util.Map;

public record SystemOneResponse(
        String model,
        Map<String, Answer> answers
) {
}
