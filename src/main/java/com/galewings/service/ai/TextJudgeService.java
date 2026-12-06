package com.galewings.service.ai;

import com.galewings.dto.TextJudgeResult;
import com.galewings.dto.ai.agent.PersonalityDto;
import com.galewings.dto.ai.systemone.Question;
import com.galewings.dto.ai.systemone.SystemOneRequest;
import com.galewings.dto.ai.systemone.SystemOneResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class TextJudgeService {

    private static final String MODEL = "tev1:4b";

    private final RestClient ollamaRestClient;

    private static final String VALUE = "value";

    private static final String USEFUL = "useful";

    private enum QuestionLevel {
        HIGH("high"),
        MEDIUM("medium"),
        LOW("low"),
        ;

        public final String value;

        QuestionLevel(String value) {
            this.value = value;
        }
    }

    public TextJudgeService(@Qualifier("ollamaRestClient") RestClient ollamaRestClient) {
        this.ollamaRestClient = ollamaRestClient;
    }

    public TextJudgeResult judge(String text) {
        var request = createRequest(text);

        SystemOneResponse response = ollamaRestClient.post()
                .uri("/v1/systemone")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(SystemOneResponse.class);

        if (response == null || response.answers() == null) {
            throw new IllegalStateException("Ollamaから判定結果を取得できませんでした。");
        }

        return toResult(response);
    }

    public TextJudgeResult judge(Map<String, ?> state) {
        var request = createRequest(state);

        SystemOneResponse response = ollamaRestClient.post()
                .uri("/v1/systemone")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(SystemOneResponse.class);

        if (response == null || response.answers() == null) {
            throw new IllegalStateException("Ollamaから判定結果を取得できませんでした。");
        }

        return toResult(response);
    }

    private SystemOneRequest createRequest(String text) {
        return new SystemOneRequest(
                MODEL,
                text,
                Map.of(
                        VALUE, new Question(
                                "choice",
                                "この文章は読む価値がありますか？",
                                Map.of(
                                        QuestionLevel.HIGH.value, "新規性、具体性、実用性、正確性が高く、読者にとって明確な価値がある",
                                        QuestionLevel.MEDIUM.value, "部分的に役立つが、情報が薄いか一般的である",
                                        QuestionLevel.LOW.value, "広告、重複、断片、根拠のない主張などで読む価値が低い"
                                )
                        ),
                        USEFUL, new Question(
                                "noul",
                                "読者が行動や判断に使える実用的な情報を含みますか？",
                                Map.of(
                                        "true", "具体的な手順、根拠、判断材料、実務上の意味が含まれる",
                                        "false", "一般論、広告、断片、根拠のない主張が中心である"
                                )
                        )
                )
        );
    }

    private SystemOneRequest createRequest(Map<String, ?> state) {
        return new SystemOneRequest(
                MODEL,
                state,
                Map.of(
                        VALUE, new Question(
                                "choice",
                                "この文章は読む価値がありますか？",
                                Map.of(
                                        QuestionLevel.HIGH.value, "新規性、具体性、実用性、正確性が高く、読者にとって明確な価値がある",
                                        QuestionLevel.MEDIUM.value, "部分的に役立つが、情報が薄いか一般的である",
                                        QuestionLevel.LOW.value, "広告、重複、断片、根拠のない主張などで読む価値が低い"
                                )
                        ),
                        USEFUL, new Question(
                                "noul",
                                "読者が行動や判断に使える実用的な情報を含みますか？",
                                Map.of(
                                        "true", "具体的な手順、根拠、判断材料、実務上の意味が含まれる",
                                        "false", "一般論、広告、断片、根拠のない主張が中心である"
                                )
                        )
                )
        );
    }

    public Map<String, Map<String, ?>> createState(String roleName, List<String> interests, String title, PersonalityDto preferences) {

        return Map.of(
                "reader", Map.of(
                        "role", roleName,
                        "interests", interests,
                        "preferences", preferences
                ),
                "article", Map.of(
                        "body", title
                )
        );
    }

    private TextJudgeResult toResult(SystemOneResponse response) {
        var value = response.answers().get(VALUE);
        var useful = response.answers().get(USEFUL);

        if (value == null || useful == null) {
            throw new IllegalStateException("判定結果の形式が不正です。");
        }

        var probabilities = value.probabilities();
        double high = probability(probabilities, QuestionLevel.HIGH.value);
        double medium = probability(probabilities, QuestionLevel.MEDIUM.value);
        double low = probability(probabilities, QuestionLevel.LOW.value);
        double usefulProbability = useful.noul() == null ? 0.0 : useful.noul();

        String label = value.choice() == null ? "unknown" : value.choice();
        boolean recommended = QuestionLevel.HIGH.value.equals(label) && usefulProbability >= 0.7;

        return new TextJudgeResult(
                label,
                high,
                medium,
                low,
                value.confidence() == null ? 0.0 : value.confidence(),
                usefulProbability,
                recommended
        );
    }

    private double probability(Map<String, Double> probabilities, String key) {
        if (probabilities == null) {
            return 0.0;
        }
        Double value = probabilities.get(key);
        return value == null ? 0.0 : value;
    }
}