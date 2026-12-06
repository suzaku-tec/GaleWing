package com.galewings.dto.ai.systemone;

import java.util.Map;

public record Answer(
        String type,
        String choice,
        Map<String, Double> probabilities,
        Double confidence,
        Double noul
) {
}