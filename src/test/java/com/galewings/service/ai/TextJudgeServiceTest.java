package com.galewings.service.ai;

import com.galewings.config.OllamaConfig;
import com.galewings.dto.TextJudgeResult;
import com.galewings.dto.ai.agent.PersonalityDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(TextJudgeService.class)
@Import(OllamaConfig.class)
class TextJudgeServiceTest {

    @Autowired
    TextJudgeService textJudgeService;

    @Autowired
    MockRestServiceServer server;

    @Test
    void testJudge() {
        // Arrange
        String text = "This is a sample text to be judged.";

        server.expect(requestTo("http://localhost:11434/v1/systemone"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        """
                                {
                                  "answers": {
                                    "value": {
                                      "choice": "high",
                                      "confidence": 0.9,
                                      "probabilities": {
                                        "high": 0.8,
                                        "medium": 0.15,
                                        "low": 0.05
                                      }
                                    },
                                    "useful": {
                                      "noul": 0.85
                                    }
                                  }
                                }
                                """,
                        MediaType.APPLICATION_JSON
                ));

        // Act
        TextJudgeResult result = textJudgeService.judge(text);


        // Assert
        assertNotNull(result);
        assertEquals("high", result.label());
        assertTrue(result.recommended());
        assertEquals(0.85, result.usefulProbability(), 0.0001);
    }

    @Test
    void testJudgeState() {
        // Arrange
        Map<String, String> state = Map.of("test_key", "test_value");

        server.expect(requestTo("http://localhost:11434/v1/systemone"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        """
                                {
                                  "answers": {
                                    "value": {
                                      "choice": "high",
                                      "confidence": 0.9,
                                      "probabilities": {
                                        "high": 0.8,
                                        "medium": 0.15,
                                        "low": 0.05
                                      }
                                    },
                                    "useful": {
                                      "noul": 0.85
                                    }
                                  }
                                }
                                """,
                        MediaType.APPLICATION_JSON
                ));

        // Act
        TextJudgeResult result = textJudgeService.judge(state);


        // Assert
        assertNotNull(result);
        assertEquals("high", result.label());
        assertTrue(result.recommended());
        assertEquals(0.85, result.usefulProbability(), 0.0001);
    }

    @Test
    void testCreateState() {
        // Arrange
        String role = "test-role";
        List<String> interests = List.of("test1", "test2");
        String title = "test-title";
        PersonalityDto personalityDto = new PersonalityDto();

        Map<String, Map<String, ?>> result = textJudgeService.createState(role, interests, title, personalityDto);

        // Assert
        assertNotNull(result);
        assertNotNull(result.get("reader"));
        assertNotNull(result.get("article"));
        assertEquals(role, result.get("reader").get("role"));
        assertEquals(interests, result.get("reader").get("interests"));
        assertEquals(personalityDto, result.get("reader").get("preferences"));
        assertEquals(title, result.get("article").get("body"));
    }
}