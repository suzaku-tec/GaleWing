package com.galewings.dto;

public record TextJudgeResult(
        String label,
        double highProbability,
        double mediumProbability,
        double lowProbability,
        double confidence,
        double usefulProbability,
        boolean recommended
) {
}
