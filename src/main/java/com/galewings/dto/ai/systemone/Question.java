package com.galewings.dto.ai.systemone;

import java.util.Map;

public record Question(
        String type,
        String instructions,
        Map<String, String> criteria
) {
}


